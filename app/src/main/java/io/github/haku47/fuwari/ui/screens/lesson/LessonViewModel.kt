package io.github.haku47.fuwari.ui.screens.lesson

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.model.Exercise
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class LessonFeedback(
    val isCorrect: Boolean,
    val correctAnswer: String
)

@Immutable
data class LessonUiState(
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val lessonId: String = "",
    val lessonTitle: String = "",
    val isLoading: Boolean = true,
    val isIndonesian: Boolean = false,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val hearts: Int = 5,
    val exercises: ImmutableList<Exercise> = persistentListOf(),
    val currentIndex: Int = 0,
    val comboCount: Int = 0,
    val maxCombo: Int = 0,
    val correctCount: Int = 0,
    val feedback: LessonFeedback? = null,
    val isCompleted: Boolean = false,
    val earnedXp: Int = 0,
    val showOutOfHeartsModal: Boolean = false,
    val isRefillMode: Boolean = false
)

class LessonViewModel(
    private val lessonId: String,
    private val isRefillDrill: Boolean,
    private val curriculumRepository: CurriculumRepository,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LessonUiState(lessonId = lessonId, isRefillMode = isRefillDrill)
    )
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            val progress = progressRepository.observeProgress().first()
            val isId = prefs.activeCourse.isIndonesianUi
            val preferIdContent: Boolean? = when (prefs.activeCourse) {
                LearningCourse.JAPANESE -> false
                LearningCourse.JAPANESE_ID -> true
                else -> null
            }

            val resolvedRefillTrack = if (prefs.activeCourse.tracks.any { it.first == progress.currentJlpt }) {
                progress.currentJlpt
            } else {
                prefs.activeCourse.tracks.first().first
            }

            val exercises = if (isRefillDrill) {
                curriculumRepository.getRefillDrillExercises(resolvedRefillTrack, 5, preferIdContent)
            } else {
                curriculumRepository.getExercisesForLesson(lessonId, preferIdContent)
            }

            val title = if (isRefillDrill) {
                if (isId) "Latihan Pemulihan Nyawa" else "Free Heart Refill Drill"
            } else {
                curriculumRepository.getLessonTitle(lessonId, isId)
            }

            _uiState.update {
                it.copy(
                    activeCourse = prefs.activeCourse,
                    lessonTitle = title,
                    isLoading = false,
                    isIndonesian = isId,
                    showFurigana = prefs.showFurigana,
                    showRomaji = prefs.showRomaji,
                    showStrokeGuide = prefs.showStrokeGuide,
                    zenMode = prefs.zenMode,
                    deafFriendlyMode = prefs.deafFriendlyMode,
                    hearts = progress.hearts,
                    exercises = exercises.toImmutableList()
                )
            }
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        ttsManager.speak(text, slow = slow)
    }

    fun toggleFurigana() {
        val next = !_uiState.value.showFurigana
        _uiState.update { it.copy(showFurigana = next) }
        viewModelScope.launch { preferencesRepository.setShowFurigana(next) }
    }

    fun toggleRomaji() {
        val next = !_uiState.value.showRomaji
        _uiState.update { it.copy(showRomaji = next) }
        viewModelScope.launch { preferencesRepository.setShowRomaji(next) }
    }

    fun submitAnswer(isCorrect: Boolean, correctAnswer: String) {
        val state = _uiState.value
        if (state.feedback != null) return
        val currentExercise = state.exercises.getOrNull(state.currentIndex) ?: return

        viewModelScope.launch {
            if (isCorrect) {
                val newCombo = state.comboCount + 1
                _uiState.update {
                    it.copy(
                        comboCount = newCombo,
                        maxCombo = maxOf(it.maxCombo, newCombo),
                        correctCount = it.correctCount + 1,
                        feedback = LessonFeedback(isCorrect = true, correctAnswer = correctAnswer)
                    )
                }
            } else {
                val newHearts = if (state.zenMode || state.isRefillMode) {
                    state.hearts
                } else {
                    progressRepository.deductHeart()
                }
                progressRepository.logMistake(
                    exerciseId = currentExercise.id,
                    lessonId = state.lessonId,
                    jlptLevel = "N5",
                    prompt = if (state.isIndonesian) currentExercise.promptId else currentExercise.promptEn,
                    correctAnswer = correctAnswer,
                    exerciseType = currentExercise::class.simpleName ?: "Exercise",
                    payloadJson = ""
                )
                _uiState.update {
                    it.copy(
                        comboCount = 0,
                        hearts = newHearts,
                        feedback = LessonFeedback(isCorrect = false, correctAnswer = correctAnswer),
                        showOutOfHeartsModal = !state.zenMode && !state.isRefillMode && newHearts <= 0
                    )
                }
            }
        }
    }

    fun continueToNext() {
        val state = _uiState.value
        if (state.showOutOfHeartsModal) return
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.exercises.size) {
            finishLesson()
        } else {
            _uiState.update {
                it.copy(currentIndex = nextIndex, feedback = null)
            }
        }
    }

    fun startFreeHeartRefill() {
        viewModelScope.launch {
            val progress = progressRepository.observeProgress().first()
            val drillExercises = curriculumRepository.getRefillDrillExercises(progress.currentJlpt, 5)
            _uiState.update {
                it.copy(
                    isRefillMode = true,
                    showOutOfHeartsModal = false,
                    feedback = null,
                    currentIndex = 0,
                    correctCount = 0,
                    comboCount = 0,
                    exercises = drillExercises
                )
            }
        }
    }

    private fun finishLesson() {
        val state = _uiState.value
        viewModelScope.launch {
            if (state.isRefillMode) {
                progressRepository.refillHearts(5)
                _uiState.update {
                    it.copy(
                        hearts = 5,
                        isCompleted = true,
                        earnedXp = 15,
                        feedback = null
                    )
                }
            } else {
                val total = state.exercises.size.coerceAtLeast(1)
                val accuracy = state.correctCount.toFloat() / total.toFloat()
                val xp = progressRepository.completeLesson(
                    lessonId = state.lessonId,
                    baseXp = 20,
                    maxCombo = state.maxCombo,
                    accuracy = accuracy
                )
                _uiState.update {
                    it.copy(
                        isCompleted = true,
                        earnedXp = xp,
                        feedback = null
                    )
                }
            }
        }
    }
}
