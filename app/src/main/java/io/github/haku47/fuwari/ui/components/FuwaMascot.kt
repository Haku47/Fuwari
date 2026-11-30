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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MascotMood {
    HAPPY,
    CHEERING,
    THINKING,
    SAD
}

/**
 * Custom Canvas floating cloud-spirit mascot (Fuwa) with 120 FPS graphicsLayer sine-wave float
 * and reactive facial expressions.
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
                onDrawBehind {
                    // Soft under-cloud shadow
                    drawOval(
                        color = accentColor.copy(alpha = 0.18f),
                        topLeft = Offset(w * 0.2f, h * 0.84f),
                        size = Size(w * 0.6f, h * 0.1f)
                    )
                }
                onDrawWithContent {
                    // Fluffy cloud body using overlapping circles
                    drawCircle(color = cloudColor, radius = w * 0.25f, center = Offset(w * 0.30f, h * 0.56f))
                    drawCircle(color = cloudColor, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.42f))
                    drawCircle(color = cloudColor, radius = w * 0.24f, center = Offset(w * 0.70f, h * 0.56f))
                    drawRoundRect(
                        color = cloudColor,
                        topLeft = Offset(w * 0.16f, h * 0.50f),
                        size = Size(w * 0.68f, h * 0.28f)
                    )

                    // Rosy cheeks
                    val cheekColor = Color(0xFFFF9BB3).copy(alpha = 0.65f)
                    drawCircle(color = cheekColor, radius = w * 0.055f, center = Offset(w * 0.31f, h * 0.58f))
                    drawCircle(color = cheekColor, radius = w * 0.055f, center = Offset(w * 0.69f, h * 0.58f))

                    // Eyes & Mouth by mood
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
                            // Happy ^ ^ eyes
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
                            drawCircle(color = eyeColor, radius = w * 0.025f, center = Offset(w * 0.52f, h * 0.60f))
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
                        }
                    }

                    // Cute accent headband / ribbon on top
                    drawCircle(color = accentColor, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.21f))
                }
            }
    ) {}
}
