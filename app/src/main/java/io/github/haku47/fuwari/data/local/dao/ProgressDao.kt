package io.github.haku47.fuwari.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import io.github.haku47.fuwari.data.local.entity.DailyActivityEntity
import io.github.haku47.fuwari.data.local.entity.MistakeEntity
import io.github.haku47.fuwari.data.local.entity.UserProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgress(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM card_mastery")
    fun observeAllMastery(): Flow<List<CardMasteryEntity>>

    @Query("SELECT * FROM card_mastery")
    suspend fun getAllMastery(): List<CardMasteryEntity>

    @Query("SELECT * FROM card_mastery WHERE cardId = :cardId LIMIT 1")
    suspend fun getMasteryById(cardId: String): CardMasteryEntity?

    @Query("SELECT * FROM card_mastery WHERE nextReviewEpochDay <= :todayEpochDay ORDER BY nextReviewEpochDay ASC")
    fun observeDueCards(todayEpochDay: Long): Flow<List<CardMasteryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(mastery: CardMasteryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMasteryList(list: List<CardMasteryEntity>)

    @Query("SELECT * FROM mistakes ORDER BY timestampMillis DESC")
    fun observeMistakes(): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteMistakeById(id: Long)

    @Query("DELETE FROM mistakes")
    suspend fun clearAllMistakes()

    @Query("DELETE FROM card_mastery")
    suspend fun clearAllMastery()

    @Query("SELECT * FROM daily_activity WHERE epochDay >= :sinceEpochDay ORDER BY epochDay ASC")
    fun observeDailyActivitySince(sinceEpochDay: Long): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getDailyActivity(epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("DELETE FROM daily_activity")
    suspend fun clearAllDailyActivity()
}
