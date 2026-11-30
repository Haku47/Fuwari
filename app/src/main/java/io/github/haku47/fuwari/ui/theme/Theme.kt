package io.github.haku47.fuwari.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalFuwariColors = staticCompositionLocalOf { LightFuwariColors }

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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val fuwariColors = if (darkTheme) DarkFuwariColors else LightFuwariColors
    val materialScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalFuwariColors provides fuwariColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = FuwariTypography,
            content = content
        )
    }
}
