package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariStrokeCanvas
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun PracticeScreen(
    uiState: PracticeUiState,
    availableKanji: List<KanjiItem>,
    onStartFreeHeartRefill: () -> Unit,
    onStartCalligraphyDrill: (List<KanjiItem>) -> Unit,
    onCloseCalligraphyDrill: () -> Unit,
    onDismissMistake: (Long) -> Unit,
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
                    Text(
                        text = if (isId) "Pusat Latihan" else "Practice Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                    androidx.compose.material3.HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Title Banner
            item(key = "practice_hero") {
                Fuwari3DCard(
                    containerColor = colors.surfaceCard,
                    borderColor = colors.skyPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) "Pusat Latihan & Lab" else "Practice & Training Hub",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isId) {
                                    "Asah pemahaman Kanji, tulis goresan Kana, dan ulas kembali soal-soal tersulit."
                                } else {
                                    "Sharpen Kanji mastery, practice stroke order writing, and review mistakes."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        FuwaMascot(
                            mood = MascotMood.CHEERING,
                            size = 64.dp,
                            accentColor = colors.skyPrimary
                        )
                    }
                }
            }

            // Free Heart Refill Card
            item(key = "heart_refill_card") {
                Fuwari3DCard(
                    borderColor = colors.coralPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = colors.coralPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isId) "Isi Nyawa Gratis (5/5 Nyawa)" else "Free Heart Refill (5/5 Hearts)",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isId) {
                                "Jawab 5 soal latihan singkat untuk memulihkan 5 nyawa secara 100% gratis kapan saja."
                            } else {
                                "Answer 5 quick practice questions to refill all 5 hearts 100% free anytime."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Fuwari3DButton(
                            onClick = onStartFreeHeartRefill,
                            containerColor = colors.coralPrimary,
                            shadowColor = colors.coralShadow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isId) "MULAI LATIHAN NYAWA" else "START HEART REFILL",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Calligraphy & Stroke Lab Card
            item(key = "calligraphy_card") {
                Fuwari3DCard(
                    borderColor = colors.skyPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Brush,
                                contentDescription = null,
                                tint = colors.skyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isId) "Latihan Menulis Kanji & Kana" else "Kanji & Kana Writing Lab",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isId) {
                                "Latih urutan goresan Kanji & Kana secara langsung pada kanvas interaktif."
                            } else {
                                "Practice Kanji & Kana stroke order writing on the interactive canvas."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Fuwari3DButton(
                            onClick = { onStartCalligraphyDrill(availableKanji) },
                            enabled = availableKanji.isNotEmpty(),
                            containerColor = colors.skyPrimary,
                            shadowColor = colors.skyShadow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isId) "LATIHAN MENULIS" else "PRACTICE WRITING",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Mistakes Section Header
            item(key = "mistakes_title") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = colors.matchaPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isId) "Bank Catatan Kesalahan (${uiState.mistakes.size})"
                            else "Mistake Review Bank (${uiState.mistakes.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Mistakes Items or Empty State
            if (uiState.mistakes.isEmpty()) {
                item(key = "no_mistakes") {
                    Fuwari3DCard(
                        borderColor = colors.matchaPrimary.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.matchaPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = if (isId) "Semua Soal Sudah Dikuasai!" else "All Mistakes Cleared!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.matchaPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isId) {
                                        "Belum ada catatan kesalahan baru. Teruskan semangat belajarmu!"
                                    } else {
                                        "No mistakes logged yet. Keep floating through lessons!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.mistakes,
                    key = { it.id },
                    contentType = { "mistake_item" }
                ) { mistake ->
                    Fuwari3DCard(
                        borderColor = colors.coralPrimary.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mistake.prompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.matchaContainer
                                ) {
                                    Text(
                                        text = "→ ${mistake.correctAnswer}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.matchaPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            IconButton(onClick = { onDismissMistake(mistake.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Mark Reviewed",
                                    tint = colors.matchaPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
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
                color = colors.background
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
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(18.dp))

                    Fuwari3DButton(
                        onClick = onCloseCalligraphyDrill,
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isId) "SELESAI MENULIS" else "DONE WRITING", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
