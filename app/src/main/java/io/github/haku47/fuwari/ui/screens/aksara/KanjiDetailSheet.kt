package io.github.haku47.fuwari.ui.screens.aksara

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.domain.model.KanjiItem
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariStrokeCanvas
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KanjiDetailSheet(
    item: KanjiItem,
    isIndonesian: Boolean,
    showStrokeGuide: Boolean,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onRadicalClick: (String) -> Unit,
    onSrsRate: (Int) -> Unit
) {
    val colors = FuwariTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.character,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = if (isIndonesian) item.meaningId else item.meaningEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${item.jlptLevel} • ${item.strokeCount} ${if (isIndonesian) "Goresan" else "Strokes"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.skyPrimary
                        )
                    }
                }

                Row {
                    IconButton(onClick = { onSpeak(item.character) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Speak",
                            tint = colors.skyPrimary
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (item.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (item.isBookmarked) colors.goldPrimary else colors.textSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Stroke Order Canvas
            if (item.strokePathsSvg.isNotEmpty()) {
                FuwariStrokeCanvas(
                    strokePathsSvg = item.strokePathsSvg,
                    showGuide = showStrokeGuide,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
            }

            // Readings
            if (item.onyomi.isNotEmpty() || item.kunyomi.isNotEmpty()) {
                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (item.onyomi.isNotEmpty()) {
                            Text(
                                text = "Onyomi: ${item.onyomi.joinToString("・")}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        if (item.kunyomi.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Kunyomi: ${item.kunyomi.joinToString("・")}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.skyPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Radicals
            if (item.radicals.isNotEmpty()) {
                Text(
                    text = if (isIndonesian) "Radikal (ketuk untuk filter)" else "Radicals (tap to filter)",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.radicals.forEach { rad ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.skyContainer,
                            border = BorderStroke(1.dp, colors.skyPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable { onRadicalClick(rad) }
                        ) {
                            Text(
                                text = rad,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.skyPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Jukugo Compounds
            if (item.compounds.isNotEmpty()) {
                Text(
                    text = if (isIndonesian) "Kata Majemuk (Jukugo)" else "Compound Words (Jukugo)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                item.compounds.forEach { comp ->
                    Fuwari3DCard(
                        onClick = { onSpeak(comp.word) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${comp.word} (${comp.reading})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isIndonesian) comp.meaningId else comp.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Speak compound",
                                tint = colors.skyPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // SM-2 SRS Self-Rating
            Text(
                text = if (isIndonesian) "Penilaian Penguasaan (SM-2 SRS)" else "Mastery Self-Rating (SM-2 SRS)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Fuwari3DButton(
                    onClick = { onSrsRate(0); onDismiss() },
                    containerColor = colors.coralPrimary,
                    shadowColor = colors.coralShadow,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isIndonesian) "Ulang" else "Again", style = MaterialTheme.typography.labelMedium)
                }
                Fuwari3DButton(
                    onClick = { onSrsRate(3); onDismiss() },
                    containerColor = colors.flameOrange,
                    shadowColor = colors.flameShadow,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isIndonesian) "Sulit" else "Hard", style = MaterialTheme.typography.labelMedium)
                }
                Fuwari3DButton(
                    onClick = { onSrsRate(4); onDismiss() },
                    containerColor = colors.skyPrimary,
                    shadowColor = colors.skyShadow,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isIndonesian) "Baik" else "Good", style = MaterialTheme.typography.labelMedium)
                }
                Fuwari3DButton(
                    onClick = { onSrsRate(5); onDismiss() },
                    containerColor = colors.matchaPrimary,
                    shadowColor = colors.matchaShadow,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isIndonesian) "Mudah" else "Easy", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}
