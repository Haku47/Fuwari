package io.github.haku47.fuwari.ui.screens.jft

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.data.model.SswTermDto
import io.github.haku47.fuwari.ui.components.PitchAccentBadge
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private enum class JftTab { JFT_A2, SSW, MENSETSU }

@Composable
fun JftSswScreen(
    uiState: JftSswUiState,
    onBack: () -> Unit,
    onSelectSswField: (String) -> Unit,
    onSaveMensetsuNote: (String, String) -> Unit,
    onSaveTermToDeck: (SswTermDto) -> Unit,
    onSpeak: (String) -> Unit,
    onClearMessage: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    var activeTab by remember { mutableStateOf(JftTab.JFT_A2) }
    val snackbarHostState = remember { SnackbarHostState() }
    val selectedQuizAnswers = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessage()
        }
    }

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
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                        }
                        Text(
                            text = if (isId) "Persiapan JFT A2 & SSW" else "JFT-Basic A2 & SSW Prep",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        }
    ) { innerPadding ->
        val pack = uiState.pack
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 3-Tab Segmented Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    JftTab.JFT_A2 to "JFT A2",
                    JftTab.SSW to "SSW Vocab",
                    JftTab.MENSETSU to "Mensetsu"
                ).forEach { (tab, label) ->
                    val selected = activeTab == tab
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.skyPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = tab }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            if (pack == null) return@Column

            when (activeTab) {
                JftTab.JFT_A2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(pack.jftTopics, key = { it.id }) { topic ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceCard,
                                border = BorderStroke(1.dp, colors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (isId) topic.titleId else topic.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.skyPrimary
                                    )
                                    topic.phrases.forEach { p ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(p.japanese, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                                Text(p.reading, style = MaterialTheme.typography.labelSmall, color = colors.skyPrimary)
                                                Text(if (isId) p.meaningId else p.meaningEn, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                            }
                                            if (!uiState.deafFriendlyMode) {
                                                IconButton(onClick = { onSpeak(p.japanese) }) {
                                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = colors.skyPrimary)
                                                }
                                            }
                                        }
                                        HorizontalDivider(color = colors.cardBorder)
                                    }

                                    // Mini JFT Check Quiz
                                    topic.quiz.forEachIndexed { qIdx, q ->
                                        val qKey = "${topic.id}_$qIdx"
                                        val chosen = selectedQuizAnswers[qKey]
                                        Text(
                                            text = if (isId) q.questionId else q.questionEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                        q.options.forEach { opt ->
                                            val isSelected = chosen == opt
                                            val isCorrect = opt == q.correctAnswer
                                            val border = when {
                                                chosen != null && isCorrect -> colors.matchaPrimary
                                                isSelected && !isCorrect -> colors.coralPrimary
                                                else -> colors.cardBorder
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.background,
                                                border = BorderStroke(1.2.dp, border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedQuizAnswers[qKey] = opt }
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

                JftTab.SSW -> {
                    val activeField = pack.sswFields.firstOrNull { it.id == uiState.selectedSswFieldId }
                        ?: pack.sswFields.first()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "ssw_fields_row") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(pack.sswFields, key = { it.id }) { field ->
                                    val selected = field.id == activeField.id
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colors.skyPrimary else colors.surfaceCard,
                                        border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                        modifier = Modifier.clickable { onSelectSswField(field.id) }
                                    ) {
                                        Text(
                                            text = "${field.jpName} • ${if (isId) field.nameId else field.nameEn}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else colors.textSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(activeField.terms, key = { "${activeField.id}_${it.word}" }) { term ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceCard,
                                border = BorderStroke(1.dp, colors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(term.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                        PitchAccentBadge(reading = term.reading, isIndonesian = isId)
                                        Text(if (isId) term.meaningId else term.meaningEn, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                    }
                                    Row {
                                        if (!uiState.deafFriendlyMode) {
                                            IconButton(onClick = { onSpeak(term.word) }) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = colors.skyPrimary)
                                            }
                                        }
                                        IconButton(onClick = { onSaveTermToDeck(term) }) {
                                            Icon(Icons.Rounded.LibraryAdd, contentDescription = "Save to Deck", tint = colors.matchaPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                JftTab.MENSETSU -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(pack.mensetsuQuestions, key = { it.id }) { q ->
                            var draft by remember(q.id, uiState.mensetsuNotes[q.id]) {
                                mutableStateOf(uiState.mensetsuNotes[q.id].orEmpty())
                            }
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
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.skyContainer
                                        ) {
                                            Text(
                                                text = if (isId) q.categoryId else q.categoryEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.skyPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (!uiState.deafFriendlyMode) {
                                            IconButton(onClick = { onSpeak(q.questionJp) }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play Question", tint = colors.skyPrimary)
                                            }
                                        }
                                    }
                                    Text(q.questionJp, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                    Text(if (isId) q.questionId else q.questionEn, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

                                    HorizontalDivider(color = colors.cardBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isId) "Contoh Jawaban (Keigo):" else "Model Answer (Polite):",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.matchaPrimary
                                        )
                                        if (!uiState.deafFriendlyMode) {
                                            IconButton(onClick = { onSpeak(q.modelAnswerJp) }, modifier = Modifier.size(30.dp)) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play Answer", tint = colors.matchaPrimary)
                                            }
                                        }
                                    }
                                    Text(q.modelAnswerJp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Text(if (isId) q.modelAnswerId else q.modelAnswerEn, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

                                    OutlinedTextField(
                                        value = draft,
                                        onValueChange = { draft = it },
                                        label = { Text(if (isId) "Catatan Jawaban Pribadi" else "Your Personal Answer Note") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(
                                        onClick = { onSaveMensetsuNote(q.id, draft) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.2.dp, colors.skyPrimary),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text(if (isId) "Simpan Catatan" else "Save Note", color = colors.skyPrimary, fontWeight = FontWeight.Bold)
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
