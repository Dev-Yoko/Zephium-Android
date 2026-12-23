package app.zephium.browser

import android.app.SearchManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.zephium.browser.data.BrowserOverlay
import app.zephium.browser.ui.screens.BrowserScreen
import app.zephium.browser.viewmodel.BrowserViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BrowserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val systemReduceMotion = isSystemReduceMotionEnabled()
        handleIntent(intent)

        setContent {
            BrowserScreen(
                viewModel = viewModel,
                systemReduceMotion = systemReduceMotion,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_VIEW -> {
                intent.dataString?.let { viewModel.handleIncomingUrl(it) }
            }
            Intent.ACTION_WEB_SEARCH -> {
                intent.getStringExtra(SearchManager.QUERY)?.let { viewModel.navigateInput(it, openInNewTab = true) }
            }
            Intent.ACTION_SEND -> {
                intent.getStringExtra(Intent.EXTRA_TEXT)?.let { viewModel.handleIncomingUrl(it.trim()) }
            }
            "app.zephium.browser.ACTION_NEW_TAB" -> viewModel.openNewTab(isPrivate = false)
            "app.zephium.browser.ACTION_NEW_PRIVATE_TAB" -> viewModel.openNewTab(isPrivate = true)
            "app.zephium.browser.ACTION_ASK_ZEPHIUM" -> viewModel.openAskZephium()
            "app.zephium.browser.ACTION_TASKS" -> viewModel.setOverlay(BrowserOverlay.Tasks)
        }
    }

    private fun isSystemReduceMotionEnabled(): Boolean = runCatching {
        val scale = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    }.getOrDefault(false)
}
