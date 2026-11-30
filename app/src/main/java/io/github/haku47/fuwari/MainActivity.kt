package io.github.haku47.fuwari

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.haku47.fuwari.core.perf.FrameRateHelper
import io.github.haku47.fuwari.data.repository.ThemeMode
import io.github.haku47.fuwari.ui.navigation.FuwariNavGraph
import io.github.haku47.fuwari.ui.screens.splash.SplashViewModel
import io.github.haku47.fuwari.ui.theme.FuwariTheme

class MainActivity : ComponentActivity() {

    private lateinit var splashViewModel: SplashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        FrameRateHelper.requestMaxRefreshRate(window)

        val container = (application as FuwariApp).container
        splashViewModel = SplashViewModel(
            preferencesRepository = container.preferencesRepository,
            progressRepository = container.progressRepository,
            curriculumRepository = container.curriculumRepository,
            kanjiRepository = container.kanjiRepository,
            ttsManager = container.ttsManager
        )

        splashScreen.setKeepOnScreenCondition {
            !splashViewModel.uiState.value.isSystemSplashReady
        }

        setContent {
            val prefs by container.preferencesRepository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = container.preferencesRepository.defaultPreferences
            )
            val isDark = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            FuwariTheme(darkTheme = isDark) {
                FuwariNavGraph(
                    container = container,
                    splashViewModel = splashViewModel
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            (application as FuwariApp).container.ttsManager.shutdown()
        }
    }
}
