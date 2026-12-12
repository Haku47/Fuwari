package io.github.haku47.fuwari.ui.screens.story

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.data.model.GradedStoryDto
import io.github.haku47.fuwari.data.model.StoryVocabDto
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.StoryRepository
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
data class StoryUiState(
    val isIndonesian: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val showFurigana: Boolean = true,
    val stories: ImmutableList<GradedStoryDto> = persistentListOf(),
    val selectedStoryId: String? = null,
    val lookupVocab: StoryVocabDto? = null,
    val statusMessage: String? = null
) {
    val selectedStory: GradedStoryDto?
        get() = selectedStoryId?.let { id -> stories.firstOrNull { it.id == id } }
}

class StoryViewModel(
    private val storyRepository: StoryRepository,
    private val customDeckRepository: CustomDeckRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ttsManager: JapaneseTtsManager
) : ViewModel() {

    private val storiesFlow = MutableStateFlow<List<GradedStoryDto>>(emptyList())
    private val selectedStoryIdFlow = MutableStateFlow<String?>(null)
    private val lookupVocabFlow = MutableStateFlow<StoryVocabDto?>(null)
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            storiesFlow.value = runCatching { storyRepository.loadStories() }.getOrDefault(emptyList())
        }
    }

    val uiState: StateFlow<StoryUiState> = combine(
        preferencesRepository.preferencesFlow,
        storiesFlow,
        selectedStoryIdFlow,
        lookupVocabFlow,
        statusMessageFlow
    ) { prefs, stories, selectedId, lookup, message ->
        StoryUiState(
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            deafFriendlyMode = prefs.deafFriendlyMode,
            showFurigana = prefs.showFurigana,
            stories = stories.toImmutableList(),
            selectedStoryId = selectedId,
            lookupVocab = lookup,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoryUiState()
    )

    fun selectStory(storyId: String?) {
        selectedStoryIdFlow.value = storyId
        lookupVocabFlow.value = null
    }

    fun openVocabLookup(vocab: StoryVocabDto?) {
        lookupVocabFlow.value = vocab
    }

    fun toggleFurigana() {
        viewModelScope.launch {
            preferencesRepository.setShowFurigana(!uiState.value.showFurigana)
        }
    }

    fun saveVocabToDeck(vocab: StoryVocabDto) {
        viewModelScope.launch {
            val isId = uiState.value.isIndonesian
            customDeckRepository.quickSaveKanjiCard(
                front = vocab.word,
                reading = vocab.reading,
                back = if (isId) vocab.meaningId else vocab.meaningEn
            )
            lookupVocabFlow.value = null
            statusMessageFlow.value = if (isId) "${vocab.word} disimpan ke Dek Pribadi!" else "Saved ${vocab.word} to Custom Deck!"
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
