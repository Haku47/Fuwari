package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = KanjiEntity::class)
@Entity(tableName = "kanji_fts")
data class KanjiFtsEntity(
    val character: String,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String,
    val jlptLevel: String
)
