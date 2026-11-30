package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.theme.FuwariTheme

/**
 * Signature 120 FPS GPU-accelerated tactile 3D button with a 4.dp bottom shadow lip
 * and spring press physics using graphicsLayer translationY.
 */
@Composable
fun Fuwari3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = FuwariTheme.colors.skyPrimary,
    shadowColor: Color = FuwariTheme.colors.skyShadow,
    contentColor: Color = Color.White,
    borderColor: Color? = null,
    cornerRadius: Dp = 16.dp,
    lipHeight: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current
    val lipPx = remember(lipHeight, density) { with(density) { lipHeight.toPx() } }

    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "Fuwari3DButtonPress"
    )

    val effectiveBg = if (enabled) containerColor else FuwariTheme.colors.cardBorder
    val effectiveShadow = if (enabled) shadowColor else FuwariTheme.colors.cardBorder.copy(alpha = 0.7f)
    val effectiveContent = if (enabled) contentColor else FuwariTheme.colors.textSecondary
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .padding(bottom = lipHeight)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val corner = CornerRadius(radiusPx, radiusPx)
                onDrawBehind {
                    drawRoundRect(
                        color = effectiveShadow,
                        topLeft = Offset(0f, lipPx),
                        size = Size(size.width, size.height),
                        cornerRadius = corner
                    )
                }
            }
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = shape,
            color = effectiveBg,
            border = borderColor?.let { BorderStroke(1.5.dp, it) },
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = pressFraction * lipPx
                }
        ) {
            CompositionLocalProvider(LocalContentColor provides effectiveContent) {
                Row(
                    modifier = Modifier.padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}
