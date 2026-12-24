package io.github.haku47.fuwari.ui.screens.jft

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.data.model.KeigoLabEntryDto
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.launch

@Composable
fun KeigoLabScreen(
    entries: List<KeigoLabEntryDto>,
    isIndonesian: Boolean,
    deafFriendlyMode: Boolean,
    onSpeak: (String) -> Unit,
    onSaveToDeck: (KeigoLabEntryDto) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isIndonesian) "Keigo Lab (Bahasa Hormat)" else "Keigo Lab (Honorifics)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "丁寧語 Teineigo • 尊敬語 Sonkeigo • 謙譲語 Kenjougo",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.baseVerb, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                Text(
                                    text = if (isIndonesian) entry.meaningId else entry.meaningEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.matchaPrimary
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSaveToDeck(entry)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isIndonesian) "${entry.baseVerb} disimpan ke Dek!" else "Saved ${entry.baseVerb} to Deck!"
                                        )
                                    }
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.LibraryAdd, contentDescription = "Save", tint = colors.matchaPrimary, modifier = Modifier.size(20.dp))
                            }
                        }

                        KeigoLevelRow(label = if (isIndonesian) "Teineigo (Sopan)" else "Teineigo (Polite)", value = entry.teineigo, color = colors.skyPrimary)
                        KeigoLevelRow(label = if (isIndonesian) "Sonkeigo (Hormat)" else "Sonkeigo (Honorific)", value = entry.sonkeigo, color = colors.goldPrimary)
                        KeigoLevelRow(label = if (isIndonesian) "Kenjougo (Merendah)" else "Kenjougo (Humble)", value = entry.kenjougo, color = Color(0xFFB388FF))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.background,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.exampleJp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text(
                                        text = if (isIndonesian) entry.exampleId else entry.exampleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                if (!deafFriendlyMode) {
                                    Spacer(Modifier.width(8.dp))
                                    IconButton(onClick = { onSpeak(entry.exampleJp) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = colors.skyPrimary, modifier = Modifier.size(20.dp))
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

@Composable
private fun KeigoLevelRow(
    label: String,
    value: String,
    color: Color
) {
    val colors = FuwariTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = color.copy(alpha = 0.14f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}
