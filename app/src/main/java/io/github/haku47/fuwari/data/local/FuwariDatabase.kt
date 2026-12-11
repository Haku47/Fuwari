package io.github.haku47.fuwari.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.haku47.fuwari.data.local.converters.FuwariConverters
import io.github.haku47.fuwari.data.local.dao.CurriculumDao
import io.github.haku47.fuwari.data.local.dao.KanjiDao
import io.github.haku47.fuwari.data.local.dao.ProgressDao
import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import io.github.haku47.fuwari.data.local.entity.DailyActivityEntity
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
        MistakeEntity::class,
        DailyActivityEntity::class
    ],
    version = 2,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_activity` (
                        `epochDay` INTEGER NOT NULL,
                        `xpEarned` INTEGER NOT NULL,
                        `lessonsCompleted` INTEGER NOT NULL,
                        `reviewsCompleted` INTEGER NOT NULL,
                        PRIMARY KEY(`epochDay`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): FuwariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FuwariDatabase::class.java,
                    "fuwari_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
