package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class JftPhraseDto(
    val japanese: String,
    val reading: String,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String
)

@Immutable
@Serializable
data class JftQuizItemDto(
    val questionEn: String,
    val questionId: String,
    val options: List<String>,
    val correctAnswer: String
)

@Immutable
@Serializable
data class JftTopicDto(
    val id: String,
    val titleEn: String,
    val titleId: String,
    val phrases: List<JftPhraseDto>,
    val quiz: List<JftQuizItemDto> = emptyList()
)

@Immutable
@Serializable
data class SswTermDto(
    val word: String,
    val reading: String,
    val meaningEn: String,
    val meaningId: String
)

@Immutable
@Serializable
data class SswFieldDto(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val jpName: String,
    val terms: List<SswTermDto>
)

@Immutable
@Serializable
data class MensetsuQuestionDto(
    val id: String,
    val categoryEn: String,
    val categoryId: String,
    val questionJp: String,
    val questionReading: String,
    val questionEn: String,
    val questionId: String,
    val modelAnswerJp: String,
    val modelAnswerReading: String,
    val modelAnswerEn: String,
    val modelAnswerId: String
)

@Immutable
@Serializable
data class JftSswPackDto(
    val jftTopics: List<JftTopicDto>,
    val sswFields: List<SswFieldDto>,
    val mensetsuQuestions: List<MensetsuQuestionDto>
)
