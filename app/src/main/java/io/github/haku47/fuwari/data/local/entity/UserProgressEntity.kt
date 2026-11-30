package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Fuwari Learner",
    val avatarColorHex: String = "#1CB0F6",
    val currentJlpt: String = "N5",
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val hearts: Int = 5,
    val completedLessonIds: List<String> = emptyList(),
    val legendaryLessonIds: List<String> = emptyList(),
    val unlockedJlptLevels: List<String> = listOf("N5", "N4", "N3", "N2", "N1"),
    val streakHistoryEpochDays: List<Long> = emptyList()
)
