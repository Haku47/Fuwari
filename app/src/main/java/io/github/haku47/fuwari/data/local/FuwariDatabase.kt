package io.github.haku47.fuwari.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.haku47.fuwari.data.local.converters.FuwariConverters
import io.github.haku47.fuwari.data.local.dao.CurriculumDao
import io.github.haku47.fuwari.data.local.dao.KanjiDao
import io.github.haku47.fuwari.data.local.dao.ProgressDao
import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import io.github.haku47.fuwari.data.local.entity.ExerciseEntity
import io.github.haku47.fuwari.data.local.entity.KanjiEntity
import io.github.haku47.fuwari.data.local.entity.KanjiFtsEntity
import io.github.haku47.fuwari.data.local.entity.LessonEntity
import io.github.haku47.fuwari.data.local.entity.MistakeEntity
import io.github.haku47.fuwari.data.local.entity.UnitEntity
import io.github.haku47.fuwari.data.local.entity.UserProgressEntity

@Database(
    entities = [
        UnitEntity::class,
        LessonEntity::class,
        ExerciseEntity::class,
        KanjiEntity::class,
        KanjiFtsEntity::class,
        UserProgressEntity::class,
        CardMasteryEntity::class,
        MistakeEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(FuwariConverters::class)
abstract class FuwariDatabase : RoomDatabase() {
    abstract fun curriculumDao(): CurriculumDao
    abstract fun kanjiDao(): KanjiDao
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: FuwariDatabase? = null

        fun getInstance(context: Context): FuwariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FuwariDatabase::class.java,
                    "fuwari_offline.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
