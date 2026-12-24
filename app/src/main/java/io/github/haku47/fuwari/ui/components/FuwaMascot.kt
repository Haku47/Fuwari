package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MascotMood {
    HAPPY,
    CHEERING,
    THINKING,
    SAD,
    PROUD,
    SLEEPY,
    EXCITED,
    LOVE
}

/**
 * Custom Canvas floating cloud-spirit mascot (Fuwa) with 120 FPS graphicsLayer sine-wave float
 * and 8 reactive vector facial expressions — zero PNG bloat, crisp at every DPI.
 */
@Composable
fun FuwaMascot(
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.HAPPY,
    size: Dp = 112.dp,
    accentColor: Color = Color(0xFF1CB0F6),
    cloudColor: Color = Color.White,
    enableFloat: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "FuwaFloat")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FuwaSineWave"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (enableFloat) {
                    translationY = floatOffset
                }
            }
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val mouthPath = Path()
                val browPath = Path()
                val decoPath = Path()

                onDrawBehind {
                    drawOval(
                        color = accentColor.copy(alpha = 0.20f),
                        topLeft = Offset(w * 0.2f, h * 0.84f),
                        size = Size(w * 0.6f, h * 0.1f)
                    )
                }

                onDrawWithContent {
                    // Fluffy cloud silhouette
                    drawCircle(color = cloudColor, radius = w * 0.25f, center = Offset(w * 0.30f, h * 0.56f))
                    drawCircle(color = cloudColor, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.42f))
                    drawCircle(color = cloudColor, radius = w * 0.24f, center = Offset(w * 0.70f, h * 0.56f))
                    drawRoundRect(
                        color = cloudColor,
                        topLeft = Offset(w * 0.16f, h * 0.50f),
                        size = Size(w * 0.68f, h * 0.28f)
                    )

                    // Soft outline shadow tint around top puff
                    val cheekAlpha = when (mood) {
                        MascotMood.LOVE, MascotMood.EXCITED -> 0.85f
                        MascotMood.SLEEPY -> 0.45f
                        else -> 0.65f
                    }
                    val cheekColor = Color(0xFFFF8FAB).copy(alpha = cheekAlpha)
                    drawCircle(color = cheekColor, radius = w * 0.056f, center = Offset(w * 0.30f, h * 0.58f))
                    drawCircle(color = cheekColor, radius = w * 0.056f, center = Offset(w * 0.70f, h * 0.58f))

                    val eyeColor = Color(0xFF2B3A42)
                    when (mood) {
                        MascotMood.HAPPY -> {
                            drawCircle(color = eyeColor, radius = w * 0.042f, center = Offset(w * 0.39f, h * 0.51f))
                            drawCircle(color = eyeColor, radius = w * 0.042f, center = Offset(w * 0.61f, h * 0.51f))
                            drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.378f, h * 0.495f))
                            drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.598f, h * 0.495f))
                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.44f, h * 0.58f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.65f, w * 0.56f, h * 0.58f)
                            drawPath(mouthPath, color = eyeColor, style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))
                        }

                        MascotMood.CHEERING -> {
                            browPath.reset()
                            browPath.moveTo(w * 0.34f, h * 0.52f)
                            browPath.quadraticTo(w * 0.39f, h * 0.45f, w * 0.44f, h * 0.52f)
                            browPath.moveTo(w * 0.56f, h * 0.52f)
                            browPath.quadraticTo(w * 0.61f, h * 0.45f, w * 0.66f, h * 0.52f)
                            drawPath(browPath, color = eyeColor, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))

                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.43f, h * 0.57f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.67f, w * 0.57f, h * 0.57f)
                            mouthPath.close()
                            drawPath(mouthPath, color = Color(0xFFFF4B4B))

                            // Side sparkles
                            drawCircle(color = Color(0xFFFBBF24), radius = w * 0.03f, center = Offset(w * 0.16f, h * 0.28f))
                            drawCircle(color = accentColor, radius = w * 0.024f, center = Offset(w * 0.84f, h * 0.30f))
                        }

                        MascotMood.THINKING -> {
                            drawCircle(color = eyeColor, radius = w * 0.04f, center = Offset(w * 0.39f, h * 0.51f))
                            drawLine(
                                color = eyeColor,
                                start = Offset(w * 0.56f, h * 0.51f),
                                end = Offset(w * 0.65f, h * 0.51f),
                                strokeWidth = w * 0.03f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(color = eyeColor, radius = w * 0.024f, center = Offset(w * 0.52f, h * 0.60f))
                            // Thought bubble dot
                            drawCircle(color = accentColor.copy(alpha = 0.7f), radius = w * 0.025f, center = Offset(w * 0.80f, h * 0.28f))
                            drawCircle(color = accentColor.copy(alpha = 0.45f), radius = w * 0.015f, center = Offset(w * 0.74f, h * 0.35f))
                        }

                        MascotMood.SAD -> {
                            drawLine(
                                color = eyeColor,
                                start = Offset(w * 0.35f, h * 0.49f),
                                end = Offset(w * 0.43f, h * 0.53f),
                                strokeWidth = w * 0.028f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = eyeColor,
                                start = Offset(w * 0.65f, h * 0.49f),
                                end = Offset(w * 0.57f, h * 0.53f),
                                strokeWidth = w * 0.028f,
                                cap = StrokeCap.Round
                            )
                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.44f, h * 0.62f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.56f, w * 0.56f, h * 0.62f)
                            drawPath(mouthPath, color = eyeColor, style = Stroke(width = w * 0.028f, cap = StrokeCap.Round))
                            // Cute tear drop
                            drawCircle(color = Color(0xFF38BDF8), radius = w * 0.025f, center = Offset(w * 0.37f, h * 0.59f))
                        }

                        MascotMood.PROUD -> {
                            // Confident closed curve eyes + golden crown
                            browPath.reset()
                            browPath.moveTo(w * 0.34f, h * 0.50f)
                            browPath.quadraticTo(w * 0.39f, h * 0.54f, w * 0.44f, h * 0.50f)
                            browPath.moveTo(w * 0.56f, h * 0.50f)
                            browPath.quadraticTo(w * 0.61f, h * 0.54f, w * 0.66f, h * 0.50f)
                            drawPath(browPath, color = eyeColor, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))

                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.44f, h * 0.59f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.64f, w * 0.56f, h * 0.59f)
                            drawPath(mouthPath, color = eyeColor, style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))

                            // Mini Golden Crown on top of head
                            decoPath.reset()
                            decoPath.moveTo(w * 0.38f, h * 0.24f)
                            decoPath.lineTo(w * 0.41f, h * 0.14f)
                            decoPath.lineTo(w * 0.47f, h * 0.20f)
                            decoPath.lineTo(w * 0.50f, h * 0.12f)
                            decoPath.lineTo(w * 0.53f, h * 0.20f)
                            decoPath.lineTo(w * 0.59f, h * 0.14f)
                            decoPath.lineTo(w * 0.62f, h * 0.24f)
                            decoPath.close()
                            drawPath(decoPath, color = Color(0xFFF59E0B))
                            drawPath(decoPath, color = Color(0xFFFDE68A), style = Stroke(width = w * 0.015f, join = StrokeJoin.Round))
                        }

                        MascotMood.SLEEPY -> {
                            // Cozy flat-closed sleeping eyes
                            browPath.reset()
                            browPath.moveTo(w * 0.34f, h * 0.52f)
                            browPath.quadraticTo(w * 0.39f, h * 0.56f, w * 0.44f, h * 0.52f)
                            browPath.moveTo(w * 0.56f, h * 0.52f)
                            browPath.quadraticTo(w * 0.61f, h * 0.56f, w * 0.66f, h * 0.52f)
                            drawPath(browPath, color = eyeColor, style = Stroke(width = w * 0.028f, cap = StrokeCap.Round))

                            // Tiny 'o' mouth
                            drawCircle(
                                color = eyeColor,
                                radius = w * 0.022f,
                                center = Offset(w * 0.50f, h * 0.60f),
                                style = Stroke(width = w * 0.022f)
                            )

                            // Mini 'Z' mark on top right
                            decoPath.reset()
                            decoPath.moveTo(w * 0.72f, h * 0.24f)
                            decoPath.lineTo(w * 0.80f, h * 0.24f)
                            decoPath.lineTo(w * 0.72f, h * 0.32f)
                            decoPath.lineTo(w * 0.80f, h * 0.32f)
                            drawPath(decoPath, color = accentColor.copy(alpha = 0.85f), style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }

                        MascotMood.EXCITED -> {
                            // Star-like diamond eyes
                            val starColor = Color(0xFFF59E0B)
                            listOf(0.39f, 0.61f).forEach { cx ->
                                decoPath.reset()
                                decoPath.moveTo(w * cx, h * 0.45f)
                                decoPath.lineTo(w * (cx + 0.045f), h * 0.51f)
                                decoPath.lineTo(w * cx, h * 0.57f)
                                decoPath.lineTo(w * (cx - 0.045f), h * 0.51f)
                                decoPath.close()
                                drawPath(decoPath, color = starColor)
                            }
                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.42f, h * 0.58f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.69f, w * 0.58f, h * 0.58f)
                            mouthPath.close()
                            drawPath(mouthPath, color = Color(0xFFFF5E7E))
                        }

                        MascotMood.LOVE -> {
                            // Cute pink heart eyes
                            val heartColor = Color(0xFFFF4D7D)
                            listOf(0.39f, 0.61f).forEach { cx ->
                                drawCircle(color = heartColor, radius = w * 0.032f, center = Offset(w * (cx - 0.02f), h * 0.495f))
                                drawCircle(color = heartColor, radius = w * 0.032f, center = Offset(w * (cx + 0.02f), h * 0.495f))
                                decoPath.reset()
                                decoPath.moveTo(w * (cx - 0.049f), h * 0.505f)
                                decoPath.lineTo(w * cx, h * 0.565f)
                                decoPath.lineTo(w * (cx + 0.049f), h * 0.505f)
                                decoPath.close()
                                drawPath(decoPath, color = heartColor)
                            }
                            mouthPath.reset()
                            mouthPath.moveTo(w * 0.45f, h * 0.59f)
                            mouthPath.quadraticTo(w * 0.50f, h * 0.64f, w * 0.55f, h * 0.59f)
                            drawPath(mouthPath, color = eyeColor, style = Stroke(width = w * 0.028f, cap = StrokeCap.Round))
                        }
                    }

                    // Cute accent ribbon/gem on top (except PROUD which wears a crown!)
                    if (mood != MascotMood.PROUD) {
                        drawCircle(color = accentColor, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.21f))
                    }
                }
            }
    ) {}
}
