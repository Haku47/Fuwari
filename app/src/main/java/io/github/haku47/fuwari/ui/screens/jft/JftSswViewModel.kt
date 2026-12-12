package io.github.haku47.fuwari.ui.screens.jft

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.model.JftSswPackDto
import io.github.haku47.fuwari.data.model.SswTermDto
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.JftSswRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class JftSswUiState(
    val isIndonesian: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val pack: JftSswPackDto? = null,
    val selectedSswFieldId: String = "kaigo",
    val mensetsuNotes: Map<String, String> = emptyMap(),
    val statusMessage: String? = null
)

class JftSswViewModel(
    private val jftSswRepository: JftSswRepository,
    private val customDeckRepository: CustomDeckRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val packFlow = MutableStateFlow<JftSswPackDto?>(null)
    private val selectedFieldFlow = MutableStateFlow("kaigo")
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            packFlow.value = runCatching { jftSswRepository.loadPack() }.getOrNull()
        }
    }

    val uiState: StateFlow<JftSswUiState> = combine(
        preferencesRepository.preferencesFlow,
        packFlow,
        selectedFieldFlow,
        jftSswRepository.observeMensetsuNotes(),
        statusMessageFlow
    ) { prefs, pack, fieldId, notes, message ->
        JftSswUiState(
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            deafFriendlyMode = prefs.deafFriendlyMode,
            pack = pack,
            selectedSswFieldId = fieldId,
            mensetsuNotes = notes,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JftSswUiState()
    )

    fun selectSswField(fieldId: String) {
        selectedFieldFlow.value = fieldId
    }

    fun saveMensetsuNote(questionId: String, note: String) {
        viewModelScope.launch {
            jftSswRepository.saveMensetsuNote(questionId, note)
            val isId = uiState.value.isIndonesian
            statusMessageFlow.value = if (isId) "Catatan jawaban disimpan!" else "Interview note saved!"
        }
    }

    fun saveSswTermToDeck(term: SswTermDto) {
        viewModelScope.launch {
            val isId = uiState.value.isIndonesian
            customDeckRepository.quickSaveKanjiCard(
                front = term.word,
                reading = term.reading,
                back = if (isId) term.meaningId else term.meaningEn
            )
            statusMessageFlow.value = if (isId) "${term.word} disimpan ke Dek Pribadi!" else "Saved ${term.word} to Custom Deck!"
        }
    }

    fun speak(text: String) {
        if (!uiState.value.deafFriendlyMode && text.isNotBlank()) {
            ttsManager.speak(text)
        }
    }

    fun clearMessage() {
        statusMessageFlow.value = null
    }
}
