package io.github.haku47.fuwari.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import io.github.haku47.fuwari.ui.theme.SplashDarkBottom
import io.github.haku47.fuwari.ui.theme.SplashDarkTop
import io.github.haku47.fuwari.ui.theme.SplashLightBottom
import io.github.haku47.fuwari.ui.theme.SplashLightTop

@Composable
fun FuwariSplashScreen(
    uiState: SplashUiState,
    onReadyToNavigate: () -> Unit
) {
    val isDark = FuwariTheme.colors.isDark
    val entranceScale = remember { Animatable(0.72f) }
    val entranceOffsetY = remember { Animatable(90f) }

    LaunchedEffect(Unit) {
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    LaunchedEffect(Unit) {
        entranceOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(uiState.isAppReady) {
        if (uiState.isAppReady) {
            onReadyToNavigate()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "SplashClouds")
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = -24f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CloudDrift"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "SplashProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val gradient = Brush.verticalGradient(
                    colors = if (isDark) listOf(SplashDarkTop, SplashDarkBottom)
                    else listOf(SplashLightTop, SplashLightBottom)
                )
                onDrawBehind {
                    drawRect(brush = gradient)
                }
            }
    ) {
        // Subtle drifting background cloud silhouettes
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = cloudDrift }
        ) {
            val cloudAlpha = if (isDark) 0.08f else 0.22f
            val c = Color.White.copy(alpha = cloudAlpha)
            drawCircle(c, radius = size.width * 0.24f, center = Offset(size.width * 0.16f, size.height * 0.20f))
            drawCircle(c, radius = size.width * 0.18f, center = Offset(size.width * 0.30f, size.height * 0.22f))
            drawCircle(c, radius = size.width * 0.26f, center = Offset(size.width * 0.84f, size.height * 0.34f))
            drawCircle(c, radius = size.width * 0.19f, center = Offset(size.width * 0.70f, size.height * 0.36f))
            drawCircle(c, radius = size.width * 0.22f, center = Offset(size.width * 0.22f, size.height * 0.76f))
        }

        // Center Hero Mascot & Brand
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = entranceScale.value
                    scaleY = entranceScale.value
                    translationY = entranceOffsetY.value
                }
            ) {
                FuwaMascot(
                    mood = MascotMood.CHEERING,
                    size = 148.dp,
                    accentColor = FuwariTheme.colors.goldPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Fuwari",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "ふわり",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White.copy(alpha = 0.92f),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = if (isDark) 0.12f else 0.22f)
            ) {
                Text(
                    text = "Weightless Japanese Learning • 100% Free & Offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Sleek bottom progress bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = uiState.statusLabel,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FuwariProgressBar(
                progress = animatedProgress,
                modifier = Modifier
                    .width(220.dp)
                    .height(14.dp)
            )
        }
    }
}

@Composable
fun FuwariProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.White.copy(alpha = 0.28f),
    fillColor: Color = Color(0xFF58CC02),
    highlightColor: Color = Color(0xFF8EE000)
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        val fillWidth = (size.width * clamped).coerceAtLeast(if (clamped > 0f) size.height else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                size = Size(fillWidth, size.height),
                cornerRadius = radius
            )
            drawRoundRect(
                color = highlightColor,
                topLeft = Offset(size.height * 0.2f, size.height * 0.18f),
                size = Size((fillWidth - size.height * 0.4f).coerceAtLeast(0f), size.height * 0.28f),
                cornerRadius = CornerRadius(size.height / 4f, size.height / 4f)
            )
        }
    }
}
