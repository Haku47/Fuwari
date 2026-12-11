package io.github.haku47.fuwari.ui.screens.path

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.domain.model.LessonNode
import io.github.haku47.fuwari.domain.model.LessonNodeStatus
import io.github.haku47.fuwari.domain.model.UnitItem
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariTopStatsBar
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private val JLPT_LEVELS = listOf("N5", "N4", "N3", "N2", "N1")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPathScreen(
    uiState: LearningPathUiState,
    onSwitchJlpt: (String) -> Unit,
    onToggleJlptSwitcher: (Boolean) -> Unit,
    onOpenGuidebook: (UnitItem?) -> Unit,
    onTogglePlacementTest: (Boolean) -> Unit,
    onSubmitPlacementTest: (Map<String, String>) -> Unit,
    onStartLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian

    val currentLessonPair = remember(uiState.units) {
        uiState.units.firstNotNullOfOrNull { u ->
            u.lessons.firstOrNull { it.status == LessonNodeStatus.CURRENT }?.let { u to it }
        } ?: uiState.units.firstOrNull()?.let { u ->
            u.lessons.firstOrNull()?.let { u to it }
        }
    }

    val totalLessons = remember(uiState.units) { uiState.units.sumOf { it.lessons.size } }
    val completedLessons = remember(uiState.units) {
        uiState.units.sumOf { u ->
            u.lessons.count { it.status == LessonNodeStatus.COMPLETED || it.status == LessonNodeStatus.LEGENDARY }
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            FuwariTopStatsBar(
                currentJlpt = uiState.currentJlpt,
                streakDays = uiState.streakDays,
                totalXp = uiState.totalXp,
                hearts = uiState.hearts,
                zenMode = uiState.zenMode,
                onJlptClick = { onToggleJlptSwitcher(true) }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented JLPT Track Selector (Instant N5–N1 switch)
            item(key = "jlpt_quick_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    JLPT_LEVELS.forEach { level ->
                        val selected = level == uiState.currentJlpt
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) colors.skyPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSwitchJlpt(level) }
                        ) {
                            Text(
                                text = level,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Sumi-Indigo "Continue Study" Hero Card
            if (currentLessonPair != null) {
                item(key = "continue_hero") {
                    val (activeUnit, activeLesson) = currentLessonPair
                    val trackProgress = if (totalLessons > 0) completedLessons.toFloat() / totalLessons.toFloat() else 0f
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.2.dp, colors.skyPrimary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartLesson(activeLesson.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.skyContainer
                                        ) {
                                            Text(
                                                text = "JLPT ${uiState.currentJlpt} • $completedLessons/$totalLessons",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.skyPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.matchaContainer,
                                            modifier = Modifier.clickable { onTogglePlacementTest(true) }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Quiz,
                                                    contentDescription = null,
                                                    tint = colors.matchaPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = if (isId) "Tes Level" else "Placement",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.matchaPrimary
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (isId) activeLesson.titleId else activeLesson.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isId) activeUnit.titleId else activeUnit.titleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                FuwaMascot(
                                    mood = MascotMood.HAPPY,
                                    size = 52.dp,
                                    accentColor = colors.skyPrimary
                                )
                            }

                            FuwariProgressBar(
                                progress = trackProgress,
                                fillColor = colors.skyPrimary,
                                trackColor = colors.cardBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "+${activeLesson.xpReward} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.goldPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.skyPrimary
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = if (isId) "Lanjutkan" else "Continue",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section Header
            item(key = "syllabus_header") {
                Text(
                    text = if (isId) "SILABUS BAB JLPT ${uiState.currentJlpt}" else "JLPT ${uiState.currentJlpt} CHAPTER SYLLABUS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textSecondary,
                    letterSpacing = 1.1.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Japanese Chapter Scroll Cards (Clean, Uniform, Non-Duolingo)
            itemsIndexed(
                items = uiState.units,
                key = { _, u -> u.id },
                contentType = { _, _ -> "chapter_card" }
            ) { index, unit ->
                ChapterCard(
                    chapterNumber = index + 1,
                    unit = unit,
                    isIndonesian = isId,
                    onGuidebookClick = { onOpenGuidebook(unit) },
                    onStartLesson = onStartLesson
                )
            }
        }
    }

    // Open-Source Freeze Domination Info Sheet (Calm, Friendly & Paywall-Free)
    if (uiState.showJlptSwitcher) {
        val shieldCount = (uiState.streakDays / 5).coerceIn(0, 3)
        val isActive = shieldCount > 0
        val progressToNext = (uiState.streakDays % 5).let { if (isActive && it == 0) 5 else it }
        ModalBottomSheet(
            onDismissRequest = { onToggleJlptSwitcher(false) },
            containerColor = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isActive) colors.matchaContainer else colors.skyContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = if (isActive) colors.matchaPrimary else colors.skyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isId) "Freeze Domination (Perisai Streak)" else "Freeze Domination (Streak Shield)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (isActive) {
                                if (isId) "Aktif • $shieldCount perisai gratis siap melindungi streakmu" else "Active • $shieldCount free shield(s) gently protecting your streak"
                            } else {
                                if (isId) "Bertahan 5 hari beruntun untuk membuka secara gratis" else "Keep a 5-day streak to unlock 100% free"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isActive) colors.matchaPrimary else colors.textSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isId) "Progres menuju Perisai" else "Shield Progress",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "$progressToNext / 5 ${if (isId) "hari" else "days"}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isActive) colors.matchaPrimary else colors.skyPrimary
                            )
                        }
                        FuwariProgressBar(
                            progress = progressToNext / 5f,
                            fillColor = if (isActive) colors.matchaPrimary else colors.skyPrimary,
                            trackColor = colors.background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        Text(
                            text = if (isId) {
                                "100% Open-Source & Tanpa Paywall: Jika kamu sedang sibuk dan terlewat 1 hari setelah streak ≥ 5 hari, Fuwari otomatis menjaga streakmu tetap aman tanpa stres atau popup mengganggu."
                            } else {
                                "100% Open-Source & Paywall-Free: Once you reach a 5-day streak, Fuwari quietly protects 1 missed day automatically—no gems, no guilt, and no intrusive popups."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Fuwari3DButton(
                    onClick = { onToggleJlptSwitcher(false) },
                    containerColor = colors.skyPrimary,
                    shadowColor = colors.skyShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isId) "MENGERTI" else "GOT IT",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    // Unit Guidebook Sheet
    val guidebook = uiState.guidebookUnit
    if (guidebook != null) {
        ModalBottomSheet(
            onDismissRequest = { onOpenGuidebook(null) },
            containerColor = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isId) guidebook.titleId else guidebook.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.skyPrimary
                )
                Spacer(Modifier.height(12.dp))
                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isId) guidebook.guidebookId else guidebook.guidebookEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (uiState.showPlacementTest) {
        PlacementTestModal(
            questions = uiState.placementQuestions,
            isIndonesian = isId,
            onDismiss = { onTogglePlacementTest(false) },
            onComplete = onSubmitPlacementTest
        )
    }
}

@Composable
private fun ChapterCard(
    chapterNumber: Int,
    unit: UnitItem,
    isIndonesian: Boolean,
    onGuidebookClick: () -> Unit,
    onStartLesson: (String) -> Unit
) {
    val colors = FuwariTheme.colors
    val accent = remember(unit.bannerColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(unit.bannerColorHex)) }
            .getOrDefault(colors.skyPrimary)
    }
    val doneCount = remember(unit.lessons) {
        unit.lessons.count { it.status == LessonNodeStatus.COMPLETED || it.status == LessonNodeStatus.LEGENDARY }
    }
    val chapterProgress = if (unit.lessons.isNotEmpty()) doneCount.toFloat() / unit.lessons.size.toFloat() else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Chapter Header with Japanese Stamp (第N章) & Guidebook Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Japanese Chapter Stamp Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "第${chapterNumber}章",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    val rawTitle = if (isIndonesian) unit.titleId else unit.titleEn
                    val cleanTitle = rawTitle.substringAfter(": ", rawTitle)
                    Text(
                        text = cleanTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isIndonesian) unit.descriptionId else unit.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onGuidebookClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Guidebook",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Slim Chapter Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FuwariProgressBar(
                    progress = chapterProgress,
                    fillColor = accent,
                    trackColor = colors.background,
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                )
                Text(
                    text = "$doneCount/${unit.lessons.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = colors.cardBorder)

            // Uniform Vertical Lesson Rows
            unit.lessons.forEachIndexed { idx, lesson ->
                ChapterLessonRow(
                    index = idx + 1,
                    lesson = lesson,
                    isIndonesian = isIndonesian,
                    accentColor = accent,
                    onClick = {
                        if (lesson.status != LessonNodeStatus.LOCKED) {
                            onStartLesson(lesson.id)
                        }
                    }
                )
                if (idx < unit.lessons.lastIndex) {
                    HorizontalDivider(
                        color = colors.cardBorder,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterLessonRow(
    index: Int,
    lesson: LessonNode,
    isIndonesian: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isLocked = lesson.status == LessonNodeStatus.LOCKED
    val isCurrent = lesson.status == LessonNodeStatus.CURRENT

    val badgeBg = when (lesson.status) {
        LessonNodeStatus.CURRENT -> accentColor
        LessonNodeStatus.COMPLETED -> colors.matchaContainer
        LessonNodeStatus.LEGENDARY -> colors.goldPrimary.copy(alpha = 0.2f)
        LessonNodeStatus.LOCKED -> colors.background
    }
    val badgeTint = when (lesson.status) {
        LessonNodeStatus.CURRENT -> Color.White
        LessonNodeStatus.COMPLETED -> colors.matchaPrimary
        LessonNodeStatus.LEGENDARY -> colors.goldPrimary
        LessonNodeStatus.LOCKED -> colors.textSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLocked, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Uniform Status Circle
        Surface(
            shape = CircleShape,
            color = badgeBg,
            border = if (isLocked) BorderStroke(1.dp, colors.cardBorder) else null,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                when (lesson.status) {
                    LessonNodeStatus.COMPLETED -> Icon(Icons.Rounded.Check, contentDescription = null, tint = badgeTint, modifier = Modifier.size(18.dp))
                    LessonNodeStatus.LEGENDARY -> Icon(Icons.Rounded.Star, contentDescription = null, tint = badgeTint, modifier = Modifier.size(18.dp))
                    LessonNodeStatus.LOCKED -> Icon(Icons.Rounded.Lock, contentDescription = null, tint = badgeTint, modifier = Modifier.size(15.dp))
                    LessonNodeStatus.CURRENT -> Text(
                        text = String.format("%02d", index),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeTint
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isIndonesian) lesson.titleId else lesson.titleEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (isLocked) colors.textSecondary else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+${lesson.xpReward} XP",
                style = MaterialTheme.typography.labelSmall,
                color = if (lesson.status == LessonNodeStatus.LEGENDARY) colors.goldPrimary else colors.textSecondary
            )
        }

        Spacer(Modifier.width(8.dp))

        if (isCurrent) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor
            ) {
                Text(
                    text = if (isIndonesian) "MULAI" else "START",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else if (!isLocked) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Start Lesson",
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
