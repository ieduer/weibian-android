package net.bdfz.weibian

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import net.bdfz.weibian.auth.ForumSignIn

/**
 * Receives the verified App Link that ends a browser sign-in, hands it to [MainActivity] and
 * finishes. It shows nothing and decides nothing: the pending attempt is checked in one place,
 * the view model.
 */
class ForumSignInCallbackActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        forwardToApp(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        forwardToApp(intent)
    }

    private fun forwardToApp(source: Intent) {
        val callback = source.data
        if (
            source.action != Intent.ACTION_VIEW ||
            callback?.scheme != ForumSignIn.CALLBACK_SCHEME ||
            callback.host != ForumSignIn.CALLBACK_HOST ||
            callback.path != ForumSignIn.CALLBACK_PATH
        ) {
            finish()
            return
        }
        startActivity(
            Intent(this, MainActivity::class.java)
                .setAction(MainActivity.ACTION_FORUM_SIGN_IN_CALLBACK)
                .setData(callback)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }
}
