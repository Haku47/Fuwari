package io.github.haku47.fuwari.ui.screens.about

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.BuildConfig
import io.github.haku47.fuwari.generated.SourceTransparencyStats
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.launch

private const val REPO_URL = "https://github.com/Haku47/Fuwari"
private val VERSION_LABEL: String get() = "Stable v${BuildConfig.VERSION_NAME} (2026-12-12)"

@Composable
fun AboutScreen(
    isIndonesian: Boolean,
    onBack: () -> Unit,
    onOpenLicenses: () -> Unit
) {
    val colors = FuwariTheme.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showWhatsNew by remember { mutableStateOf(false) }

    val openRepo = {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isIndonesian) "Tentang" else "About",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                    }
                    IconButton(onClick = { openRepo() }) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = "GitHub",
                            tint = colors.skyPrimary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // App Identity Card
            item(key = "app_identity") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.skyContainer,
                            border = BorderStroke(1.dp, colors.skyPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FuwaMascot(
                                    mood = MascotMood.HAPPY,
                                    size = 44.dp,
                                    accentColor = colors.skyPrimary
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Fuwari",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "ふわり • v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Version Card
            item(key = "version_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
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
                        TintedIconBadge(icon = Icons.Rounded.Info)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isIndonesian) "Versi" else "Version",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = VERSION_LABEL,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString("Fuwari $VERSION_LABEL"))
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isIndonesian) "Info versi disalin!" else "Version info copied!"
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy version",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // What's New Card
            item(key = "whats_new_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWhatsNew = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TintedIconBadge(icon = Icons.Rounded.NewReleases)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = if (isIndonesian) "Apa yang baru" else "What's new",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isIndonesian) "Catatan rilis v1.0.1 – v${BuildConfig.VERSION_NAME}" else "Release notes v1.0.1 – v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Source Code Transparency Card
            item(key = "source_transparency") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TintedIconBadge(icon = Icons.Rounded.QueryStats)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Source Code Transparency",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "github.com/Haku47/Fuwari",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            IconButton(onClick = { openRepo() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = "Open GitHub",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TransparencyStatBox(
                                label = "Kotlin Lines",
                                value = SourceTransparencyStats.KOTLIN_LINES,
                                filesLabel = "${SourceTransparencyStats.KOTLIN_FILES} files",
                                modifier = Modifier.weight(1f)
                            )
                            TransparencyStatBox(
                                label = "Total Lines",
                                value = SourceTransparencyStats.TOTAL_LINES,
                                filesLabel = "${SourceTransparencyStats.TOTAL_FILES} files",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Open Source Licenses Card
            item(key = "licenses_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLicenses)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TintedIconBadge(icon = Icons.Rounded.VerifiedUser)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = if (isIndonesian) "Lisensi Open Source" else "Open source licenses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }

    if (showWhatsNew) {
        Dialog(onDismissRequest = { showWhatsNew = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isIndonesian) "Pembaruan Terbaru (v${BuildConfig.VERSION_NAME})" else "What's New (v${BuildConfig.VERSION_NAME})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    val notes = if (isIndonesian) {
                        listOf(
                            "• Dek Flashcard Pribadi (buat/edit/review flip-card, ekspor JSON & impor CSV/TSV Anki)",
                            "• Indikator Pitch Accent (Heiban, Atamadaka, Nakadaka, Odaka) & simpan cepat ke dek",
                            "• Toggle cepat Furigana & Romaji langsung di sesi pelajaran",
                            "• 2.393 Kanji (100% Jōyō Kanji) + 92 Kana dengan stroke order KanjiVG lengkap",
                            "• Kurikulum JLPT Unit 1–9 lengkap (47 Unit, 143 Pelajaran, 871 Soal) & Adaptive Icon Sumi-Indigo"
                        )
                    } else {
                        listOf(
                            "• Custom Flashcard Decks (create/study flip-cards, export JSON & import Anki CSV/TSV)",
                            "• Visual Pitch Accent contours (Heiban, Atamadaka, Nakadaka, Odaka) & 1-tap save to deck",
                            "• Instant Furigana & Romaji quick toggles inside lessons",
                            "• 2,393 Kanji (100% official Joyo) + 92 Kana with complete KanjiVG stroke order",
                            "• Enriched JLPT Units 1–9 (47 Units, 143 Lessons, 871 Exercises) & Sumi-Indigo Adaptive Icon"
                        )
                    }
                    notes.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showWhatsNew = false },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, colors.skyPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.skyPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isIndonesian) "TUTUP" else "CLOSE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TintedIconBadge(icon: ImageVector) {
    val colors = FuwariTheme.colors
    Surface(
        shape = CircleShape,
        color = colors.skyContainer,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.skyPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TransparencyStatBox(
    label: String,
    value: String,
    filesLabel: String,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.background,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                fontWeight = FontWeight.ExtraBold,
                color = colors.skyPrimary
            )
            Text(
                text = filesLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
        }
    }
}
