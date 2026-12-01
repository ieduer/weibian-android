package net.bdfz.weibian

import net.bdfz.weibian.auth.CallbackOutcome
import net.bdfz.weibian.auth.ForumSignIn
import net.bdfz.weibian.auth.ForumSignInCoordinator
import net.bdfz.weibian.auth.PendingSignIn
import net.bdfz.weibian.auth.PendingSignInStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ForumSignInTest {
    private val pending = PendingSignIn(
        state = STATE,
        codeVerifier = RFC_VERIFIER,
        createdAtEpochMillis = CREATED_AT,
    )

    @Test
    fun `challenge matches RFC 7636 appendix B`() {
        assertEquals(RFC_CHALLENGE, ForumSignIn.codeChallenge(RFC_VERIFIER))
    }

    @Test
    fun `challenge rejects a verifier outside the PKCE rules`() {
        assertThrows(IllegalArgumentException::class.java) {
            ForumSignIn.codeChallenge("a".repeat(42))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ForumSignIn.codeChallenge("a".repeat(129))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ForumSignIn.codeChallenge("a".repeat(42) + "+")
        }
    }

    @Test
    fun `new attempt encodes 32 random bytes as unpadded base64url`() {
        val requested = mutableListOf<Int>()
        val attempt = ForumSignIn.newAttempt(CREATED_AT) { count ->
            requested += count
            ByteArray(count) { 0xFF.toByte() }
        }

        // 32 bytes of 0xFF: plain base64 would give '/' characters and a trailing '='.
        assertEquals(listOf(32, 32), requested)
        assertEquals("_".repeat(42) + "8", attempt.state)
        assertEquals("_".repeat(42) + "8", attempt.codeVerifier)
        assertEquals(CREATED_AT, attempt.createdAtEpochMillis)
    }

    @Test
    fun `every attempt gets a fresh state and verifier`() {
        val first = ForumSignIn.newAttempt(CREATED_AT)
        val second = ForumSignIn.newAttempt(CREATED_AT)

        listOf(first.state, first.codeVerifier, second.state, second.codeVerifier).forEach {
            assertTrue(Regex("[A-Za-z0-9_-]{43}").matches(it))
        }
        assertEquals(
            4,
            setOf(first.state, first.codeVerifier, second.state, second.codeVerifier).size,
        )
    }

    @Test
    fun `authorize address follows the User Center contract`() {
        val expected = "https://my.bdfz.net/api/native/app/authorize" +
            "?client=weibian-android" +
            "&state=$STATE" +
            "&code_challenge=$RFC_CHALLENGE" +
            "&code_challenge_method=S256"

        assertEquals(expected, ForumSignIn.authorizeUrl("https://my.bdfz.net", pending))
        assertEquals(expected, ForumSignIn.authorizeUrl("https://my.bdfz.net/", pending))
        assertFalse(expected.contains(RFC_VERIFIER))
    }

    @Test
    fun `valid callback yields the code and the pending verifier`() {
        val outcome = outcomeOf("$CALLBACK?code=$CODE&state=$STATE")

        assertTrue(outcome is CallbackOutcome.Authorized)
        outcome as CallbackOutcome.Authorized
        assertEquals(CODE, outcome.code)
        assertEquals(RFC_VERIFIER, outcome.codeVerifier)
    }

    @Test
    fun `parameter order does not matter`() {
        assertTrue(outcomeOf("$CALLBACK?state=$STATE&code=$CODE") is CallbackOutcome.Authorized)
    }

    @Test
    fun `access denied is a cancel`() {
        assertSame(
            CallbackOutcome.Cancelled,
            outcomeOf("$CALLBACK?error=access_denied&state=$STATE"),
        )
    }

    @Test
    fun `other errors and mixed shapes fail`() {
        assertSame(CallbackOutcome.Failed, outcomeOf("$CALLBACK?error=server_error&state=$STATE"))
        assertSame(
            CallbackOutcome.Failed,
            outcomeOf("$CALLBACK?error=access_denied&code=$CODE&state=$STATE"),
        )
    }

    @Test
    fun `wrong or missing state is ignored`() {
        val otherState = "B".repeat(43)

        assertSame(CallbackOutcome.Ignored, outcomeOf("$CALLBACK?code=$CODE&state=$otherState"))
        assertSame(CallbackOutcome.Ignored, outcomeOf("$CALLBACK?code=$CODE"))
        assertSame(CallbackOutcome.Ignored, outcomeOf("$CALLBACK?code=$CODE&state="))
        assertSame(
            CallbackOutcome.Ignored,
            outcomeOf("$CALLBACK?error=access_denied&state=$otherState"),
        )
        assertSame(CallbackOutcome.Ignored, outcomeOf(CALLBACK))
    }

    @Test
    fun `missing code fails without a code to exchange`() {
        assertSame(CallbackOutcome.Failed, outcomeOf("$CALLBACK?state=$STATE"))
        assertSame(CallbackOutcome.Failed, outcomeOf("$CALLBACK?code=&state=$STATE"))
    }

    @Test
    fun `malformed code fails`() {
        listOf(
            CODE.dropLast(1),
            CODE + "0",
            CODE.uppercase(),
            "g" + CODE.drop(1),
            CODE.dropLast(3) + "%20a",
        ).forEach { code ->
            assertSame(code, CallbackOutcome.Failed, outcomeOf("$CALLBACK?code=$code&state=$STATE"))
        }
    }

    @Test
    fun `only the exact callback address is accepted`() {
        val query = "?code=$CODE&state=$STATE"
        listOf(
            "http://my.bdfz.net/native/weibian/callback$query",
            "https://my.bdfz.net.example.com/native/weibian/callback$query",
            "https://evil.example/native/weibian/callback$query",
            "https://MY.BDFZ.NET/native/weibian/callback$query",
            "https://user@my.bdfz.net/native/weibian/callback$query",
            "https://my.bdfz.net:8443/native/weibian/callback$query",
            "https://my.bdfz.net/native/weibian/callback/$query",
            "https://my.bdfz.net/native/weibian/callback/extra$query",
            "https://my.bdfz.net/native/recite/callback$query",
            "https://my.bdfz.net/native/weibian/%63allback$query",
            "https://my.bdfz.net/$query",
            "net.bdfz.weibian.direct:/native/weibian/callback$query",
            "mailto:someone@my.bdfz.net",
            "not a uri",
            "",
        ).forEach { address ->
            assertNull(address, ForumSignIn.parseCallback(address))
            assertSame(address, CallbackOutcome.Ignored, outcomeOf(address))
        }
        assertNull(ForumSignIn.parseCallback(null))
        assertNotNull(
            ForumSignIn.parseCallback("https://my.bdfz.net:443/native/weibian/callback$query"),
        )
    }

    @Test
    fun `repeated or broken query parameters are rejected`() {
        assertNull(ForumSignIn.parseCallback("$CALLBACK?code=$CODE&state=$STATE&state=$STATE"))
        assertNull(ForumSignIn.parseCallback("$CALLBACK?code=$CODE&code=$CODE&state=$STATE"))
        assertNull(ForumSignIn.parseCallback("$CALLBACK?code=$CODE&state=$STATE&=x"))
        assertNull(ForumSignIn.parseCallback("$CALLBACK?code=$CODE&state=%zz"))
        assertNull(
            ForumSignIn.parseCallback(
                "$CALLBACK?code=$CODE&state=$STATE" + "&pad=" + "x".repeat(2048),
            ),
        )
    }

    @Test
    fun `callback without a pending attempt is ignored`() {
        val params = ForumSignIn.parseCallback("$CALLBACK?code=$CODE&state=$STATE")

        assertSame(CallbackOutcome.Ignored, ForumSignIn.matchCallback(params, null, CREATED_AT))
        assertSame(CallbackOutcome.Ignored, ForumSignIn.matchCallback(null, pending, CREATED_AT))
    }

    @Test
    fun `pending attempt expires after ten minutes`() {
        val tenMinutes = 10 * 60 * 1000L
        assertEquals(tenMinutes, ForumSignIn.PENDING_MAX_AGE_MILLIS)

        assertFalse(pending.isExpired(CREATED_AT))
        assertFalse(pending.isExpired(CREATED_AT + tenMinutes))
        assertTrue(pending.isExpired(CREATED_AT + tenMinutes + 1))
        assertTrue(pending.isExpired(CREATED_AT - 1))
    }

    @Test
    fun `expired attempt never yields a code`() {
        val late = CREATED_AT + ForumSignIn.PENDING_MAX_AGE_MILLIS + 1

        assertSame(CallbackOutcome.Expired, outcomeOf("$CALLBACK?code=$CODE&state=$STATE", late))
        assertSame(
            CallbackOutcome.Expired,
            outcomeOf("$CALLBACK?error=access_denied&state=$STATE", late),
        )
        // An expired attempt is still not ended by somebody else's callback.
        assertSame(
            CallbackOutcome.Ignored,
            outcomeOf("$CALLBACK?code=$CODE&state=${"B".repeat(43)}", late),
        )
    }

    @Test
    fun `pending attempt survives a storage round trip`() {
        assertEquals(pending, PendingSignIn.fromJsonOrNull(pending.toJson()))
    }

    @Test
    fun `damaged stored attempt is dropped`() {
        listOf(
            "",
            "not json",
            "{}",
            """{"state":"$STATE","createdAt":1}""",
            """{"state":"short","codeVerifier":"$RFC_VERIFIER","createdAt":1}""",
            """{"state":"$STATE","codeVerifier":"has space ${"a".repeat(43)}","createdAt":1}""",
            """{"state":"$STATE","codeVerifier":"$RFC_VERIFIER","createdAt":-1}""",
            """{"state":"$STATE","codeVerifier":"$RFC_VERIFIER","createdAt":"soon"}""",
        ).forEach { stored ->
            assertNull(stored, PendingSignIn.fromJsonOrNull(stored))
        }
    }

    @Test
    fun `state verifier and code stay out of debug text`() {
        val authorized = outcomeOf("$CALLBACK?code=$CODE&state=$STATE")
        val params = ForumSignIn.parseCallback("$CALLBACK?code=$CODE&state=$STATE")

        listOf(pending.toString(), authorized.toString(), params.toString()).forEach { text ->
            assertFalse(text.contains(STATE))
            assertFalse(text.contains(RFC_VERIFIER))
            assertFalse(text.contains(CODE))
        }
    }

    @Test
    fun `begin stores a fresh attempt each time before returning the address`() {
        val store = FakeStore()
        val coordinator = ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT })

        val firstUrl = coordinator.begin()
        val first = store.value!!
        val secondUrl = coordinator.begin()
        val second = store.value!!

        assertEquals(ForumSignIn.authorizeUrl(USER_CENTER, first), firstUrl)
        assertEquals(ForumSignIn.authorizeUrl(USER_CENTER, second), secondUrl)
        assertEquals(2, store.writes)
        assertEquals(CREATED_AT, second.createdAtEpochMillis)
        assertNotEquals(first.state, second.state)
        assertNotEquals(first.codeVerifier, second.codeVerifier)
        assertFalse(secondUrl.contains(second.codeVerifier))
    }

    @Test
    fun `begin yields no address when the attempt cannot be stored`() {
        val store = FakeStore(failWrites = true)
        val coordinator = ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT })

        assertThrows(IllegalStateException::class.java) { coordinator.begin() }
        assertNull(store.value)
    }

    @Test
    fun `matching callback is claimed exactly once`() {
        val store = FakeStore(pending)
        val coordinator = ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT + 1_000 })
        val callback = "$CALLBACK?code=$CODE&state=$STATE"

        val first = coordinator.claim(callback)
        val second = coordinator.claim(callback)

        assertTrue(first is CallbackOutcome.Authorized)
        assertEquals(RFC_VERIFIER, (first as CallbackOutcome.Authorized).codeVerifier)
        assertNull(store.value)
        assertSame(CallbackOutcome.Ignored, second)
    }

    @Test
    fun `callback for an earlier attempt is ignored after a new attempt began`() {
        val store = FakeStore(pending)
        val coordinator = ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT + 1_000 })

        coordinator.begin()
        val replacement = store.value!!

        assertSame(CallbackOutcome.Ignored, coordinator.claim("$CALLBACK?code=$CODE&state=$STATE"))
        assertEquals(replacement, store.value)
    }

    @Test
    fun `unrelated callbacks leave the pending attempt alone`() {
        val store = FakeStore(pending)
        val coordinator = ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT + 1_000 })

        assertSame(
            CallbackOutcome.Ignored,
            coordinator.claim("$CALLBACK?code=$CODE&state=${"B".repeat(43)}"),
        )
        assertSame(CallbackOutcome.Ignored, coordinator.claim("$CALLBACK?error=access_denied"))
        assertEquals(0, store.clears)
        assertSame(
            CallbackOutcome.Ignored,
            coordinator.claim("https://evil.example/native/weibian/callback?code=$CODE&state=$STATE"),
        )
        assertSame(CallbackOutcome.Ignored, coordinator.claim(null))

        assertEquals(pending, store.value)
        // A link that is not the callback address is rejected before the store is even read.
        assertEquals(2, store.reads)
        assertTrue(
            coordinator.claim("$CALLBACK?code=$CODE&state=$STATE") is CallbackOutcome.Authorized,
        )
    }

    @Test
    fun `cancel failure and expiry all end the pending attempt`() {
        val cases = listOf(
            Triple("$CALLBACK?error=access_denied&state=$STATE", 1_000L, CallbackOutcome.Cancelled),
            Triple("$CALLBACK?state=$STATE", 1_000L, CallbackOutcome.Failed),
            Triple(
                "$CALLBACK?code=$CODE&state=$STATE",
                ForumSignIn.PENDING_MAX_AGE_MILLIS + 1,
                CallbackOutcome.Expired,
            ),
        )
        cases.forEach { (callback, age, expected) ->
            val store = FakeStore(pending)
            val coordinator =
                ForumSignInCoordinator(store, USER_CENTER, now = { CREATED_AT + age })

            assertSame(callback, expected, coordinator.claim(callback))
            assertNull(callback, store.value)
        }
    }

    @Test
    fun `cancel and expiry cleanup clear the store`() {
        val cancelled = FakeStore(pending)
        ForumSignInCoordinator(cancelled, USER_CENTER, now = { CREATED_AT }).cancel()
        assertNull(cancelled.value)

        val fresh = FakeStore(pending)
        ForumSignInCoordinator(fresh, USER_CENTER, now = { CREATED_AT + 1_000 }).dropExpired()
        assertEquals(pending, fresh.value)

        val stale = FakeStore(pending)
        ForumSignInCoordinator(
            stale,
            USER_CENTER,
            now = { CREATED_AT + ForumSignIn.PENDING_MAX_AGE_MILLIS + 1 },
        ).dropExpired()
        assertNull(stale.value)
    }

    private fun outcomeOf(callback: String, now: Long = CREATED_AT + 1_000): CallbackOutcome =
        ForumSignIn.matchCallback(ForumSignIn.parseCallback(callback), pending, now)

    private class FakeStore(
        var value: PendingSignIn? = null,
        private val failWrites: Boolean = false,
    ) : PendingSignInStore {
        var reads = 0
        var writes = 0
        var clears = 0

        override fun readPendingSignIn(): PendingSignIn? {
            reads += 1
            return value
        }

        override fun writePendingSignIn(pending: PendingSignIn) {
            check(!failWrites) { "disk full" }
            writes += 1
            value = pending
        }

        override fun clearPendingSignIn() {
            clears += 1
            value = null
        }
    }

    private companion object {
        const val RFC_VERIFIER = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
        const val RFC_CHALLENGE = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"
        const val USER_CENTER = "https://my.bdfz.net"
        const val CALLBACK = "https://my.bdfz.net/native/weibian/callback"
        const val CREATED_AT = 1_800_000_000_000L
        val STATE = "A".repeat(43)
        val CODE = "0123456789abcdef".repeat(4)
    }
}
