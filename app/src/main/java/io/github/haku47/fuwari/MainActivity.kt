package io.github.haku47.fuwari

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.haku47.fuwari.core.perf.FrameRateHelper
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.ThemeMode
import io.github.haku47.fuwari.ui.navigation.FuwariNavGraph
import io.github.haku47.fuwari.ui.navigation.FuwariRoutes
import io.github.haku47.fuwari.ui.screens.splash.FuwariSplashScreen
import io.github.haku47.fuwari.ui.screens.splash.FuwariStatusSplashScreen
import io.github.haku47.fuwari.ui.screens.splash.SplashViewModel
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var splashViewModel: SplashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        FrameRateHelper.requestMaxRefreshRate(window)

        val container = (application as FuwariApp).container
        splashViewModel = SplashViewModel(
            preferencesRepository = container.preferencesRepository,
            authRepository = container.authRepository,
            progressRepository = container.progressRepository,
            curriculumRepository = container.curriculumRepository,
            kanjiRepository = container.kanjiRepository,
            ttsManager = container.ttsManager
        )

        setContent {
            val splashState by splashViewModel.uiState.collectAsStateWithLifecycle()
            val prefs by container.preferencesRepository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = container.preferencesRepository.defaultPreferences
            )
            val isDark = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Launch stages: 0 = Animated Splash, 1 = Social Status (FREE/ZEN/FREEZE), 2 = App NavGraph
            var launchStage by remember { mutableIntStateOf(0) }

            LaunchedEffect(splashState.isAppReady) {
                if (splashState.isAppReady && launchStage == 0) {
                    delay(500L)
                    launchStage = 1
                }
            }

            FuwariTheme(
                darkTheme = isDark,
                fontScaleMultiplier = prefs.fontScale.multiplier,
                highContrast = prefs.highContrast
            ) {
                Crossfade(targetState = launchStage, label = "LaunchStageTransition") { stage ->
                    when (stage) {
                        0 -> FuwariSplashScreen(
                            uiState = splashState,
                            onReadyToNavigate = {}
                        )
                        1 -> FuwariStatusSplashScreen(
                            zenMode = prefs.zenMode,
                            streakDays = splashState.streakDays,
                            isIndonesian = prefs.activeCourse.isIndonesianUi,
                            onContinue = { launchStage = 2 }
                        )
                        else -> {
                            val startDest = if (splashState.isLoggedIn) {
                                FuwariRoutes.PATH
                            } else {
                                FuwariRoutes.WELCOME
                            }
                            FuwariNavGraph(container = container, startDestination = startDest)
                        }
                    }
                }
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
