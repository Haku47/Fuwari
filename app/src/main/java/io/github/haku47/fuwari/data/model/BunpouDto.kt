package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class BunpouPackDto(
    val version: Int = 1,
    val entries: List<BunpouEntryDto> = emptyList()
)

@Immutable
@Serializable
data class BunpouEntryDto(
    val id: String,
    val pattern: String,
    val reading: String = "",
    val category: String = "PATTERN", // PARTICLE | PATTERN
    val jlptLevel: String = "N5",
    val meaningEn: String = "",
    val meaningId: String = "",
    val connectionEn: String = "",
    val connectionId: String = "",
    val explanationEn: String = "",
    val explanationId: String = "",
    val contrastNoteEn: String = "",
    val contrastNoteId: String = "",
    val examples: List<BunpouExampleDto> = emptyList()
)

@Immutable
@Serializable
data class BunpouExampleDto(
    val japanese: String,
    val furigana: String = "",
    val romaji: String = "",
    val translationEn: String = "",
    val translationId: String = ""
)
