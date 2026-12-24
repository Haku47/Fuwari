package io.github.haku47.fuwari.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import io.github.haku47.fuwari.data.local.entity.DictionaryEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {

    @Query("SELECT COUNT(*) FROM dictionary_entries")
    suspend fun getCount(): Int

    @Query("SELECT * FROM dictionary_entries ORDER BY CASE jlptLevel WHEN 'N5' THEN 1 WHEN 'N4' THEN 2 WHEN 'N3' THEN 3 WHEN 'N2' THEN 4 WHEN 'N1' THEN 5 ELSE 6 END, rowid ASC LIMIT 120")
    fun observeTopEntries(): Flow<List<DictionaryEntryEntity>>

    @Query(
        """
        SELECT dictionary_entries.* FROM dictionary_entries
        JOIN dictionary_fts ON dictionary_entries.rowid = dictionary_fts.rowid
        WHERE dictionary_fts MATCH :ftsQuery
        ORDER BY CASE dictionary_entries.jlptLevel WHEN 'N5' THEN 1 WHEN 'N4' THEN 2 WHEN 'N3' THEN 3 WHEN 'N2' THEN 4 WHEN 'N1' THEN 5 ELSE 6 END, dictionary_entries.strokeCount ASC
        LIMIT 120
        """
    )
    fun searchFts(ftsQuery: String): Flow<List<DictionaryEntryEntity>>

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE (word LIKE :likeQuery OR reading LIKE :likeQuery OR romaji LIKE :likeQuery OR meaningEn LIKE :likeQuery OR meaningId LIKE :likeQuery OR radicals LIKE :likeQuery)
        ORDER BY CASE jlptLevel WHEN 'N5' THEN 1 WHEN 'N4' THEN 2 WHEN 'N3' THEN 3 WHEN 'N2' THEN 4 WHEN 'N1' THEN 5 ELSE 6 END
        LIMIT 120
        """
    )
    fun searchLike(likeQuery: String): Flow<List<DictionaryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DictionaryEntryEntity>)

    @Query("DELETE FROM dictionary_entries")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<DictionaryEntryEntity>) {
        deleteAll()
        insertAll(items)
    }
}
