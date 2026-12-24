package io.github.haku47.fuwari.ui.screens.dictionary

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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.data.local.entity.DictionaryEntryEntity
import io.github.haku47.fuwari.ui.components.PitchAccentBadge
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private val POS_FILTERS = listOf("ALL", "VERB", "ADJ", "NOUN", "PARTICLE", "EXPRESSION")
private val JLPT_FILTERS = listOf("ALL", "N5", "N4", "N3", "N2", "N1")

@Composable
fun DictionaryScreen(
    uiState: DictionaryUiState,
    onQueryChange: (String) -> Unit,
    onSelectPosFilter: (String) -> Unit,
    onSelectJlptFilter: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onSaveToDeck: (DictionaryEntryEntity) -> Unit,
    onClearMessage: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val snackbarHostState = remember { SnackbarHostState() }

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
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) "Kamus Offline Terpadu" else "Offline Dictionary",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) {
                                    "Room FTS • ${uiState.results.size} hasil ditampilkan"
                                } else {
                                    "Room FTS • ${uiState.results.size} results shown"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isId) "Cari Kanji, Kana, Romaji, arti, radikal..." else "Search Kanji, Kana, Romaji, meaning, radical...",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.skyPrimary)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = colors.textSecondary)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.skyPrimary,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.surfaceCard,
                    unfocusedContainerColor = colors.surfaceCard,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(POS_FILTERS, key = { it }) { pos ->
                    val selected = uiState.posFilter == pos
                    val label = when (pos) {
                        "ALL" -> if (isId) "Semua" else "All"
                        "VERB" -> if (isId) "Kata Kerja" else "Verbs"
                        "ADJ" -> if (isId) "Kata Sifat" else "Adjectives"
                        "NOUN" -> if (isId) "Kata Benda" else "Nouns"
                        "PARTICLE" -> if (isId) "Partikel" else "Particles"
                        "EXPRESSION" -> if (isId) "Ungkapan" else "Expressions"
                        else -> pos
                    }
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.skyPrimary else colors.surfaceCard,
                        border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                        modifier = Modifier.clickable { onSelectPosFilter(pos) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(7.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(JLPT_FILTERS, key = { it }) { lvl ->
                    val selected = uiState.jlptFilter == lvl
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) colors.matchaContainer else colors.surfaceCard,
                        border = BorderStroke(1.dp, if (selected) colors.matchaPrimary else colors.cardBorder),
                        modifier = Modifier.clickable { onSelectJlptFilter(lvl) }
                    ) {
                        Text(
                            text = if (lvl == "ALL") (if (isId) "Semua Level" else "All Levels") else lvl,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) colors.matchaPrimary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.results, key = { it.id }) { entry ->
                    DictionaryEntryCard(
                        entry = entry,
                        isIndonesian = isId,
                        deafFriendlyMode = uiState.deafFriendlyMode,
                        onSpeak = { onSpeak(entry.reading.ifBlank { entry.word }) },
                        onSaveToDeck = { onSaveToDeck(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DictionaryEntryCard(
    entry: DictionaryEntryEntity,
    isIndonesian: Boolean,
    deafFriendlyMode: Boolean,
    onSpeak: () -> Unit,
    onSaveToDeck: () -> Unit
) {
    val colors = FuwariTheme.colors
    val posLabel = when (entry.partOfSpeech) {
        "VERB_ICHIDAN" -> if (isIndonesian) "KK Ichidan" else "Ichidan Verb"
        "VERB_GODAN" -> if (isIndonesian) "KK Godan" else "Godan Verb"
        "ADJ_I" -> if (isIndonesian) "KS-i" else "i-Adj"
        "ADJ_NA" -> if (isIndonesian) "KS-na" else "na-Adj"
        "PARTICLE" -> if (isIndonesian) "Partikel" else "Particle"
        "EXPRESSION" -> if (isIndonesian) "Ungkapan" else "Expression"
        else -> if (isIndonesian) "KB" else "Noun"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.word,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.skyPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = entry.jlptLevel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.skyPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.background,
                            border = BorderStroke(1.dp, colors.cardBorder)
                        ) {
                            Text(
                                text = posLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (entry.reading.isNotBlank() && entry.reading != entry.word) {
                        Text(
                            text = "${entry.reading}  •  ${entry.romaji}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.skyPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (!deafFriendlyMode) {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Speak",
                            tint = colors.skyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(onClick = onSaveToDeck, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryAdd,
                        contentDescription = "Save to Custom Deck",
                        tint = colors.matchaPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (entry.reading.isNotBlank() && entry.reading.length <= 8) {
                PitchAccentBadge(
                    reading = entry.reading,
                    isIndonesian = isIndonesian
                )
            }

            Text(
                text = if (isIndonesian) entry.meaningId else entry.meaningEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.matchaPrimary
            )

            if (entry.strokeCount > 0 || entry.radicals.isNotBlank()) {
                Text(
                    text = buildString {
                        if (entry.strokeCount > 0) append("${entry.strokeCount} ${if (isIndonesian) "goresan" else "strokes"}")
                        if (entry.radicals.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append("${if (isIndonesian) "Radikal" else "Radicals"}: ${entry.radicals}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            if (entry.exampleJp.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = entry.exampleJp,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (isIndonesian) entry.exampleId else entry.exampleEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}
