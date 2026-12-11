package io.github.haku47.fuwari.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals

class StreakAndXpEngineTest {

    private val engine = StreakAndXpEngine()

    @Test
    fun `calculateLessonXp applies combo cap and accuracy bonus`() {
        assertEquals(35, engine.calculateLessonXp(baseXp = 20, maxCombo = 24, accuracy = 1.0f))
        assertEquals(22, engine.calculateLessonXp(baseXp = 20, maxCombo = 4, accuracy = 0.8f))
    }

    @Test
    fun `validateStreak applies free 5-day Freeze Shield for 1 missed day`() {
        assertEquals(5, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 100L))
        assertEquals(5, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 101L))
        // 5-day streak earns Freeze Domination shield -> 1 missed day (diff == 2) preserved!
        assertEquals(5, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 102L))
        // Longer gap (diff == 3) still resets gracefully
        assertEquals(0, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 103L))
        // Under 5 days -> no freeze shield yet
        assertEquals(0, engine.validateStreak(3, lastActiveEpochDay = 100L, todayEpochDay = 102L))
        assertEquals(0, engine.validateStreak(5, lastActiveEpochDay = 0L, todayEpochDay = 102L))
    }

    @Test
    fun `freezeShieldCount scales per 5 days and caps at 3`() {
        assertEquals(0, engine.freezeShieldCount(4))
        assertEquals(1, engine.freezeShieldCount(5))
        assertEquals(2, engine.freezeShieldCount(10))
        assertEquals(3, engine.freezeShieldCount(25))
    }

    @Test
    fun `incrementStreakOnActivity increments on consecutive day or freeze grace day`() {
        assertEquals(6 to 101L, engine.incrementStreakOnActivity(5, 100L, 101L))
        assertEquals(6 to 102L, engine.incrementStreakOnActivity(5, 100L, 102L))
        assertEquals(5 to 100L, engine.incrementStreakOnActivity(5, 100L, 100L))
        assertEquals(1 to 105L, engine.incrementStreakOnActivity(5, 100L, 105L))
    }
}
