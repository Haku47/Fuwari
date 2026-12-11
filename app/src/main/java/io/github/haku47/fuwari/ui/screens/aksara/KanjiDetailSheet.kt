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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.LibraryAdd
import io.github.haku47.fuwari.ui.components.PitchAccentBadge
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.ui.platform.LocalContext
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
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
    strokeSensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    isTtsReady: Boolean = true,
    deafFriendlyMode: Boolean = false,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveToDeck: () -> Unit = {},
    onRadicalClick: (String) -> Unit,
    onSrsRate: (Int) -> Unit
) {
    val colors = FuwariTheme.colors
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.background,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Hero Character Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.character,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isIndonesian) item.meaningId else item.meaningEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.skyContainer
                            ) {
                                Text(
                                    text = item.jlptLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surfaceCard,
                                border = BorderStroke(1.dp, colors.cardBorder)
                            ) {
                                Text(
                                    text = "${item.strokeCount} ${if (isIndonesian) "Goresan" else "Strokes"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!deafFriendlyMode) {
                        val heroSpeakText = if (item.category == "KANJI") {
                            item.kunyomi.firstOrNull()?.replace(".", "")
                                ?: item.onyomi.firstOrNull()
                                ?: item.character
                        } else {
                            item.character
                        }
                        IconButton(onClick = { onSpeak(heroSpeakText) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Speak",
                                tint = colors.skyPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    IconButton(onClick = onSaveToDeck) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryAdd,
                            contentDescription = "Save to Custom Deck",
                            tint = colors.matchaPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (item.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (item.isBookmarked) colors.goldPrimary else colors.textSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!isTtsReady && !deafFriendlyMode) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.coralContainer,
                    border = BorderStroke(1.dp, colors.coralPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isIndonesian) {
                                "Suara TTS Jepang (ja-JP) belum terpasang di perangkat."
                            } else {
                                "Japanese TTS voice (ja-JP) is not installed on this device."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.coralPrimary,
                            modifier = Modifier.clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        ) {
                            Text(
                                text = if (isIndonesian) "Pasang" else "Install",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Stroke Order Interactive Canvas
            if (item.strokePathsSvg.isNotEmpty()) {
                FuwariStrokeCanvas(
                    strokePathsSvg = item.strokePathsSvg,
                    showGuide = showStrokeGuide,
                    sensitivity = strokeSensitivity,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }

            // Readings Card (Onyomi & Kunyomi)
            if (item.onyomi.isNotEmpty() || item.kunyomi.isNotEmpty()) {
                Fuwari3DCard(
                    borderColor = colors.skyPrimary.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        if (item.onyomi.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.skyContainer
                                ) {
                                    Text(
                                        text = "Onyomi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.skyPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = item.onyomi.joinToString(" ・ "),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!deafFriendlyMode) {
                                    IconButton(
                                        onClick = { onSpeak(item.onyomi.first()) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak Onyomi",
                                            tint = colors.skyPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (item.onyomi.isNotEmpty() && item.kunyomi.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                        }

                        if (item.kunyomi.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.matchaContainer
                                ) {
                                    Text(
                                        text = "Kunyomi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.matchaPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = item.kunyomi.joinToString(" ・ "),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.matchaPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!deafFriendlyMode) {
                                    IconButton(
                                        onClick = { onSpeak(item.kunyomi.first().replace(".", "")) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak Kunyomi",
                                            tint = colors.matchaPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Radicals Breakdown
            if (item.radicals.isNotEmpty()) {
                Text(
                    text = if (isIndonesian) "Radikal (ketuk untuk filter)" else "Radicals (tap to filter)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.radicals.forEach { rad ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.skyContainer,
                            border = BorderStroke(1.5.dp, colors.skyPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.clickable { onRadicalClick(rad) }
                        ) {
                            Text(
                                text = rad,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.skyPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Jukugo Compounds List
            if (item.compounds.isNotEmpty()) {
                Text(
                    text = if (isIndonesian) "Kata Majemuk (Jukugo)" else "Compound Words (Jukugo)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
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
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${comp.word} (${comp.reading})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                if (comp.reading.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    PitchAccentBadge(
                                        reading = comp.reading,
                                        isIndonesian = isIndonesian
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isIndonesian) comp.meaningId else comp.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                            IconButton(onClick = { onSpeak(comp.word) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak compound",
                                    tint = colors.skyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // SM-2 SRS Mastery Self-Rating
            Text(
                text = if (isIndonesian) "Penilaian Penguasaan (SM-2 SRS)" else "Mastery Self-Rating (SM-2 SRS)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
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

            Spacer(Modifier.height(32.dp))
        }
    }
}
