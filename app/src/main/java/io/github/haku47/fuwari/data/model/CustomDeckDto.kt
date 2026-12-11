package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class CustomFlashcardDto(
    val id: String,
    val front: String,
    val reading: String = "",
    val back: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Immutable
@Serializable
data class CustomDeckDto(
    val id: String,
    val title: String,
    val description: String = "",
    val cards: List<CustomFlashcardDto> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Immutable
@Serializable
data class CustomDecksEnvelopeDto(
    val schemaVersion: Int = 1,
    val decks: List<CustomDeckDto> = emptyList()
)
