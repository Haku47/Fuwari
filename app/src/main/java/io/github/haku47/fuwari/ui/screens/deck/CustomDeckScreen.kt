package io.github.haku47.fuwari.ui.screens.deck

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.model.CustomDeckDto
import io.github.haku47.fuwari.ui.components.PitchAccentBadge
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CustomDeckScreen(
    uiState: CustomDeckUiState,
    onBack: () -> Unit,
    onSelectDeck: (String?) -> Unit,
    onCreateDeck: (String, String) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onAddCard: (String, String, String, String, String) -> Unit,
    onDeleteCard: (String, String) -> Unit,
    onExportAllJson: () -> String,
    onImportText: (String, String) -> Unit,
    onExportSuccess: () -> Unit,
    onClearMessage: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDeckDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var studyingDeck by remember { mutableStateOf<CustomDeckDto?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = onExportAllJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray())
                    }
                }
                onExportSuccess()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (!text.isNullOrBlank()) {
                    onImportText(text, if (isId) "Dek Impor" else "Imported Deck")
                }
            }
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessage()
        }
    }

    val selectedDeck = uiState.selectedDeck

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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = {
                                    if (selectedDeck != null) onSelectDeck(null) else onBack()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.textPrimary
                                )
                            }
                            Text(
                                text = selectedDeck?.title ?: (if (isId) "Dek Flashcard Pribadi" else "Custom Flashcard Decks"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                        }

                        IconButton(
                            onClick = {
                                if (selectedDeck != null) showAddCardDialog = true
                                else showCreateDeckDialog = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add",
                                tint = colors.skyPrimary
                            )
                        }
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        }
    ) { innerPadding ->
        if (selectedDeck == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Import / Export Bar (JSON + Anki CSV/TSV)
                item(key = "io_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "text/csv", "text/tab-separated-values", "text/plain", "*/*"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, colors.matchaPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = colors.matchaPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isId) "Impor JSON/CSV" else "Import JSON/CSV",
                                color = colors.matchaPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { exportLauncher.launch("fuwari_custom_decks.json") },
                            enabled = uiState.decks.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, colors.skyPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = colors.skyPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isId) "Ekspor JSON" else "Export JSON",
                                color = colors.skyPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (uiState.decks.isEmpty()) {
                    item(key = "empty_decks") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Style, contentDescription = null, tint = colors.skyPrimary, modifier = Modifier.size(40.dp))
                                Text(
                                    text = if (isId) "Belum Ada Dek Pribadi" else "No Custom Decks Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isId) {
                                        "Buat dek kartu sendiri atau impor daftar kosakata dari JSON / CSV / TSV (Anki)."
                                    } else {
                                        "Create your own flashcard deck or import vocabulary from JSON / CSV / TSV (Anki)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = { showCreateDeckDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.5.dp, colors.skyPrimary)
                                ) {
                                    Text(if (isId) "+ Buat Dek Pertama" else "+ Create First Deck", color = colors.skyPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.decks, key = { it.id }) { deck ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDeck(deck.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = deck.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.textPrimary
                                    )
                                    if (deck.description.isNotBlank()) {
                                        Text(
                                            text = deck.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${deck.cards.size} ${if (isId) "kartu" else "cards"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyPrimary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (deck.cards.isNotEmpty()) {
                                        IconButton(onClick = { studyingDeck = deck }) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Study", tint = colors.matchaPrimary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteDeck(deck.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.coralPrimary)
                                    }
                                }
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "deck_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { studyingDeck = selectedDeck },
                            enabled = selectedDeck.cards.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, colors.matchaPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.matchaPrimary)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isId) "Mulai Review" else "Study Deck",
                                color = colors.matchaPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showAddCardDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, colors.skyPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.skyPrimary)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isId) "Tambah Kartu" else "Add Card",
                                color = colors.skyPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                items(selectedDeck.cards, key = { it.id }) { card ->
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = card.front,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary
                                )
                                if (card.reading.isNotBlank()) {
                                    PitchAccentBadge(reading = card.reading, isIndonesian = isId)
                                }
                                Text(
                                    text = card.back,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Row {
                                if (!uiState.deafFriendlyMode) {
                                    IconButton(onClick = { onSpeak(card.reading.ifBlank { card.front }) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = colors.skyPrimary)
                                    }
                                }
                                IconButton(onClick = { onDeleteCard(selectedDeck.id, card.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.coralPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDeckDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showCreateDeckDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isId) "Buat Dek Baru" else "Create New Deck",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        label = { Text(if (isId) "Nama Dek" else "Deck Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        singleLine = true,
                        label = { Text(if (isId) "Deskripsi (opsional)" else "Description (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showCreateDeckDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isId) "Batal" else "Cancel") }
                        OutlinedButton(
                            onClick = {
                                onCreateDeck(title, desc)
                                showCreateDeckDialog = false
                            },
                            border = BorderStroke(1.5.dp, colors.skyPrimary),
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isId) "Simpan" else "Save", color = colors.skyPrimary, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    if (showAddCardDialog && selectedDeck != null) {
        var front by remember { mutableStateOf("") }
        var reading by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddCardDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId) "Tambah Kartu" else "Add Flashcard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    OutlinedTextField(
                        value = front,
                        onValueChange = { front = it },
                        singleLine = true,
                        label = { Text(if (isId) "Depan (Kanji / Kata)" else "Front (Kanji / Word)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reading,
                        onValueChange = { reading = it },
                        singleLine = true,
                        label = { Text(if (isId) "Bacaan (Hiragana)" else "Reading (Hiragana)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = back,
                        onValueChange = { back = it },
                        singleLine = true,
                        label = { Text(if (isId) "Belakang (Arti)" else "Back (Meaning)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showAddCardDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isId) "Batal" else "Cancel") }
                        OutlinedButton(
                            onClick = {
                                onAddCard(selectedDeck.id, front, reading, back, "")
                                showAddCardDialog = false
                            },
                            border = BorderStroke(1.5.dp, colors.skyPrimary),
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isId) "Tambah" else "Add", color = colors.skyPrimary, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    val studyTarget = studyingDeck
    if (studyTarget != null && studyTarget.cards.isNotEmpty()) {
        var idx by remember(studyTarget.id) { mutableIntStateOf(0) }
        var revealed by remember(studyTarget.id, idx) { mutableStateOf(false) }
        val card = studyTarget.cards[idx % studyTarget.cards.size]

        Dialog(onDismissRequest = { studyingDeck = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "${studyTarget.title} (${idx + 1}/${studyTarget.cards.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.5.dp, if (revealed) colors.matchaPrimary else colors.skyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { revealed = !revealed }
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = card.front,
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            if (revealed) {
                                if (card.reading.isNotBlank()) {
                                    PitchAccentBadge(reading = card.reading, isIndonesian = isId)
                                }
                                Text(
                                    text = card.back,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.matchaPrimary,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = if (isId) "Ketuk untuk balik kartu" else "Tap to flip card",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!uiState.deafFriendlyMode) {
                            OutlinedButton(
                                onClick = { onSpeak(card.reading.ifBlank { card.front }) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.skyPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = colors.skyPrimary)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (idx + 1 < studyTarget.cards.size) {
                                    idx++
                                    revealed = false
                                } else {
                                    studyingDeck = null
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, colors.matchaPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.matchaPrimary),
                            modifier = Modifier.weight(2f)
                        ) {
                            Text(
                                text = if (idx + 1 < studyTarget.cards.size) {
                                    if (isId) "Kartu Berikutnya" else "Next Card"
                                } else {
                                    if (isId) "Selesai" else "Finish"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
