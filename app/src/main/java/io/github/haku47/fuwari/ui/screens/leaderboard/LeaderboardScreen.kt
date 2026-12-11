package io.github.haku47.fuwari.ui.screens.leaderboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.launch

@Composable
fun LeaderboardScreen(
    uiState: LeaderboardUiState,
    onToggleCheer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) "Dojo Honor Roll" else "Dojo Honor Roll",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) {
                                    "Komunitas sehat • Tanpa degradasi • Cap 150 XP/hari"
                                } else {
                                    "Healthy community • No demotion • 150 XP/day cap"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(uiState.weeklyCardShareText))
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isId) "Weekly Dojo Card disalin!" else "Weekly Dojo Card copied!"
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Share Weekly Dojo Card",
                                tint = colors.skyPrimary
                            )
                        }
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Healthy Community Banner
            item(key = "healthy_banner") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.matchaPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.matchaContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = colors.matchaPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) {
                                    "Honor Roll Mingguan (${uiState.honorRollCount} anggota ≥ 5 hari)"
                                } else {
                                    "Weekly Honor Roll (${uiState.honorRollCount} members ≥ 5 days)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isId) {
                                    "Fokus pada konsistensi belajar. Beri semangat 'Otsukaresama!' tanpa tekanan peringkat."
                                } else {
                                    "Ranked by weekly consistency, not XP farming. Send 'Otsukaresama!' cheers stress-free."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            item(key = "circle_label") {
                Text(
                    text = if (isId) "LINGKARAN BELAJAR MINGGU INI (OFFLINE)" else "THIS WEEK'S STUDY CIRCLE (OFFLINE)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textSecondary,
                    letterSpacing = 1.0.sp
                )
            }

            itemsIndexed(uiState.members, key = { _, m -> m.id }) { _, member ->
                val isHonor = member.weeklyActiveDays >= 5
                val (obiKanji, obiColor) = when {
                    member.weeklyActiveDays >= 7 -> "金帯" to colors.goldPrimary
                    member.weeklyActiveDays >= 5 -> "緑帯" to colors.matchaPrimary
                    member.weeklyActiveDays >= 3 -> "青帯" to colors.skyPrimary
                    else -> "白帯" to colors.textSecondary
                }
                val borderColor = when {
                    member.isCurrentUser -> colors.skyPrimary
                    isHonor -> colors.matchaPrimary.copy(alpha = 0.45f)
                    else -> colors.cardBorder
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (member.isCurrentUser) colors.skyContainer.copy(alpha = 0.25f) else colors.surfaceCard,
                    border = BorderStroke(if (member.isCurrentUser) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Japanese Dojo Belt Badge (Obi — Non-Duolingo Consistency Stamp)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = obiColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, obiColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = obiKanji,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = obiColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (member.isCurrentUser) {
                                        "${member.displayName} (${if (isId) "Kamu" else "You"})"
                                    } else {
                                        member.displayName
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isHonor) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Honor Roll",
                                        tint = colors.matchaPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "JLPT ${member.jlptLevel} • ${member.weeklyActiveDays}/7d • ${member.cappedWeeklyXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (member.streakDays >= 5) Icons.Rounded.AcUnit else Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (member.streakDays >= 5) colors.matchaPrimary else colors.flameOrange,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "${member.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (member.streakDays >= 5) colors.matchaPrimary else colors.flameOrange
                                    )
                                }
                            }
                        }

                        if (!member.isCurrentUser) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (member.cheered) colors.coralContainer else colors.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (member.cheered) colors.coralPrimary else colors.cardBorder
                                ),
                                modifier = Modifier.clickable { onToggleCheer(member.id) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (member.cheered) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Cheer",
                                        tint = if (member.cheered) colors.coralPrimary else colors.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (member.cheered) "お疲れ様!" else "Cheer",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (member.cheered) colors.coralPrimary else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
