package io.github.haku47.fuwari.ui.screens.profile

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.AuthRepository
import io.github.haku47.fuwari.data.repository.JapaneseFontScale
import io.github.haku47.fuwari.data.repository.LearningCourse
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
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val displayName: String = "Fuwari Learner",
    val avatarColorHex: String = "#1CB0F6",
    val currentJlpt: String = "N5",
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val completedLessonsCount: Int = 0,
    val kanjiMasteredCount: Int = 0,
    val jlptProgressMap: Map<String, Float> = emptyMap(),
    val streakHistoryEpochDays: ImmutableList<Long> = persistentListOf(),
    val dailyActivityMap: Map<Long, Int> = emptyMap(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.EN,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val strokeSensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val ttsSpeed: Float = 1.0f,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val fontScale: JapaneseFontScale = JapaneseFontScale.NORMAL,
    val highContrast: Boolean = false,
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
        progressRepository.observeDailyActivityMap(days = 84),
        preferencesRepository.preferencesFlow,
        backupMessageFlow
    ) { progress, masteryCount, activityMap, prefs, message ->
        ProfileUiState(
            activeCourse = prefs.activeCourse,
            displayName = progress.displayName,
            avatarColorHex = progress.avatarColorHex,
            currentJlpt = progress.currentJlpt,
            totalXp = progress.totalXp,
            streakDays = progress.streakDays,
            completedLessonsCount = progress.completedLessonIds.size,
            kanjiMasteredCount = masteryCount,
            jlptProgressMap = computeCourseProgress(prefs.activeCourse, progress.completedLessonIds),
            streakHistoryEpochDays = progress.streakHistoryEpochDays.toImmutableList(),
            dailyActivityMap = activityMap,
            themeMode = prefs.themeMode,
            language = prefs.language,
            showFurigana = prefs.showFurigana,
            showRomaji = prefs.showRomaji,
            showStrokeGuide = prefs.showStrokeGuide,
            strokeSensitivity = prefs.strokeSensitivity,
            zenMode = prefs.zenMode,
            deafFriendlyMode = prefs.deafFriendlyMode,
            ttsSpeed = prefs.ttsSpeed,
            reminderEnabled = prefs.reminderEnabled,
            reminderHour = prefs.reminderHour,
            reminderMinute = prefs.reminderMinute,
            fontScale = prefs.fontScale,
            highContrast = prefs.highContrast,
            backupMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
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

    fun setStrokeSensitivity(sensitivity: StrokeSensitivity) {
        viewModelScope.launch { preferencesRepository.setStrokeSensitivity(sensitivity) }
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

    fun setReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            preferencesRepository.setReminder(enabled, hour, minute)
        }
    }

    fun setFontScale(scale: JapaneseFontScale) {
        viewModelScope.launch { preferencesRepository.setFontScale(scale) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHighContrast(enabled) }
    }

    suspend fun generateBackupJson(): String {
        val accountId = authRepository.getCurrentUserSnapshot()?.id
        return progressRepository.exportBackupJson(accountId = accountId)
    }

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
                val snapshot = progressRepository.exportBackupJson(accountId = user.id)
                preferencesRepository.saveAccountSnapshot(user.id, snapshot)
            }
            progressRepository.resetProgress()
            authRepository.logout()
            onLoggedOut()
        }
    }

    private fun computeCourseProgress(course: LearningCourse, completedLessonIds: List<String>): Map<String, Float> {
        val totals: Map<String, Pair<String, Int>> = when (course) {
            LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> mapOf(
                "N5" to ("n5_" to 31),
                "N4" to ("n4_" to 31),
                "N3" to ("n3_" to 27),
                "N2" to ("n2_" to 27),
                "N1" to ("n1_" to 27)
            )
            LearningCourse.ENGLISH -> mapOf(
                "EN_A1" to ("en_a1_" to 18),
                "EN_A2" to ("en_a2_" to 18),
                "EN_B1" to ("en_b1_" to 18)
            )
            LearningCourse.JAVANESE -> mapOf(
                "JV_NGOKO" to ("jv_ng_" to 18),
                "JV_KRAMA" to ("jv_kr_" to 18),
                "JV_AKSARA" to ("jv_ak_" to 18)
            )
            LearningCourse.KOREAN -> mapOf(
                "KO_HANGUL" to ("ko_hangul_" to 18),
                "KO_TOPIK1" to ("ko_topik1_" to 18),
                "KO_TOPIK2" to ("ko_topik2_" to 18)
            )
        }
        return totals.mapValues { (_, pair) ->
            val (prefix, total) = pair
            val done = completedLessonIds.count { it.startsWith(prefix) }
            (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
    }
}
