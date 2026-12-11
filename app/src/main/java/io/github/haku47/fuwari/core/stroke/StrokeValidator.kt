package io.github.haku47.fuwari.core.stroke

import androidx.compose.ui.geometry.Offset
import kotlin.math.hypot

/**
 * Configurable tolerance level for touch stroke validation.
 */
enum class StrokeSensitivity(
    val toleranceFactor: Float,
    val fallbackStartFactor: Float,
    val minDot: Float
) {
    STRICT(toleranceFactor = 0.20f, fallbackStartFactor = 0.26f, minDot = 0.65f),
    NORMAL(toleranceFactor = 0.28f, fallbackStartFactor = 0.36f, minDot = 0.45f),
    RELAXED(toleranceFactor = 0.38f, fallbackStartFactor = 0.48f, minDot = 0.30f)
}

/**
 * Validates user touch stroke direction, start/end proximity, and stroke order
 * against the target 109x109 KanjiVG SVG stroke.
 */
object StrokeValidator {

    fun validateStroke(
        userPoints: List<Offset>,
        target: SvgPathParser.ParsedStroke,
        canvasSizePx: Float,
        sensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL
    ): Boolean = validateStroke(
        userPoints = userPoints,
        targetStart = target.startPoint,
        targetEnd = target.endPoint,
        canvasSizePx = canvasSizePx,
        sensitivity = sensitivity
    )

    fun validateStroke(
        userPoints: List<Offset>,
        targetStart: Offset,
        targetEnd: Offset,
        canvasSizePx: Float,
        sensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL
    ): Boolean {
        if (userPoints.size < 2 || canvasSizePx <= 0f) return false

        val userStart = userPoints.first()
        val userEnd = userPoints.last()
        val tolerance = canvasSizePx * sensitivity.toleranceFactor

        val startDist = hypot(userStart.x - targetStart.x, userStart.y - targetStart.y)
        val endDist = hypot(userEnd.x - targetEnd.x, userEnd.y - targetEnd.y)

        if (startDist <= tolerance && endDist <= tolerance) {
            return true
        }

        // Direction vector cosine similarity fallback for slightly offset freehand strokes
        val targetDx = targetEnd.x - targetStart.x
        val targetDy = targetEnd.y - targetStart.y
        val userDx = userEnd.x - userStart.x
        val userDy = userEnd.y - userStart.y

        val targetLen = hypot(targetDx, targetDy)
        val userLen = hypot(userDx, userDy)
        if (targetLen < 1f || userLen < canvasSizePx * 0.06f) return false

        val dot = (targetDx * userDx + targetDy * userDy) / (targetLen * userLen)
        return dot >= sensitivity.minDot && startDist <= canvasSizePx * sensitivity.fallbackStartFactor
    }
}
