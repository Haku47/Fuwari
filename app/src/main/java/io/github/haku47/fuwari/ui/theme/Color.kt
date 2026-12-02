package io.github.haku47.fuwari.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Primary (Fuji Indigo - original Fuwari identity)
val SkyPrimary = Color(0xFF6C7BFF)
val SkyShadow = Color(0xFF4B56CC)
val SkyContainer = Color(0xFFE5E8FF)

// Secondary / Success (Seiji Jade Teal)
val MatchaPrimary = Color(0xFF2EC4B6)
val MatchaShadow = Color(0xFF1F9489)
val MatchaContainer = Color(0xFFD6F7F3)

// Accent / Streak (Sakura Coral & Lantern Amber)
val CoralPrimary = Color(0xFFFF6B8B)
val CoralShadow = Color(0xFFD14767)
val CoralContainer = Color(0xFFFFE4EB)
val FlameOrange = Color(0xFFFFA94D)
val FlameShadow = Color(0xFFCC7D29)

// Legendary / JLPT Tiers (Kitsune Gold & Wisteria)
val GoldPrimary = Color(0xFFF4C430)
val GoldShadow = Color(0xFFC49818)
val LegendaryPurple = Color(0xFFB388FF)
val LegendaryShadow = Color(0xFF8358CC)

// Neutral Surfaces - Light (Warm Washi Paper)
val LightBackground = Color(0xFFFAF8F5)
val LightSurfaceCard = Color(0xFFF1EDE6)
val LightCardBorder = Color(0xFFE0D9CE)
val LightTextPrimary = Color(0xFF232533)
val LightTextSecondary = Color(0xFF6A6F85)

// Neutral Surfaces - Dark (Deep Sumi-Indigo)
val DarkBackground = Color(0xFF0F111A)
val DarkSurfaceCard = Color(0xFF1A1D2B)
val DarkCardBorder = Color(0xFF2B3045)
val DarkTextPrimary = Color(0xFFF3F4F8)
val DarkTextSecondary = Color(0xFFA0A6BD)

// Splash gradients
val SplashLightTop = Color(0xFF6C7BFF)
val SplashLightBottom = Color(0xFF98A3FF)
val SplashDarkTop = Color(0xFF0F111A)
val SplashDarkBottom = Color(0xFF1C2038)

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
    skyContainer = Color(0xFF232852),
    matchaContainer = Color(0xFF143838),
    coralContainer = Color(0xFF451E2B),
)
