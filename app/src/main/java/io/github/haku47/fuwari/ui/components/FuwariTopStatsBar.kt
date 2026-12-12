package io.github.haku47.fuwari.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Diamond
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun FuwariTopStatsBar(
    currentJlpt: String,
    streakDays: Int,
    totalXp: Int,
    hearts: Int,
    zenMode: Boolean,
    onJlptClick: () -> Unit,
    activeCourse: LearningCourse = LearningCourse.JAPANESE,
    onCourseClick: () -> Unit = onJlptClick,
    onXpClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val shieldCount = (streakDays / 5).coerceIn(0, 3)
    val isFreezeActive = shieldCount > 0
    val flagRes = when (activeCourse) {
        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> R.drawable.ic_flag_jp
        LearningCourse.ENGLISH -> R.drawable.ic_flag_en
        LearningCourse.JAVANESE -> R.drawable.ic_flag_jv
        LearningCourse.KOREAN -> R.drawable.ic_flag_kr
    }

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
            // 1. Active Language Course Flag + Code (Tap to switch JP / EN / JV)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCourseClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Image(
                    painter = painterResource(id = flagRes),
                    contentDescription = activeCourse.titleEn,
                    modifier = Modifier.size(width = 28.dp, height = 20.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = activeCourse.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
            }

            // 2. Flame Streak Counter
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = if (streakDays > 0) colors.flameOrange else colors.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(4.dp))
                AnimatedCounterText(
                    value = streakDays.toString(),
                    color = if (streakDays > 0) colors.flameOrange else colors.textSecondary
                )
            }

            // 3. Indigo Crystal XP Counter (Tap to open Fuwari Dojo Shop)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onXpClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = "XP Shop",
                    tint = colors.skyPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(5.dp))
                AnimatedCounterText(
                    value = totalXp.toString(),
                    color = colors.skyPrimary
                )
            }

            // 4. Open-Source Outlined Badge (FREEZE ×N when >=5d, or FREE / ZEN — Zero Paywall!)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isFreezeActive) colors.matchaPrimary.copy(alpha = 0.14f) else Color.Transparent,
                border = BorderStroke(
                    width = 1.6.dp,
                    color = if (isFreezeActive) colors.matchaPrimary else colors.skyPrimary
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onJlptClick)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    if (isFreezeActive) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = "Freeze Shield",
                            tint = colors.matchaPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = when {
                            isFreezeActive -> "FREEZE ×$shieldCount"
                            zenMode -> "ZEN"
                            else -> "FREE"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (isFreezeActive) colors.matchaPrimary else colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedCounterText(
    value: String,
    color: Color
) {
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
            color = color
        )
    }
}
