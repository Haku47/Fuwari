package io.github.haku47.fuwari.ui.screens.splash

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.KanjiRepository
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class SplashUiState(
    val isSystemSplashReady: Boolean = false,
    val isAppReady: Boolean = false,
    val progress: Float = 0.15f,
    val statusLabel: String = "Preparing Fuwari..."
)

class SplashViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val progressRepository: ProgressRepository,
    private val curriculumRepository: CurriculumRepository,
    private val kanjiRepository: KanjiRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        runStartupPipeline()
    }

    private fun runStartupPipeline() {
        viewModelScope.launch {
            // Release Android 12+ system splash immediately (< 100ms) to hand off to FuwariSplashScreen
            _uiState.update { it.copy(isSystemSplashReady = true, progress = 0.25f) }

            val minDisplayDeferred = async { delay(650L) }

            val taskA = async(Dispatchers.IO) {
                val prefs = preferencesRepository.preferencesFlow.first()
                ttsManager.setSpeechRate(prefs.ttsSpeed)
                progressRepository.ensureLocalProfile()
                progressRepository.validateDailyStreak()
            }

            val taskB = async(Dispatchers.IO) {
                curriculumRepository.ensureInitialSeed()
                kanjiRepository.ensureInitialSeed()
            }

            val taskC = async(Dispatchers.Default) {
                ttsManager.warmUp()
            }

            taskA.await()
            _uiState.update { it.copy(progress = 0.60f, statusLabel = "Loading Kanji & JLPT N5–N1...") }

            awaitAll(taskB, taskC)
            _uiState.update { it.copy(progress = 0.92f, statusLabel = "Ready to float!") }

            minDisplayDeferred.await()
            _uiState.update { it.copy(progress = 1.0f, isAppReady = true) }
        }
    }
}
