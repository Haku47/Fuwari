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
import io.github.haku47.fuwari.data.local.dao.DictionaryDao
import io.github.haku47.fuwari.data.local.dao.KanjiDao
import io.github.haku47.fuwari.data.local.dao.ProgressDao
import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import io.github.haku47.fuwari.data.local.entity.DailyActivityEntity
import io.github.haku47.fuwari.data.local.entity.DictionaryEntryEntity
import io.github.haku47.fuwari.data.local.entity.DictionaryFtsEntity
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
        DailyActivityEntity::class,
        DictionaryEntryEntity::class,
        DictionaryFtsEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(FuwariConverters::class)
abstract class FuwariDatabase : RoomDatabase() {
    abstract fun curriculumDao(): CurriculumDao
    abstract fun kanjiDao(): KanjiDao
    abstract fun progressDao(): ProgressDao
    abstract fun dictionaryDao(): DictionaryDao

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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dictionary_entries` (
                        `rowid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `id` TEXT NOT NULL,
                        `word` TEXT NOT NULL,
                        `reading` TEXT NOT NULL,
                        `romaji` TEXT NOT NULL,
                        `meaningEn` TEXT NOT NULL,
                        `meaningId` TEXT NOT NULL,
                        `partOfSpeech` TEXT NOT NULL,
                        `jlptLevel` TEXT NOT NULL,
                        `strokeCount` INTEGER NOT NULL,
                        `radicals` TEXT NOT NULL,
                        `dictionaryForm` TEXT NOT NULL,
                        `exampleJp` TEXT NOT NULL,
                        `exampleFuri` TEXT NOT NULL,
                        `exampleEn` TEXT NOT NULL,
                        `exampleId` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dictionary_entries_jlptLevel` ON `dictionary_entries` (`jlptLevel`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dictionary_entries_partOfSpeech` ON `dictionary_entries` (`partOfSpeech`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dictionary_entries_strokeCount` ON `dictionary_entries` (`strokeCount`)")
                db.execSQL(
                    """
                    CREATE VIRTUAL TABLE IF NOT EXISTS `dictionary_fts` USING FTS4(
                        `word` TEXT NOT NULL,
                        `reading` TEXT NOT NULL,
                        `romaji` TEXT NOT NULL,
                        `meaningEn` TEXT NOT NULL,
                        `meaningId` TEXT NOT NULL,
                        `radicals` TEXT NOT NULL,
                        `jlptLevel` TEXT NOT NULL,
                        content=`dictionary_entries`
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_dictionary_fts_BEFORE_UPDATE BEFORE UPDATE ON `dictionary_entries` BEGIN DELETE FROM `dictionary_fts` WHERE `docid`=OLD.`rowid`; END")
                db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_dictionary_fts_BEFORE_DELETE BEFORE DELETE ON `dictionary_entries` BEGIN DELETE FROM `dictionary_fts` WHERE `docid`=OLD.`rowid`; END")
                db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_dictionary_fts_AFTER_UPDATE AFTER UPDATE ON `dictionary_entries` BEGIN INSERT INTO `dictionary_fts`(`docid`, `word`, `reading`, `romaji`, `meaningEn`, `meaningId`, `radicals`, `jlptLevel`) VALUES (NEW.`rowid`, NEW.`word`, NEW.`reading`, NEW.`romaji`, NEW.`meaningEn`, NEW.`meaningId`, NEW.`radicals`, NEW.`jlptLevel`); END")
                db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_dictionary_fts_AFTER_INSERT AFTER INSERT ON `dictionary_entries` BEGIN INSERT INTO `dictionary_fts`(`docid`, `word`, `reading`, `romaji`, `meaningEn`, `meaningId`, `radicals`, `jlptLevel`) VALUES (NEW.`rowid`, NEW.`word`, NEW.`reading`, NEW.`romaji`, NEW.`meaningEn`, NEW.`meaningId`, NEW.`radicals`, NEW.`jlptLevel`); END")
            }
        }

        fun getInstance(context: Context): FuwariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FuwariDatabase::class.java,
                    "fuwari_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
