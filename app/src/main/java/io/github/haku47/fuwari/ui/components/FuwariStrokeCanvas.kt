package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import io.github.haku47.fuwari.core.stroke.StrokeValidator
import io.github.haku47.fuwari.core.stroke.SvgPathParser
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * 120Hz Japanese calligraphy stroke-order animator & guided/memory touch canvas.
 * Pre-allocates Path objects and handles awaitEachGesture for zero GC pauses.
 */
@Composable
fun FuwariStrokeCanvas(
    strokePathsSvg: ImmutableList<String>,
    modifier: Modifier = Modifier,
    showGuide: Boolean = true,
    sensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    onCompleted: () -> Unit = {}
) {
    val colors = FuwariTheme.colors
    val haptic = LocalHapticFeedback.current
    var canvasSizePx by remember { mutableIntStateOf(0) }
    var currentStrokeIndex by remember(strokePathsSvg) { mutableIntStateOf(0) }
    var isAnimatingOrder by remember(strokePathsSvg) { mutableStateOf(false) }
    var errorFlash by remember { mutableStateOf(false) }

    val parsedStrokes = remember(strokePathsSvg, canvasSizePx) {
        if (canvasSizePx <= 0) emptyList()
        else strokePathsSvg.map { SvgPathParser.parseAndScale(it, canvasSizePx.toFloat()) }
    }

    val activePoints = remember { mutableStateListOf<Offset>() }
    val activePath = remember { Path() }
    val animProgress = remember { Animatable(0f) }
    val animPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    LaunchedEffect(isAnimatingOrder, parsedStrokes) {
        if (isAnimatingOrder && parsedStrokes.isNotEmpty()) {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = parsedStrokes.size.toFloat(),
                animationSpec = tween(
                    durationMillis = (parsedStrokes.size * 520).coerceAtLeast(600),
                    easing = LinearEasing
                )
            )
            isAnimatingOrder = false
        }
    }

    LaunchedEffect(errorFlash) {
        if (errorFlash) {
            kotlinx.coroutines.delay(350L)
            errorFlash = false
        }
    }

    Column(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceCard,
            border = BorderStroke(
                2.dp,
                when {
                    errorFlash -> colors.coralPrimary
                    currentStrokeIndex >= strokePathsSvg.size && strokePathsSvg.isNotEmpty() -> colors.matchaPrimary
                    else -> colors.cardBorder
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .onSizeChanged { canvasSizePx = it.width }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(parsedStrokes, currentStrokeIndex, sensitivity) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (currentStrokeIndex >= parsedStrokes.size) return@awaitEachGesture

                                activePoints.clear()
                                activePoints.add(down.position)
                                activePath.reset()
                                activePath.moveTo(down.position.x, down.position.y)

                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (change.pressed) {
                                        activePoints.add(change.position)
                                        activePath.lineTo(change.position.x, change.position.y)
                                        change.consume()
                                    }
                                } while (event.changes.any { it.pressed })

                                val target = parsedStrokes.getOrNull(currentStrokeIndex)
                                if (target != null) {
                                    val valid = StrokeValidator.validateStroke(
                                        userPoints = activePoints,
                                        target = target,
                                        canvasSizePx = size.width.toFloat(),
                                        sensitivity = sensitivity
                                    )
                                    if (valid) {
                                        val next = currentStrokeIndex + 1
                                        currentStrokeIndex = next
                                        if (next >= parsedStrokes.size) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onCompleted()
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        errorFlash = true
                                    }
                                }
                                activePoints.clear()
                                activePath.reset()
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)

                    // Crosshair calligraphy grid
                    drawLine(
                        color = colors.cardBorder,
                        start = Offset(w / 2f, 0f),
                        end = Offset(w / 2f, h),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = colors.cardBorder,
                        start = Offset(0f, h / 2f),
                        end = Offset(w, h / 2f),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )

                    // Faint guide strokes
                    if (showGuide) {
                        parsedStrokes.forEachIndexed { idx, stroke ->
                            val isNext = idx == currentStrokeIndex
                            drawPath(
                                path = stroke.path,
                                color = if (isNext) colors.skyPrimary.copy(alpha = 0.35f)
                                else colors.textSecondary.copy(alpha = 0.16f),
                                style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            if (isNext) {
                                drawCircle(
                                    color = colors.skyPrimary,
                                    radius = 12f,
                                    center = stroke.startPoint
                                )
                            }
                        }
                    }

                    // Completed user strokes
                    for (i in 0 until currentStrokeIndex.coerceAtMost(parsedStrokes.size)) {
                        drawPath(
                            path = parsedStrokes[i].path,
                            color = colors.textPrimary,
                            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    // Animated stroke-order playback
                    if (isAnimatingOrder) {
                        val p = animProgress.value
                        val fullCount = p.toInt()
                        val partial = p - fullCount
                        for (i in 0 until fullCount.coerceAtMost(parsedStrokes.size)) {
                            drawPath(
                                path = parsedStrokes[i].path,
                                color = colors.skyPrimary,
                                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        if (fullCount < parsedStrokes.size) {
                            val current = parsedStrokes[fullCount]
                            pathMeasure.setPath(current.path, false)
                            animPath.reset()
                            pathMeasure.getSegment(0f, current.length * partial, animPath, true)
                            drawPath(
                                path = animPath,
                                color = colors.skyPrimary,
                                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Live 120Hz finger/stylus stroke
                    if (activePoints.size > 1) {
                        drawPath(
                            path = activePath,
                            color = if (errorFlash) colors.coralPrimary else colors.skyPrimary,
                            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stroke ${currentStrokeIndex.coerceAtMost(strokePathsSvg.size)} / ${strokePathsSvg.size}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { isAnimatingOrder = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Animate Stroke Order",
                        tint = colors.skyPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        currentStrokeIndex = 0
                        activePoints.clear()
                        activePath.reset()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Clear Canvas",
                        tint = colors.textSecondary
                    )
                }
            }
        }
    }
}
