package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun FuwariTopStatsBar(
    currentJlpt: String,
    streakDays: Int,
    totalXp: Int,
    hearts: Int,
    zenMode: Boolean,
    onJlptClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val shieldCount = (streakDays / 5).coerceIn(0, 3)
    val isFreezeActive = shieldCount > 0

    Surface(
        color = colors.background,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Open-Source Freeze Domination / Streak Shield Pill (Unlocked at 5+ days, 100% Free)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isFreezeActive) colors.matchaContainer else colors.skyContainer,
                border = BorderStroke(
                    1.2.dp,
                    if (isFreezeActive) colors.matchaPrimary.copy(alpha = 0.55f)
                    else colors.skyPrimary.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onJlptClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = "Freeze Domination Shield",
                        tint = if (isFreezeActive) colors.matchaPrimary else colors.skyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isFreezeActive) "Freeze ×$shieldCount" else "${streakDays.coerceAtMost(5)}/5d",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isFreezeActive) colors.matchaPrimary else colors.skyPrimary
                    )
                }
            }

            // Streak Pill
            StatItemPill(
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = colors.flameOrange,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = streakDays.toString(),
                textColor = colors.flameOrange,
                containerColor = colors.flameOrange.copy(alpha = 0.12f)
            )

            // XP Pill
            StatItemPill(
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "XP",
                        tint = colors.goldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = totalXp.toString(),
                textColor = colors.goldShadow,
                containerColor = colors.goldPrimary.copy(alpha = 0.12f)
            )

            // Hearts Pill
            StatItemPill(
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Hearts",
                        tint = colors.coralPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                customValue = {
                    if (zenMode) {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = "Zen Mode Unlimited Hearts",
                            tint = colors.coralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = hearts.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.coralPrimary
                        )
                    }
                },
                containerColor = colors.coralPrimary.copy(alpha = 0.12f)
            )
        }
    }
}

@Composable
private fun StatItemPill(
    icon: @Composable () -> Unit,
    value: String = "",
    customValue: (@Composable () -> Unit)? = null,
    textColor: Color = Color.Unspecified,
    containerColor: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(Modifier.width(5.dp))
            if (customValue != null) {
                customValue()
            } else {
                AnimatedContent(
                    targetState = value,
                    transitionSpec = {
                        slideInVertically { height -> height } + fadeIn() togetherWith
                                slideOutVertically { height -> -height } + fadeOut() using
                                SizeTransform(clip = false)
                    },
                    label = "StatCounterAnim"
                ) { targetVal ->
                    Text(
                        text = targetVal,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                }
            }
        }
    }
}
