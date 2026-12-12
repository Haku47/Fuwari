package io.github.haku47.fuwari.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.delay

/**
 * Step 2: Social Status Splash Screen (Detects ZEN Mode vs FREE Open Source vs FREEZE Shield)
 * Auto-advances smoothly after ~1.1s, or tap anywhere to continue immediately.
 */
@Composable
fun FuwariStatusSplashScreen(
    zenMode: Boolean,
    streakDays: Int,
    isIndonesian: Boolean,
    onContinue: () -> Unit
) {
    val shieldCount = (streakDays / 5).coerceIn(0, 3)
    val scale = remember { Animatable(0.84f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        delay(1050L)
        onContinue()
    }

    val (badgeText, badgeBorder, headline, subtitle, gradientColors) = when {
        zenMode -> StatusDisplayData(
            badgeText = "ZEN",
            badgeBorder = Color(0xFFB388FF),
            headline = if (isIndonesian) "Mode Zen Aktif" else "Zen Mode Active",
            subtitle = if (isIndonesian) {
                "Nyawa tak terbatas & fokus belajar tenang — 100% gratis."
            } else {
                "Unlimited hearts & calm distraction-free learning — 100% free."
            },
            gradientColors = listOf(Color(0xFF141129), Color(0xFF0A0D18))
        )
        shieldCount > 0 -> StatusDisplayData(
            badgeText = "FREEZE ×$shieldCount",
            badgeBorder = Color(0xFF2EC4B6),
            headline = if (isIndonesian) "Perisai Freeze Aktif" else "Freeze Shield Active",
            subtitle = if (isIndonesian) {
                "Runtunan $streakDays hari terlindungi secara gratis & open source."
            } else {
                "$streakDays-day streak protected automatically — open source & free."
            },
            gradientColors = listOf(Color(0xFF0C1E26), Color(0xFF0A0D18))
        )
        else -> StatusDisplayData(
            badgeText = "FREE",
            badgeBorder = Color(0xFF38BDF8),
            headline = if (isIndonesian) "Fuwari Open Source" else "Fuwari Open Source",
            subtitle = if (isIndonesian) {
                "100% gratis, 100% offline, tanpa iklan & tanpa paywall selamanya."
            } else {
                "100% free, 100% offline, zero ads & zero paywalls forever."
            },
            gradientColors = listOf(Color(0xFF0F1930), Color(0xFF0A0D18))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onContinue
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        ) {
            FuwaMascot(
                mood = MascotMood.CHEERING,
                size = 116.dp,
                accentColor = badgeBorder
            )

            Spacer(Modifier.height(22.dp))

            // Outlined Glowing Status Badge (FREE / ZEN / FREEZE)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeBorder.copy(alpha = 0.14f),
                border = BorderStroke(2.2.dp, badgeBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = when {
                            zenMode -> Icons.Rounded.AllInclusive
                            shieldCount > 0 -> Icons.Rounded.AcUnit
                            else -> Icons.Rounded.Verified
                        },
                        contentDescription = null,
                        tint = badgeBorder,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = headline,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB6C2D9),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        Text(
            text = if (isIndonesian) "Ketuk untuk lanjut" else "Tap to continue",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF7B8BA8),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}

private data class StatusDisplayData(
    val badgeText: String,
    val badgeBorder: Color,
    val headline: String,
    val subtitle: String,
    val gradientColors: List<Color>
)

/**
 * Step 3: Welcome Screen — Pick any desired language course freely before Login / Register.
 */
@Composable
fun WelcomeCourseScreen(
    initialCourse: LearningCourse,
    isIndonesian: Boolean,
    onContinueToAuth: (LearningCourse) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    var selectedCourse by remember(initialCourse) { mutableStateOf(initialCourse) }

    Surface(
        color = colors.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "welcome_header") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.skyContainer.copy(alpha = 0.35f),
                            border = BorderStroke(2.dp, colors.skyPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier.size(84.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = "Fuwari Cloud",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isIndonesian) "Selamat Datang di Fuwari!" else "Welcome to Fuwari!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isIndonesian) {
                                "Pilih bahasa yang ingin kamu pelajari dulu, lalu masuk atau daftar akun lokalmu."
                            } else {
                                "Choose any language course you'd like to learn first, then sign in or register your local account."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                items(LearningCourse.entries, key = { it.name }) { course ->
                    val selected = course == selectedCourse
                    val mainFlagRes = when (course) {
                        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> R.drawable.ic_flag_jp
                        LearningCourse.ENGLISH -> R.drawable.ic_flag_en
                        LearningCourse.JAVANESE -> R.drawable.ic_flag_jv
                        LearningCourse.KOREAN -> R.drawable.ic_flag_kr
                    }
                    val subFlagRes = when (course) {
                        LearningCourse.JAPANESE -> R.drawable.ic_flag_en
                        LearningCourse.JAPANESE_ID, LearningCourse.ENGLISH, LearningCourse.JAVANESE, LearningCourse.KOREAN -> R.drawable.ic_flag_id
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) colors.skyContainer.copy(alpha = 0.28f) else colors.surfaceCard,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.5.dp,
                            color = if (selected) colors.skyPrimary else colors.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCourse = course }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(width = 48.dp, height = 36.dp)) {
                                Image(
                                    painter = painterResource(id = mainFlagRes),
                                    contentDescription = course.titleEn,
                                    modifier = Modifier
                                        .size(width = 42.dp, height = 30.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .align(Alignment.TopStart)
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = colors.surfaceCard,
                                    border = BorderStroke(1.2.dp, colors.surfaceCard),
                                    modifier = Modifier
                                        .size(width = 20.dp, height = 14.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 1.dp, y = 1.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = subFlagRes),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                }
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isIndonesian) course.titleId else course.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isIndonesian) course.subtitleId else course.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            if (selected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = colors.skyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = { onContinueToAuth(selectedCourse) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.skyPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isIndonesian) "LANJUT KE LOGIN / DAFTAR" else "CONTINUE TO LOGIN / REGISTER",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}
