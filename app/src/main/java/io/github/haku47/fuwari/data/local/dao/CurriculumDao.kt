package io.github.haku47.fuwari.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import io.github.haku47.fuwari.data.local.entity.ExerciseEntity
import io.github.haku47.fuwari.data.local.entity.LessonEntity
import io.github.haku47.fuwari.data.local.entity.UnitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurriculumDao {

    @Query("SELECT COUNT(*) FROM units")
    suspend fun getUnitCount(): Int

    @Query("SELECT COUNT(*) FROM units WHERE jlptLevel = :jlptLevel")
    suspend fun getUnitCountForLevel(jlptLevel: String): Int

    @Query("SELECT * FROM units WHERE jlptLevel = :jlptLevel ORDER BY orderIndex ASC")
    fun observeUnitsByLevel(jlptLevel: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM lessons WHERE jlptLevel = :jlptLevel ORDER BY orderIndex ASC")
    fun observeLessonsByLevel(jlptLevel: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    suspend fun getExercisesForLesson(lessonId: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE lessonId LIKE :jlptPrefix || '%' ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomExercisesByLevel(jlptPrefix: String, limit: Int): List<ExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE lessonId LIKE :jlptPrefix || '%'")
    suspend fun deleteExercisesForLevel(jlptPrefix: String)

    @Query("DELETE FROM lessons WHERE jlptLevel = :jlptLevel")
    suspend fun deleteLessonsForLevel(jlptLevel: String)

    @Query("DELETE FROM units WHERE jlptLevel = :jlptLevel")
    suspend fun deleteUnitsForLevel(jlptLevel: String)

    @Transaction
    suspend fun insertCurriculumBatch(
        units: List<UnitEntity>,
        lessons: List<LessonEntity>,
        exercises: List<ExerciseEntity>
    ) {
        insertUnits(units)
        insertLessons(lessons)
        insertExercises(exercises)
    }
}
