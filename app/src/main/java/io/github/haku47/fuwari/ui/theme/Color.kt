package io.github.haku47.fuwari.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Primary (Sky Cloud Blue)
val SkyPrimary = Color(0xFF1CB0F6)
val SkyShadow = Color(0xFF1899D6)
val SkyContainer = Color(0xFFDDF4FF)

// Secondary / Success (Matcha Mint)
val MatchaPrimary = Color(0xFF58CC02)
val MatchaShadow = Color(0xFF46A302)
val MatchaContainer = Color(0xFFD7FFB8)

// Accent / Streak (Sakura Coral & Flame)
val CoralPrimary = Color(0xFFFF4B4B)
val CoralShadow = Color(0xFFEA2B2B)
val CoralContainer = Color(0xFFFFDFE0)
val FlameOrange = Color(0xFFFF9600)
val FlameShadow = Color(0xFFCC7800)

// Legendary / JLPT Tiers
val GoldPrimary = Color(0xFFFFC800)
val GoldShadow = Color(0xFFE5A500)
val LegendaryPurple = Color(0xFFCE82FF)
val LegendaryShadow = Color(0xFFA568CC)

// Neutral Surfaces - Light
val LightBackground = Color(0xFFFFFFFF)
val LightSurfaceCard = Color(0xFFF7F7F7)
val LightCardBorder = Color(0xFFE5E5E5)
val LightTextPrimary = Color(0xFF3C3C3C)
val LightTextSecondary = Color(0xFF777777)

// Neutral Surfaces - Dark (AMOLED)
val DarkBackground = Color(0xFF131F24)
val DarkSurfaceCard = Color(0xFF202F36)
val DarkCardBorder = Color(0xFF37464F)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFAFAFAF)

// Splash gradients
val SplashLightTop = Color(0xFF1CB0F6)
val SplashLightBottom = Color(0xFF56CCF2)
val SplashDarkTop = Color(0xFF131F24)
val SplashDarkBottom = Color(0xFF1B2D36)

@Immutable
data class FuwariColors(
    val isDark: Boolean,
    val background: Color,
    val surfaceCard: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val skyPrimary: Color = SkyPrimary,
    val skyShadow: Color = SkyShadow,
    val skyContainer: Color = SkyContainer,
    val matchaPrimary: Color = MatchaPrimary,
    val matchaShadow: Color = MatchaShadow,
    val matchaContainer: Color = MatchaContainer,
    val coralPrimary: Color = CoralPrimary,
    val coralShadow: Color = CoralShadow,
    val coralContainer: Color = CoralContainer,
    val flameOrange: Color = FlameOrange,
    val flameShadow: Color = FlameShadow,
    val goldPrimary: Color = GoldPrimary,
    val goldShadow: Color = GoldShadow,
    val legendaryPurple: Color = LegendaryPurple,
    val legendaryShadow: Color = LegendaryShadow,
)

val LightFuwariColors = FuwariColors(
    isDark = false,
    background = LightBackground,
    surfaceCard = LightSurfaceCard,
    cardBorder = LightCardBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
)

val DarkFuwariColors = FuwariColors(
    isDark = true,
    background = DarkBackground,
    surfaceCard = DarkSurfaceCard,
    cardBorder = DarkCardBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    skyContainer = Color(0xFF15384B),
    matchaContainer = Color(0xFF1E3A12),
    coralContainer = Color(0xFF421C1E),
)
