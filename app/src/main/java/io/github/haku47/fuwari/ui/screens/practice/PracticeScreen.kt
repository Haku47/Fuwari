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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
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
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariStrokeCanvas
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

    Scaffold(
        containerColor = colors.background,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                Text(
                    text = if (uiState.isIndonesian) "Pusat Latihan" else "Practice Hub",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
            }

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
                                tint = colors.coralPrimary
                            )
                            Spacer(Modifier.padding(4.dp))
                            Text(
                                text = if (uiState.isIndonesian) "Isi Nyawa Gratis" else "Free Heart Refill",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (uiState.isIndonesian) {
                                "Jawab 5 soal singkat untuk memulihkan 5 nyawa secara gratis kapan saja."
                            } else {
                                "Complete 5 quick questions to restore all 5 hearts 100% free anytime."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Fuwari3DButton(
                            onClick = onStartFreeHeartRefill,
                            containerColor = colors.coralPrimary,
                            shadowColor = colors.coralShadow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (uiState.isIndonesian) "MULAI LATIHAN NYAWA" else "START HEART REFILL",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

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
                                tint = colors.skyPrimary
                            )
                            Spacer(Modifier.padding(4.dp))
                            Text(
                                text = if (uiState.isIndonesian) "Latihan Kaligrafi 120Hz" else "120Hz Calligraphy Drill",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (uiState.isIndonesian) {
                                "Latih urutan goresan Kanji & Kana secara acak."
                            } else {
                                "Practice random Kanji & Kana stroke order on the 120Hz canvas."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Fuwari3DButton(
                            onClick = { onStartCalligraphyDrill(availableKanji) },
                            enabled = availableKanji.isNotEmpty(),
                            containerColor = colors.skyPrimary,
                            shadowColor = colors.skyShadow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (uiState.isIndonesian) "LATIHAN MENULIS" else "PRACTICE WRITING",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item(key = "mistakes_title") {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (uiState.isIndonesian) "Catatan Kesalahan (${uiState.mistakes.size})"
                    else "Mistake Review (${uiState.mistakes.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            if (uiState.mistakes.isEmpty()) {
                item(key = "no_mistakes") {
                    Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (uiState.isIndonesian) {
                                "Belum ada kesalahan! Terus pertahankan!"
                            } else {
                                "No mistakes logged yet! Keep floating!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = uiState.mistakes,
                    key = { it.id },
                    contentType = { "mistake_item" }
                ) { mistake ->
                    Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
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
                                Text(
                                    text = "→ ${mistake.correctAnswer}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.matchaPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { onDismissMistake(mistake.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Mark Reviewed",
                                    tint = colors.matchaPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val drillKanji = uiState.drillKanji
    if (drillKanji != null) {
        Dialog(onDismissRequest = onCloseCalligraphyDrill) {
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                color = colors.background
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "${drillKanji.character} — ${if (uiState.isIndonesian) drillKanji.meaningId else drillKanji.meaningEn}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    FuwariStrokeCanvas(
                        strokePathsSvg = drillKanji.strokePathsSvg,
                        showGuide = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Fuwari3DButton(
                        onClick = onCloseCalligraphyDrill,
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (uiState.isIndonesian) "SELESAI" else "DONE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
