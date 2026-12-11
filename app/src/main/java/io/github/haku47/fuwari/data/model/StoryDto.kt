package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class StoryVocabDto(
    val word: String,
    val reading: String,
    val meaningEn: String,
    val meaningId: String
)

@Immutable
@Serializable
data class StoryParagraphDto(
    val japanese: String,
    val furigana: String,
    val translationEn: String,
    val translationId: String,
    val vocab: List<StoryVocabDto> = emptyList()
)

@Immutable
@Serializable
data class StoryQuizDto(
    val questionEn: String,
    val questionId: String,
    val options: List<String>,
    val correctAnswer: String
)

@Immutable
@Serializable
data class GradedStoryDto(
    val id: String,
    val jlptLevel: String,
    val titleJp: String,
    val titleReading: String,
    val titleEn: String,
    val titleId: String,
    val summaryEn: String,
    val summaryId: String,
    val paragraphs: List<StoryParagraphDto>,
    val dokkaiQuiz: List<StoryQuizDto> = emptyList()
)

@Immutable
@Serializable
data class StoryPackDto(
    val stories: List<GradedStoryDto>
)
