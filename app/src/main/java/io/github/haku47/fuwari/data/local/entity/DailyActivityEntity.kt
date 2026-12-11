package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey
    val epochDay: Long,
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val reviewsCompleted: Int = 0
)
