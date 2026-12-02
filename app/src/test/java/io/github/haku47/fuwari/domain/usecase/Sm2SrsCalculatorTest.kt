package io.github.haku47.fuwari.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Sm2SrsCalculatorTest {

    private val calculator = Sm2SrsCalculator()

    @Test
    fun `first good review sets 1 day interval and 1 repetition`() {
        val result = calculator.calculateNext(
            current = null,
            cardId = "kanji_ichi",
            quality = 4,
            todayEpochDay = 100L
        )
        assertEquals(1, result.repetitions)
        assertEquals(1, result.intervalDays)
        assertEquals(101L, result.nextReviewEpochDay)
    }

    @Test
    fun `second good review sets 6 day interval`() {
        val first = calculator.calculateNext(null, "kanji_ichi", 4, 100L)
        val second = calculator.calculateNext(first, "kanji_ichi", 4, 101L)
        assertEquals(2, second.repetitions)
        assertEquals(6, second.intervalDays)
        assertEquals(107L, second.nextReviewEpochDay)
    }

    @Test
    fun `again rating resets repetitions to 0 and interval to 1`() {
        val first = calculator.calculateNext(null, "kanji_ichi", 5, 100L)
        val second = calculator.calculateNext(first, "kanji_ichi", 5, 101L)
        val lapsed = calculator.calculateNext(second, "kanji_ichi", 0, 107L)
        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.intervalDays)
        assertTrue(lapsed.easeFactor >= 1.3f)
    }
}
