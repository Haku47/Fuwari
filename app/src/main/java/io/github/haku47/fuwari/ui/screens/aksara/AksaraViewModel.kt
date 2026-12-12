package io.github.haku47.fuwari.ui.screens.aksara

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.KanjiRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.model.KanjiItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AksaraTab { HIRAGANA, KATAKANA, KANJI }

@Immutable
data class AksaraUiState(
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val selectedTab: AksaraTab = AksaraTab.KANJI,
    val jlptFilter: String = "N5",
    val radicalFilter: String? = null,
    val bookmarkedOnly: Boolean = false,
    val searchQuery: String = "",
    val isIndonesian: Boolean = false,
    val showStrokeGuide: Boolean = true,
    val strokeSensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    val isTtsReady: Boolean = true,
    val deafFriendlyMode: Boolean = false,
    val items: ImmutableList<KanjiItem> = persistentListOf(),
    val selectedItem: KanjiItem? = null
)

class AksaraViewModel(
    private val kanjiRepository: KanjiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager,
    private val customDeckRepository: CustomDeckRepository? = null
) : ViewModel() {

    private val tabFlow = MutableStateFlow(AksaraTab.KANJI)
    private val jlptFilterFlow = MutableStateFlow("N5")
    private val radicalFilterFlow = MutableStateFlow<String?>(null)
    private val bookmarkedOnlyFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedIdFlow = MutableStateFlow<String?>(null)

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private val itemsFlow = combine(
        tabFlow,
        jlptFilterFlow,
        searchQueryFlow.debounce(120L)
    ) { tab, jlpt, query -> Triple(tab, jlpt, query) }
        .flatMapLatest { (tab, jlpt, query) ->
            if (query.isNotBlank()) {
                kanjiRepository.searchKanjiFts(query)
            } else {
                when (tab) {
                    AksaraTab.HIRAGANA -> kanjiRepository.observeHiragana()
                    AksaraTab.KATAKANA -> kanjiRepository.observeKatakana()
                    AksaraTab.KANJI -> kanjiRepository.observeKanji(jlpt)
                }
            }
        }

    val uiState: StateFlow<AksaraUiState> = combine(
        tabFlow,
        jlptFilterFlow,
        radicalFilterFlow,
        searchQueryFlow,
        preferencesRepository.preferencesFlow,
        itemsFlow,
        selectedIdFlow,
        ttsManager.isReady,
        bookmarkedOnlyFlow
    ) { values ->
        val tab = values[0] as AksaraTab
        val jlpt = values[1] as String
        val radical = values[2] as String?
        val query = values[3] as String
        val prefs = values[4] as io.github.haku47.fuwari.data.repository.UserPreferences
        @Suppress("UNCHECKED_CAST")
        val rawItems = values[5] as ImmutableList<KanjiItem>
        val selectedId = values[6] as String?
        val ttsReady = values[7] as Boolean
        val bookmarkedOnly = values[8] as Boolean

        val filtered = rawItems.asSequence()
            .filter {
                if (query.isBlank()) true
                else {
                    val matchesTab = it.category.equals(tab.name, ignoreCase = true)
                    val matchesJlpt = tab != AksaraTab.KANJI || jlpt == "ALL" || it.jlptLevel == jlpt
                    matchesTab && matchesJlpt
                }
            }
            .filter { radical == null || radical in it.radicals }
            .filter { !bookmarkedOnly || it.isBookmarked }
            .toList()
            .toImmutableList()

        AksaraUiState(
            activeCourse = prefs.activeCourse,
            selectedTab = tab,
            jlptFilter = jlpt,
            radicalFilter = radical,
            bookmarkedOnly = bookmarkedOnly,
            searchQuery = query,
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            showStrokeGuide = prefs.showStrokeGuide,
            strokeSensitivity = prefs.strokeSensitivity,
            isTtsReady = ttsReady,
            deafFriendlyMode = prefs.deafFriendlyMode,
            items = filtered,
            selectedItem = selectedId?.let { id -> rawItems.firstOrNull { it.id == id } }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AksaraUiState()
    )

    fun selectTab(tab: AksaraTab) {
        tabFlow.value = tab
        radicalFilterFlow.value = null
    }

    fun selectJlptFilter(jlpt: String) {
        jlptFilterFlow.value = jlpt
    }

    fun toggleRadicalFilter(radical: String) {
        radicalFilterFlow.value = if (radicalFilterFlow.value == radical) null else radical
        selectedIdFlow.value = null
    }

    fun toggleBookmarkedOnly() {
        bookmarkedOnlyFlow.value = !bookmarkedOnlyFlow.value
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun openDetail(item: KanjiItem?) {
        selectedIdFlow.value = item?.id
    }

    fun toggleBookmark(item: KanjiItem) {
        viewModelScope.launch {
            kanjiRepository.toggleBookmark(item.id, !item.isBookmarked)
        }
    }

    fun saveToCustomDeck(item: KanjiItem) {
        val repo = customDeckRepository ?: return
        viewModelScope.launch {
            val isId = uiState.value.isIndonesian
            val reading = item.kunyomi.firstOrNull()?.replace(".", "")
                ?: item.onyomi.firstOrNull()
                ?: item.romaji
            val meaning = if (isId) item.meaningId else item.meaningEn
            repo.quickSaveKanjiCard(
                front = item.character,
                reading = reading,
                back = meaning
            )
        }
    }

    fun saveQuickCard(front: String, reading: String, back: String) {
        val repo = customDeckRepository ?: return
        viewModelScope.launch {
            repo.quickSaveKanjiCard(front = front, reading = reading, back = back)
        }
    }

    fun recordSrs(cardId: String, quality: Int) {
        viewModelScope.launch {
            kanjiRepository.recordSrsReview(cardId, quality)
        }
    }

    fun speak(text: String) {
        ttsManager.speak(text)
    }
}
