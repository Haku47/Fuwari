package io.github.haku47.fuwari.ui.screens.profile

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.AuthRepository
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.ThemeMode
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class ProfileUiState(
    val displayName: String = "Fuwari Learner",
    val avatarColorHex: String = "#1CB0F6",
    val currentJlpt: String = "N5",
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val completedLessonsCount: Int = 0,
    val kanjiMasteredCount: Int = 0,
    val jlptProgressMap: Map<String, Float> = emptyMap(),
    val streakHistoryEpochDays: ImmutableList<Long> = persistentListOf(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.ID,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val ttsSpeed: Float = 1.0f,
    val backupMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val backupMessageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        progressRepository.observeProgress(),
        progressRepository.observeMasteryCount(),
        preferencesRepository.preferencesFlow,
        backupMessageFlow
    ) { progress, masteryCount, prefs, message ->
        ProfileUiState(
            displayName = progress.displayName,
            avatarColorHex = progress.avatarColorHex,
            currentJlpt = progress.currentJlpt,
            totalXp = progress.totalXp,
            streakDays = progress.streakDays,
            completedLessonsCount = progress.completedLessonIds.size,
            kanjiMasteredCount = masteryCount,
            jlptProgressMap = computeJlptProgress(progress.completedLessonIds),
            streakHistoryEpochDays = progress.streakHistoryEpochDays.toImmutableList(),
            themeMode = prefs.themeMode,
            language = prefs.language,
            showFurigana = prefs.showFurigana,
            showRomaji = prefs.showRomaji,
            showStrokeGuide = prefs.showStrokeGuide,
            zenMode = prefs.zenMode,
            deafFriendlyMode = prefs.deafFriendlyMode,
            ttsSpeed = prefs.ttsSpeed,
            backupMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )

    fun updateProfile(displayName: String, avatarColorHex: String) {
        viewModelScope.launch {
            progressRepository.updateProfile(displayName, avatarColorHex)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setShowFurigana(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowFurigana(enabled) }
    }

    fun setShowRomaji(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowRomaji(enabled) }
    }

    fun setShowStrokeGuide(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowStrokeGuide(enabled) }
    }

    fun setZenMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setZenMode(enabled) }
    }

    fun setDeafFriendlyMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDeafFriendlyMode(enabled) }
    }

    fun setTtsSpeed(speed: Float) {
        ttsManager.setSpeechRate(speed)
        viewModelScope.launch { preferencesRepository.setTtsSpeed(speed) }
    }

    suspend fun generateBackupJson(): String = progressRepository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = progressRepository.importBackupJson(rawJson)
            val isId = uiState.value.language == AppLanguage.ID
            backupMessageFlow.value = if (result.isSuccess) {
                if (isId) "Progres berhasil dipulihkan!" else "Progress restored successfully!"
            } else {
                if (isId) "File backup tidak valid." else "Invalid backup JSON file."
            }
        }
    }

    fun notifyExportSuccess() {
        val isId = uiState.value.language == AppLanguage.ID
        backupMessageFlow.value = if (isId) "Backup JSON berhasil disimpan!" else "Backup JSON saved locally!"
    }

    fun clearBackupMessage() {
        backupMessageFlow.value = null
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUserSnapshot()
            if (user != null && !user.isGuest) {
                val snapshot = progressRepository.exportBackupJson()
                preferencesRepository.saveAccountSnapshot(user.id, snapshot)
            }
            progressRepository.resetProgress()
            authRepository.logout()
            onLoggedOut()
        }
    }

    private fun computeJlptProgress(completedLessonIds: List<String>): Map<String, Float> {
        val totals = mapOf("N5" to 28, "N4" to 28, "N3" to 26, "N2" to 26, "N1" to 26)
        return totals.mapValues { (level, total) ->
            val prefix = "${level.lowercase()}_"
            val done = completedLessonIds.count { it.startsWith(prefix) }
            (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
    }
}
