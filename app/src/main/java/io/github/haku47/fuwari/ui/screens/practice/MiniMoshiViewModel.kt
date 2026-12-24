package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.OfflineAudioPlayer
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.model.Exercise
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class MiniMoshiQuestion(
    val id: String,
    val prompt: String,
    val mainText: String,
    val readingHint: String,
    val options: ImmutableList<String>,
    val correctAnswer: String
)

@Immutable
data class MiniMoshiReviewItem(
    val mainText: String,
    val chosenAnswer: String,
    val correctAnswer: String
)

@Immutable
data class MiniMoshiUiState(
    val isIndonesian: Boolean = false,
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val selectedTrack: String = "N5",
    val readingVocabOnly: Boolean = false,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val remainingSeconds: Int = 300,
    val questions: ImmutableList<MiniMoshiQuestion> = persistentListOf(),
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val missedItems: ImmutableList<MiniMoshiReviewItem> = persistentListOf()
)

class MiniMoshiViewModel(
    private val curriculumRepository: CurriculumRepository,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val offlineAudioPlayer: OfflineAudioPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(MiniMoshiUiState())
    val uiState: StateFlow<MiniMoshiUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            val progress = progressRepository.observeProgress().first()
            val track = if (prefs.activeCourse.tracks.any { it.first == progress.currentJlpt }) {
                progress.currentJlpt
            } else {
                prefs.activeCourse.defaultTrack
            }
            _uiState.update {
                it.copy(
                    isIndonesian = prefs.activeCourse.isIndonesianUi,
                    activeCourse = prefs.activeCourse,
                    selectedTrack = track,
                    readingVocabOnly = prefs.deafFriendlyMode
                )
            }
        }
    }

    fun selectTrack(track: String) {
        _uiState.update { it.copy(selectedTrack = track) }
    }

    fun setReadingVocabOnly(enabled: Boolean) {
        _uiState.update { it.copy(readingVocabOnly = enabled) }
    }

    fun startExam() {
        viewModelScope.launch {
            val current = _uiState.value
            val preferId: Boolean? = when (current.activeCourse) {
                LearningCourse.JAPANESE -> false
                LearningCourse.JAPANESE_ID -> true
                else -> null
            }
            val raw = curriculumRepository.getRefillDrillExercises(
                jlptLevel = current.selectedTrack,
                count = 24,
                preferIndonesian = preferId
            )
            val isId = current.isIndonesian
            val questions = raw.mapNotNull { ex ->
                if (current.readingVocabOnly && ex is Exercise.KanaOrKanjiListen) {
                    return@mapNotNull null
                }
                val options = when (ex) {
                    is Exercise.MultipleChoiceMeaning -> ex.options
                    is Exercise.FillInTheBlank -> ex.options
                    is Exercise.KanjiReadingAndCompound -> ex.options
                    is Exercise.KanaOrKanjiListen -> ex.options
                    else -> emptyList()
                }
                if (options.size < 2 || ex.correctAnswer.isBlank()) return@mapNotNull null
                MiniMoshiQuestion(
                    id = ex.id,
                    prompt = if (isId) ex.promptId else ex.promptEn,
                    mainText = ex.japaneseText.ifBlank { ex.romajiText },
                    readingHint = ex.furiganaText.ifBlank { ex.romajiText },
                    options = options.shuffled().toImmutableList(),
                    correctAnswer = ex.correctAnswer
                )
            }.take(10).toImmutableList()

            _uiState.update {
                it.copy(
                    isRunning = true,
                    isFinished = false,
                    remainingSeconds = 300,
                    questions = questions,
                    currentIndex = 0,
                    correctCount = 0,
                    missedItems = persistentListOf()
                )
            }
            startCountdown()
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && _uiState.value.remainingSeconds > 0) {
                delay(1000L)
                _uiState.update { state ->
                    val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                    if (next == 0) {
                        state.copy(remainingSeconds = 0, isRunning = false, isFinished = true)
                    } else {
                        state.copy(remainingSeconds = next)
                    }
                }
            }
        }
    }

    fun submitAnswer(chosen: String) {
        val state = _uiState.value
        val q = state.questions.getOrNull(state.currentIndex) ?: return
        val isCorrect = chosen == q.correctAnswer
        val updatedMissed = if (isCorrect) {
            state.missedItems
        } else {
            (state.missedItems + MiniMoshiReviewItem(q.mainText, chosen, q.correctAnswer)).toImmutableList()
        }
        val nextCorrect = state.correctCount + if (isCorrect) 1 else 0
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.questions.size) {
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    correctCount = nextCorrect,
                    missedItems = updatedMissed,
                    isRunning = false,
                    isFinished = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    correctCount = nextCorrect,
                    missedItems = updatedMissed,
                    currentIndex = nextIndex
                )
            }
        }
    }

    fun speak(text: String) {
        if (!_uiState.value.readingVocabOnly && text.isNotBlank()) {
            offlineAudioPlayer.playOrSpeak(null, text)
        }
    }

    fun resetExam() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(isRunning = false, isFinished = false, currentIndex = 0, correctCount = 0, missedItems = persistentListOf())
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
