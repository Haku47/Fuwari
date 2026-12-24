package io.github.haku47.fuwari.ui.screens.path

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun TopCourseDropdownOverlay(
    visible: Boolean,
    activeCourse: LearningCourse,
    completedLessons: Int,
    totalLessons: Int,
    isIndonesian: Boolean,
    onSelectCourse: (LearningCourse) -> Unit,
    onOpenCatalog: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val safeTotal = totalLessons.coerceAtLeast(1)
    val courseScore = ((completedLessons * 100) / safeTotal).coerceIn(1, 100)
    val nextScore = (courseScore + 1).coerceAtMost(100)
    val progressFraction = ((completedLessons.toFloat() / safeTotal.toFloat()).coerceIn(0.08f, 1f))

    Box(modifier = modifier.fillMaxSize()) {
        // Dimmed backdrop over the learning path
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        // Slide-down dropdown panel directly under TopStatsBar
        AnimatedVisibility(
            visible = visible,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 6.dp, bottom = 20.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                    Spacer(Modifier.height(14.dp))

                    // 1. Horizontal Enrolled Courses Flag Row + "+ Courses" Tile
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        items(LearningCourse.entries, key = { it.name }) { course ->
                            val isSelected = course == activeCourse
                            CourseFlagTile(
                                course = course,
                                isSelected = isSelected,
                                isIndonesian = isIndonesian,
                                onClick = { onSelectCourse(course) }
                            )
                        }

                        item(key = "add_course_tile") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenCatalog)
                                    .padding(vertical = 2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(2.dp, colors.cardBorder),
                                    modifier = Modifier.size(width = 64.dp, height = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "All Courses",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(7.dp))
                                Text(
                                    text = if (isIndonesian) "Kursus" else "Courses",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 2. Course Fluency Score Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.background,
                        border = BorderStroke(1.5.dp, colors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "$courseScore",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(colors.cardBorder.copy(alpha = 0.7f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressFraction)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(colors.matchaPrimary)
                                    )
                                }
                                Text(
                                    text = "$nextScore",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textSecondary
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            val courseTitle = if (isIndonesian) activeCourse.titleId else activeCourse.titleEn
                            Text(
                                text = if (isIndonesian) {
                                    "Skor $courseTitle-mu $courseScore ($completedLessons/$safeTotal pelajaran)"
                                } else {
                                    "Your $courseTitle score is $courseScore ($completedLessons/$safeTotal lessons)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = if (isIndonesian) "JELAJAHI SEMUA KURSUS" else "EXPLORE ALL COURSES",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.skyPrimary,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenCatalog)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 3. Offline Specialty Tracks ("Kursus Baru" style — 100% real Fuwari tracks)
                    Text(
                        text = if (isIndonesian) "Jalur Spesial Offline" else "Offline Specialty Tracks",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SpecialtyTrackTile(
                            label = if (isIndonesian) "Kanji & JLPT" else "Kanji & JLPT",
                            icon = Icons.Rounded.Translate,
                            bgColor = Color(0xFF38BDF8),
                            badgeText = null,
                            onClick = { onSelectCourse(LearningCourse.JAPANESE) }
                        )
                        SpecialtyTrackTile(
                            label = if (isIndonesian) "English Lab" else "English Lab",
                            icon = Icons.Rounded.RecordVoiceOver,
                            bgColor = Color(0xFFA78BFA),
                            badgeText = null,
                            onClick = { onSelectCourse(LearningCourse.ENGLISH) }
                        )
                        SpecialtyTrackTile(
                            label = if (isIndonesian) "Aksara Jawa" else "Aksara Jawa",
                            icon = Icons.Rounded.AutoStories,
                            bgColor = Color(0xFF10B981),
                            badgeText = if (isIndonesian) "BARU" else "NEW",
                            onClick = { onSelectCourse(LearningCourse.JAVANESE) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseFlagTile(
    course: LearningCourse,
    isSelected: Boolean,
    isIndonesian: Boolean,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    val mainFlagRes = when (course) {
        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> R.drawable.ic_flag_jp
        LearningCourse.ENGLISH -> R.drawable.ic_flag_en
        LearningCourse.JAVANESE -> R.drawable.ic_flag_jv
        LearningCourse.KOREAN -> R.drawable.ic_flag_kr
    }
    // Small corner sub-flag shows the source/base language
    val baseFlagRes = when (course) {
        LearningCourse.JAPANESE -> R.drawable.ic_flag_en
        LearningCourse.JAPANESE_ID, LearningCourse.ENGLISH, LearningCourse.JAVANESE, LearningCourse.KOREAN -> R.drawable.ic_flag_id
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(modifier = Modifier.size(width = 68.dp, height = 52.dp)) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = colors.background,
                border = BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) colors.skyPrimary else colors.cardBorder
                ),
                modifier = Modifier
                    .size(width = 64.dp, height = 46.dp)
                    .align(Alignment.TopStart)
            ) {
                Image(
                    painter = painterResource(id = mainFlagRes),
                    contentDescription = course.titleEn,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            // Corner base-language mini flag
            Surface(
                shape = RoundedCornerShape(5.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.5.dp, colors.surfaceCard),
                modifier = Modifier
                    .size(width = 24.dp, height = 18.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp)
            ) {
                Image(
                    painter = painterResource(id = baseFlagRes),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = when (course) {
                LearningCourse.JAPANESE -> "Japanese"
                LearningCourse.JAPANESE_ID -> if (isIndonesian) "Jepang (ID)" else "Japanese (ID)"
                LearningCourse.ENGLISH -> if (isIndonesian) "Inggris" else "English"
                LearningCourse.JAVANESE -> if (isIndonesian) "Jawa" else "Javanese"
                LearningCourse.KOREAN -> if (isIndonesian) "Korea" else "Korean"
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (isSelected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpecialtyTrackTile(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    badgeText: String?,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(modifier = Modifier.size(width = 68.dp, height = 56.dp)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bgColor,
                modifier = Modifier
                    .size(width = 60.dp, height = 50.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = colors.coralPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CourseCatalogFullScreenDialog(
    activeCourse: LearningCourse,
    isIndonesian: Boolean,
    onConfirmCourse: (LearningCourse) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = FuwariTheme.colors
    var pendingCourse by remember(activeCourse) { mutableStateOf(activeCourse) }
    var expandIndonesianTracks by remember { mutableStateOf(true) }
    var expandGlobalTracks by remember { mutableStateOf(true) }

    BackHandler(onBack = onDismiss)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.matchaPrimary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.matchaPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = if (isIndonesian) "100% OFFLINE & GRATIS" else "100% OFFLINE & FREE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.matchaPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Button(
                                onClick = { onConfirmCourse(pendingCourse) },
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
                                    text = if (isIndonesian) "LANJUTKAN" else "CONTINUE",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                    // Fuwari Cloud Mascot + Speech Bubble
                    item(key = "mascot_prompt") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.skyContainer.copy(alpha = 0.35f),
                                border = BorderStroke(2.dp, colors.skyPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.size(68.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = "Fuwari Cloud",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceCard,
                                border = BorderStroke(1.5.dp, colors.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isIndonesian) {
                                        "Apa yang ingin kamu pelajari hari ini?"
                                    } else {
                                        "What would you like to learn today?"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    // Section 1: For Indonesian Speakers
                    item(key = "sec_id_header") {
                        CatalogSectionHeader(
                            title = if (isIndonesian) "Untuk penutur bahasa Indonesia" else "For Indonesian speakers",
                            expanded = expandIndonesianTracks,
                            onToggle = { expandIndonesianTracks = !expandIndonesianTracks }
                        )
                    }

                    if (expandIndonesianTracks) {
                        item(key = "cat_jp_id") {
                            CatalogCourseRow(
                                course = LearningCourse.JAPANESE_ID,
                                flagRes = R.drawable.ic_flag_jp,
                                title = if (isIndonesian) "Bahasa Jepang (dari Indonesia)" else "Japanese (from Indonesian)",
                                subtitle = if (isIndonesian) {
                                    "JLPT N5–N1 • 47 Unit • 871 Soal • 6.669 Kanji & Goresan"
                                } else {
                                    "JLPT N5–N1 • 47 Units • 871 Exercises • Indonesian Guide"
                                },
                                badgeText = "ID",
                                selected = pendingCourse == LearningCourse.JAPANESE_ID,
                                onClick = { pendingCourse = LearningCourse.JAPANESE_ID }
                            )
                        }
                        item(key = "cat_en") {
                            CatalogCourseRow(
                                course = LearningCourse.ENGLISH,
                                flagRes = R.drawable.ic_flag_en,
                                title = if (isIndonesian) "Bahasa Inggris" else "English (from Indonesian)",
                                subtitle = if (isIndonesian) {
                                    "CEFR A1–B1 • 27 Unit • 486 Soal • Phonetics Lab"
                                } else {
                                    "CEFR A1–B1 • 27 Units • 486 Exercises • Phonetics Lab"
                                },
                                badgeText = null,
                                selected = pendingCourse == LearningCourse.ENGLISH,
                                onClick = { pendingCourse = LearningCourse.ENGLISH }
                            )
                        }
                        item(key = "cat_jv") {
                            CatalogCourseRow(
                                course = LearningCourse.JAVANESE,
                                flagRes = R.drawable.ic_flag_jv,
                                title = if (isIndonesian) "Bahasa Jawa" else "Javanese (from Indonesian)",
                                subtitle = if (isIndonesian) {
                                    "Ngoko, Krama & Aksara • 27 Unit • 486 Soal"
                                } else {
                                    "Ngoko, Krama & Aksara • 27 Units • 486 Exercises"
                                },
                                badgeText = null,
                                selected = pendingCourse == LearningCourse.JAVANESE,
                                onClick = { pendingCourse = LearningCourse.JAVANESE }
                            )
                        }
                        item(key = "cat_kr") {
                            CatalogCourseRow(
                                course = LearningCourse.KOREAN,
                                flagRes = R.drawable.ic_flag_kr,
                                title = if (isIndonesian) "Bahasa Korea" else "Korean (from Indonesian)",
                                subtitle = if (isIndonesian) {
                                    "Hangul, TOPIK I & II • 27 Unit • 486 Soal • Lab Hangul"
                                } else {
                                    "Hangul, TOPIK I & II • 27 Units • 486 Exercises • Hangul Lab"
                                },
                                badgeText = if (isIndonesian) "BARU" else "NEW",
                                selected = pendingCourse == LearningCourse.KOREAN,
                                onClick = { pendingCourse = LearningCourse.KOREAN }
                            )
                        }
                    }

                    // Section 2: For English Speakers (100% English — Zero Indonesian)
                    item(key = "sec_global_header") {
                        Spacer(Modifier.height(4.dp))
                        CatalogSectionHeader(
                            title = if (isIndonesian) "Untuk penutur bahasa Inggris" else "For English speakers",
                            expanded = expandGlobalTracks,
                            onToggle = { expandGlobalTracks = !expandGlobalTracks }
                        )
                    }

                    if (expandGlobalTracks) {
                        item(key = "cat_jp") {
                            CatalogCourseRow(
                                course = LearningCourse.JAPANESE,
                                flagRes = R.drawable.ic_flag_jp,
                                title = "Japanese (from English)",
                                subtitle = "JLPT N5–N1 • 47 Units • 871 Exercises • 100% English",
                                badgeText = "FLAGSHIP",
                                selected = pendingCourse == LearningCourse.JAPANESE,
                                onClick = { pendingCourse = LearningCourse.JAPANESE }
                            )
                        }
                    }
                }
            }
        }

@Composable
private fun CatalogSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val colors = FuwariTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

@Composable
private fun CatalogCourseRow(
    course: LearningCourse,
    flagRes: Int,
    title: String,
    subtitle: String,
    badgeText: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.skyContainer.copy(alpha = 0.28f) else colors.surfaceCard,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.5.dp,
            color = if (selected) colors.skyPrimary else colors.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = flagRes),
                contentDescription = course.titleEn,
                modifier = Modifier
                    .size(width = 40.dp, height = 28.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    if (badgeText != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (badgeText == "FLAGSHIP") colors.skyPrimary.copy(alpha = 0.18f) else colors.matchaPrimary.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (badgeText == "FLAGSHIP") colors.skyPrimary else colors.matchaPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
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
