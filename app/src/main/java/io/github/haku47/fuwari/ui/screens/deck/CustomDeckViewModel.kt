package io.github.haku47.fuwari.ui.screens.deck

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.model.CustomDeckDto
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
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
data class CustomDeckUiState(
    val isIndonesian: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val decks: ImmutableList<CustomDeckDto> = persistentListOf(),
    val selectedDeckId: String? = null,
    val statusMessage: String? = null
) {
    val selectedDeck: CustomDeckDto?
        get() = selectedDeckId?.let { id -> decks.firstOrNull { it.id == id } }
}

class CustomDeckViewModel(
    private val customDeckRepository: CustomDeckRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val selectedDeckIdFlow = MutableStateFlow<String?>(null)
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CustomDeckUiState> = combine(
        customDeckRepository.observeDecks(),
        preferencesRepository.preferencesFlow,
        selectedDeckIdFlow,
        statusMessageFlow
    ) { decks, prefs, selectedId, message ->
        CustomDeckUiState(
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            deafFriendlyMode = prefs.deafFriendlyMode,
            decks = decks.toImmutableList(),
            selectedDeckId = selectedId,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomDeckUiState()
    )

    fun selectDeck(deckId: String?) {
        selectedDeckIdFlow.value = deckId
    }

    fun createDeck(title: String, description: String) {
        viewModelScope.launch {
            val created = customDeckRepository.createDeck(title, description)
            selectedDeckIdFlow.value = created.id
        }
    }

    fun deleteDeck(deckId: String) {
        viewModelScope.launch {
            if (selectedDeckIdFlow.value == deckId) {
                selectedDeckIdFlow.value = null
            }
            customDeckRepository.deleteDeck(deckId)
        }
    }

    fun addCard(deckId: String, front: String, reading: String, back: String, notes: String) {
        viewModelScope.launch {
            customDeckRepository.addCard(deckId, front, reading, back, notes)
        }
    }

    fun deleteCard(deckId: String, cardId: String) {
        viewModelScope.launch {
            customDeckRepository.deleteCard(deckId, cardId)
        }
    }

    fun exportAllDecksJson(): String = customDeckRepository.exportAllDecksJson()

    fun importDecksFromText(rawText: String, fallbackTitle: String) {
        viewModelScope.launch {
            val result = customDeckRepository.importDecksFromText(rawText, fallbackTitle)
            val isId = uiState.value.isIndonesian
            statusMessageFlow.value = if (result.isSuccess) {
                val count = result.getOrDefault(0)
                if (isId) "Berhasil mengimpor $count kartu!" else "Imported $count cards successfully!"
            } else {
                if (isId) "Gagal mengimpor file. Pastikan format JSON atau CSV/TSV valid." else "Import failed. Use valid JSON or Anki CSV/TSV format."
            }
        }
    }

    fun notifyExportSuccess() {
        val isId = uiState.value.isIndonesian
        statusMessageFlow.value = if (isId) "Dek berhasil diekspor ke JSON!" else "Decks exported to JSON!"
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun speak(text: String) {
        if (!uiState.value.deafFriendlyMode && text.isNotBlank()) {
            ttsManager.speak(text)
        }
    }
}
