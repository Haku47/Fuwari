package io.github.haku47.fuwari.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals

class PlacementTestEngineTest {

    private val engine = PlacementTestEngine()

    @Test
    fun `all wrong answers place user in N5`() {
        assertEquals("N5", engine.evaluateLevel(emptyMap()))
    }

    @Test
    fun `all correct answers place user in N1`() {
        val allCorrect = engine.getQuestions().associate { it.id to it.correctAnswer }
        assertEquals("N1", engine.evaluateLevel(allCorrect))
    }

    @Test
    fun `n5 and n4 correct answers place user in N4`() {
        val answers = engine.getQuestions()
            .filter { it.levelWeight in listOf("N5", "N4") }
            .associate { it.id to it.correctAnswer }
        assertEquals("N4", engine.evaluateLevel(answers))
    }
}
