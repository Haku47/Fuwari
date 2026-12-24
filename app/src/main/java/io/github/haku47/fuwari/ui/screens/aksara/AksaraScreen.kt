package io.github.haku47.fuwari.ui.screens.aksara

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.haku47.fuwari.data.repository.LearningCourse
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private val JLPT_FILTERS = listOf("N5", "N4", "N3", "N2", "N1", "EXTRA", "HYOGAI", "JIS", "ALL")

@Composable
fun AksaraScreen(
    uiState: AksaraUiState,
    onSelectTab: (AksaraTab) -> Unit,
    onSelectJlptFilter: (String) -> Unit,
    onToggleRadicalFilter: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleBookmarkedOnly: () -> Unit = {},
    onOpenDetail: (KanjiItem?) -> Unit,
    onSpeak: (String) -> Unit,
    onToggleBookmark: (KanjiItem) -> Unit,
    onSaveToDeck: (KanjiItem) -> Unit = {},
    onSaveQuickCard: (String, String, String) -> Unit = { _, _, _ -> },
    onSrsRate: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.activeCourse == LearningCourse.JAVANESE) {
        JavaneseScriptLabScreen(
            isIndonesian = uiState.isIndonesian,
            onSaveQuickCard = onSaveQuickCard,
            modifier = modifier
        )
        return
    }
    if (uiState.activeCourse == LearningCourse.ENGLISH) {
        EnglishPhraseLabScreen(
            isIndonesian = uiState.isIndonesian,
            onSaveQuickCard = onSaveQuickCard,
            modifier = modifier
        )
        return
    }
    if (uiState.activeCourse == LearningCourse.KOREAN) {
        KoreanHangulLabScreen(
            isIndonesian = uiState.isIndonesian,
            onSaveQuickCard = onSaveQuickCard,
            modifier = modifier
        )
        return
    }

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
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isId) "Lab Aksara" else "Script Lab",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${uiState.items.size} ${if (isId) "karakter" else "characters"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }

                        IconButton(onClick = onToggleBookmarkedOnly) {
                            Icon(
                                imageVector = if (uiState.bookmarkedOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Filter Bookmarked",
                                tint = if (uiState.bookmarkedOnly) colors.goldPrimary else colors.textSecondary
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Compact FTS Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isId) "Cari Kanji, Romaji, Arti..." else "Search Kanji, Romaji, Meaning...",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.skyPrimary,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.surfaceCard,
                    unfocusedContainerColor = colors.surfaceCard
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            // Flat Segmented Script Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AksaraTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.skyPrimary else Color.Transparent,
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
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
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
                                fontWeight = FontWeight.Bold,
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

            Spacer(Modifier.height(10.dp))

            // High-Performance Lightweight Grid (no 3D shadow/animation overhead)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.items,
                    key = { it.id },
                    contentType = { "aksara_tile" }
                ) { item ->
                    AksaraGridTile(
                        item = item,
                        isIndonesian = isId,
                        onClick = { onOpenDetail(item) }
                    )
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
            strokeSensitivity = uiState.strokeSensitivity,
            isTtsReady = uiState.isTtsReady,
            deafFriendlyMode = uiState.deafFriendlyMode,
            onDismiss = { onOpenDetail(null) },
            onSpeak = onSpeak,
            onToggleBookmark = { onToggleBookmark(selected) },
            onSaveToDeck = { onSaveToDeck(selected) },
            onRadicalClick = onToggleRadicalFilter,
            onSrsRate = { q -> onSrsRate(selected.id, q) }
        )
    }
}

@Composable
private fun AksaraGridTile(
    item: KanjiItem,
    isIndonesian: Boolean,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isMastered = item.masteryRepetitions > 0
    val borderColor = when {
        isMastered -> colors.matchaPrimary
        item.isBookmarked -> colors.goldPrimary
        else -> colors.cardBorder
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isMastered) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Mastered",
                    tint = colors.matchaPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(14.dp)
                )
            } else if (item.isBookmarked) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = colors.goldPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(14.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = item.character,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(3.dp))
                val subtitle = if (item.category == "KANJI") {
                    if (isIndonesian) item.meaningId else item.meaningEn
                } else {
                    item.romaji
                }
                Text(
                    text = subtitle,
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
