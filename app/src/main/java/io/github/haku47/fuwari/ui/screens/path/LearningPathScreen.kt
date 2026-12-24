package io.github.haku47.fuwari.ui.screens.path

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.LearningCourse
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
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.sin

private val JLPT_LEVELS = listOf("N5", "N4", "N3", "N2", "N1")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPathScreen(
    uiState: LearningPathUiState,
    onSwitchCourse: (LearningCourse) -> Unit = {},
    onToggleCourseSwitcher: (Boolean) -> Unit = {},
    onSwitchJlpt: (String) -> Unit,
    onToggleJlptSwitcher: (Boolean) -> Unit,
    onOpenGuidebook: (UnitItem?) -> Unit,
    onTogglePlacementTest: (Boolean) -> Unit,
    onSubmitPlacementTest: (Map<String, String>) -> Unit,
    onStartLesson: (String) -> Unit,
    onOpenCourseCatalog: () -> Unit = {},
    onOpenDojoShop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val completedCourseLessons = remember(uiState.units) {
        uiState.units.sumOf { unit -> unit.lessons.count { it.status == LessonNodeStatus.COMPLETED } }
    }
    val totalCourseLessons = remember(uiState.units) {
        uiState.units.sumOf { it.lessons.size }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        containerColor = colors.background,
        topBar = {
            FuwariTopStatsBar(
                currentJlpt = uiState.currentJlpt,
                streakDays = uiState.streakDays,
                totalXp = uiState.totalXp,
                hearts = uiState.hearts,
                zenMode = uiState.zenMode,
                onJlptClick = {
                    if (uiState.showCourseSwitcher) onToggleCourseSwitcher(false)
                    onToggleJlptSwitcher(true)
                },
                activeCourse = uiState.activeCourse,
                onCourseClick = { onToggleCourseSwitcher(!uiState.showCourseSwitcher) },
                onXpClick = {
                    if (uiState.showCourseSwitcher) onToggleCourseSwitcher(false)
                    onOpenDojoShop()
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
            // Dynamic Course Track Bar (N5–N1 for JP | A1–B1 for EN | Ngoko/Krama/Aksara for JV)
            item(key = "jlpt_quick_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        uiState.activeCourse.tracks.forEach { (trackId, label) ->
                            val selected = trackId == uiState.currentJlpt
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) colors.skyPrimary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSwitchJlpt(trackId) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                        }
                    }
                    if (uiState.activeCourse.isJapaneseTrack) {
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = colors.matchaContainer,
                            border = BorderStroke(1.dp, colors.matchaPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.clickable { onTogglePlacementTest(true) }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = "Placement Test",
                                tint = colors.matchaPrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(19.dp)
                            )
                        }
                    }
                }
            }

            // Japanese Garden Stepping-Stone (Tobi-ishi 飛び石) Zig-Zag Units
            itemsIndexed(
                items = uiState.units,
                key = { _, u -> u.id },
                contentType = { _, _ -> "tobiishi_unit" }
            ) { index, unit ->
                TobiIshiUnitSection(
                    chapterNumber = index + 1,
                    activeCourse = uiState.activeCourse,
                    jlptLevel = uiState.currentJlpt,
                    unit = unit,
                    isIndonesian = isId,
                    onGuidebookClick = { onOpenGuidebook(unit) },
                    onStartLesson = onStartLesson
                )
            }
        }

            // Slide-Down Top Course Switcher Overlay (directly under FuwariTopStatsBar)
            TopCourseDropdownOverlay(
                visible = uiState.showCourseSwitcher,
                activeCourse = uiState.activeCourse,
                completedLessons = completedCourseLessons,
                totalLessons = totalCourseLessons,
                isIndonesian = isId,
                onSelectCourse = { course ->
                    onSwitchCourse(course)
                    onToggleCourseSwitcher(false)
                },
                onOpenCatalog = {
                    onToggleCourseSwitcher(false)
                    onOpenCourseCatalog()
                },
                onDismiss = { onToggleCourseSwitcher(false) }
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
private fun TobiIshiUnitSection(
    chapterNumber: Int,
    activeCourse: LearningCourse,
    jlptLevel: String,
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
    val rawTitle = if (isIndonesian) unit.titleId else unit.titleEn
    val cleanTitle = rawTitle.substringAfter(": ", rawTitle)
    val trackBadge = activeCourse.tracks.firstOrNull { it.first == jlptLevel }?.second ?: jlptLevel
    val headerEyebrow = when (activeCourse) {
        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> "第${chapterNumber}章 • $trackBadge UNIT $chapterNumber"
        LearningCourse.ENGLISH -> "CEFR $trackBadge • UNIT $chapterNumber"
        LearningCourse.JAVANESE -> "BAB $chapterNumber • ${trackBadge.uppercase()}"
        LearningCourse.KOREAN -> "제${chapterNumber}과 • ${trackBadge.uppercase()}"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Sumi-Indigo Chapter Header Banner (Split Guidebook Compartment)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceCard,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerEyebrow,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        letterSpacing = 0.9.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = cleanTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                VerticalDivider(
                    modifier = Modifier.height(34.dp),
                    color = accent.copy(alpha = 0.35f)
                )
                IconButton(onClick = onGuidebookClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Guidebook",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Distinct Japanese Tobi-ishi (飛び石) Zig-Zag Rounded-Square Stepping Stones
        Box(modifier = Modifier.fillMaxWidth()) {
            // Consistent Expressive Fuwa Mascot reacting to each chapter's status
            if (unit.lessons.size >= 2) {
                val mascotOnLeft = chapterNumber % 2 == 1
                val hasCurrent = unit.lessons.any { it.status == LessonNodeStatus.CURRENT }
                val allCompleted = unit.lessons.all { it.status == LessonNodeStatus.COMPLETED || it.status == LessonNodeStatus.LEGENDARY }
                val chapterMood = when {
                    allCompleted -> MascotMood.PROUD
                    hasCurrent -> MascotMood.EXCITED
                    else -> listOf(
                        MascotMood.HAPPY,
                        MascotMood.THINKING,
                        MascotMood.LOVE,
                        MascotMood.SLEEPY,
                        MascotMood.CHEERING
                    )[(chapterNumber - 1) % 5]
                }
                FuwaMascot(
                    mood = chapterMood,
                    size = 66.dp,
                    accentColor = accent,
                    modifier = Modifier
                        .align(if (mascotOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(horizontal = 14.dp)
                        .alpha(0.92f)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                unit.lessons.forEachIndexed { idx, lesson ->
                    val direction = if (chapterNumber % 2 == 1) 1.0 else -1.0
                    val waveOffsetDp = remember(idx, chapterNumber) {
                        (sin(idx * 1.25 + 0.4) * 54.0 * direction).dp
                    }
                    TobiIshiStoneNode(
                        index = idx,
                        lesson = lesson,
                        isIndonesian = isIndonesian,
                        accentColor = accent,
                        onClick = {
                            if (lesson.status != LessonNodeStatus.LOCKED) {
                                onStartLesson(lesson.id)
                            }
                        },
                        modifier = Modifier.graphicsLayer {
                            translationX = waveOffsetDp.toPx()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TobiIshiStoneNode(
    index: Int,
    lesson: LessonNode,
    isIndonesian: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isCurrent = lesson.status == LessonNodeStatus.CURRENT
    val isLocked = lesson.status == LessonNodeStatus.LOCKED

    val infiniteTransition = rememberInfiniteTransition(label = "TobiIshiPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StonePulse"
    )

    val (bgColor, shadowColor, icon) = when (lesson.status) {
        LessonNodeStatus.CURRENT -> Triple(
            accentColor,
            accentColor.copy(alpha = 0.55f),
            when (index % 3) {
                0 -> Icons.Rounded.PlayArrow
                1 -> Icons.Rounded.Brush
                else -> Icons.Rounded.Headphones
            }
        )
        LessonNodeStatus.COMPLETED -> Triple(colors.matchaPrimary, colors.matchaShadow, Icons.Rounded.Check)
        LessonNodeStatus.LEGENDARY -> Triple(colors.goldPrimary, colors.goldShadow, Icons.Rounded.Star)
        LessonNodeStatus.LOCKED -> Triple(colors.surfaceCard, colors.cardBorder, Icons.Rounded.Lock)
    }

    val stoneShape = RoundedCornerShape(22.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (isCurrent) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.2.dp, accentColor),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = if (isIndonesian) "MULAI" else "START",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                if (isCurrent) {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
            }
        ) {
            // Outer Orbital Halo for Current Stone (Distinct Japanese Hanko Frame)
            if (isCurrent) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(2.2.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.size(82.dp)
                ) {}
            }

            // 3D Stone Shadow Base
            Surface(
                shape = stoneShape,
                color = shadowColor,
                modifier = Modifier
                    .size(66.dp)
                    .graphicsLayer { translationY = 5.dp.toPx() }
            ) {}

            // Tobi-ishi Rounded-Square Stone Face
            Surface(
                shape = stoneShape,
                color = bgColor,
                border = if (isLocked) BorderStroke(1.2.dp, colors.cardBorder) else null,
                modifier = Modifier
                    .size(66.dp)
                    .clickable(enabled = !isLocked, onClick = onClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = lesson.titleEn,
                        tint = if (isLocked) colors.textSecondary else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        Text(
            text = if (isIndonesian) lesson.titleId else lesson.titleEn,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isLocked) colors.textSecondary else colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(124.dp)
        )
    }
}
