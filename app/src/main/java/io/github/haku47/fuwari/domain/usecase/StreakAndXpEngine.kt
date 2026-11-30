package io.github.haku47.fuwari.domain.usecase

import java.time.LocalDate

/**
 * Combo multiplier XP calculation & epoch-day streak validation.
 */
class StreakAndXpEngine {

    fun calculateLessonXp(baseXp: Int, maxCombo: Int, accuracy: Float): Int {
        val comboBonus = (maxCombo / 2).coerceAtMost(10)
        val accuracyBonus = if (accuracy >= 0.99f) 5 else 0
        return baseXp + comboBonus + accuracyBonus
    }

    fun validateStreak(
        currentStreak: Int,
        lastActiveEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Int {
        if (lastActiveEpochDay == 0L) return 0
        val diff = todayEpochDay - lastActiveEpochDay
        return when {
            diff <= 1L -> currentStreak
            else -> 0
        }
    }

    fun incrementStreakOnActivity(
        currentStreak: Int,
        lastActiveEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Pair<Int, Long> {
        return when {
            lastActiveEpochDay == todayEpochDay -> currentStreak.coerceAtLeast(1) to todayEpochDay
            lastActiveEpochDay == todayEpochDay - 1L -> (currentStreak + 1) to todayEpochDay
            else -> 1 to todayEpochDay
        }
    }
}
