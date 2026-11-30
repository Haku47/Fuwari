package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class CurriculumPackDto(
    val jlptLevel: String,
    val units: List<UnitDto>
)

@Immutable
@Serializable
data class UnitDto(
    val id: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val descriptionEn: String,
    val descriptionId: String,
    val guidebookEn: String,
    val guidebookId: String,
    val bannerColorHex: String = "#1CB0F6",
    val lessons: List<LessonDto>
)

@Immutable
@Serializable
data class LessonDto(
    val id: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val xpReward: Int = 20,
    val isLegendary: Boolean = false,
    val exercises: List<ExerciseDto>
)

@Immutable
@Serializable
data class ExerciseDto(
    val id: String,
    val orderIndex: Int,
    val type: String,
    val promptEn: String = "",
    val promptId: String = "",
    val japaneseText: String = "",
    val furiganaText: String = "",
    val romajiText: String = "",
    val audioText: String = "",
    val correctAnswer: String = "",
    val options: List<String> = emptyList(),
    val wordBank: List<String> = emptyList(),
    val pairs: Map<String, String> = emptyMap(),
    val targetKanji: String = "",
    val strokePathsSvg: List<String> = emptyList(),
    val hintEn: String = "",
    val hintId: String = ""
)
