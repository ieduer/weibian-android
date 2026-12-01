package net.bdfz.weibian.auth

import org.json.JSONObject
import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.io.encoding.Base64

/**
 * One browser sign-in attempt. It is written to the encrypted store before the browser opens,
 * so the attempt survives the app process being killed while the browser is in front.
 */
data class PendingSignIn(
    val state: String,
    val codeVerifier: String,
    val createdAtEpochMillis: Long,
) {
    init {
        require(ForumSignIn.STATE_PATTERN.matches(state))
        require(ForumSignIn.VERIFIER_PATTERN.matches(codeVerifier))
        require(createdAtEpochMillis >= 0)
    }

    /** A clock that moved backwards makes the age unknowable, so that also counts as expired. */
    fun isExpired(nowEpochMillis: Long): Boolean {
        val age = nowEpochMillis - createdAtEpochMillis
        return age < 0 || age > ForumSignIn.PENDING_MAX_AGE_MILLIS
    }

    fun toJson(): String = JSONObject()
        .put(KEY_STATE, state)
        .put(KEY_VERIFIER, codeVerifier)
        .put(KEY_CREATED_AT, createdAtEpochMillis)
        .toString()

    override fun toString(): String = "PendingSignIn(<redacted>)"

    companion object {
        private const val KEY_STATE = "state"
        private const val KEY_VERIFIER = "codeVerifier"
        private const val KEY_CREATED_AT = "createdAt"

        fun fromJsonOrNull(json: String): PendingSignIn? = runCatching {
            val stored = JSONObject(json)
            PendingSignIn(
                state = stored.getString(KEY_STATE),
                codeVerifier = stored.getString(KEY_VERIFIER),
                createdAtEpochMillis = stored.getLong(KEY_CREATED_AT),
            )
        }.getOrNull()
    }
}

/** The parts of a callback link the app looks at, after the link itself was accepted. */
data class CallbackParams(
    val state: String?,
    val code: String?,
    val error: String?,
) {
    override fun toString(): String = "CallbackParams(<redacted>)"
}

sealed interface CallbackOutcome {
    /** Not this app's pending attempt: say nothing, keep the attempt, never call the server. */
    data object Ignored : CallbackOutcome

    /** The right attempt, returned after it expired. */
    data object Expired : CallbackOutcome

    /** The person declined on the confirmation page. */
    data object Cancelled : CallbackOutcome

    /** The right attempt, but the link carries no usable one-time code. */
    data object Failed : CallbackOutcome

    class Authorized(val code: String, val codeVerifier: String) : CallbackOutcome {
        override fun toString(): String = "Authorized(<redacted>)"
    }
}

/**
 * Forum sign-in through the system browser: the User Center contract for the registered
 * standalone client `weibian-android`. Everything here is plain Kotlin so it runs in JVM tests.
 */
object ForumSignIn {
    const val CLIENT = "weibian-android"
    const val AUTHORIZE_PATH = "/api/native/app/authorize"
    const val EXCHANGE_PATH = "/api/session/native-exchange"
    const val CALLBACK_SCHEME = "https"
    const val CALLBACK_HOST = "my.bdfz.net"
    const val CALLBACK_PATH = "/native/weibian/callback"
    const val PENDING_MAX_AGE_MILLIS = 10 * 60 * 1000L

