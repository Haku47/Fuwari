package io.github.haku47.fuwari.ui.screens.aksara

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private val JLPT_FILTERS = listOf("ALL", "N5", "N4", "N3", "N2", "N1")

@Composable
fun AksaraScreen(
    uiState: AksaraUiState,
    onSelectTab: (AksaraTab) -> Unit,
    onSelectJlptFilter: (String) -> Unit,
    onToggleRadicalFilter: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenDetail: (KanjiItem?) -> Unit,
    onSpeak: (String) -> Unit,
    onToggleBookmark: (KanjiItem) -> Unit,
    onSrsRate: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors

    Scaffold(
        containerColor = colors.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isIndonesian) "Lab Aksara & Kanji" else "Kana & Kanji Lab",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.skyContainer
                ) {
                    Text(
                        text = "${uiState.items.size} ${if (uiState.isIndonesian) "Aksara" else "Entries"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.skyPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Instant FTS4 Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (uiState.isIndonesian) "Cari Kanji, Romaji, Arti..." else "Search Kanji, Romaji, Meaning...",
                        color = colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.skyPrimary)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = colors.textSecondary)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.skyPrimary,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.surfaceCard,
                    unfocusedContainerColor = colors.surfaceCard
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Category Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AksaraTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.skyPrimary else colors.surfaceCard,
                        border = BorderStroke(1.5.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectTab(tab) }
                    ) {
                        Text(
                            text = when (tab) {
                                AksaraTab.HIRAGANA -> "Hiragana"
                                AksaraTab.KATAKANA -> "Katakana"
                                AksaraTab.KANJI -> "Kanji"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else colors.textPrimary,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .align(Alignment.CenterVertically),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            if (uiState.selectedTab == AksaraTab.KANJI && uiState.searchQuery.isBlank()) {
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(JLPT_FILTERS, key = { it }) { level ->
                        val selected = uiState.jlptFilter == level
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) colors.skyContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                            modifier = Modifier.clickable { onSelectJlptFilter(level) }
                        ) {
                            Text(
                                text = level,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.skyPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.radicalFilter != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.matchaContainer,
                    modifier = Modifier.clickable { onToggleRadicalFilter(uiState.radicalFilter) }
                ) {
                    Text(
                        text = "Radical: ${uiState.radicalFilter} ✕",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.matchaPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Kanji & Kana Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 100.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.items,
                    key = { it.id },
                    contentType = { "aksara_tile" }
                ) { item ->
                    Fuwari3DCard(
                        onClick = { onOpenDetail(item) },
                        borderColor = if (item.masteryRepetitions > 0) colors.matchaPrimary else colors.cardBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (item.masteryRepetitions > 0) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Mastered",
                                    tint = colors.matchaPrimary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(16.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = item.character,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (uiState.isIndonesian) item.meaningId else item.meaningEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.jlptLevel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.skyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (item.strokeCount > 0) {
                                        Text(
                                            text = "• ${item.strokeCount}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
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

    val selected = uiState.selectedItem
    if (selected != null) {
        KanjiDetailSheet(
            item = selected,
            isIndonesian = uiState.isIndonesian,
            showStrokeGuide = uiState.showStrokeGuide,
            isTtsReady = uiState.isTtsReady,
            deafFriendlyMode = uiState.deafFriendlyMode,
            onDismiss = { onOpenDetail(null) },
            onSpeak = onSpeak,
            onToggleBookmark = { onToggleBookmark(selected) },
            onRadicalClick = onToggleRadicalFilter,
            onSrsRate = { q -> onSrsRate(selected.id, q) }
        )
    }
}
