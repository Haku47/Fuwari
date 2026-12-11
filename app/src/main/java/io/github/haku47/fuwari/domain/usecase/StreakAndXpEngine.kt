package io.github.haku47.fuwari.domain.usecase

import java.time.LocalDate

/**
 * Combo multiplier XP calculation & epoch-day streak validation
 * with open-source, paywall-free Freeze Domination (Streak Shield unlocked at 5+ days).
 */
class StreakAndXpEngine {

    companion object {
        const val FREEZE_UNLOCK_DAYS = 5
        const val MAX_FREEZE_SHIELDS = 3
    }

    fun freezeShieldCount(streakDays: Int): Int =
        (streakDays / FREEZE_UNLOCK_DAYS).coerceIn(0, MAX_FREEZE_SHIELDS)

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
            // Open-source Streak Freeze: >= 5 days streak grants 1 calm grace day automatically
            diff == 2L && currentStreak >= FREEZE_UNLOCK_DAYS -> currentStreak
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
            lastActiveEpochDay == todayEpochDay - 2L && currentStreak >= FREEZE_UNLOCK_DAYS ->
                (currentStreak + 1) to todayEpochDay
            else -> 1 to todayEpochDay
        }
    }
}
