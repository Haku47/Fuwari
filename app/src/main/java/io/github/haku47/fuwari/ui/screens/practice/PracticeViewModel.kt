package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import io.github.haku47.fuwari.data.local.entity.MistakeEntity
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.KanjiRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.model.KanjiItem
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
data class ListeningDrillState(
    val target: KanjiItem,
    val speakText: String,
    val options: ImmutableList<String>,
    val correctOption: String,
    val selectedOption: String? = null,
    val score: Int = 0,
    val totalAnswered: Int = 0
)

@Immutable
data class PracticeUiState(
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val isIndonesian: Boolean = false,
    val hearts: Int = 5,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val ttsSpeed: Float = 1.0f,
    val strokeSensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    val sessionFilter: String = "ALL",
    val dueCardsCount: Int = 0,
    val mistakes: ImmutableList<MistakeEntity> = persistentListOf(),
    val drillKanji: KanjiItem? = null,
    val listeningDrill: ListeningDrillState? = null
)

class PracticeViewModel(
    private val progressRepository: ProgressRepository,
    private val kanjiRepository: KanjiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val drillKanjiFlow = MutableStateFlow<KanjiItem?>(null)
    private val sessionFilterFlow = MutableStateFlow("ALL")
    private val listeningDrillFlow = MutableStateFlow<ListeningDrillState?>(null)

    val uiState: StateFlow<PracticeUiState> = combine(
        progressRepository.observeProgress(),
        progressRepository.observeMistakes(),
        progressRepository.observeDueCardCount(),
        preferencesRepository.preferencesFlow,
        drillKanjiFlow,
        sessionFilterFlow,
        listeningDrillFlow
    ) { values ->
        val progress = values[0] as io.github.haku47.fuwari.data.local.entity.UserProgressEntity
        @Suppress("UNCHECKED_CAST")
        val mistakes = values[1] as List<MistakeEntity>
        val dueCount = values[2] as Int
        val prefs = values[3] as io.github.haku47.fuwari.data.repository.UserPreferences
        val drillKanji = values[4] as KanjiItem?
        val filter = values[5] as String
        val listening = values[6] as ListeningDrillState?

        ttsManager.setSpeechRate(prefs.ttsSpeed)

        val validFilters = when (prefs.activeCourse) {
            LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> setOf("ALL", "MISTAKES", "N5", "N4", "N3", "N2", "N1")
            LearningCourse.ENGLISH -> setOf("ALL", "MISTAKES", "EN_A1", "EN_A2", "EN_B1")
            LearningCourse.JAVANESE -> setOf("ALL", "MISTAKES", "JV_NGOKO", "JV_KRAMA", "JV_AKSARA")
            LearningCourse.KOREAN -> setOf("ALL", "MISTAKES", "KO_HANGUL", "KO_TOPIK1", "KO_TOPIK2")
        }
        val effectiveFilter = if (filter in validFilters) filter else "ALL"

        val courseMistakes = mistakes.filter { m ->
            when (prefs.activeCourse) {
                LearningCourse.ENGLISH -> m.lessonId.startsWith("en_", ignoreCase = true)
                LearningCourse.JAVANESE -> m.lessonId.startsWith("jv_", ignoreCase = true)
                LearningCourse.KOREAN -> m.lessonId.startsWith("ko_", ignoreCase = true)
                LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID ->
                    !m.lessonId.startsWith("en_", ignoreCase = true) &&
                        !m.lessonId.startsWith("jv_", ignoreCase = true) &&
                        !m.lessonId.startsWith("ko_", ignoreCase = true)
            }
        }
        val filteredMistakes = when (effectiveFilter) {
            "ALL", "MISTAKES" -> courseMistakes
            else -> courseMistakes.filter { it.lessonId.startsWith(effectiveFilter.lowercase()) }
        }

        PracticeUiState(
            activeCourse = prefs.activeCourse,
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            hearts = progress.hearts,
            zenMode = prefs.zenMode,
            deafFriendlyMode = prefs.deafFriendlyMode,
            ttsSpeed = prefs.ttsSpeed,
            strokeSensitivity = prefs.strokeSensitivity,
            sessionFilter = effectiveFilter,
            dueCardsCount = dueCount,
            mistakes = filteredMistakes.toImmutableList(),
            drillKanji = drillKanji,
            listeningDrill = listening
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PracticeUiState()
    )

    fun setSessionFilter(filter: String) {
        sessionFilterFlow.value = filter
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesRepository.setTtsSpeed(speed)
            ttsManager.setSpeechRate(speed)
        }
    }

    fun dismissMistake(id: Long) {
        viewModelScope.launch {
            progressRepository.removeMistake(id)
        }
    }

    fun startCalligraphyDrill(kanjiList: List<KanjiItem>) {
        val filter = sessionFilterFlow.value
        val scoped = if (filter in listOf("N5", "N4", "N3", "N2", "N1")) {
            kanjiList.filter { it.jlptLevel == filter }
        } else {
            kanjiList
        }
        val candidate = scoped.filter { it.strokePathsSvg.isNotEmpty() }.randomOrNull()
            ?: kanjiList.filter { it.strokePathsSvg.isNotEmpty() }.randomOrNull()
        drillKanjiFlow.value = candidate
    }

    fun closeCalligraphyDrill() {
        drillKanjiFlow.value = null
    }

    fun startListeningDrill(kanjiList: List<KanjiItem>) {
        nextListeningQuestion(kanjiList, resetScore = true)
    }

    fun nextListeningQuestion(kanjiList: List<KanjiItem>, resetScore: Boolean = false) {
        val filter = sessionFilterFlow.value
        val scoped = if (filter in listOf("N5", "N4", "N3", "N2", "N1")) {
            kanjiList.filter { it.jlptLevel == filter }
        } else {
            kanjiList
        }
        val pool = if (scoped.size >= 4) scoped else kanjiList
        if (pool.size < 4) return

        val isId = uiState.value.isIndonesian
        val target = pool.random()
        val labelOf: (KanjiItem) -> String = { item ->
            val meaning = if (isId) item.meaningId else item.meaningEn
            "${item.character} — $meaning"
        }
        val correct = labelOf(target)
        val distractors = pool.filter { it.id != target.id }.shuffled().take(3).map(labelOf)
        val options = (distractors + correct).shuffled().toImmutableList()
        val speakText = target.kunyomi.firstOrNull()?.replace(".", "")
            ?: target.onyomi.firstOrNull()
            ?: target.character

        val prev = if (resetScore) null else listeningDrillFlow.value
        listeningDrillFlow.value = ListeningDrillState(
            target = target,
            speakText = speakText,
            options = options,
            correctOption = correct,
            selectedOption = null,
            score = prev?.score ?: 0,
            totalAnswered = prev?.totalAnswered ?: 0
        )
        if (!uiState.value.deafFriendlyMode) {
            ttsManager.speak(speakText)
        }
    }

    fun speakListeningPrompt(slow: Boolean = false) {
        val current = listeningDrillFlow.value ?: return
        if (!uiState.value.deafFriendlyMode) {
            ttsManager.speak(current.speakText, slow = slow)
        }
    }

    fun submitListeningAnswer(choice: String) {
        val current = listeningDrillFlow.value ?: return
        if (current.selectedOption != null) return
        val isCorrect = choice == current.correctOption
        listeningDrillFlow.value = current.copy(
            selectedOption = choice,
            score = current.score + if (isCorrect) 1 else 0,
            totalAnswered = current.totalAnswered + 1
        )
    }

    fun closeListeningDrill() {
        ttsManager.stop()
        listeningDrillFlow.value = null
    }
}
