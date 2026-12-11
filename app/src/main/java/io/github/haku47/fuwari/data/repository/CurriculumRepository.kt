package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.local.dao.CurriculumDao
import io.github.haku47.fuwari.data.local.entity.ExerciseEntity
import io.github.haku47.fuwari.data.local.entity.LessonEntity
import io.github.haku47.fuwari.data.local.entity.UnitEntity
import io.github.haku47.fuwari.data.model.CurriculumPackDto
import io.github.haku47.fuwari.data.model.ExerciseDto
import io.github.haku47.fuwari.domain.model.Exercise
import io.github.haku47.fuwari.domain.model.LessonNode
import io.github.haku47.fuwari.domain.model.LessonNodeStatus
import io.github.haku47.fuwari.domain.model.UnitItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

class CurriculumRepository(
    private val context: Context,
    private val curriculumDao: CurriculumDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val json: Json
) {
    private fun targetSeedVersion(jlptLevel: String): Int = when (jlptLevel.uppercase()) {
        "N5", "N4", "N3", "N2", "N1" -> 3
        else -> 1
    }

    suspend fun isInitialSeedComplete(): Boolean = withContext(Dispatchers.IO) {
        curriculumDao.getUnitCount() > 0
    }

    suspend fun ensureInitialSeed() = withContext(Dispatchers.IO) {
        ensureLevelLoaded("N5")
    }

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun ensureLevelLoaded(jlptLevel: String) = withContext(Dispatchers.IO) {
        val count = curriculumDao.getUnitCountForLevel(jlptLevel)
        val savedVersion = preferencesRepository.getCurriculumSeedVersion(jlptLevel)
        val targetVersion = targetSeedVersion(jlptLevel)
        if (count == 0 || savedVersion < targetVersion) {
            if (count > 0) {
                curriculumDao.deleteExercisesForLevel("${jlptLevel.lowercase()}_")
                curriculumDao.deleteLessonsForLevel(jlptLevel)
                curriculumDao.deleteUnitsForLevel(jlptLevel)
            }
            importLevelFromAssets(jlptLevel)
            preferencesRepository.setCurriculumSeedVersion(jlptLevel, targetVersion)
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    private suspend fun importLevelFromAssets(jlptLevel: String) {
        val fileName = "curriculum/${jlptLevel.lowercase()}_curriculum.json"
        val pack: CurriculumPackDto = context.assets.open(fileName).use { stream ->
            json.decodeFromStream(stream)
        }

        val unitEntities = ArrayList<UnitEntity>(pack.units.size)
        val lessonEntities = ArrayList<LessonEntity>()
        val exerciseEntities = ArrayList<ExerciseEntity>()

        pack.units.forEach { u ->
            unitEntities.add(
                UnitEntity(
                    id = u.id,
                    jlptLevel = pack.jlptLevel,
                    orderIndex = u.orderIndex,
                    titleEn = u.titleEn,
                    titleId = u.titleId,
                    descriptionEn = u.descriptionEn,
                    descriptionId = u.descriptionId,
                    guidebookEn = u.guidebookEn,
                    guidebookId = u.guidebookId,
                    bannerColorHex = u.bannerColorHex
                )
            )
            u.lessons.forEach { l ->
                lessonEntities.add(
                    LessonEntity(
                        id = l.id,
                        unitId = u.id,
                        jlptLevel = pack.jlptLevel,
                        orderIndex = l.orderIndex,
                        titleEn = l.titleEn,
                        titleId = l.titleId,
                        xpReward = l.xpReward,
                        isLegendary = l.isLegendary
                    )
                )
                l.exercises.forEach { e ->
                    exerciseEntities.add(
                        ExerciseEntity(
                            id = e.id,
                            lessonId = l.id,
                            orderIndex = e.orderIndex,
                            type = e.type,
                            payloadJson = json.encodeToString(e)
                        )
                    )
                }
            }
        }

        curriculumDao.insertCurriculumBatch(unitEntities, lessonEntities, exerciseEntities)
    }

    fun observeLearningPath(
        jlptLevel: String,
        completedLessonIdsFlow: Flow<List<String>>,
        legendaryLessonIdsFlow: Flow<List<String>>
    ): Flow<ImmutableList<UnitItem>> {
        return combine(
            curriculumDao.observeUnitsByLevel(jlptLevel),
            curriculumDao.observeLessonsByLevel(jlptLevel),
            completedLessonIdsFlow,
            legendaryLessonIdsFlow
        ) { units, lessons, completedIds, legendaryIds ->
            val completedSet = completedIds.toHashSet()
            val legendarySet = legendaryIds.toHashSet()
            val orderedLessons = lessons.sortedBy { it.orderIndex }
            val firstUncompletedId = orderedLessons.firstOrNull { it.id !in completedSet }?.id

            val lessonsByUnit = orderedLessons.groupBy { it.unitId }

            units.map { unit ->
                val unitLessons = (lessonsByUnit[unit.id] ?: emptyList()).map { l ->
                    val status = when {
                        l.id in legendarySet -> LessonNodeStatus.LEGENDARY
                        l.id in completedSet -> LessonNodeStatus.COMPLETED
                        l.id == firstUncompletedId -> LessonNodeStatus.CURRENT
                        else -> LessonNodeStatus.LOCKED
                    }
                    LessonNode(
                        id = l.id,
                        unitId = l.unitId,
                        jlptLevel = l.jlptLevel,
                        orderIndex = l.orderIndex,
                        titleEn = l.titleEn,
                        titleId = l.titleId,
                        xpReward = l.xpReward,
                        status = status
                    )
                }.toImmutableList()

                UnitItem(
                    id = unit.id,
                    jlptLevel = unit.jlptLevel,
                    orderIndex = unit.orderIndex,
                    titleEn = unit.titleEn,
                    titleId = unit.titleId,
                    descriptionEn = unit.descriptionEn,
                    descriptionId = unit.descriptionId,
                    guidebookEn = unit.guidebookEn,
                    guidebookId = unit.guidebookId,
                    bannerColorHex = unit.bannerColorHex,
                    lessons = unitLessons
                )
            }.toImmutableList()
        }
    }

    suspend fun getExercisesForLesson(lessonId: String): ImmutableList<Exercise> =
        withContext(Dispatchers.IO) {
            curriculumDao.getExercisesForLesson(lessonId).mapNotNull { entity ->
                parseExerciseEntity(entity)
            }.toImmutableList()
        }

    suspend fun getRefillDrillExercises(jlptLevel: String, count: Int = 5): ImmutableList<Exercise> =
        withContext(Dispatchers.IO) {
            ensureLevelLoaded(jlptLevel)
            curriculumDao.getRandomExercisesByLevel(jlptLevel.lowercase(), count).mapNotNull {
                parseExerciseEntity(it)
            }.toImmutableList()
        }

    suspend fun getLessonTitle(lessonId: String, isIndonesian: Boolean): String =
        withContext(Dispatchers.IO) {
            val lesson = curriculumDao.getLessonById(lessonId)
            if (lesson == null) "Lesson" else if (isIndonesian) lesson.titleId else lesson.titleEn
        }

    fun parseExerciseDto(dto: ExerciseDto): Exercise {
        return when (dto.type) {
            "SentenceBuilder" -> Exercise.SentenceBuilder(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.japaneseText },
                correctAnswer = dto.correctAnswer,
                wordBank = dto.wordBank.toImmutableList()
            )
            "PairMatching" -> Exercise.PairMatching(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText,
                correctAnswer = dto.correctAnswer,
                pairs = dto.pairs.toImmutableMap()
            )
            "KanaOrKanjiListen" -> Exercise.KanaOrKanjiListen(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.japaneseText },
                correctAnswer = dto.correctAnswer,
                options = dto.options.toImmutableList()
            )
            "FillInTheBlank" -> Exercise.FillInTheBlank(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.japaneseText },
                correctAnswer = dto.correctAnswer,
                options = dto.options.toImmutableList(),
                hintEn = dto.hintEn,
                hintId = dto.hintId
            )
            "KanjiReadingAndCompound" -> Exercise.KanjiReadingAndCompound(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.japaneseText },
                correctAnswer = dto.correctAnswer,
                targetKanji = dto.targetKanji,
                options = dto.options.toImmutableList()
            )
            "KanjiOrKanaWriting" -> Exercise.KanjiOrKanaWriting(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.targetKanji },
                correctAnswer = dto.correctAnswer.ifBlank { dto.targetKanji },
                targetKanji = dto.targetKanji,
                strokePathsSvg = dto.strokePathsSvg.toImmutableList()
            )
            else -> Exercise.MultipleChoiceMeaning(
                id = dto.id,
                promptEn = dto.promptEn,
                promptId = dto.promptId,
                japaneseText = dto.japaneseText,
                furiganaText = dto.furiganaText,
                romajiText = dto.romajiText,
                audioText = dto.audioText.ifBlank { dto.japaneseText },
                correctAnswer = dto.correctAnswer,
                options = dto.options.toImmutableList()
            )
        }
    }

    private fun parseExerciseEntity(entity: ExerciseEntity): Exercise? {
        return runCatching {
            val dto = json.decodeFromString<ExerciseDto>(entity.payloadJson)
            parseExerciseDto(dto)
        }.getOrNull()
    }
}
