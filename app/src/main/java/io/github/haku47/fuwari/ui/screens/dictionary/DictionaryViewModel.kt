package io.github.haku47.fuwari.ui.screens.dictionary

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.OfflineAudioPlayer
import io.github.haku47.fuwari.data.local.entity.DictionaryEntryEntity
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.DictionaryRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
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

@Immutable
data class DictionaryUiState(
    val isIndonesian: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val searchQuery: String = "",
    val posFilter: String = "ALL", // ALL, VERB, ADJ, NOUN, PARTICLE, EXPRESSION
    val jlptFilter: String = "ALL", // ALL, N5, N4, N3, N2, N1
    val results: ImmutableList<DictionaryEntryEntity> = persistentListOf(),
    val statusMessage: String? = null
)

class DictionaryViewModel(
    private val dictionaryRepository: DictionaryRepository,
    private val customDeckRepository: CustomDeckRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val offlineAudioPlayer: OfflineAudioPlayer
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val posFilterFlow = MutableStateFlow("ALL")
    private val jlptFilterFlow = MutableStateFlow("ALL")
    private val messageFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            runCatching { dictionaryRepository.ensureInitialSeed() }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private val rawResultsFlow = queryFlow
        .debounce(100L)
        .flatMapLatest { q -> dictionaryRepository.searchEntries(q) }

    val uiState: StateFlow<DictionaryUiState> = combine(
        preferencesRepository.preferencesFlow,
        queryFlow,
        posFilterFlow,
        jlptFilterFlow,
        rawResultsFlow,
        messageFlow
    ) { values ->
        val prefs = values[0] as io.github.haku47.fuwari.data.repository.UserPreferences
        val query = values[1] as String
        val posFilter = values[2] as String
        val jlptFilter = values[3] as String
        @Suppress("UNCHECKED_CAST")
        val rawResults = values[4] as List<DictionaryEntryEntity>
        val msg = values[5] as String?

        val filtered = rawResults.filter { e ->
            val matchPos = when (posFilter) {
                "ALL" -> true
                "VERB" -> e.partOfSpeech.startsWith("VERB")
                "ADJ" -> e.partOfSpeech.startsWith("ADJ")
                else -> e.partOfSpeech == posFilter
            }
            val matchJlpt = jlptFilter == "ALL" || e.jlptLevel == jlptFilter
            matchPos && matchJlpt
        }.toImmutableList()

        DictionaryUiState(
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            deafFriendlyMode = prefs.deafFriendlyMode,
            searchQuery = query,
            posFilter = posFilter,
            jlptFilter = jlptFilter,
            results = filtered,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DictionaryUiState()
    )

    fun updateQuery(query: String) {
        queryFlow.value = query
    }

    fun selectPosFilter(pos: String) {
        posFilterFlow.value = pos
    }

    fun selectJlptFilter(jlpt: String) {
        jlptFilterFlow.value = jlpt
    }

    fun speak(word: String) {
        if (!uiState.value.deafFriendlyMode && word.isNotBlank()) {
            offlineAudioPlayer.playOrSpeak(null, word)
        }
    }

    fun saveToDeck(entry: DictionaryEntryEntity) {
        viewModelScope.launch {
            val isId = uiState.value.isIndonesian
            customDeckRepository.quickSaveKanjiCard(
                front = entry.word,
                reading = entry.reading,
                back = if (isId) entry.meaningId else entry.meaningEn
            )
            messageFlow.value = if (isId) {
                "${entry.word} disimpan ke Dek Pribadi!"
            } else {
                "Saved ${entry.word} to Custom Deck!"
            }
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }
}
