package io.github.haku47.fuwari.core.stroke

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StrokeValidatorTest {

    private val canvasSize = 300f
    private val targetStart = Offset(60f, 90f)
    private val targetEnd = Offset(240f, 90f)

    @Test
    fun exactHorizontalStrokePassesInAllSensitivities() {
        val points = listOf(Offset(62f, 92f), Offset(150f, 90f), Offset(238f, 89f))
        for (sensitivity in StrokeSensitivity.entries) {
            assertTrue(
                StrokeValidator.validateStroke(points, targetStart, targetEnd, canvasSize, sensitivity),
                "Expected exact stroke to pass in $sensitivity mode"
            )
        }
    }

    @Test
    fun reversedStrokeIsRejected() {
        val reversed = listOf(Offset(240f, 90f), Offset(150f, 90f), Offset(60f, 90f))
        assertFalse(
            StrokeValidator.validateStroke(reversed, targetStart, targetEnd, canvasSize, StrokeSensitivity.NORMAL)
        )
    }

    @Test
    fun singlePointOrZeroCanvasIsRejected() {
        assertFalse(
            StrokeValidator.validateStroke(listOf(targetStart), targetStart, targetEnd, canvasSize)
        )
        assertFalse(
            StrokeValidator.validateStroke(listOf(targetStart, targetEnd), targetStart, targetEnd, 0f)
        )
    }

    @Test
    fun relaxedSensitivityAcceptsWiderOffsetThanStrict() {
        // Offset by 95px (~31.6% of 300px canvas) — outside STRICT (20%) & NORMAL (28%), inside RELAXED (38%)
        val slightlyWide = listOf(Offset(60f, 185f), Offset(240f, 185f))
        assertFalse(
            StrokeValidator.validateStroke(slightlyWide, targetStart, targetEnd, canvasSize, StrokeSensitivity.STRICT)
        )
        assertTrue(
            StrokeValidator.validateStroke(slightlyWide, targetStart, targetEnd, canvasSize, StrokeSensitivity.RELAXED)
        )
    }

    @Test
    fun perpendicularStrokeIsRejectedEvenInRelaxedMode() {
        val vertical = listOf(Offset(60f, 90f), Offset(60f, 260f))
        assertFalse(
            StrokeValidator.validateStroke(vertical, targetStart, targetEnd, canvasSize, StrokeSensitivity.RELAXED)
        )
    }
}
