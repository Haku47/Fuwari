package io.github.haku47.fuwari.ui.screens.path

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.model.UnitItem
import io.github.haku47.fuwari.domain.usecase.PlacementQuestion
import io.github.haku47.fuwari.domain.usecase.PlacementTestEngine
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class LearningPathUiState(
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val currentJlpt: String = "N5",
    val streakDays: Int = 0,
    val totalXp: Int = 0,
    val hearts: Int = 5,
    val zenMode: Boolean = false,
    val isIndonesian: Boolean = false,
    val units: ImmutableList<UnitItem> = persistentListOf(),
    val guidebookUnit: UnitItem? = null,
    val showCourseSwitcher: Boolean = false,
    val showJlptSwitcher: Boolean = false,
    val showPlacementTest: Boolean = false,
    val placementQuestions: ImmutableList<PlacementQuestion> = persistentListOf()
)

class LearningPathViewModel(
    private val curriculumRepository: CurriculumRepository,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val placementTestEngine: PlacementTestEngine
) : ViewModel() {

    private val progressFlow = progressRepository.observeProgress()
    private val guidebookUnitFlow = MutableStateFlow<UnitItem?>(null)
    private val showCourseSwitcherFlow = MutableStateFlow(false)
    private val showJlptSwitcherFlow = MutableStateFlow(false)
    private val showPlacementTestFlow = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val unitsFlow = progressFlow
        .map { it.currentJlpt }
        .distinctUntilChanged()
        .flatMapLatest { level ->
            curriculumRepository.ensureLevelLoaded(level)
            curriculumRepository.observeLearningPath(
                jlptLevel = level,
                completedLessonIdsFlow = progressFlow.map { it.completedLessonIds },
                legendaryLessonIdsFlow = progressFlow.map { it.legendaryLessonIds }
            )
        }

    val uiState: StateFlow<LearningPathUiState> = combine(
        progressFlow,
        preferencesRepository.preferencesFlow,
        unitsFlow,
        guidebookUnitFlow,
        showCourseSwitcherFlow,
        showJlptSwitcherFlow,
        showPlacementTestFlow
    ) { values ->
        val progress = values[0] as io.github.haku47.fuwari.data.local.entity.UserProgressEntity
        val prefs = values[1] as io.github.haku47.fuwari.data.repository.UserPreferences
        @Suppress("UNCHECKED_CAST")
        val units = values[2] as ImmutableList<UnitItem>
        val guidebookUnit = values[3] as UnitItem?
        val showCourse = values[4] as Boolean
        val showSwitcher = values[5] as Boolean
        val showPlacement = values[6] as Boolean

        LearningPathUiState(
            activeCourse = prefs.activeCourse,
            currentJlpt = progress.currentJlpt,
            streakDays = progress.streakDays,
            totalXp = progress.totalXp,
            hearts = progress.hearts,
            zenMode = prefs.zenMode,
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            units = units,
            guidebookUnit = guidebookUnit,
            showCourseSwitcher = showCourse,
            showJlptSwitcher = showSwitcher,
            showPlacementTest = showPlacement,
            placementQuestions = placementTestEngine.getQuestions().toImmutableList()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearningPathUiState()
    )

    fun switchCourse(course: LearningCourse) {
        viewModelScope.launch {
            preferencesRepository.setActiveCourse(course)
            curriculumRepository.ensureLevelLoaded(course.defaultTrack)
            progressRepository.switchJlptLevel(course.defaultTrack)
            showCourseSwitcherFlow.value = false
        }
    }

    fun setShowCourseSwitcher(show: Boolean) {
        showCourseSwitcherFlow.value = show
    }

    fun switchJlptLevel(level: String) {
        viewModelScope.launch {
            curriculumRepository.ensureLevelLoaded(level)
            progressRepository.switchJlptLevel(level)
            showJlptSwitcherFlow.value = false
        }
    }

    fun setShowJlptSwitcher(show: Boolean) {
        showJlptSwitcherFlow.value = show
    }

    fun openGuidebook(unit: UnitItem?) {
        guidebookUnitFlow.value = unit
    }

    fun setShowPlacementTest(show: Boolean) {
        showPlacementTestFlow.value = show
        if (show) showJlptSwitcherFlow.value = false
    }

    fun submitPlacementTest(answers: Map<String, String>) {
        val recommended = placementTestEngine.evaluateLevel(answers)
        switchJlptLevel(recommended)
        showPlacementTestFlow.value = false
    }
}
