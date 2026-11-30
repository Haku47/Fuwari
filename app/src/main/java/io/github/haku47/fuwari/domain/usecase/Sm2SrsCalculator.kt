package io.github.haku47.fuwari.domain.usecase

import io.github.haku47.fuwari.data.local.entity.CardMasteryEntity
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * SuperMemo-2 (SM-2) Spaced Repetition interval & ease-factor calculator.
 * Quality score: 0 (Again), 3 (Hard), 4 (Good), 5 (Easy).
 */
class Sm2SrsCalculator {

    fun calculateNext(
        current: CardMasteryEntity?,
        cardId: String,
        quality: Int,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): CardMasteryEntity {
        val q = quality.coerceIn(0, 5)
        val prevEase = current?.easeFactor ?: 2.5f
        val prevReps = current?.repetitions ?: 0
        val prevInterval = current?.intervalDays ?: 0

        val newEase = max(
            1.3f,
            prevEase + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        )

        val (newReps, newInterval) = if (q < 3) {
            0 to 1
        } else {
            val reps = prevReps + 1
            val interval = when (reps) {
                1 -> 1
                2 -> 6
                else -> (prevInterval * newEase).roundToInt().coerceAtLeast(1)
            }
            reps to interval
        }

        return CardMasteryEntity(
            cardId = cardId,
            intervalDays = newInterval,
            easeFactor = newEase,
            repetitions = newReps,
            nextReviewEpochDay = todayEpochDay + newInterval,
            lastScore = q
        )
    }
}
