package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.model.KeigoLabEntryDto
import io.github.haku47.fuwari.data.model.KeigoLabPackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

class KeigoLabRepository(
    private val context: Context,
    private val json: Json
) {
    @Volatile
    private var cached: List<KeigoLabEntryDto>? = null

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun loadEntries(): List<KeigoLabEntryDto> = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val pack: KeigoLabPackDto = context.assets.open("jft_ssw/keigo_lab_pack.json").use { stream ->
            json.decodeFromStream(stream)
        }
        cached = pack.entries
        pack.entries
    }
}
