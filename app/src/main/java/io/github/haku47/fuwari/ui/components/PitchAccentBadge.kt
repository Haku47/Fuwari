package io.github.haku47.fuwari.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.domain.usecase.PitchAccentAnalyzer
import io.github.haku47.fuwari.domain.usecase.PitchAccentType
import io.github.haku47.fuwari.ui.theme.FuwariTheme

/**
 * Compact visual pitch accent contour (High/Low bar per mora + Heiban/Atamadaka/Nakadaka/Odaka tag).
 */
@Composable
fun PitchAccentBadge(
    reading: String,
    isIndonesian: Boolean,
    modifier: Modifier = Modifier
) {
    val info = remember(reading) { PitchAccentAnalyzer.analyze(reading) }
    if (info.morae.isEmpty()) return

    val colors = FuwariTheme.colors
    val accentColor = when (info.type) {
        PitchAccentType.HEIBAN -> colors.skyPrimary
        PitchAccentType.ATAMADAKA -> colors.coralPrimary
        PitchAccentType.NAKADAKA -> colors.goldPrimary
        PitchAccentType.ODAKA -> colors.matchaPrimary
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mora pitch step visual
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            info.morae.forEachIndexed { idx, mora ->
                val isHigh = info.highFlags.getOrElse(idx) { false }
                val isDrop = info.downstep == idx + 1
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.dp)
                            .background(if (isHigh) accentColor else colors.cardBorder.copy(alpha = 0.25f))
                    )
                    Text(
                        text = mora + if (isDrop) "↓" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = if (isHigh) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isHigh) colors.textPrimary else colors.textSecondary
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
        ) {
            Text(
                text = if (isIndonesian) "${info.type.jpName} • ${info.type.labelId.substringBefore(" ")}" else "${info.type.jpName} • ${info.type.labelEn.substringBefore(" ")}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
