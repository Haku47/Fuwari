package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kanji_items",
    indices = [
        Index(value = ["jlptLevel"]),
        Index(value = ["strokeCount"]),
        Index(value = ["category"])
    ]
)
data class KanjiEntity(
    @PrimaryKey(autoGenerate = true) val rowid: Int = 0,
    val id: String,
    val character: String,
    val category: String, // "HIRAGANA", "KATAKANA", "KANJI"
    val jlptLevel: String, // "KANA", "N5", "N4", "N3", "N2", "N1"
    val strokeCount: Int,
    val onyomi: List<String>,
    val kunyomi: List<String>,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String,
    val radicals: List<String>,
    val strokePathsSvg: List<String>,
    val compoundsJson: String,
    val isBookmarked: Boolean = false
)
