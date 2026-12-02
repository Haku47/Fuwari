package io.github.haku47.fuwari.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import io.github.haku47.fuwari.data.local.entity.KanjiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KanjiDao {

    @Query("SELECT COUNT(*) FROM kanji_items")
    suspend fun getKanjiCount(): Int

    @Query("SELECT * FROM kanji_items WHERE category = :category ORDER BY rowid ASC")
    fun observeByCategory(category: String): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji_items WHERE category = 'KANJI' AND jlptLevel = :jlptLevel ORDER BY strokeCount ASC, rowid ASC")
    fun observeKanjiByJlpt(jlptLevel: String): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji_items WHERE category = 'KANJI' ORDER BY jlptLevel DESC, strokeCount ASC")
    fun observeAllKanji(): Flow<List<KanjiEntity>>

    @Query(
        """
        SELECT kanji_items.* FROM kanji_items
        JOIN kanji_fts ON kanji_items.rowid = kanji_fts.rowid
        WHERE kanji_fts MATCH :ftsQuery
        ORDER BY kanji_items.strokeCount ASC
        LIMIT 200
        """
    )
    fun searchKanjiFts(ftsQuery: String): Flow<List<KanjiEntity>>

    @Query("SELECT * FROM kanji_items WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<KanjiEntity?>

    @Query("SELECT * FROM kanji_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): KanjiEntity?

    @Query("SELECT * FROM kanji_items WHERE isBookmarked = 1 ORDER BY rowid ASC")
    fun observeBookmarked(): Flow<List<KanjiEntity>>

    @Query("UPDATE kanji_items SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<KanjiEntity>)

    @Query("SELECT id FROM kanji_items WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("DELETE FROM kanji_items")
    suspend fun deleteAll()

    @Transaction
    suspend fun insertBatch(items: List<KanjiEntity>) {
        insertAll(items)
    }
}
