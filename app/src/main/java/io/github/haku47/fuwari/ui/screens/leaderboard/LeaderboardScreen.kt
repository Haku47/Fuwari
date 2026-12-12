package io.github.haku47.fuwari.ui.screens.leaderboard

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.LearningCourse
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

    var selectedTierIndex by remember(uiState.currentTierIndex) {
        mutableIntStateOf(uiState.currentTierIndex)
    }
    val carouselState = rememberLazyListState()

    LaunchedEffect(uiState.currentTierIndex) {
        carouselState.animateScrollToItem((uiState.currentTierIndex - 1).coerceAtLeast(0))
    }

    val displayedTier = uiState.tiers.getOrElse(selectedTierIndex) { uiState.tiers.first() }
    val isDisplayedTierUnlocked = selectedTierIndex <= uiState.currentTierIndex
    val tierAccent = Color(displayedTier.accentHex)

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Showcase Header (Title + Timer + Horizontal Swipeable Dojo Crest Carousel)
            Surface(
                color = colors.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isId) displayedTier.titleId else displayedTier.titleEn,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = tierAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, tierAccent.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = displayedTier.kanji,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tierAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDisplayedTierUnlocked) Icons.Rounded.Schedule else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (isDisplayedTierUnlocked) colors.textSecondary else tierAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isDisplayedTierUnlocked) {
                                        if (isId) {
                                            "${uiState.daysLeftInCycle} HARI LAGI • Tanpa degradasi"
                                        } else {
                                            "${uiState.daysLeftInCycle}D LEFT • No demotion"
                                        }
                                    } else {
                                        val remaining = (displayedTier.minTotalXp - uiState.totalXp).coerceAtLeast(0)
                                        if (isId) {
                                            "Buka di ${displayedTier.minTotalXp} XP ($remaining XP lagi)"
                                        } else {
                                            "Unlocks at ${displayedTier.minTotalXp} XP ($remaining XP to go)"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDisplayedTierUnlocked) colors.textSecondary else tierAccent
                                )
                            }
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

                    // Horizontal Swipeable Dojo Crest Carousel
                    LazyRow(
                        state = carouselState,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(uiState.tiers, key = { _, tier -> tier.id }) { index, tier ->
                            val isSelected = index == selectedTierIndex
                            val isCurrent = index == uiState.currentTierIndex
                            val isUnlocked = index <= uiState.currentTierIndex
                            val crestSize by animateDpAsState(
                                targetValue = if (isSelected) 76.dp else 58.dp,
                                label = "crestSize"
                            )
                            val crestAlpha by animateFloatAsState(
                                targetValue = when {
                                    isSelected -> 1f
                                    isUnlocked -> 0.85f
                                    else -> 0.42f
                                },
                                label = "crestAlpha"
                            )
                            val accent = Color(tier.accentHex)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(82.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedTierIndex = index }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(80.dp)
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        colors = listOf(
                                                            accent.copy(alpha = 0.28f),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                        )
                                    }

                                    val colorFilter = if (!isUnlocked) {
                                        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) })
                                    } else {
                                        null
                                    }

                                    Image(
                                        painter = painterResource(id = tier.crestResId),
                                        contentDescription = tier.titleEn,
                                        colorFilter = colorFilter,
                                        modifier = Modifier
                                            .size(crestSize)
                                            .alpha(crestAlpha)
                                    )

                                    if (isCurrent) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accent,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .offset(y = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isId) "AKTIF" else "YOU",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF0F172A),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Compact Healthy Community Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = colors.matchaPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isId) {
                                    "Lingkaran Sehat • Cap 150 XP/hari"
                                } else {
                                    "Healthy Circle • 150 XP/day cap"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary
                            )
                        }
                        Text(
                            text = if (isId) {
                                "${uiState.honorRollCount} Honor Roll"
                            } else {
                                "${uiState.honorRollCount} Honor Roll"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.matchaPrimary
                        )
                    }

                    HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                }
            }

            // Clean, Breathable Member List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp)
            ) {
                itemsIndexed(uiState.members, key = { _, m -> m.id }) { index, member ->
                    val rank = index + 1
                    DojoMemberRow(
                        rank = rank,
                        member = member,
                        isIndonesian = isId,
                        onToggleCheer = { onToggleCheer(member.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DojoMemberRow(
    rank: Int,
    member: DojoMemberEntry,
    isIndonesian: Boolean,
    onToggleCheer: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isHonor = member.weeklyActiveDays >= 5
    val rowBg = if (member.isCurrentUser) {
        colors.skyContainer.copy(alpha = 0.26f)
    } else {
        Color.Transparent
    }

    val flagRes = when (member.course) {
        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> R.drawable.ic_flag_jp
        LearningCourse.ENGLISH -> R.drawable.ic_flag_en
        LearningCourse.JAVANESE -> R.drawable.ic_flag_jv
        LearningCourse.KOREAN -> R.drawable.ic_flag_kr
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(enabled = !member.isCurrentUser) { onToggleCheer() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Top-3 Metallic Medal or Crisp Rank Number
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.width(34.dp)
        ) {
            when (rank) {
                1 -> RankMedalBadge(rank = "1", fill = Color(0xFFF59E0B), border = Color(0xFFFDE68A), textColor = Color(0xFF451A03))
                2 -> RankMedalBadge(rank = "2", fill = Color(0xFF94A3B8), border = Color(0xFFE2E8F0), textColor = Color(0xFF0F172A))
                3 -> RankMedalBadge(rank = "3", fill = Color(0xFFC27849), border = Color(0xFFFDBA74), textColor = Color(0xFF431407))
                else -> Text(
                    text = "$rank",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (member.isCurrentUser) colors.matchaPrimary else colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        // Avatar Circle with Optional Honor / Freeze Shield Badge
        Box(modifier = Modifier.size(46.dp)) {
            Surface(
                shape = CircleShape,
                color = Color(member.avatarColorHex),
                border = if (member.isCurrentUser) {
                    BorderStroke(2.dp, colors.skyPrimary)
                } else {
                    null
                },
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = member.displayName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            // Corner Status Badge (Honor Roll or 5d Freeze Shield)
            if (isHonor || member.streakDays >= 5) {
                Surface(
                    shape = CircleShape,
                    color = colors.background,
                    modifier = Modifier
                        .size(19.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isHonor) Icons.Rounded.Verified else Icons.Rounded.AcUnit,
                            contentDescription = null,
                            tint = if (isHonor) colors.goldPrimary else colors.skyPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        // Middle: Display Name + Course Flag + Track & Streak
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (member.isCurrentUser) {
                        "${member.displayName} (${if (isIndonesian) "Kamu" else "You"})"
                    } else {
                        member.displayName
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = flagRes),
                    contentDescription = member.course.code,
                    modifier = Modifier
                        .size(width = 20.dp, height = 14.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(
                    text = "${member.trackBadge} • ${member.weeklyActiveDays}/7d • ${member.streakDays}🔥",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Right: Crisp XP + Lightweight 1-Tap Cheer Heart
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${member.cappedWeeklyXp} XP",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (member.isCurrentUser) colors.matchaPrimary else colors.textSecondary
            )

            if (!member.isCurrentUser) {
                Surface(
                    shape = CircleShape,
                    color = if (member.cheered) colors.coralContainer else colors.surfaceCard,
                    border = BorderStroke(
                        1.dp,
                        if (member.cheered) colors.coralPrimary else colors.cardBorder
                    ),
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onToggleCheer() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (member.cheered) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Cheer Otsukaresama",
                            tint = if (member.cheered) colors.coralPrimary else colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankMedalBadge(
    rank: String,
    fill: Color,
    border: Color,
    textColor: Color
) {
    Surface(
        shape = CircleShape,
        color = fill,
        border = BorderStroke(2.dp, border),
        modifier = Modifier.size(28.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = rank,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}
