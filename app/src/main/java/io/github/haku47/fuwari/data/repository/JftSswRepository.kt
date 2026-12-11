package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.model.JftSswPackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class JftSswRepository(
    private val context: Context,
    private val json: Json
) {
    private val notesFile: File
        get() = File(context.filesDir, "fuwari_mensetsu_notes.json")

    private val notesState = MutableStateFlow<Map<String, String>>(loadNotesFromDisk())

    fun observeMensetsuNotes(): Flow<Map<String, String>> = notesState.asStateFlow()

    suspend fun loadPack(): JftSswPackDto = withContext(Dispatchers.IO) {
        context.assets.open("jft_ssw/jft_ssw_pack.json").bufferedReader().use { reader ->
            json.decodeFromString<JftSswPackDto>(reader.readText())
        }
    }

    private fun loadNotesFromDisk(): Map<String, String> {
        if (!notesFile.exists()) return emptyMap()
        return runCatching {
            json.decodeFromString<Map<String, String>>(notesFile.readText())
        }.getOrDefault(emptyMap())
    }

    suspend fun saveMensetsuNote(questionId: String, note: String) = withContext(Dispatchers.IO) {
        val updated = notesState.value.toMutableMap().apply {
            if (note.isBlank()) remove(questionId) else put(questionId, note)
        }
        notesState.value = updated
        notesFile.writeText(json.encodeToString(updated))
    }
}