    internal val STATE_PATTERN = Regex("[A-Za-z0-9_-]{43,128}")
    internal val VERIFIER_PATTERN = Regex("[A-Za-z0-9._~-]{43,128}")
    private val CODE_PATTERN = Regex("[0-9a-f]{64}")
    private const val MAX_CALLBACK_LENGTH = 2048
    private const val RANDOM_BYTES = 32
    private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)

    fun secureRandomBytes(count: Int): ByteArray = ByteArray(count).also(SecureRandom()::nextBytes)

    fun newAttempt(
        nowEpochMillis: Long,
        randomBytes: (Int) -> ByteArray = ::secureRandomBytes,
    ): PendingSignIn = PendingSignIn(
        state = base64Url.encode(randomBytes(RANDOM_BYTES)),
        codeVerifier = base64Url.encode(randomBytes(RANDOM_BYTES)),
        createdAtEpochMillis = nowEpochMillis,
    )

    /** RFC 7636 S256: base64url(SHA-256(verifier)) without padding. */
    fun codeChallenge(codeVerifier: String): String {
        require(VERIFIER_PATTERN.matches(codeVerifier)) { "Invalid PKCE verifier." }
        return base64Url.encode(
            MessageDigest.getInstance("SHA-256").digest(codeVerifier.toByteArray(Charsets.US_ASCII)),
        )
    }

    /** Every value is url-safe by construction, so nothing here needs percent-encoding. */
    fun authorizeUrl(userCenterUrl: String, attempt: PendingSignIn): String =
        "${userCenterUrl.trimEnd('/')}$AUTHORIZE_PATH" +
            "?client=$CLIENT" +
            "&state=${attempt.state}" +
            "&code_challenge=${codeChallenge(attempt.codeVerifier)}" +
            "&code_challenge_method=S256"

    /** Returns null unless the link is exactly this app's callback address with a clean query. */
    fun parseCallback(callbackUri: String?): CallbackParams? {
        if (callbackUri.isNullOrEmpty() || callbackUri.length > MAX_CALLBACK_LENGTH) return null
        val uri = try {
            URI(callbackUri)
        } catch (_: URISyntaxException) {
            return null
        }
        if (
            uri.isOpaque ||
            uri.scheme != CALLBACK_SCHEME ||
            uri.host != CALLBACK_HOST ||
            uri.rawUserInfo != null ||
            (uri.port != -1 && uri.port != 443) ||
            uri.rawPath != CALLBACK_PATH
        ) {
            return null
        }
        val query = parseUniqueQuery(uri.rawQuery) ?: return null
        return CallbackParams(
            state = query["state"],
            code = query["code"],
            error = query["error"],
        )
    }

    /**
     * Decides what a callback means for the pending attempt. Only a callback carrying the
     * pending attempt's own state can end that attempt; anything else is ignored.
     */
    fun matchCallback(
        params: CallbackParams?,
        pending: PendingSignIn?,
        nowEpochMillis: Long,
    ): CallbackOutcome {
        if (params == null || pending == null) return CallbackOutcome.Ignored
        val state = params.state ?: return CallbackOutcome.Ignored
        if (!constantTimeEquals(state, pending.state)) return CallbackOutcome.Ignored
        if (pending.isExpired(nowEpochMillis)) return CallbackOutcome.Expired
        if (params.error != null) {
            return if (params.error == "access_denied" && params.code == null) {
                CallbackOutcome.Cancelled
            } else {
                CallbackOutcome.Failed
            }
        }
        val code = params.code?.takeIf(CODE_PATTERN::matches) ?: return CallbackOutcome.Failed
        return CallbackOutcome.Authorized(code = code, codeVerifier = pending.codeVerifier)
    }

    private fun parseUniqueQuery(rawQuery: String?): Map<String, String>? {
        if (rawQuery.isNullOrEmpty()) return emptyMap()
        val result = LinkedHashMap<String, String>()
        for (entry in rawQuery.split('&')) {
            val parts = entry.split('=', limit = 2)
            val key = decodeOrNull(parts[0]) ?: return null
            val value = decodeOrNull(parts.getOrElse(1) { "" }) ?: return null
            if (key.isEmpty() || result.put(key, value) != null) return null
        }
        return result
    }

    private fun decodeOrNull(value: String): String? = try {
        URLDecoder.decode(value, "UTF-8")
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun constantTimeEquals(left: String, right: String): Boolean = MessageDigest.isEqual(
        left.toByteArray(Charsets.UTF_8),
        right.toByteArray(Charsets.UTF_8),
    )
}

/** Where the pending attempt lives. A write must be on disk before it returns. */
interface PendingSignInStore {
    fun readPendingSignIn(): PendingSignIn?

    fun writePendingSignIn(pending: PendingSignIn)

    fun clearPendingSignIn()
}

/** Owns the single pending attempt: a fresh one per start, ended by the first matching callback. */
class ForumSignInCoordinator(
    private val store: PendingSignInStore,
    private val userCenterUrl: String,
    private val now: () -> Long = System::currentTimeMillis,
    private val randomBytes: (Int) -> ByteArray = ForumSignIn::secureRandomBytes,
) {
    /** Replaces any earlier attempt and returns the address to open in the browser. */
    @Synchronized
    fun begin(): String {
        val attempt = ForumSignIn.newAttempt(now(), randomBytes)
        store.writePendingSignIn(attempt)
        return ForumSignIn.authorizeUrl(userCenterUrl, attempt)
    }

    /**
     * Ends the pending attempt when the callback belongs to it, whatever the result, so a
     * callback can be acted on at most once. An unrelated callback leaves the attempt alone.
     */
    @Synchronized
    fun claim(callbackUri: String?): CallbackOutcome {
        val params = ForumSignIn.parseCallback(callbackUri) ?: return CallbackOutcome.Ignored
        val outcome = ForumSignIn.matchCallback(params, store.readPendingSignIn(), now())
        if (outcome != CallbackOutcome.Ignored) store.clearPendingSignIn()
        return outcome
    }

    @Synchronized
    fun cancel() {
        store.clearPendingSignIn()
    }

    @Synchronized
    fun dropExpired() {
        val pending = store.readPendingSignIn() ?: return
        if (pending.isExpired(now())) store.clearPendingSignIn()
    }
}
