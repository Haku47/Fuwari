package io.github.haku47.fuwari.ui.screens.about

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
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
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private data class OpenSourceDependency(
    val name: String,
    val version: String,
    val author: String,
    val license: String
)

private val OPEN_SOURCE_DEPENDENCIES = listOf(
    OpenSourceDependency("AndroidX Core KTX", "1.15.0", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("AndroidX Core SplashScreen", "1.0.1", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("AndroidX Lifecycle & ViewModel", "2.8.7", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("Activity Compose", "1.9.3", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("Jetpack Compose BOM & Material 3", "2024.12.01", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("Navigation Compose", "2.8.5", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("Room Database & KSP", "2.6.1", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("DataStore Preferences", "1.1.1", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("ProfileInstaller", "1.4.1", "The Android Open Source Project", "Apache License 2.0"),
    OpenSourceDependency("Kotlin & Kotlinx Coroutines", "2.0.21 / 1.9.0", "JetBrains", "Apache License 2.0"),
    OpenSourceDependency("Kotlinx Serialization JSON", "1.7.3", "JetBrains", "Apache License 2.0"),
    OpenSourceDependency("Kotlinx Collections Immutable", "0.3.8", "JetBrains", "Apache License 2.0"),
    OpenSourceDependency("EDICT & KANJIDIC2 (kanjiapi.dev)", "JLPT N5–N1", "EDRDG / Jonathan Waller", "CC-BY-SA 4.0 / EDRDG"),
    OpenSourceDependency("KanjiVG Stroke Order Data", "r20260714", "Ulrich Apel & KanjiVG Contributors", "CC-BY-SA 3.0"),
    OpenSourceDependency("CEFR English–Indonesian Lexical Data", "A1–B1", "Wiktionary & Open CEFR Contributors", "CC-BY-SA 4.0"),
    OpenSourceDependency("Javanese Ngoko/Krama & Hanacaraka Unicode", "U+A980–U+A9DF", "Unicode Consortium & Wiktionary Javanese", "Unicode v3 / CC-BY-SA 4.0"),
    OpenSourceDependency("Korean Hangul & TOPIK Public Lexical Data", "Hangul / TOPIK I–II", "NIKL Revised Romanization, Unicode U+AC00–U+D7AF & Wiktionary", "CC-BY-SA 4.0 / Public Domain"),
    OpenSourceDependency("Core Japanese Dictionary & Example Sentences", "2,274+ Entries", "EDRDG JMdict, Tatoeba & Fuwari Contributors", "CC-BY-SA 4.0 / CC-BY 2.0 FR")
)

@Composable
fun OpenSourceLicensesScreen(
    isIndonesian: Boolean,
    onBack: () -> Unit
) {
    val colors = FuwariTheme.colors

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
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
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isIndonesian) "Lisensi Open Source" else "Open source licenses",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            item(key = "licenses_container") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        OPEN_SOURCE_DEPENDENCIES.forEachIndexed { index, dep ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dep.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = dep.version,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = dep.author,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.skyContainer
                                ) {
                                    Text(
                                        text = dep.license,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (index < OPEN_SOURCE_DEPENDENCIES.lastIndex) {
                                HorizontalDivider(
                                    color = colors.cardBorder,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
