package io.github.haku47.fuwari.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

val LocalFuwariColors = staticCompositionLocalOf { DarkFuwariColors }

private val LightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = LightBackground,
    primaryContainer = SkyContainer,
    secondary = MatchaPrimary,
    onSecondary = LightBackground,
    secondaryContainer = MatchaContainer,
    error = CoralPrimary,
    onError = LightBackground,
    errorContainer = CoralContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurfaceCard,
    onSurface = LightTextPrimary,
    outline = LightCardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyPrimary,
    onPrimary = DarkTextPrimary,
    primaryContainer = DarkFuwariColors.skyContainer,
    secondary = MatchaPrimary,
    onSecondary = DarkTextPrimary,
    secondaryContainer = DarkFuwariColors.matchaContainer,
    error = CoralPrimary,
    onError = DarkTextPrimary,
    errorContainer = DarkFuwariColors.coralContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceCard,
    onSurface = DarkTextPrimary,
    outline = DarkCardBorder
)

object FuwariTheme {
    val colors: FuwariColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFuwariColors.current
}

@Composable
fun FuwariTheme(
    darkTheme: Boolean = true,
    fontScaleMultiplier: Float = 1.0f,
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseColors = if (darkTheme) DarkFuwariColors else LightFuwariColors
    val fuwariColors = if (highContrast) {
        if (darkTheme) {
            baseColors.copy(
                background = Color(0xFF000000),
                surfaceCard = Color(0xFF10131C),
                cardBorder = Color(0xFF6C7BFF),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFD6DCF0)
            )
        } else {
            baseColors.copy(
                background = Color(0xFFFFFFFF),
                surfaceCard = Color(0xFFF5F7FF),
                cardBorder = Color(0xFF1E293B),
                textPrimary = Color(0xFF000000),
                textSecondary = Color(0xFF1E293B)
            )
        }
    } else {
        baseColors
    }
    val materialScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * fontScaleMultiplier).coerceIn(0.85f, 1.6f)
    )

    CompositionLocalProvider(
        LocalFuwariColors provides fuwariColors,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = FuwariTypography,
            content = content
        )
    }
}
