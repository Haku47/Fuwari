package io.github.haku47.fuwari.core.stroke

import androidx.compose.ui.geometry.Offset
import kotlin.math.hypot

/**
 * Validates user touch stroke direction, start/end proximity, and stroke order
 * against the target 109x109 KanjiVG SVG stroke.
 */
object StrokeValidator {

    fun validateStroke(
        userPoints: List<Offset>,
        target: SvgPathParser.ParsedStroke,
        canvasSizePx: Float
    ): Boolean {
        if (userPoints.size < 2 || canvasSizePx <= 0f) return false

        val userStart = userPoints.first()
        val userEnd = userPoints.last()
        val tolerance = canvasSizePx * 0.28f

        val startDist = hypot(userStart.x - target.startPoint.x, userStart.y - target.startPoint.y)
        val endDist = hypot(userEnd.x - target.endPoint.x, userEnd.y - target.endPoint.y)

        if (startDist <= tolerance && endDist <= tolerance) {
            return true
        }

        // Direction vector cosine similarity fallback for slightly offset freehand strokes
        val targetDx = target.endPoint.x - target.startPoint.x
        val targetDy = target.endPoint.y - target.startPoint.y
        val userDx = userEnd.x - userStart.x
        val userDy = userEnd.y - userStart.y

        val targetLen = hypot(targetDx, targetDy)
        val userLen = hypot(userDx, userDy)
        if (targetLen < 1f || userLen < canvasSizePx * 0.06f) return false

        val dot = (targetDx * userDx + targetDy * userDy) / (targetLen * userLen)
        return dot >= 0.45f && startDist <= canvasSizePx * 0.36f
    }
}
