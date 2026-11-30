package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class KanjiCompoundDto(
    val word: String,
    val reading: String,
    val meaningEn: String,
    val meaningId: String
)

@Immutable
@Serializable
data class KanjiDto(
    val id: String,
    val character: String,
    val category: String, // "HIRAGANA", "KATAKANA", "KANJI"
    val jlptLevel: String, // "KANA", "N5", "N4", "N3", "N2", "N1"
    val strokeCount: Int,
    val onyomi: List<String> = emptyList(),
    val kunyomi: List<String> = emptyList(),
    val romaji: String = "",
    val meaningEn: String = "",
    val meaningId: String = "",
    val radicals: List<String> = emptyList(),
    val strokePathsSvg: List<String> = emptyList(),
    val compounds: List<KanjiCompoundDto> = emptyList()
)
