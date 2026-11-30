package io.github.haku47.fuwari.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.theme.FuwariTheme

/**
 * Outlined tactile 3D card with cached bottom lip shadow via Modifier.drawWithCache.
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
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .padding(bottom = lipHeight)
            .drawWithCache {
                val lipPx = lipHeight.toPx()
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
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.5.dp, borderColor),
            modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ) {
            Box(content = content)
        }
    }
}
