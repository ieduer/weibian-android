package net.bdfz.weibian

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import net.bdfz.weibian.network.ApiClient
import net.bdfz.weibian.network.ApiException
import net.bdfz.weibian.network.ForumSignInExchange
import net.bdfz.weibian.security.AppSession
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class ForumSignInExchangeTest {
    private lateinit var server: HttpServer
    private lateinit var baseUrl: String
    private val replyStatus = AtomicInteger(200)
    private val replyBody = AtomicReference(SUCCESS)
    private val meStatus = AtomicInteger(200)
    private val meBody = AtomicReference("""{"slug":"reader-1","displayName":"Canonical Name"}""")
    private val calls = mutableListOf<String>()
    private val exchangeCalls = AtomicInteger(0)
    private val redirectTargetCalls = AtomicInteger(0)
    private val lastMethod = AtomicReference("")
    private val lastBody = AtomicReference("")
    private val lastContentType = AtomicReference<String?>(null)
    private val lastOrigin = AtomicReference<String?>(null)
    private val lastCookie = AtomicReference<String?>(null)
    private val meCookie = AtomicReference<String?>(null)

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        baseUrl = "http://127.0.0.1:${server.address.port}"
        server.createContext("/api/session/native-exchange") { exchange ->
            synchronized(calls) { calls += "exchange" }
            exchangeCalls.incrementAndGet()
            lastMethod.set(exchange.requestMethod)
            lastBody.set(exchange.requestBody.bufferedReader().use { it.readText() })
            lastContentType.set(exchange.requestHeaders.getFirst("Content-Type"))
            lastOrigin.set(exchange.requestHeaders.getFirst("Origin"))
            lastCookie.set(exchange.requestHeaders.getFirst("Cookie"))
            if (replyStatus.get() in 300..399) {
                exchange.responseHeaders.add("Location", "$baseUrl/elsewhere")
            }
            exchange.respond(replyStatus.get(), replyBody.get())
        }
        server.createContext("/api/me") { exchange ->
            synchronized(calls) { calls += "me" }
            meCookie.set(exchange.requestHeaders.getFirst("Cookie"))
            exchange.respond(meStatus.get(), meBody.get())
        }
        server.createContext("/elsewhere") { exchange ->
            redirectTargetCalls.incrementAndGet()
            exchange.requestBody.use { it.readBytes() }
            exchange.respond(200, SUCCESS)
        }
        server.start()
    }

    @After
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun `exchange posts exactly the contract body with no origin and no cookie`() {
        val claimed = exchange().exchange(CODE, VERIFIER)

        assertEquals("POST", lastMethod.get())
        assertEquals("application/json", lastContentType.get())
        assertNull(lastOrigin.get())
        assertNull(lastCookie.get())
        val body = JSONObject(lastBody.get())
        assertEquals(setOf("client", "code", "codeVerifier"), body.keys().asSequence().toSet())
        assertEquals("weibian-android", body.getString("client"))
        assertEquals(CODE, body.getString("code"))
        assertEquals(VERIFIER, body.getString("codeVerifier"))

        assertEquals("reader-1", claimed.slug)
        assertEquals("bdfz_uc_session=$TOKEN", claimed.cookie)
        assertEquals(1, exchangeCalls.get())
    }

    @Test
    fun `sign in is confirmed through me like a password sign in before a session is returned`() {
        val session = signIn()

        assertEquals(listOf("exchange", "me"), synchronized(calls) { calls.toList() })
        assertEquals("bdfz_uc_session=$TOKEN", meCookie.get())
        assertEquals("reader-1", session.slug)
        // The stored identity is the one `/api/me` states, not the one the exchange claimed.
        assertEquals("Canonical Name", session.displayName)
        assertEquals("bdfz_uc_session=$TOKEN", session.cookie)
        assertFalse(session.toString().contains(CODE))
        assertFalse(session.toString().contains(VERIFIER))
    }

    @Test
    fun `sign in fails closed when me resolves the token to another account`() {
        meBody.set("""{"slug":"reader-2","displayName":"Someone Else"}""")

        val error = assertThrows(ApiException::class.java) { signIn() }

        assertEquals(409, error.status)
        assertEquals(FAILED, error.message)
    }

    @Test
    fun `sign in fails calmly when me rejects or cannot describe the new session`() {
        meStatus.set(401)
        meBody.set("""{"ok":false,"message":"server wording $TOKEN"}""")
        val rejected = assertThrows(ApiException::class.java) { signIn() }
        assertEquals(401, rejected.status)
        assertEquals(FAILED, rejected.message)

        meStatus.set(200)
        meBody.set("""{"slug":"Not A Slug"}""")
        val malformed = assertThrows(ApiException::class.java) { signIn() }
        assertEquals(FAILED, malformed.message)

        assertEquals(2, exchangeCalls.get())
    }

    @Test
    fun `network loss during confirmation is reported as a network failure`() {
        val error = assertThrows(ApiException::class.java) {
            exchange().signIn(CODE, VERIFIER) { throw IOException("connection reset $TOKEN") }
        }

        assertEquals(0, error.status)
        assertEquals(NETWORK, error.message)
        assertTrue(error.cause is IOException)
    }

    @Test
    fun `expired or used code is a calm failure and is not retried`() {
        replyStatus.set(401)
        replyBody.set("""{"ok":false,"error":"invalid_grant $CODE"}""")

        val error = assertThrows(ApiException::class.java) { signIn() }

        assertEquals(401, error.status)
        assertEquals("这次登录已失效，请再试一次。", error.message)
        assertEquals(listOf("exchange"), synchronized(calls) { calls.toList() })
    }

    @Test
    fun `any status other than 200 fails without repeating the server wording`() {
        listOf(201, 204, 400, 403, 429, 500).forEach { code ->
            replyStatus.set(code)
            replyBody.set(if (code == 204) "" else SUCCESS.replace("}}", """},"message":"$VERIFIER"}"""))

            val error = assertThrows(ApiException::class.java) { signIn() }

            assertEquals(code, error.status)
            assertEquals(FAILED, error.message)
        }
        assertFalse(synchronized(calls) { "me" in calls })
    }

    @Test
    fun `unexpected success shapes fail before any session is confirmed`() {
        listOf(
            """{"ok":false,"client":"weibian-android","token":"$TOKEN","user":{"slug":"reader-1"}}""",
            """{"ok":"true","client":"weibian-android","token":"$TOKEN","user":{"slug":"reader-1"}}""",
            """{"client":"weibian-android","token":"$TOKEN","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"recite-android","token":"$TOKEN","user":{"slug":"reader-1"}}""",
            """{"ok":true,"token":"$TOKEN","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":null,"user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":12345,"user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"a; other=1","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"a b","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"a\r\nX-Injected: 1","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"${"a".repeat(4097)}","user":{"slug":"reader-1"}}""",
            """{"ok":true,"client":"weibian-android","token":"$TOKEN"}""",
            """{"ok":true,"client":"weibian-android","token":"$TOKEN","user":{"slug":""}}""",
            """{"ok":true,"client":"weibian-android","token":"$TOKEN","user":{"slug":null}}""",
            "not json",
            "",
        ).forEach { body ->
            replyBody.set(body)

            val error = assertThrows(body, ApiException::class.java) { signIn() }

            assertEquals(body, FAILED, error.message)
        }
        assertFalse(synchronized(calls) { "me" in calls })
    }

    @Test
    fun `oversized reply fails instead of being read into memory`() {
        replyBody.set(SUCCESS.replace("}}", """},"pad":"${"x".repeat(70_000)}"}"""))

        val error = assertThrows(ApiException::class.java) { signIn() }

        assertEquals(FAILED, error.message)
        assertFalse(synchronized(calls) { "me" in calls })
    }

    @Test
    fun `redirect is not followed with the one time code`() {
        listOf(301, 302, 307, 308).forEach { code ->
            replyStatus.set(code)

            val error = assertThrows(ApiException::class.java) { signIn() }

            assertEquals(code, error.status)
            assertEquals(FAILED, error.message)
        }
        assertEquals(0, redirectTargetCalls.get())
    }

    @Test
    fun `network failure has no status and is not retried`() {
        server.stop(0)

        val error = assertThrows(ApiException::class.java) { signIn() }

        assertEquals(0, error.status)
        assertEquals(NETWORK, error.message)
        assertTrue(error.cause != null)
        assertEquals(0, exchangeCalls.get())
    }

    private fun exchange() = ForumSignInExchange(userCenterUrl = baseUrl)

    /** The production wiring: the exchange, then ApiClient's own `/api/me` confirmation. */
    private fun signIn(): AppSession =
        exchange().signIn(CODE, VERIFIER, ApiClient(userCenterUrl = baseUrl)::validateSession)

    private fun HttpExchange.respond(status: Int, body: String) {
        val bytes = body.toByteArray()
        responseHeaders.add("Content-Type", "application/json")
        if (bytes.isEmpty()) {
            sendResponseHeaders(status, -1)
            close()
        } else {
            sendResponseHeaders(status, bytes.size.toLong())
            responseBody.use { it.write(bytes) }
        }
    }

    private companion object {
        const val VERIFIER = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
        const val TOKEN = "opaque.session-token_0123456789"
        const val FAILED = "登录未完成，请再试一次。"
        const val NETWORK = "网络暂时不可用，请稍后再试。"
        val CODE = "0123456789abcdef".repeat(4)
        val SUCCESS =
            """{"ok":true,"client":"weibian-android","token":"$TOKEN","user":{"slug":"reader-1","displayName":"Reader One"}}"""
    }
}
