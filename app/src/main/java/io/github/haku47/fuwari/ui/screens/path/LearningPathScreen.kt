package io.github.haku47.fuwari.ui.screens.path

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.domain.model.LessonNode
import io.github.haku47.fuwari.domain.model.LessonNodeStatus
import io.github.haku47.fuwari.domain.model.UnitItem
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariTopStatsBar
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlin.math.sin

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
            contentPadding = PaddingValues(bottom = 100.dp, start = 16.dp, end = 16.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(
                items = uiState.units,
                key = { it.id },
                contentType = { "unit_section" }
            ) { unit ->
                UnitSection(
                    unit = unit,
                    isIndonesian = uiState.isIndonesian,
                    onGuidebookClick = { onOpenGuidebook(unit) },
                    onStartLesson = onStartLesson
                )
            }
        }
    }

    // JLPT N5-N1 Free Switcher Sheet
    if (uiState.showJlptSwitcher) {
        ModalBottomSheet(
            onDismissRequest = { onToggleJlptSwitcher(false) },
            containerColor = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (uiState.isIndonesian) "Pilih Level JLPT (100% Gratis)" else "Choose JLPT Track (100% Free)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (uiState.isIndonesian) {
                        "Semua level N5–N1 terbuka penuh secara gratis, tanpa paywall atau iklan."
                    } else {
                        "All N5–N1 levels are unlocked 100% free—no paywalls or ads."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(16.dp))

                JLPT_LEVELS.forEach { level ->
                    val selected = level == uiState.currentJlpt
                    Fuwari3DButton(
                        onClick = { onSwitchJlpt(level) },
                        containerColor = if (selected) colors.skyPrimary else colors.surfaceCard,
                        shadowColor = if (selected) colors.skyShadow else colors.cardBorder,
                        borderColor = if (selected) null else colors.cardBorder,
                        contentColor = if (selected) Color.White else colors.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "JLPT $level",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Fuwari3DButton(
                    onClick = { onTogglePlacementTest(true) },
                    containerColor = colors.matchaPrimary,
                    shadowColor = colors.matchaShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.isIndonesian) "Ikuti Tes Penempatan (10 Soal)" else "Take Placement Test (10 Qs)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(Modifier.height(24.dp))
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
                    text = if (uiState.isIndonesian) guidebook.titleId else guidebook.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.skyPrimary
                )
                Spacer(Modifier.height(12.dp))
                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (uiState.isIndonesian) guidebook.guidebookId else guidebook.guidebookEn,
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
            isIndonesian = uiState.isIndonesian,
            onDismiss = { onTogglePlacementTest(false) },
            onComplete = onSubmitPlacementTest
        )
    }
}

@Composable
private fun UnitSection(
    unit: UnitItem,
    isIndonesian: Boolean,
    onGuidebookClick: () -> Unit,
    onStartLesson: (String) -> Unit
) {
    val colors = FuwariTheme.colors
    val bannerColor = remember(unit.bannerColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(unit.bannerColorHex)) }
            .getOrDefault(colors.skyPrimary)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Unit Banner
        Fuwari3DCard(
            containerColor = bannerColor,
            borderColor = bannerColor,
            shadowColor = bannerColor.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isIndonesian) unit.titleId else unit.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isIndonesian) unit.descriptionId else unit.descriptionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                ) {
                    IconButton(onClick = onGuidebookClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Guidebook",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Winding Sine-Wave Lesson Nodes
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                unit.lessons.forEachIndexed { idx, lesson ->
                    val waveOffsetDp = remember(idx) { (sin(idx * 1.15) * 58.0).dp }
                    LessonNodeBubble(
                        lesson = lesson,
                        isIndonesian = isIndonesian,
                        accentColor = bannerColor,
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

            if (unit.lessons.size >= 2) {
                FuwaMascot(
                    mood = MascotMood.HAPPY,
                    size = 84.dp,
                    accentColor = bannerColor,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun LessonNodeBubble(
    lesson: LessonNode,
    isIndonesian: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "CurrentNodePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NodePulseScale"
    )

    val (bgColor, shadowColor, icon) = when (lesson.status) {
        LessonNodeStatus.CURRENT -> Triple(accentColor, accentColor.copy(alpha = 0.7f), Icons.Rounded.PlayArrow)
        LessonNodeStatus.COMPLETED -> Triple(colors.matchaPrimary, colors.matchaShadow, Icons.Rounded.Check)
        LessonNodeStatus.LEGENDARY -> Triple(colors.goldPrimary, colors.goldShadow, Icons.Rounded.Star)
        LessonNodeStatus.LOCKED -> Triple(colors.cardBorder, colors.textSecondary.copy(alpha = 0.35f), Icons.Rounded.Lock)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (lesson.status == LessonNodeStatus.CURRENT) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor,
                shadowElevation = 2.dp,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = if (isIndonesian) "MULAI" else "START",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer {
                    if (lesson.status == LessonNodeStatus.CURRENT) {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                }
        ) {
            Surface(
                shape = CircleShape,
                color = shadowColor,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer { translationY = 5.dp.toPx() }
            ) {}

            Surface(
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier
                    .size(72.dp)
                    .clickable(enabled = lesson.status != LessonNodeStatus.LOCKED, onClick = onClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = lesson.titleEn,
                        tint = if (lesson.status == LessonNodeStatus.LOCKED) colors.textSecondary else Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = if (isIndonesian) lesson.titleId else lesson.titleEn,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (lesson.status == LessonNodeStatus.CURRENT) FontWeight.Bold else FontWeight.Medium,
            color = if (lesson.status == LessonNodeStatus.LOCKED) colors.textSecondary else colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.width(130.dp)
        )
    }
}
