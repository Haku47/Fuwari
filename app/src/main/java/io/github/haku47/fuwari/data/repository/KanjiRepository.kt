package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.local.dao.KanjiDao
import io.github.haku47.fuwari.data.local.dao.ProgressDao
import io.github.haku47.fuwari.data.local.entity.KanjiEntity
import io.github.haku47.fuwari.data.model.KanjiCompoundDto
import io.github.haku47.fuwari.data.model.KanjiDto
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.domain.usecase.Sm2SrsCalculator
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

class KanjiRepository(
    private val context: Context,
    private val kanjiDao: KanjiDao,
    private val progressDao: ProgressDao,
    private val sm2SrsCalculator: Sm2SrsCalculator,
    private val json: Json
) {

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun ensureInitialSeed() = withContext(Dispatchers.IO) {
        if (kanjiDao.getKanjiCount() > 0) return@withContext

        val files = listOf(
            "kanji/kana_strokes.json",
            "kanji/kanji_n5.json",
            "kanji/kanji_n4.json",
            "kanji/kanji_n3.json",
            "kanji/kanji_n2.json",
            "kanji/kanji_n1.json"
        )

        val entities = ArrayList<KanjiEntity>()
        files.forEach { path ->
            runCatching {
                context.assets.open(path).use { stream ->
                    val list: List<KanjiDto> = json.decodeFromStream(stream)
                    list.forEach { dto ->
                        entities.add(dto.toEntity())
                    }
                }
            }
        }
        if (entities.isNotEmpty()) {
            kanjiDao.insertBatch(entities)
        }
    }

    fun observeHiragana(): Flow<ImmutableList<KanjiItem>> =
        combine(kanjiDao.observeByCategory("HIRAGANA"), progressDao.observeAllMastery()) { list, mastery ->
            val map = mastery.associateBy { it.cardId }
            list.map { it.toDomain(map[it.id]) }.toImmutableList()
        }

    fun observeKatakana(): Flow<ImmutableList<KanjiItem>> =
        combine(kanjiDao.observeByCategory("KATAKANA"), progressDao.observeAllMastery()) { list, mastery ->
            val map = mastery.associateBy { it.cardId }
            list.map { it.toDomain(map[it.id]) }.toImmutableList()
        }

    fun observeKanji(jlptFilter: String?): Flow<ImmutableList<KanjiItem>> {
        val source = if (jlptFilter == null || jlptFilter == "ALL") {
            kanjiDao.observeAllKanji()
        } else {
            kanjiDao.observeKanjiByJlpt(jlptFilter)
        }
        return combine(source, progressDao.observeAllMastery()) { list, mastery ->
            val map = mastery.associateBy { it.cardId }
            list.map { it.toDomain(map[it.id]) }.toImmutableList()
        }
    }

    fun searchKanjiFts(rawQuery: String): Flow<ImmutableList<KanjiItem>> {
        val sanitized = sanitizeFtsQuery(rawQuery)
        return combine(kanjiDao.searchKanjiFts(sanitized), progressDao.observeAllMastery()) { list, mastery ->
            val map = mastery.associateBy { it.cardId }
            list.map { it.toDomain(map[it.id]) }.toImmutableList()
        }
    }

    fun observeKanjiById(id: String): Flow<KanjiItem?> =
        combine(kanjiDao.observeById(id), progressDao.observeAllMastery()) { entity, mastery ->
            val map = mastery.associateBy { it.cardId }
            entity?.toDomain(map[entity.id])
        }

    suspend fun toggleBookmark(id: String, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        kanjiDao.setBookmarked(id, bookmarked)
    }

    suspend fun recordSrsReview(cardId: String, quality: Int) = withContext(Dispatchers.IO) {
        val current = progressDao.getMasteryById(cardId)
        val next = sm2SrsCalculator.calculateNext(current, cardId, quality)
        progressDao.upsertMastery(next)
    }

    private fun sanitizeFtsQuery(raw: String): String {
        val cleaned = raw.trim()
            .replace("\"", "")
            .replace("*", "")
            .replace(":", "")
            .replace("-", " ")
        if (cleaned.isBlank()) return "*"
        return cleaned.split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { "$it*" }
    }

    private fun KanjiDto.toEntity(): KanjiEntity = KanjiEntity(
        id = id,
        character = character,
        category = category,
        jlptLevel = jlptLevel,
        strokeCount = strokeCount,
        onyomi = onyomi,
        kunyomi = kunyomi,
        romaji = romaji,
        meaningEn = meaningEn,
        meaningId = meaningId,
        radicals = radicals,
        strokePathsSvg = strokePathsSvg,
        compoundsJson = json.encodeToString(compounds),
        isBookmarked = false
    )

    private fun KanjiEntity.toDomain(mastery: io.github.haku47.fuwari.data.local.entity.CardMasteryEntity?): KanjiItem {
        val compoundsList = runCatching {
            json.decodeFromString<List<KanjiCompoundDto>>(compoundsJson)
        }.getOrDefault(emptyList())

        return KanjiItem(
            id = id,
            character = character,
            category = category,
            jlptLevel = jlptLevel,
            strokeCount = strokeCount,
            onyomi = onyomi.toImmutableList(),
            kunyomi = kunyomi.toImmutableList(),
            romaji = romaji,
            meaningEn = meaningEn,
            meaningId = meaningId,
            radicals = radicals.toImmutableList(),
            strokePathsSvg = strokePathsSvg.toImmutableList(),
            compounds = compoundsList.toImmutableList(),
            isBookmarked = isBookmarked,
            masteryRepetitions = mastery?.repetitions ?: 0,
            nextReviewEpochDay = mastery?.nextReviewEpochDay ?: 0L
        )
    }
}
