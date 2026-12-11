package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.model.CustomDeckDto
import io.github.haku47.fuwari.data.model.CustomDecksEnvelopeDto
import io.github.haku47.fuwari.data.model.CustomFlashcardDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Pure parser/serializer for JSON and Anki-compatible CSV/TSV flashcard imports.
 */
object CustomDeckParser {

    fun parseCsvOrTsv(rawText: String): List<CustomFlashcardDto> {
        val lines = rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toList()
        if (lines.isEmpty()) return emptyList()

        val result = mutableListOf<CustomFlashcardDto>()
        lines.forEachIndexed { index, line ->
            val delimiter = if (line.contains('\t')) '\t' else ','
            val cols = splitRespectingQuotes(line, delimiter)
            if (cols.size < 2) return@forEachIndexed

            // Skip optional header row
            val firstLower = cols[0].lowercase()
            if (index == 0 && (firstLower == "front" || firstLower == "word" || firstLower == "kanji" || firstLower == "japanese")) {
                return@forEachIndexed
            }

            val front = cols[0].trim()
            val (reading, back, notes) = when {
                cols.size >= 4 -> Triple(cols[1].trim(), cols[2].trim(), cols[3].trim())
                cols.size == 3 -> Triple(cols[1].trim(), cols[2].trim(), "")
                else -> Triple("", cols[1].trim(), "")
            }

            if (front.isNotBlank() && back.isNotBlank()) {
                result.add(
                    CustomFlashcardDto(
                        id = "card_${UUID.randomUUID().toString().take(8)}_$index",
                        front = front,
                        reading = reading,
                        back = back,
                        notes = notes
                    )
                )
            }
        }
        return result
    }

    private fun splitRespectingQuotes(line: String, delimiter: Char): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    out.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
            i++
        }
        out.add(sb.toString())
        return out
    }
}

class CustomDeckRepository(
    private val context: Context,
    private val json: Json
) {
    private val storageFile: File
        get() = File(context.filesDir, "fuwari_custom_decks.json")

    private val decksState = MutableStateFlow<List<CustomDeckDto>>(loadFromDisk())

    fun observeDecks(): Flow<List<CustomDeckDto>> = decksState.asStateFlow()

    private fun loadFromDisk(): List<CustomDeckDto> {
        if (!storageFile.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<CustomDecksEnvelopeDto>(storageFile.readText()).decks
        }.getOrDefault(emptyList())
    }

    private suspend fun persist(updated: List<CustomDeckDto>) = withContext(Dispatchers.IO) {
        decksState.value = updated
        storageFile.writeText(json.encodeToString(CustomDecksEnvelopeDto(decks = updated)))
    }

    suspend fun createDeck(title: String, description: String = ""): CustomDeckDto {
        val cleanTitle = title.trim().ifBlank { "My Deck" }
        val deck = CustomDeckDto(
            id = "deck_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            description = description.trim()
        )
        persist(listOf(deck) + decksState.value)
        return deck
    }

    suspend fun deleteDeck(deckId: String) {
        persist(decksState.value.filterNot { it.id == deckId })
    }

    suspend fun addCard(
        deckId: String,
        front: String,
        reading: String,
        back: String,
        notes: String = ""
    ) {
        val cleanFront = front.trim()
        val cleanBack = back.trim()
        if (cleanFront.isEmpty() || cleanBack.isEmpty()) return

        val card = CustomFlashcardDto(
            id = "card_${UUID.randomUUID().toString().take(8)}",
            front = cleanFront,
            reading = reading.trim(),
            back = cleanBack,
            notes = notes.trim()
        )
        val updated = decksState.value.map { deck ->
            if (deck.id == deckId) {
                deck.copy(
                    cards = listOf(card) + deck.cards,
                    updatedAtMillis = System.currentTimeMillis()
                )
            } else deck
        }
        persist(updated)
    }

    suspend fun quickSaveKanjiCard(
        front: String,
        reading: String,
        back: String
    ) {
        val existing = decksState.value.firstOrNull { it.id == "deck_saved_kanji" }
        val targetDeckId = if (existing == null) {
            val created = CustomDeckDto(
                id = "deck_saved_kanji",
                title = "Saved Kanji & Words",
                description = "Quick-saved from Script Lab"
            )
            persist(listOf(created) + decksState.value)
            created.id
        } else {
            existing.id
        }
        val alreadyExists = decksState.value
            .firstOrNull { it.id == targetDeckId }
            ?.cards
            ?.any { it.front == front } == true
        if (!alreadyExists) {
            addCard(targetDeckId, front, reading, back)
        }
    }

    suspend fun deleteCard(deckId: String, cardId: String) {
        val updated = decksState.value.map { deck ->
            if (deck.id == deckId) {
                deck.copy(
                    cards = deck.cards.filterNot { it.id == cardId },
                    updatedAtMillis = System.currentTimeMillis()
                )
            } else deck
        }
        persist(updated)
    }

    fun exportAllDecksJson(): String =
        json.encodeToString(CustomDecksEnvelopeDto(decks = decksState.value))

    suspend fun importDecksFromText(rawText: String, fallbackDeckTitle: String = "Imported Deck"): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = rawText.trim()
                if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                    val importedDecks = runCatching {
                        json.decodeFromString<CustomDecksEnvelopeDto>(trimmed).decks
                    }.getOrElse {
                        listOf(json.decodeFromString<CustomDeckDto>(trimmed))
                    }
                    if (importedDecks.isEmpty()) error("No decks found in JSON")
                    val existingIds = decksState.value.map { it.id }.toSet()
                    val merged = importedDecks.map { d ->
                        if (d.id in existingIds) d.copy(id = "deck_${UUID.randomUUID().toString().take(8)}") else d
                    } + decksState.value
                    persist(merged)
                    importedDecks.sumOf { it.cards.size }
                } else {
                    val cards = CustomDeckParser.parseCsvOrTsv(trimmed)
                    if (cards.isEmpty()) error("No valid CSV/TSV rows found")
                    val deck = CustomDeckDto(
                        id = "deck_${UUID.randomUUID().toString().take(8)}",
                        title = fallbackDeckTitle.trim().ifBlank { "Imported Anki Deck" },
                        description = "Imported from CSV/TSV (${cards.size} cards)",
                        cards = cards
                    )
                    persist(listOf(deck) + decksState.value)
                    cards.size
                }
            }
        }
}
