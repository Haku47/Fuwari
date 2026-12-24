package io.github.haku47.fuwari.ui.screens.bunpou

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.OfflineAudioPlayer
import io.github.haku47.fuwari.data.model.BunpouEntryDto
import io.github.haku47.fuwari.data.repository.BunpouRepository
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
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
data class BunpouUiState(
    val isIndonesian: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val hasNativeAudioPack: Boolean = false,
    val selectedFilter: String = "ALL", // ALL, PARTICLE, N5, N4, N3, N2, N1
    val searchQuery: String = "",
    val entries: ImmutableList<BunpouEntryDto> = persistentListOf(),
    val statusMessage: String? = null
)

class BunpouViewModel(
    private val bunpouRepository: BunpouRepository,
    private val customDeckRepository: CustomDeckRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val offlineAudioPlayer: OfflineAudioPlayer
) : ViewModel() {

    private val allEntriesFlow = MutableStateFlow<List<BunpouEntryDto>>(emptyList())
    private val filterFlow = MutableStateFlow("ALL")
    private val queryFlow = MutableStateFlow("")
    private val messageFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            allEntriesFlow.value = runCatching { bunpouRepository.loadEntries() }.getOrDefault(emptyList())
        }
    }

    val uiState: StateFlow<BunpouUiState> = combine(
        preferencesRepository.preferencesFlow,
        allEntriesFlow,
        filterFlow,
        queryFlow,
        messageFlow
    ) { prefs, all, filter, query, msg ->
        val isId = prefs.activeCourse.isIndonesianUi
        val q = query.trim().lowercase()
        val filtered = all.filter { entry ->
            val matchesFilter = when (filter) {
                "ALL" -> true
                "PARTICLE" -> entry.category.equals("PARTICLE", ignoreCase = true)
                else -> entry.jlptLevel.equals(filter, ignoreCase = true)
            }
            val matchesQuery = q.isEmpty() ||
                entry.pattern.lowercase().contains(q) ||
                entry.reading.lowercase().contains(q) ||
                entry.meaningEn.lowercase().contains(q) ||
                entry.meaningId.lowercase().contains(q)
            matchesFilter && matchesQuery
        }.toImmutableList()

        BunpouUiState(
            isIndonesian = isId,
            deafFriendlyMode = prefs.deafFriendlyMode,
            hasNativeAudioPack = offlineAudioPlayer.hasInstalledAudioPack(),
            selectedFilter = filter,
            searchQuery = query,
            entries = filtered,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = BunpouUiState()
    )

    fun selectFilter(filter: String) {
        filterFlow.value = filter
    }

    fun updateQuery(query: String) {
        queryFlow.value = query
    }

    fun speak(audioKey: String, japaneseText: String) {
        if (!uiState.value.deafFriendlyMode) {
            offlineAudioPlayer.playOrSpeak(audioKey, japaneseText)
        }
    }

    fun saveToDeck(entry: BunpouEntryDto) {
        viewModelScope.launch {
            val isId = uiState.value.isIndonesian
            customDeckRepository.quickSaveKanjiCard(
                front = entry.pattern,
                reading = if (isId) entry.connectionId else entry.connectionEn,
                back = if (isId) entry.meaningId else entry.meaningEn
            )
            messageFlow.value = if (isId) {
                "${entry.pattern} disimpan ke Dek Pribadi!"
            } else {
                "Saved ${entry.pattern} to Custom Deck!"
            }
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }
}
