package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.local.dao.DictionaryDao
import io.github.haku47.fuwari.data.local.entity.DictionaryEntryEntity
import io.github.haku47.fuwari.data.model.DictionaryPackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

class DictionaryRepository(
    private val context: Context,
    private val dictionaryDao: DictionaryDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val json: Json
) {
    companion object {
        const val CURRENT_DICTIONARY_SEED_VERSION = 1
    }

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun ensureInitialSeed() = withContext(Dispatchers.IO) {
        val count = dictionaryDao.getCount()
        val savedVersion = preferencesRepository.getDictionarySeedVersion()
        if (count > 0 && savedVersion >= CURRENT_DICTIONARY_SEED_VERSION) return@withContext

        val pack: DictionaryPackDto = context.assets.open("dictionary/core_dictionary.json").use { stream ->
            json.decodeFromStream(stream)
        }
        val entities = pack.entries.map { dto ->
            DictionaryEntryEntity(
                id = dto.id,
                word = dto.word,
                reading = dto.reading,
                romaji = dto.romaji,
                meaningEn = dto.meaningEn,
                meaningId = dto.meaningId,
                partOfSpeech = dto.partOfSpeech,
                jlptLevel = dto.jlptLevel,
                strokeCount = dto.strokeCount,
                radicals = dto.radicals,
                dictionaryForm = dto.dictionaryForm.ifBlank { dto.word },
                exampleJp = dto.exampleJp,
                exampleFuri = dto.exampleFuri,
                exampleEn = dto.exampleEn,
                exampleId = dto.exampleId
            )
        }
        if (entities.isNotEmpty()) {
            dictionaryDao.replaceAll(entities)
            preferencesRepository.setDictionarySeedVersion(CURRENT_DICTIONARY_SEED_VERSION)
        }
    }

    fun searchEntries(rawQuery: String): Flow<List<DictionaryEntryEntity>> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            return dictionaryDao.observeTopEntries().flowOn(Dispatchers.IO)
        }
        // Use LIKE for CJK/substring queries (FTS4 unicode61 tokenizer doesn't split unspaced Japanese)
        val hasCjk = trimmed.any { it.code in 0x3000..0x9FFF }
        return if (hasCjk) {
            dictionaryDao.searchLike("%$trimmed%").flowOn(Dispatchers.IO)
        } else {
            val safeToken = trimmed.replace(Regex("[^a-zA-Z0-9\\s]"), "").trim()
            if (safeToken.isEmpty()) {
                dictionaryDao.searchLike("%$trimmed%").flowOn(Dispatchers.IO)
            } else {
                val ftsQuery = safeToken.split(Regex("\\s+")).joinToString(" ") { "$it*" }
                dictionaryDao.searchFts(ftsQuery).flowOn(Dispatchers.IO)
            }
        }
    }
}
