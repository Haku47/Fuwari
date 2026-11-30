package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "card_mastery")
data class CardMasteryEntity(
    @PrimaryKey val cardId: String,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0,
    val nextReviewEpochDay: Long = 0L,
    val lastScore: Int = 0
)
