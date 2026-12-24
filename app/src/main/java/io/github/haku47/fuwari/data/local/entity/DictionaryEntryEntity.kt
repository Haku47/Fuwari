package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dictionary_entries",
    indices = [
        Index(value = ["jlptLevel"]),
        Index(value = ["partOfSpeech"]),
        Index(value = ["strokeCount"])
    ]
)
data class DictionaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val rowid: Int = 0,
    val id: String,
    val word: String,
    val reading: String,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String,
    val partOfSpeech: String,
    val jlptLevel: String,
    val strokeCount: Int,
    val radicals: String,
    val dictionaryForm: String,
    val exampleJp: String,
    val exampleFuri: String,
    val exampleEn: String,
    val exampleId: String
)
