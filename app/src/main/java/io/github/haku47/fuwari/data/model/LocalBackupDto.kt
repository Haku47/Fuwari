package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class CardMasteryBackupDto(
    val cardId: String,
    val intervalDays: Int,
    val easeFactor: Float,
    val repetitions: Int,
    val nextReviewEpochDay: Long,
    val lastScore: Int
)

@Immutable
@Serializable
data class LocalBackupDto(
    val schemaVersion: Int = 2,
    val accountId: String? = null,
    val exportedAtMillis: Long,
    val displayName: String,
    val avatarColorHex: String,
    val currentJlpt: String,
    val totalXp: Int,
    val streakDays: Int,
    val lastActiveEpochDay: Long,
    val hearts: Int,
    val completedLessonIds: List<String>,
    val legendaryLessonIds: List<String>,
    val streakHistoryEpochDays: List<Long>,
    val bookmarkedKanjiIds: List<String>,
    val cardMasteries: List<CardMasteryBackupDto>
)
