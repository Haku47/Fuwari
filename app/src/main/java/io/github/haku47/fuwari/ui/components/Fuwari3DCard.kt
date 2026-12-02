package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
 * Outlined tactile 3D card with GPU-accelerated press spring physics
 * and cached bottom lip shadow via Modifier.drawWithCache.
 */
@Composable
fun Fuwari3DCard(
    modifier: Modifier = Modifier,
    containerColor: Color = FuwariTheme.colors.surfaceCard,
    borderColor: Color = FuwariTheme.colors.cardBorder,
    shadowColor: Color = FuwariTheme.colors.cardBorder,
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current
    val lipPx = remember(lipHeight, density) { with(density) { lipHeight.toPx() } }

    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "Fuwari3DCardPress"
    )

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .padding(bottom = lipHeight)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val corner = CornerRadius(radiusPx, radiusPx)
                onDrawBehind {
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(0f, lipPx),
                        size = Size(size.width, size.height),
                        cornerRadius = corner
                    )
                }
            }
    ) {
        if (onClick != null) {
            Surface(
                onClick = onClick,
                interactionSource = interactionSource,
                shape = shape,
                color = containerColor,
                border = BorderStroke(1.5.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = pressFraction * lipPx
                    }
            ) {
                Box(modifier = Modifier.fillMaxWidth(), content = content)
            }
        } else {
            Surface(
                shape = shape,
                color = containerColor,
                border = BorderStroke(1.5.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth(), content = content)
            }
        }
    }
}
