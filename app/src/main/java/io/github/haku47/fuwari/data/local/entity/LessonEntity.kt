package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    indices = [Index(value = ["unitId", "orderIndex"])]
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val jlptLevel: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val xpReward: Int,
    val isLegendary: Boolean = false
)
