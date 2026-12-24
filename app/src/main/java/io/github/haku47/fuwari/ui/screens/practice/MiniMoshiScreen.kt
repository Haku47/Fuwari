package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun MiniMoshiScreen(
    uiState: MiniMoshiUiState,
    onSelectTrack: (String) -> Unit,
    onSetReadingVocabOnly: (Boolean) -> Unit,
    onStartExam: () -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onResetExam: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val mins = uiState.remainingSeconds / 60
    val secs = uiState.remainingSeconds % 60
    val formattedTimer = String.format("%02d:%02d", mins, secs)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) "Simulasi Mini-Moshi" else "Mini-Moshi Mock Drill",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) "Ujian kilat berwaktu • Tanpa penalti nyawa" else "Timed readiness check • Zero hearts penalty",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        if (uiState.isRunning) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.skyContainer,
                                modifier = Modifier.padding(end = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = colors.skyPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = formattedTimer,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.skyPrimary
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            when {
                !uiState.isRunning && !uiState.isFinished -> {
                    // Setup screen
                    Text(
                        text = if (isId) "PILIH TINGKAT UJIAN" else "SELECT EXAM LEVEL",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.activeCourse.tracks, key = { it.first }) { (trackId, label) ->
                            val selected = uiState.selectedTrack == trackId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.skyPrimary else colors.surfaceCard,
                                border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                modifier = Modifier.clickable { onSelectTrack(trackId) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = colors.matchaPrimary, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isId) "Khusus Bacaan & Kosakata (Tanpa Audio)" else "Reading & Vocabulary Only (No Audio)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isId) "Ramah tunarungu • Semua soal 100% visual." else "Deaf-friendly • 100% visual questions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = uiState.readingVocabOnly,
                                onCheckedChange = onSetReadingVocabOnly
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isId) "Format Mini-Moshi" else "Mini-Moshi Format",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) {
                                    "• 10 soal acak dari kurikulum offline\n• Batas waktu 5 menit tanpa pengurangan nyawa\n• Ambang lulus target: ≥ 70%"
                                } else {
                                    "• 10 randomized questions from offline curriculum\n• 5-minute timer with zero hearts lost\n• Target pass mark: ≥ 70%"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Button(
                        onClick = onStartExam,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.matchaPrimary, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isId) "MULAI MINI-MOSHI" else "START MINI-MOSHI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                uiState.isRunning -> {
                    val q = uiState.questions.getOrNull(uiState.currentIndex)
                    val total = uiState.questions.size.coerceAtLeast(1)
                    FuwariProgressBar(
                        progress = (uiState.currentIndex + 1).toFloat() / total.toFloat(),
                        trackColor = colors.cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${uiState.currentIndex + 1} / $total",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    if (q != null) {
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.5.dp, colors.skyPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = q.mainText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                if (q.readingHint.isNotBlank() && q.readingHint != q.mainText) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = q.readingHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.skyPrimary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        q.options.forEach { opt ->
                            Fuwari3DButton(
                                onClick = { onSubmitAnswer(opt) },
                                containerColor = colors.surfaceCard,
                                shadowColor = colors.cardBorder,
                                borderColor = colors.cardBorder,
                                contentColor = colors.textPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .heightIn(min = 56.dp)
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                else -> {
                    // Result & Diagnostic Screen
                    val total = uiState.questions.size.coerceAtLeast(1)
                    val percent = (uiState.correctCount * 100) / total
                    val passed = percent >= 70

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "result_card") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (passed) colors.matchaPrimary else colors.goldPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = if (passed) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (passed) colors.matchaPrimary else colors.goldPrimary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "$percent% (${uiState.correctCount}/$total)",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (passed) {
                                            if (isId) "Lulus target Mini-Moshi! Siap lanjut." else "Mini-Moshi Passed! Ready for the next tier."
                                        } else {
                                            if (isId) "Hampir sampai! Ulas poin yang terlewat di bawah." else "Almost there! Review missed items below."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        if (uiState.missedItems.isNotEmpty()) {
                            item(key = "missed_header") {
                                Text(
                                    text = if (isId) "ULASAN JAWABAN TERLEWAT" else "MISSED ITEMS REVIEW",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textSecondary
                                )
                            }
                            items(uiState.missedItems) { miss ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceCard,
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(miss.mainText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                        Text("${if (isId) "Jawabanmu" else "Your answer"}: ${miss.chosenAnswer}", style = MaterialTheme.typography.bodySmall, color = colors.coralPrimary)
                                        Text("${if (isId) "Benar" else "Correct"}: ${miss.correctAnswer}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.matchaPrimary)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onResetExam,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.skyPrimary, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = if (isId) "COBA LAGI" else "TRY AGAIN",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
