package io.github.haku47.fuwari.core.stroke

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Converts 109x109 KanjiVG SVG path strings into scaled Compose Path objects
 * and extracts start/end anchor points for 120Hz stroke validation.
 */
object SvgPathParser {

    const val KANJIVG_VIEWBOX = 109f

    data class ParsedStroke(
        val path: Path,
        val startPoint: Offset,
        val endPoint: Offset,
        val length: Float
    )

    fun parseAndScale(svgPath: String, canvasSizePx: Float): ParsedStroke {
        val rawPath = PathParser().parsePathString(svgPath).toPath()
        val scale = canvasSizePx / KANJIVG_VIEWBOX
        val matrix = Matrix().apply { scale(scale, scale) }
        rawPath.transform(matrix)

        val measure = PathMeasure()
        measure.setPath(rawPath, false)
        val length = measure.length
        val start = if (length > 0f) measure.getPosition(0f) else Offset.Zero
        val end = if (length > 0f) measure.getPosition(length) else Offset.Zero

        return ParsedStroke(
            path = rawPath,
            startPoint = start,
            endPoint = end,
            length = length
        )
    }
}
