package net.bdfz.weibian

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import net.bdfz.weibian.ui.WeibianApp
import net.bdfz.weibian.ui.WeibianTheme
import net.bdfz.weibian.ui.WeibianViewModel

class MainActivity : ComponentActivity() {
    // The same instance WeibianApp would obtain by default; the activity needs it as well to
    // pass on a sign-in callback that arrives while nothing is composed yet.
    private val viewModel: WeibianViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeibianTheme {
                Surface(Modifier.fillMaxSize()) {
                    WeibianApp(
                        viewModel = viewModel,
                        onForumSignIn = ::launchForumSignIn,
                    )
                }
            }
        }
        // A recreated activity still holds the intent that first started it; only a fresh start
        // may act on it. A callback that reaches a running activity arrives through onNewIntent.
        if (savedInstanceState == null) handleForumSignInCallback(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleForumSignInCallback(intent)
    }

    override fun onResume() {
        super.onResume()
        // onCreate and onNewIntent both run before this, so a callback that has just come back
        // is claimed first and an attempt that ran out of time still gets its notice.
        viewModel.dropExpiredForumSignIn()
    }

    private fun handleForumSignInCallback(intent: Intent?) {
        if (intent?.action != ACTION_FORUM_SIGN_IN_CALLBACK) return
        viewModel.handleForumSignInCallback(intent.dataString)
    }

    private fun launchForumSignIn() {
        lifecycleScope.launch {
            val address = viewModel.beginForumSignIn() ?: return@launch
            if (!openInBrowser(address.toUri())) viewModel.onForumSignInBrowserUnavailable()
        }
    }

    /** Prefers a Custom Tab; falls back to whatever can view a web address. */
    private fun openInBrowser(address: Uri): Boolean =
        started {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                .build()
                .launchUrl(this, address)
        } || started {
            startActivity(Intent(Intent.ACTION_VIEW, address).addCategory(Intent.CATEGORY_BROWSABLE))
        }

    private inline fun started(start: () -> Unit): Boolean = try {
        start()
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    companion object {
        const val ACTION_FORUM_SIGN_IN_CALLBACK = "net.bdfz.weibian.action.FORUM_SIGN_IN_CALLBACK"
    }
}
