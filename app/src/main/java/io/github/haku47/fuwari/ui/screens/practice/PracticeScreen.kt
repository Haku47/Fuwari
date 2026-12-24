package io.github.haku47.fuwari.ui.screens.practice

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.FuwariStrokeCanvas
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private val SESSION_FILTERS = listOf("ALL", "MISTAKES", "N5", "N4", "N3", "N2", "N1")
private val TTS_SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f)

@Composable
fun PracticeScreen(
    uiState: PracticeUiState,
    availableKanji: List<KanjiItem>,
    onStartFreeHeartRefill: () -> Unit,
    onStartCalligraphyDrill: (List<KanjiItem>) -> Unit,
    onCloseCalligraphyDrill: () -> Unit,
    onDismissMistake: (Long) -> Unit,
    onSelectSessionFilter: (String) -> Unit = {},
    onSelectTtsSpeed: (Float) -> Unit = {},
    onStartListeningDrill: (List<KanjiItem>) -> Unit = {},
    onSpeakListeningPrompt: (Boolean) -> Unit = {},
    onSubmitListeningAnswer: (String) -> Unit = {},
    onNextListeningQuestion: (List<KanjiItem>) -> Unit = {},
    onCloseListeningDrill: () -> Unit = {},
    onOpenCustomDecks: () -> Unit = {},
    onOpenJftSsw: () -> Unit = {},
    onOpenStories: () -> Unit = {},
    onOpenBunpou: () -> Unit = {},
    onOpenMiniMoshi: () -> Unit = {},
    onOpenDictionary: () -> Unit = {},
    onOpenConjugation: () -> Unit = {},
    onOpenKeigoLab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(
                color = colors.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = when (uiState.activeCourse) {
                                    LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> if (isId) "Dojo Latihan" else "Practice Dojo"
                                    LearningCourse.ENGLISH -> if (isId) "Dojo Bahasa Inggris" else "English Practice Dojo"
                                    LearningCourse.JAVANESE -> if (isId) "Dojo Basa Jawa" else "Javanese Practice Dojo"
                                    LearningCourse.KOREAN -> if (isId) "Dojo Bahasa Korea" else "Korean Practice Dojo"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = when (uiState.activeCourse) {
                                    LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> if (isId) "Asah Kanji, goresan & evaluasi diri" else "Sharpen Kanji, strokes & self-review"
                                    LearningCourse.ENGLISH -> if (isId) "Latih kosakata A1–B1, dek pribadi & evaluasi" else "Sharpen A1–B1 vocabulary, decks & review"
                                    LearningCourse.JAVANESE -> if (isId) "Asah Ngoko, Krama Inggil & Aksara Jawa" else "Sharpen Ngoko, Krama & Javanese Script"
                                    LearningCourse.KOREAN -> if (isId) "Asah Hangul, TOPIK I–II & dek pribadi" else "Sharpen Hangul, TOPIK I–II & decks"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        FuwaMascot(
                            mood = MascotMood.CHEERING,
                            size = 44.dp,
                            accentColor = colors.skyPrimary
                        )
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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Session Filter & TTS Speed Controls (Adapts to Active Course: JP / EN / JV)
            item(key = "session_filters") {
                val courseFilters = when (uiState.activeCourse) {
                    LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> SESSION_FILTERS
                    LearningCourse.ENGLISH -> listOf("ALL", "MISTAKES", "EN_A1", "EN_A2", "EN_B1")
                    LearningCourse.JAVANESE -> listOf("ALL", "MISTAKES", "JV_NGOKO", "JV_KRAMA", "JV_AKSARA")
                    LearningCourse.KOREAN -> listOf("ALL", "MISTAKES", "KO_HANGUL", "KO_TOPIK1", "KO_TOPIK2")
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(courseFilters) { filter ->
                            val selected = uiState.sessionFilter == filter
                            val label = when (filter) {
                                "ALL" -> if (isId) "Semua" else "All"
                                "MISTAKES" -> if (isId) "Evaluasi" else "Mistakes"
                                "EN_A1" -> "A1"
                                "EN_A2" -> "A2"
                                "EN_B1" -> "B1"
                                "JV_NGOKO" -> "Ngoko"
                                "JV_KRAMA" -> "Krama"
                                "JV_AKSARA" -> "Aksara"
                                "KO_HANGUL" -> "Hangul"
                                "KO_TOPIK1" -> "TOPIK I"
                                "KO_TOPIK2" -> "TOPIK II"
                                else -> filter
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) colors.skyPrimary else colors.surfaceCard,
                                border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                modifier = Modifier.clickable { onSelectSessionFilter(filter) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (!uiState.deafFriendlyMode && uiState.activeCourse.isJapaneseTrack) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = colors.skyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isId) "Kecepatan TTS" else "TTS Speed",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TTS_SPEED_OPTIONS.forEach { speed ->
                                        val selected = kotlin.math.abs(uiState.ttsSpeed - speed) < 0.05f
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) colors.skyPrimary else colors.background,
                                            border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                            modifier = Modifier.clickable { onSelectTtsSpeed(speed) }
                                        ) {
                                            Text(
                                                text = "${speed}x",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else colors.textSecondary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2-Column Japanese Study Desk Actions
            item(key = "dojo_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId) "SESI LATIHAN CEPAT" else "QUICK DRILL SESSIONS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textSecondary,
                        letterSpacing = 1.1.sp
                    )
                    if (uiState.activeCourse.isJapaneseTrack) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.Favorite,
                                title = if (isId) "Isi Nyawa" else "Heart Refill",
                                subtitle = if (isId) "5 soal kilat gratis" else "5 quick free drills",
                                actionLabel = if (isId) "Mulai" else "Start",
                                accent = colors.coralPrimary,
                                accentContainer = colors.coralContainer,
                                enabled = true,
                                onClick = onStartFreeHeartRefill,
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.Rounded.Brush,
                                title = if (isId) "Kanvas Goresan" else "Stroke Dojo",
                                subtitle = if (isId) "${availableKanji.size} karakter siap" else "${availableKanji.size} chars ready",
                                actionLabel = if (isId) "Tulis" else "Write",
                                accent = colors.skyPrimary,
                                accentContainer = colors.skyContainer,
                                enabled = availableKanji.isNotEmpty(),
                                onClick = { onStartCalligraphyDrill(availableKanji) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = if (uiState.deafFriendlyMode) Icons.Rounded.Visibility else Icons.Rounded.Headphones,
                                title = if (uiState.deafFriendlyMode) {
                                    if (isId) "Kuis Visual" else "Visual Drill"
                                } else {
                                    if (isId) "Listening / Dikte" else "Listening Drill"
                                },
                                subtitle = if (uiState.deafFriendlyMode) {
                                    if (isId) "Tebak Kanji dari bacaan" else "Match Kanji by reading"
                                } else {
                                    if (isId) "Audio TTS & tebak arti" else "TTS audio & meaning"
                                },
                                actionLabel = if (isId) "Mulai" else "Drill",
                                accent = colors.matchaPrimary,
                                accentContainer = colors.matchaContainer,
                                enabled = availableKanji.size >= 4,
                                onClick = { onStartListeningDrill(availableKanji) },
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.Rounded.Style,
                                title = if (isId) "Dek Pribadi" else "Custom Decks",
                                subtitle = if (isId) "Flip-card & impor Anki" else "Flip-cards & Anki CSV",
                                actionLabel = if (isId) "Buka" else "Open",
                                accent = colors.goldPrimary,
                                accentContainer = colors.goldPrimary.copy(alpha = 0.16f),
                                enabled = true,
                                onClick = onOpenCustomDecks,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.WorkOutline,
                                title = "JFT A2 & SSW",
                                subtitle = if (isId) "6 bidang kerja & Mensetsu" else "6 work fields & Mensetsu",
                                actionLabel = if (isId) "Pelajari" else "Study",
                                accent = colors.skyPrimary,
                                accentContainer = colors.skyContainer,
                                enabled = true,
                                onClick = onOpenJftSsw,
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                title = if (isId) "Cerita & Dokkai" else "Stories & Dokkai",
                                subtitle = if (isId) "4 cerita rakyat N5–N3" else "4 folktales N5–N3",
                                actionLabel = if (isId) "Baca" else "Read",
                                accent = colors.matchaPrimary,
                                accentContainer = colors.matchaContainer,
                                enabled = true,
                                onClick = onOpenStories,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.Translate,
                                title = if (isId) "Referensi Bunpou" else "Bunpou Reference",
                                subtitle = if (isId) "Partikel & pola N5–N1" else "Particles & N5–N1 rules",
                                actionLabel = if (isId) "Buka" else "Study",
                                accent = colors.goldPrimary,
                                accentContainer = colors.goldPrimary.copy(alpha = 0.16f),
                                enabled = true,
                                onClick = onOpenBunpou,
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.Rounded.Timer,
                                title = "Mini-Moshi",
                                subtitle = if (isId) "Ujian kilat 5 mnt gratis" else "5-min timed mock drill",
                                actionLabel = if (isId) "Mulai" else "Start",
                                accent = colors.coralPrimary,
                                accentContainer = colors.coralContainer,
                                enabled = true,
                                onClick = onOpenMiniMoshi,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.Search,
                                title = if (isId) "Kamus Offline" else "Offline Dictionary",
                                subtitle = if (isId) "2.274 entri Room FTS" else "2,274 Room FTS entries",
                                actionLabel = if (isId) "Cari" else "Search",
                                accent = colors.skyPrimary,
                                accentContainer = colors.skyContainer,
                                enabled = true,
                                onClick = onOpenDictionary,
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.Rounded.Speed,
                                title = if (isId) "Drill Konjugasi" else "Conjugation Drill",
                                subtitle = if (isId) "9 bentuk & Time Attack 60d" else "9 forms & 60s Time Attack",
                                actionLabel = if (isId) "Latih" else "Drill",
                                accent = colors.matchaPrimary,
                                accentContainer = colors.matchaContainer,
                                enabled = true,
                                onClick = onOpenConjugation,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.WorkOutline,
                                title = if (isId) "Keigo Lab" else "Keigo Lab",
                                subtitle = if (isId) "Sopan, Hormat & Merendah" else "Teineigo, Sonkeigo & Humble",
                                actionLabel = if (isId) "Pelajari" else "Study",
                                accent = Color(0xFFB388FF),
                                accentContainer = Color(0xFFB388FF).copy(alpha = 0.16f),
                                enabled = true,
                                onClick = onOpenKeigoLab,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.weight(1f))
                        }
                    } else {
                        // English (EN), Javanese (JV), & Korean (KR) Course Practice Bento (Uniform 2-Column)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.Favorite,
                                title = if (isId) "Latihan Kilat" else "Quick Refill Drill",
                                subtitle = when (uiState.activeCourse) {
                                    LearningCourse.ENGLISH -> if (isId) "5 soal Bahasa Inggris gratis" else "5 free English drills"
                                    LearningCourse.KOREAN -> if (isId) "5 soal Bahasa Korea gratis" else "5 free Korean drills"
                                    else -> if (isId) "5 soal Basa Jawa gratis" else "5 free Javanese drills"
                                },
                                actionLabel = if (isId) "Mulai" else "Start",
                                accent = colors.coralPrimary,
                                accentContainer = colors.coralContainer,
                                enabled = true,
                                onClick = onStartFreeHeartRefill,
                                modifier = Modifier.weight(1f)
                            )
                            DojoActionTile(
                                icon = Icons.Rounded.Style,
                                title = if (isId) "Dek Pribadi" else "Custom Decks",
                                subtitle = if (isId) "Flip-card & impor Anki" else "Flip-cards & Anki CSV",
                                actionLabel = if (isId) "Buka" else "Open",
                                accent = colors.goldPrimary,
                                accentContainer = colors.goldPrimary.copy(alpha = 0.16f),
                                enabled = true,
                                onClick = onOpenCustomDecks,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DojoActionTile(
                                icon = Icons.Rounded.Timer,
                                title = "Mini-Moshi",
                                subtitle = if (isId) "Ujian kilat 5 mnt tanpa nyawa" else "5-min timed mock drill",
                                actionLabel = if (isId) "Mulai" else "Start",
                                accent = colors.skyPrimary,
                                accentContainer = colors.skyContainer,
                                enabled = true,
                                onClick = onOpenMiniMoshi,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Mistake Review Bank (Clean Grouped List)
            item(key = "mistakes_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isId) "CATATAN EVALUASI" else "MISTAKE REVIEW BANK",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textSecondary,
                            letterSpacing = 1.1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.mistakes.isEmpty()) colors.matchaContainer else colors.coralContainer
                        ) {
                            Text(
                                text = "${uiState.mistakes.size} ${if (isId) "item" else "items"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.mistakes.isEmpty()) colors.matchaPrimary else colors.coralPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (uiState.mistakes.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.matchaContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.matchaPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = if (isId) "Semua Soal Sudah Dikuasai" else "All Mistakes Cleared",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (isId) {
                                            "Belum ada catatan kesalahan baru. Lanjutkan belajarmu!"
                                        } else {
                                            "No mistakes logged yet. Keep progressing through lessons!"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                uiState.mistakes.forEachIndexed { index, mistake ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mistake.prompt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "→ ${mistake.correctAnswer}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.matchaPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        IconButton(onClick = { onDismissMistake(mistake.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Mark Reviewed",
                                                tint = colors.matchaPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    if (index < uiState.mistakes.lastIndex) {
                                        HorizontalDivider(
                                            color = colors.cardBorder,
                                            modifier = Modifier.padding(horizontal = 16.dp)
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

    // Interactive Calligraphy Drill Modal Dialog
    val drillKanji = uiState.drillKanji
    if (drillKanji != null) {
        Dialog(onDismissRequest = onCloseCalligraphyDrill) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = drillKanji.character,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) drillKanji.meaningId else drillKanji.meaningEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.skyPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.skyContainer
                        ) {
                            Text(
                                text = "${drillKanji.jlptLevel} • ${drillKanji.strokeCount} ${if (isId) "Goresan" else "Strokes"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.skyPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    FuwariStrokeCanvas(
                        strokePathsSvg = drillKanji.strokePathsSvg,
                        showGuide = true,
                        sensitivity = uiState.strokeSensitivity,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(18.dp))

                    OutlinedButton(
                        onClick = onCloseCalligraphyDrill,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, colors.matchaPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.matchaPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isId) "SELESAI MENULIS" else "DONE WRITING",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Listening / Dictation Drill Dialog (v1.0.6)
    val listening = uiState.listeningDrill
    if (listening != null) {
        Dialog(onDismissRequest = onCloseListeningDrill) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.deafFriendlyMode) {
                                if (isId) "Kuis Visual" else "Visual Quiz"
                            } else {
                                if (isId) "Listening / Dikte" else "Listening Drill"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.matchaContainer
                        ) {
                            Text(
                                text = "${listening.score}/${listening.totalAnswered}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.matchaPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (uiState.deafFriendlyMode) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.skyContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = listening.speakText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.skyPrimary
                                )
                                if (listening.target.romaji.isNotBlank()) {
                                    Text(
                                        text = listening.target.romaji,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSpeakListeningPrompt(false) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, colors.skyPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = colors.skyPrimary)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isId) "Putar" else "Play", color = colors.skyPrimary, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onSpeakListeningPrompt(true) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, colors.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isId) "Pelan" else "Slow", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    listening.options.forEach { option ->
                        val isAnswered = listening.selectedOption != null
                        val isCorrect = option == listening.correctOption
                        val isSelected = option == listening.selectedOption
                        val borderColor = when {
                            isAnswered && isCorrect -> colors.matchaPrimary
                            isAnswered && isSelected && !isCorrect -> colors.coralPrimary
                            else -> colors.cardBorder
                        }
                        val bgColor = when {
                            isAnswered && isCorrect -> colors.matchaContainer
                            isAnswered && isSelected && !isCorrect -> colors.coralContainer
                            else -> colors.surfaceCard
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isAnswered) { onSubmitListeningAnswer(option) }
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCloseListeningDrill,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isId) "Tutup" else "Close", color = colors.textSecondary, fontWeight = FontWeight.Bold)
                        }
                        if (listening.selectedOption != null) {
                            OutlinedButton(
                                onClick = { onNextListeningQuestion(availableKanji) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, colors.skyPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isId) "Lanjut" else "Next", color = colors.skyPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DojoActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    accent: Color,
    accentContainer: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier
            .height(164.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) accent else colors.textSecondary
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (enabled) accent else colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
