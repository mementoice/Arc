package com.dinesh.arc

import com.dinesh.arc.util.AppUpdater
import com.dinesh.arc.util.WhatsNewAfterUpdate
import com.dinesh.arc.util.UpdatePopup
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.dinesh.arc.data.local.AppDatabase
import com.dinesh.arc.data.news.BriefingRepository
import com.dinesh.arc.data.news.GeminiApiClient
import com.dinesh.arc.data.repository.SettingsRepository
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.news.NewsViewModel
import com.dinesh.arc.ui.navigation.Destinations
import com.dinesh.arc.ui.navigation.ArcNavGraph
import com.dinesh.arc.ui.theme.FontProvider
import com.dinesh.arc.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val newsViewModel: NewsViewModel by viewModels {
        NewsViewModel.Factory(
            BriefingRepository(
                geminiApiClient = GeminiApiClient(),
                cacheDao = AppDatabase.getDatabase(applicationContext).briefingCacheDao(),
                settingsRepository = SettingsRepository(applicationContext)
            )
        )
    }
    private var pendingSharedUrl by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A fresh start means any downloaded update has been installed or dropped.
        if (savedInstanceState == null) AppUpdater.cleanUp(this)

        handleIncomingIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            val appFontFamily = remember(settings.appFont) {
                FontProvider.getFontFamily(settings.appFont)
            }
            val headingFont = remember(settings.headingFont) {
                FontProvider.getFontFamily(settings.headingFont)
            }

            // If a URL was shared or opened via intent, automatically load it
            LaunchedEffect(pendingSharedUrl) {
                pendingSharedUrl?.let { url ->
                    // Shared links land in the Reader tab, which opens the article once it loads.
                    runCatching {
                        navController.navigate(Destinations.LIBRARY) {
                            popUpTo(Destinations.HOME)
                            launchSingleTop = true
                        }
                    }
                    viewModel.loadArticleFromUrl(url)
                    pendingSharedUrl = null
                }
            }

            val currentDensity = LocalDensity.current
            val scaledDensity = remember(currentDensity, settings.appScale) {
                val scale = settings.appScale.coerceIn(0.75f, 1.5f)
                Density(
                    density = currentDensity.density * scale,
                    fontScale = currentDensity.fontScale * scale
                )
            }

            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                MyApplicationTheme(
                    themeMode = settings.themeMode,
                    colorStyle = settings.colorStyle,
                    accent = settings.accent,
                    appFontFamily = appFontFamily
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        ArcNavGraph(
                            navController = navController,
                            viewModel = viewModel,
                            newsViewModel = newsViewModel,
                            headingFont = headingFont
                        )
                        WhatsNewAfterUpdate()
                        UpdatePopup()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        when (intent.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrBlank()) {
                        val extracted = extractUrl(sharedText)
                        if (extracted != null) {
                            pendingSharedUrl = extracted
                        }
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                val dataUri: Uri? = intent.data
                if (dataUri != null) {
                    val uriString = dataUri.toString().trim()
                    if (uriString.startsWith("http://", ignoreCase = true) || uriString.startsWith("https://", ignoreCase = true)) {
                        pendingSharedUrl = uriString
                    }
                }
            }
        }
    }

    private fun extractUrl(text: String): String? {
        val trimmed = text.trim()
        val urlPattern = Regex("https?://[^\\s]+")
        val match = urlPattern.find(trimmed)
        return match?.value ?: if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) trimmed else null
    }
}
