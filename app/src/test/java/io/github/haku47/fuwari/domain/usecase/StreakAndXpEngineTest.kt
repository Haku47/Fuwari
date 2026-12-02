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
    fun `validateStreak keeps streak for today or yesterday and resets after gap`() {
        assertEquals(5, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 100L))
        assertEquals(5, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 101L))
        assertEquals(0, engine.validateStreak(5, lastActiveEpochDay = 100L, todayEpochDay = 102L))
        assertEquals(0, engine.validateStreak(5, lastActiveEpochDay = 0L, todayEpochDay = 102L))
    }

    @Test
    fun `incrementStreakOnActivity increments on consecutive day`() {
        assertEquals(6 to 101L, engine.incrementStreakOnActivity(5, 100L, 101L))
        assertEquals(5 to 100L, engine.incrementStreakOnActivity(5, 100L, 100L))
        assertEquals(1 to 105L, engine.incrementStreakOnActivity(5, 100L, 105L))
    }
}
