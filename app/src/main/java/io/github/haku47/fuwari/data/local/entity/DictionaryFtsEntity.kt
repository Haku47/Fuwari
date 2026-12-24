package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = DictionaryEntryEntity::class)
@Entity(tableName = "dictionary_fts")
data class DictionaryFtsEntity(
    val word: String,
    val reading: String,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String,
    val radicals: String,
    val jlptLevel: String
)
