package io.github.haku47.fuwari.ui.screens.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun LessonFeedbackSheet(
    feedback: LessonFeedback?,
    isIndonesian: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    AnimatedVisibility(
        visible = feedback != null,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ) {
        if (feedback != null) {
            val bgColor = if (feedback.isCorrect) colors.matchaContainer else colors.coralContainer
            val accentColor = if (feedback.isCorrect) colors.matchaPrimary else colors.coralPrimary
            val shadowColor = if (feedback.isCorrect) colors.matchaShadow else colors.coralShadow

            Surface(
                color = bgColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (feedback.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (feedback.isCorrect) {
                                        if (isIndonesian) "Bagus sekali!" else "Nicely done!"
                                    } else {
                                        if (isIndonesian) "Jawaban yang benar:" else "Correct solution:"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accentColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (!feedback.isCorrect) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = feedback.correctAnswer,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.coralPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        FuwaMascot(
                            mood = if (feedback.isCorrect) MascotMood.CHEERING else MascotMood.THINKING,
                            size = 52.dp,
                            accentColor = accentColor
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Fuwari3DButton(
                        onClick = onContinue,
                        containerColor = accentColor,
                        shadowColor = shadowColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isIndonesian) "LANJUT" else "CONTINUE",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonCelebrationScreen(
    earnedXp: Int,
    accuracyPercent: Int,
    maxCombo: Int,
    isRefillMode: Boolean,
    isIndonesian: Boolean,
    onDone: () -> Unit
) {
    val colors = FuwariTheme.colors
    Surface(
        color = colors.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FuwaMascot(
                mood = MascotMood.CHEERING,
                size = 144.dp,
                accentColor = colors.goldPrimary
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = when {
                    isRefillMode && isIndonesian -> "Nyawa Penuh Kembali!"
                    isRefillMode -> "Hearts Refilled!"
                    isIndonesian -> "Pelajaran Selesai!"
                    else -> "Lesson Complete!"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = colors.matchaPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPillCard(
                    label = "XP",
                    value = "+$earnedXp",
                    accent = colors.goldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = if (isIndonesian) "Akurasi" else "Accuracy",
                    value = "$accuracyPercent%",
                    accent = colors.matchaPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = "Combo",
                    value = "${maxCombo}x",
                    accent = colors.skyPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(36.dp))

            Fuwari3DButton(
                onClick = onDone,
                containerColor = colors.skyPrimary,
                shadowColor = colors.skyShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isIndonesian) "SELESAI" else "FINISH",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    Fuwari3DCard(
        containerColor = colors.surfaceCard,
        borderColor = accent,
        shadowColor = accent.copy(alpha = 0.4f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
