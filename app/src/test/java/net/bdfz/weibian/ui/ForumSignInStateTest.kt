package net.bdfz.weibian.ui

import net.bdfz.weibian.auth.CallbackOutcome
import net.bdfz.weibian.network.ApiException
import net.bdfz.weibian.security.AppSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

class ForumSignInStateTest {
    @Test
    fun `callback that is not this device's attempt shows nothing`() {
        assertNull(forumSignInCallbackNotice(CallbackOutcome.Ignored))
    }

    @Test
    fun `authorized callback shows nothing until the exchange has an answer`() {
        assertNull(
            forumSignInCallbackNotice(
                CallbackOutcome.Authorized(code = "c".repeat(64), codeVerifier = "v".repeat(43)),
            ),
        )
    }

    @Test
    fun `cancelled expired and failed callbacks each get their own calm notice`() {
        val notices = listOf(
            forumSignInCallbackNotice(CallbackOutcome.Cancelled),
            forumSignInCallbackNotice(CallbackOutcome.Expired),
            forumSignInCallbackNotice(CallbackOutcome.Failed),
        )

        assertEquals(
            listOf("已取消登录。", "这次登录已超时，请再试一次。", "登录未完成，请再试一次。"),
            notices,
        )
    }

    @Test
    fun `exchange failure keeps its own wording and anything else gets the plain notice`() {
        assertEquals(
            "这次登录已失效，请再试一次。",
            forumSignInFailureNotice(ApiException("这次登录已失效，请再试一次。", status = 401)),
        )
        assertEquals(
            "登录未完成，请再试一次。",
            forumSignInFailureNotice(IOException("raw transport text")),
        )
        assertEquals(
            "登录未完成，请再试一次。",
            forumSignInFailureNotice(IllegalStateException("unexpected")),
        )
    }

    @Test
    fun `account switch clears browser sign in progress and notice`() {
        val state = UiState(
            forumSignInBusy = true,
            forumSignInNotice = "这次登录已超时，请再试一次。",
            loginBusy = true,
            loginError = "old",
        )

        val signedIn = state.afterAccountSwitch(
            AppSession(
                slug = "reader-1",
                displayName = "Reader",
                cookie = "bdfz_uc_session=opaque-session",
            ),
        )

        assertFalse(signedIn.forumSignInBusy)
        assertNull(signedIn.forumSignInNotice)
        assertFalse(signedIn.loginBusy)
        assertNull(signedIn.loginError)
    }
}
