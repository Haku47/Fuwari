package io.github.haku47.fuwari.ui.screens.story

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.model.StoryVocabDto
import io.github.haku47.fuwari.ui.components.PitchAccentBadge
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryScreen(
    uiState: StoryUiState,
    onBack: () -> Unit,
    onSelectStory: (String?) -> Unit,
    onOpenLookup: (StoryVocabDto?) -> Unit,
    onToggleFurigana: () -> Unit,
    onSaveVocabToDeck: (StoryVocabDto) -> Unit,
    onSpeak: (String) -> Unit,
    onClearMessage: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val snackbarHostState = remember { SnackbarHostState() }
    var showTranslation by remember { mutableStateOf(true) }
    val selectedQuizAnswers = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessage()
        }
    }

    val story = uiState.selectedStory

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (story != null) onSelectStory(null) else onBack()
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                        }
                        Text(
                            text = story?.let { "${it.titleJp} • ${if (isId) it.titleId else it.titleEn}" }
                                ?: (if (isId) "Cerita Rakyat & Dokkai" else "Graded Reading & Folktales"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        }
    ) { innerPadding ->
        if (story == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.stories, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectStory(item.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.skyContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = colors.skyPrimary)
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${item.titleJp} (${item.titleReading})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.textPrimary
                                    )
                                    Surface(shape = RoundedCornerShape(6.dp), color = colors.matchaContainer) {
                                        Text(
                                            text = item.jlptLevel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.matchaPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isId) item.titleId else item.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.skyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isId) item.summaryId else item.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Reading toggles
                item(key = "story_toggles") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.showFurigana) colors.skyContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (uiState.showFurigana) colors.skyPrimary else colors.cardBorder),
                            modifier = Modifier.clickable(onClick = onToggleFurigana)
                        ) {
                            Text(
                                text = if (uiState.showFurigana) "ふりがな ON" else "ふりがな OFF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.showFurigana) colors.skyPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (showTranslation) colors.matchaContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (showTranslation) colors.matchaPrimary else colors.cardBorder),
                            modifier = Modifier.clickable { showTranslation = !showTranslation }
                        ) {
                            Text(
                                text = if (showTranslation) {
                                    if (isId) "Terjemahan ON" else "Translation ON"
                                } else {
                                    if (isId) "Terjemahan OFF" else "Translation OFF"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (showTranslation) colors.matchaPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Story Paragraphs + Tap-to-Lookup Vocab Chips
                items(story.paragraphs.indices.toList(), key = { "para_$it" }) { idx ->
                    val para = story.paragraphs[idx]
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${if (isId) "Bagian" else "Part"} ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyPrimary
                                )
                                if (!uiState.deafFriendlyMode) {
                                    IconButton(onClick = { onSpeak(para.japanese) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Read Paragraph", tint = colors.skyPrimary)
                                    }
                                }
                            }

                            Text(
                                text = para.japanese,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            if (uiState.showFurigana) {
                                Text(
                                    text = para.furigana,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.skyPrimary
                                )
                            }

                            if (showTranslation) {
                                Text(
                                    text = if (isId) para.translationId else para.translationEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }

                            if (para.vocab.isNotEmpty()) {
                                HorizontalDivider(color = colors.cardBorder)
                                Text(
                                    text = if (isId) "Ketuk kata untuk kamus & simpan ke dek:" else "Tap a word to look up & save to deck:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    para.vocab.forEach { v ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = colors.background,
                                            border = BorderStroke(1.dp, colors.skyPrimary.copy(alpha = 0.5f)),
                                            modifier = Modifier.clickable { onOpenLookup(v) }
                                        ) {
                                            Text(
                                                text = v.word,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Mini Dokkai Comprehension Quiz
                if (story.dokkaiQuiz.isNotEmpty()) {
                    item(key = "dokkai_quiz") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.matchaPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isId) "Mini-Kuis Pemahaman (Dokkai)" else "Comprehension Check (Dokkai)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.matchaPrimary
                                )
                                story.dokkaiQuiz.forEachIndexed { qIdx, q ->
                                    val key = "${story.id}_$qIdx"
                                    val chosen = selectedQuizAnswers[key]
                                    Text(
                                        text = if (isId) q.questionId else q.questionEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    q.options.forEach { opt ->
                                        val isSelected = chosen == opt
                                        val isCorrect = opt == q.correctAnswer
                                        val borderColor = when {
                                            chosen != null && isCorrect -> colors.matchaPrimary
                                            isSelected && !isCorrect -> colors.coralPrimary
                                            else -> colors.cardBorder
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = colors.background,
                                            border = BorderStroke(1.2.dp, borderColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedQuizAnswers[key] = opt }
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.textPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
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
    }

    // Tap-to-Lookup Dictionary Dialog
    val lookup = uiState.lookupVocab
    if (lookup != null) {
        Dialog(onDismissRequest = { onOpenLookup(null) }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lookup.word,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        if (!uiState.deafFriendlyMode) {
                            IconButton(onClick = { onSpeak(lookup.word) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = colors.skyPrimary)
                            }
                        }
                    }
                    PitchAccentBadge(reading = lookup.reading, isIndonesian = isId)
                    Text(
                        text = if (isId) lookup.meaningId else lookup.meaningEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.matchaPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenLookup(null) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isId) "Tutup" else "Close")
                        }
                        OutlinedButton(
                            onClick = { onSaveVocabToDeck(lookup) },
                            border = BorderStroke(1.5.dp, colors.matchaPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.LibraryAdd, contentDescription = null, tint = colors.matchaPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isId) "Simpan" else "Save", color = colors.matchaPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
