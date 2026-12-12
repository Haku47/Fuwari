package io.github.haku47.fuwari.ui.screens.splash

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.repository.AuthRepository
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.KanjiRepository
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class SplashUiState(
    val isAppReady: Boolean = false,
    val isLoggedIn: Boolean = false,
    val streakDays: Int = 0,
    val progress: Float = 0.15f,
    val statusLabel: String = "Preparing Fuwari..."
)

class SplashViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val authRepository: AuthRepository,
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

            val loggedIn = authRepository.getCurrentUserSnapshot() != null
            awaitAll(taskA, taskB, taskC)
            val currentStreak = progressRepository.observeProgress().first().streakDays
            _uiState.update {
                it.copy(
                    progress = 1.0f,
                    isLoggedIn = loggedIn,
                    streakDays = currentStreak,
                    isAppReady = true
                )
            }
        }
    }
}
