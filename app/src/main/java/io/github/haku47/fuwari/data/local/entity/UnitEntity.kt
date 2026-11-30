package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey val id: String,
    val jlptLevel: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val descriptionEn: String,
    val descriptionId: String,
    val guidebookEn: String,
    val guidebookId: String,
    val bannerColorHex: String
)
