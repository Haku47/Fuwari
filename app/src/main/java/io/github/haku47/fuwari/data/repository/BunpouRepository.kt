package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.model.BunpouEntryDto
import io.github.haku47.fuwari.data.model.BunpouPackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

class BunpouRepository(
    private val context: Context,
    private val json: Json
) {
    @Volatile
    private var cachedEntries: List<BunpouEntryDto>? = null

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun loadEntries(): List<BunpouEntryDto> = withContext(Dispatchers.IO) {
        cachedEntries?.let { return@withContext it }
        val pack: BunpouPackDto = context.assets.open("bunpou/bunpou_pack.json").use { stream ->
            json.decodeFromStream(stream)
        }
        cachedEntries = pack.entries
        pack.entries
    }
}
