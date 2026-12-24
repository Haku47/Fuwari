package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class DictionaryPackDto(
    val version: Int = 1,
    val entries: List<DictionaryEntryDto> = emptyList()
)

@Immutable
@Serializable
data class DictionaryEntryDto(
    val id: String,
    val word: String,
    val reading: String = "",
    val romaji: String = "",
    val meaningEn: String = "",
    val meaningId: String = "",
    val partOfSpeech: String = "NOUN",
    val jlptLevel: String = "N5",
    val strokeCount: Int = 0,
    val radicals: String = "",
    val dictionaryForm: String = "",
    val exampleJp: String = "",
    val exampleFuri: String = "",
    val exampleEn: String = "",
    val exampleId: String = ""
)
