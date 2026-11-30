package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.data.local.entity.MistakeEntity
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.KanjiRepository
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
data class PracticeUiState(
    val isIndonesian: Boolean = true,
    val hearts: Int = 5,
    val zenMode: Boolean = false,
    val dueCardsCount: Int = 0,
    val mistakes: ImmutableList<MistakeEntity> = persistentListOf(),
    val drillKanji: KanjiItem? = null
)

class PracticeViewModel(
    private val progressRepository: ProgressRepository,
    private val kanjiRepository: KanjiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val drillKanjiFlow = MutableStateFlow<KanjiItem?>(null)

    val uiState: StateFlow<PracticeUiState> = combine(
        progressRepository.observeProgress(),
        progressRepository.observeMistakes(),
        progressRepository.observeDueCardCount(),
        preferencesRepository.preferencesFlow,
        drillKanjiFlow
    ) { progress, mistakes, dueCount, prefs, drillKanji ->
        PracticeUiState(
            isIndonesian = prefs.language == AppLanguage.ID,
            hearts = progress.hearts,
            zenMode = prefs.zenMode,
            dueCardsCount = dueCount,
            mistakes = mistakes.toImmutableList(),
            drillKanji = drillKanji
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PracticeUiState()
    )

    fun dismissMistake(id: Long) {
        viewModelScope.launch {
            progressRepository.removeMistake(id)
        }
    }

    fun startCalligraphyDrill(kanjiList: List<KanjiItem>) {
        val candidate = kanjiList.filter { it.strokePathsSvg.isNotEmpty() }.randomOrNull()
        drillKanjiFlow.value = candidate
    }

    fun closeCalligraphyDrill() {
        drillKanjiFlow.value = null
    }
}
