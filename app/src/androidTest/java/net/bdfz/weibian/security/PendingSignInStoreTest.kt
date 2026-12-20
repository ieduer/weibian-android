package net.bdfz.weibian.security

import android.content.Context
import androidx.core.content.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.bdfz.weibian.auth.ForumSignIn
import net.bdfz.weibian.auth.PendingSignIn
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PendingSignInStoreTest {
    private lateinit var context: Context
    private lateinit var store: SecureSessionStore

    @Before
    fun prepare() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        store = SecureSessionStore(context)
        store.clear()
        store.clearPendingSignIn()
    }

    @After
    fun close() {
        store.clear()
        store.clearPendingSignIn()
    }

    @Test
    fun pendingAttemptIsEncryptedAndReadableByALaterStoreInstance() {
        val pending = ForumSignIn.newAttempt(nowEpochMillis = 1_800_000_000_000L)

        store.writePendingSignIn(pending)

        // What a restarted process would see: a new store over the same preferences file.
        assertEquals(pending, SecureSessionStore(context).readPendingSignIn())
        val raw = preferences().getString(PENDING_KEY, null).orEmpty()
        assertFalse(raw.isEmpty())
        assertFalse(raw.contains(pending.state))
        assertFalse(raw.contains(pending.codeVerifier))
    }

    @Test
    fun pendingAttemptAndSessionDoNotDisturbEachOther() {
        val session = AppSession(
            slug = "account-a",
            displayName = "A",
            cookie = "bdfz_uc_session=cookie-a",
        )
        val pending = ForumSignIn.newAttempt(nowEpochMillis = 1_800_000_000_000L)

        store.write(session)
        store.writePendingSignIn(pending)
        store.clear()
        assertEquals(pending, store.readPendingSignIn())

        store.write(session)
        store.clearPendingSignIn()
        assertNull(store.readPendingSignIn())
        assertEquals(session, store.read())
    }

    @Test
    fun unreadablePendingAttemptIsDroppedInsteadOfGuessed() {
        preferences().edit(commit = true) {
            putString(PENDING_KEY, "bm90IGEgcmVhbCBjaXBoZXJ0ZXh0")
        }

        assertNull(store.readPendingSignIn())
        assertFalse(preferences().contains(PENDING_KEY))
    }

    @Test
    fun replacingAnAttemptKeepsOnlyTheNewestOne() {
        val first: PendingSignIn = ForumSignIn.newAttempt(nowEpochMillis = 1_800_000_000_000L)
        val second: PendingSignIn = ForumSignIn.newAttempt(nowEpochMillis = 1_800_000_060_000L)

        store.writePendingSignIn(first)
        store.writePendingSignIn(second)

        assertEquals(second, store.readPendingSignIn())
    }

    private fun preferences() =
        context.getSharedPreferences("weibian_secure_session", Context.MODE_PRIVATE)

    private companion object {
        const val PENDING_KEY = "pending_forum_sign_in"
    }
}
