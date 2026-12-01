package net.bdfz.weibian.network

import net.bdfz.weibian.BuildConfig
import net.bdfz.weibian.auth.ForumSignIn
import net.bdfz.weibian.security.AppSession
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Trades the one-time code from the browser callback for a User Center session.
 *
 * This sits beside [ApiClient] instead of inside it because `ApiClient.kt` is one of the
 * digest-pinned reviewed surfaces checked by `scripts/verify-inactive-candidate.mjs`; a sign-in
 * change must not move that anchor.
 *
 * Every failure leaves here as an [ApiException] with wording written for the account card.
 * The server's own text is never shown or kept: it is not written for this screen and could
 * repeat the code.
 */
class ForumSignInExchange(
    private val userCenterUrl: String = BuildConfig.USER_CENTER_URL,
    client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        // The code lives 90 seconds, so there is nothing to gain from waiting longer than this.
        .callTimeout(45, TimeUnit.SECONDS)
        .build(),
) {
    // The one-time code and verifier must reach User Center only, so a redirect is a failure.
    private val client = client.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    /**
     * The whole sign-in: exchange the code, then confirm the session exactly as a password
     * sign-in does. [confirmSession] is [ApiClient.validateSession], which asks `/api/me` and
     * applies this app's own slug and cookie rules before a session may be stored.
     *
     * The code is single-use, so nothing here is retried.
     */
    fun signIn(
        code: String,
        codeVerifier: String,
        confirmSession: (AppSession) -> AppSession,
    ): AppSession {
        val claimed = exchange(code, codeVerifier)
        return try {
            confirmSession(claimed)
        } catch (error: ApiException) {
            throw ApiException(FORUM_SIGN_IN_FAILED, error.status)
        } catch (error: IOException) {
            throw networkFailure(error)
        } catch (_: RuntimeException) {
            // `/api/me` answered with an identity this app refuses (shape, slug or cookie rules).
            throw ApiException(FORUM_SIGN_IN_FAILED)
        }
    }

    /** Only HTTP 200 with the exact expected shape counts. The result is not yet confirmed. */
    internal fun exchange(code: String, codeVerifier: String): AppSession {
        val body = JSONObject()
            .put("client", ForumSignIn.CLIENT)
            .put("code", code)
            .put("codeVerifier", codeVerifier)
            .toString()
            .toByteArray(Charsets.UTF_8)
        val request = Request.Builder()
            .url("${userCenterUrl.trimEnd('/')}${ForumSignIn.EXCHANGE_PATH}")
            // A byte body keeps the header at exactly `application/json`. No Origin and no
            // Cookie are added: this client has no cookie jar and sets neither header.
            .post(body.toRequestBody(PLAIN_JSON))
            .build()
        val (status, text) = try {
            client.newCall(request).execute().use { response ->
                val source = response.body.source()
                source.request(MAX_RESPONSE_BYTES + 1)
                if (source.buffer.size > MAX_RESPONSE_BYTES) {
                    throw ApiException(FORUM_SIGN_IN_FAILED, response.code)
                }
                response.code to source.buffer.readUtf8()
            }
        } catch (error: ApiException) {
            throw error
        } catch (error: IOException) {
            throw networkFailure(error)
        }
        if (status == 401) throw ApiException(FORUM_SIGN_IN_EXPIRED, 401)
        if (status != 200) throw ApiException(FORUM_SIGN_IN_FAILED, status)

        val payload = runCatching { JSONObject(text) }.getOrNull()
        val token = payload?.stringOrEmpty("token").orEmpty()
        val user = payload?.optJSONObject("user")
        val slug = user?.stringOrEmpty("slug").orEmpty()
        if (
            payload == null ||
            payload.opt("ok") != true ||
            payload.stringOrEmpty("client") != ForumSignIn.CLIENT ||
            !SESSION_TOKEN.matches(token) ||
            slug.isBlank()
        ) {
            throw ApiException(FORUM_SIGN_IN_FAILED, status)
        }
        return AppSession(
            slug = slug,
            displayName = user?.stringOrEmpty("displayName").orEmpty().ifBlank { slug },
            cookie = "bdfz_uc_session=$token",
        )
    }

    private fun networkFailure(cause: IOException): ApiException =
        ApiException(FORUM_SIGN_IN_NETWORK).apply { initCause(cause) }

    private companion object {
        const val MAX_RESPONSE_BYTES = 64L * 1024
        val PLAIN_JSON = "application/json".toMediaType()

        // RFC 6265 cookie-octet: the token is sent back as a cookie value, so nothing that
        // could split or extend the Cookie header is accepted. Every match also satisfies
        // ApiClient's own session-cookie rule, which `/api/me` confirmation applies again.
        val SESSION_TOKEN = Regex("[\\x21\\x23-\\x2B\\x2D-\\x3A\\x3C-\\x5B\\x5D-\\x7E]{1,4096}")
    }
}

internal const val FORUM_SIGN_IN_FAILED = "登录未完成，请再试一次。"
internal const val FORUM_SIGN_IN_EXPIRED = "这次登录已失效，请再试一次。"
internal const val FORUM_SIGN_IN_NETWORK = "网络暂时不可用，请稍后再试。"

/** Only a real JSON string counts; JSON null, a missing key and other types all read as empty. */
private fun JSONObject.stringOrEmpty(name: String): String = (opt(name) as? String).orEmpty()
