package io.github.haku47.fuwari.data.repository

import io.github.haku47.fuwari.data.local.dao.ProgressDao
import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import io.github.haku47.fuwari.data.local.entity.DailyActivityEntity
import io.github.haku47.fuwari.data.local.entity.MistakeEntity
import io.github.haku47.fuwari.data.local.entity.UserProgressEntity
import io.github.haku47.fuwari.data.model.CardMasteryBackupDto
import io.github.haku47.fuwari.data.model.LocalBackupDto
import io.github.haku47.fuwari.domain.usecase.StreakAndXpEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

class ProgressRepository(
    private val progressDao: ProgressDao,
    private val streakAndXpEngine: StreakAndXpEngine,
    private val json: Json
) {

    fun observeProgress(): Flow<UserProgressEntity> =
        progressDao.observeUserProgress().map { it ?: UserProgressEntity() }

    fun observeMistakes(): Flow<List<MistakeEntity>> = progressDao.observeMistakes()

    fun observeDueCardCount(): Flow<Int> =
        progressDao.observeDueCards(LocalDate.now().toEpochDay()).map { it.size }

    fun observeMasteryCount(): Flow<Int> =
        progressDao.observeAllMastery().map { list -> list.count { it.repetitions >= 1 } }

    fun observeDailyActivityMap(days: Int = 84): Flow<Map<Long, Int>> {
        val since = LocalDate.now().toEpochDay() - days.toLong()
        return progressDao.observeDailyActivitySince(since).map { list ->
            list.associate { it.epochDay to (it.xpEarned.coerceAtLeast(if (it.lessonsCompleted > 0 || it.reviewsCompleted > 0) 10 else 0)) }
        }
    }

    suspend fun ensureLocalProfile() = withContext(Dispatchers.IO) {
        if (progressDao.getUserProgress() == null) {
            progressDao.upsertUserProgress(UserProgressEntity(avatarColorHex = "#6C7BFF"))
        }
    }

    suspend fun resetProgress(displayName: String = "Fuwari Learner") = withContext(Dispatchers.IO) {
        progressDao.upsertUserProgress(
            UserProgressEntity(
                id = 1,
                displayName = displayName.trim().ifBlank { "Fuwari Learner" },
                avatarColorHex = "#6C7BFF",
                currentJlpt = "N5",
                totalXp = 0,
                streakDays = 0,
                lastActiveEpochDay = 0L,
                hearts = 5,
                completedLessonIds = emptyList(),
                legendaryLessonIds = emptyList(),
                unlockedJlptLevels = listOf("N5", "N4", "N3", "N2", "N1"),
                streakHistoryEpochDays = emptyList()
            )
        )
        progressDao.clearAllMistakes()
        progressDao.clearAllMastery()
        progressDao.clearAllDailyActivity()
    }

    suspend fun validateDailyStreak() = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        val validated = streakAndXpEngine.validateStreak(
            currentStreak = current.streakDays,
            lastActiveEpochDay = current.lastActiveEpochDay
        )
        if (validated != current.streakDays) {
            progressDao.upsertUserProgress(current.copy(streakDays = validated))
        }
    }

    suspend fun switchJlptLevel(jlptLevel: String) = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        progressDao.upsertUserProgress(current.copy(currentJlpt = jlptLevel))
    }

    suspend fun updateProfile(displayName: String, avatarColorHex: String) = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        progressDao.upsertUserProgress(
            current.copy(
                displayName = displayName.trim().ifBlank { "Fuwari Learner" },
                avatarColorHex = avatarColorHex
            )
        )
    }

    suspend fun deductHeart(): Int = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        val updated = (current.hearts - 1).coerceAtLeast(0)
        progressDao.upsertUserProgress(current.copy(hearts = updated))
        updated
    }

    suspend fun refillHearts(heartsToRestore: Int = 5) = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        progressDao.upsertUserProgress(current.copy(hearts = heartsToRestore.coerceIn(1, 5)))
    }

    suspend fun completeLesson(
        lessonId: String,
        baseXp: Int,
        maxCombo: Int,
        accuracy: Float,
        isLegendaryAttempt: Boolean = false
    ): Int = withContext(Dispatchers.IO) {
        val current = progressDao.getUserProgress() ?: UserProgressEntity()
        val earnedXp = streakAndXpEngine.calculateLessonXp(baseXp, maxCombo, accuracy)
        val (newStreak, today) = streakAndXpEngine.incrementStreakOnActivity(
            currentStreak = current.streakDays,
            lastActiveEpochDay = current.lastActiveEpochDay
        )

        val updatedCompleted = (current.completedLessonIds + lessonId).distinct()
        val updatedLegendary = if (isLegendaryAttempt) {
            (current.legendaryLessonIds + lessonId).distinct()
        } else {
            current.legendaryLessonIds
        }
        val updatedHistory = (current.streakHistoryEpochDays + today).distinct().takeLast(90)

        progressDao.upsertUserProgress(
            current.copy(
                totalXp = current.totalXp + earnedXp,
                streakDays = newStreak,
                lastActiveEpochDay = today,
                completedLessonIds = updatedCompleted,
                legendaryLessonIds = updatedLegendary,
                streakHistoryEpochDays = updatedHistory
            )
        )
        val existingDay = progressDao.getDailyActivity(today)
        progressDao.upsertDailyActivity(
            DailyActivityEntity(
                epochDay = today,
                xpEarned = (existingDay?.xpEarned ?: 0) + earnedXp,
                lessonsCompleted = (existingDay?.lessonsCompleted ?: 0) + 1,
                reviewsCompleted = existingDay?.reviewsCompleted ?: 0
            )
        )
        earnedXp
    }

    suspend fun logMistake(
        exerciseId: String,
        lessonId: String,
        jlptLevel: String,
        prompt: String,
        correctAnswer: String,
        exerciseType: String,
        payloadJson: String
    ) = withContext(Dispatchers.IO) {
        progressDao.insertMistake(
            MistakeEntity(
                exerciseId = exerciseId,
                lessonId = lessonId,
                jlptLevel = jlptLevel,
                prompt = prompt,
                correctAnswer = correctAnswer,
                exerciseType = exerciseType,
                payloadJson = payloadJson,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeMistake(id: Long) = withContext(Dispatchers.IO) {
        progressDao.deleteMistakeById(id)
    }

    suspend fun exportBackupJson(
        bookmarkedIds: List<String> = emptyList(),
        accountId: String? = null
    ): String =
        withContext(Dispatchers.IO) {
            val current = progressDao.getUserProgress() ?: UserProgressEntity()
            val masteries = progressDao.getAllMastery().map {
                CardMasteryBackupDto(
                    cardId = it.cardId,
                    intervalDays = it.intervalDays,
                    easeFactor = it.easeFactor,
                    repetitions = it.repetitions,
                    nextReviewEpochDay = it.nextReviewEpochDay,
                    lastScore = it.lastScore
                )
            }
            val backup = LocalBackupDto(
                schemaVersion = 2,
                accountId = accountId,
                exportedAtMillis = System.currentTimeMillis(),
                displayName = current.displayName,
                avatarColorHex = current.avatarColorHex,
                currentJlpt = current.currentJlpt,
                totalXp = current.totalXp,
                streakDays = current.streakDays,
                lastActiveEpochDay = current.lastActiveEpochDay,
                hearts = current.hearts,
                completedLessonIds = current.completedLessonIds,
                legendaryLessonIds = current.legendaryLessonIds,
                streakHistoryEpochDays = current.streakHistoryEpochDays,
                bookmarkedKanjiIds = bookmarkedIds,
                cardMasteries = masteries
            )
            json.encodeToString(backup)
        }

    suspend fun importBackupJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = json.decodeFromString<LocalBackupDto>(rawJson)
            val current = progressDao.getUserProgress() ?: UserProgressEntity()
            progressDao.upsertUserProgress(
                current.copy(
                    displayName = backup.displayName,
                    avatarColorHex = backup.avatarColorHex,
                    currentJlpt = backup.currentJlpt,
                    totalXp = backup.totalXp,
                    streakDays = backup.streakDays,
                    lastActiveEpochDay = backup.lastActiveEpochDay,
                    hearts = backup.hearts,
                    completedLessonIds = backup.completedLessonIds,
                    legendaryLessonIds = backup.legendaryLessonIds,
                    streakHistoryEpochDays = backup.streakHistoryEpochDays
                )
            )
            val entities = backup.cardMasteries.map {
                CardMasteryEntity(
                    cardId = it.cardId,
                    intervalDays = it.intervalDays,
                    easeFactor = it.easeFactor,
                    repetitions = it.repetitions,
                    nextReviewEpochDay = it.nextReviewEpochDay,
                    lastScore = it.lastScore
                )
            }
            if (entities.isNotEmpty()) {
                progressDao.upsertMasteryList(entities)
            }
        }
    }
}
