package io.github.haku47.fuwari.ui.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.ThemeMode
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AVATAR_COLORS = listOf("#1CB0F6", "#58CC02", "#FF9600", "#CE82FF", "#FF4B4B")

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onUpdateProfile: (String, String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetShowFurigana: (Boolean) -> Unit,
    onSetShowRomaji: (Boolean) -> Unit,
    onSetShowStrokeGuide: (Boolean) -> Unit,
    onSetZenMode: (Boolean) -> Unit,
    onSetTtsSpeed: (Float) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onExportSuccess: () -> Unit,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.language == AppLanguage.ID
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditDialog by remember { mutableStateOf(false) }

    val avatarColor = remember(uiState.avatarColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(uiState.avatarColorHex)) }
            .getOrDefault(colors.skyPrimary)
    }

    LaunchedEffect(uiState.backupMessage) {
        val msg = uiState.backupMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessage()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val jsonText = onGenerateBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonText.toByteArray(Charsets.UTF_8))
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
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (raw != null) {
                    onImportBackupJson(raw)
                }
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_header") {
                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FuwaMascot(
                                mood = MascotMood.HAPPY,
                                size = 72.dp,
                                accentColor = avatarColor
                            )
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = uiState.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "JLPT ${uiState.currentJlpt} • ${if (isId) "Profil Lokal Offline" else "Local Offline Profile"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.skyPrimary
                                )
                            }
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = colors.skyPrimary)
                        }
                    }
                }
            }

            item(key = "stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        title = "XP",
                        value = uiState.totalXp.toString(),
                        accent = colors.goldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        title = if (isId) "Streak" else "Streak",
                        value = "${uiState.streakDays}d",
                        accent = colors.flameOrange,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        title = "Kanji",
                        value = uiState.kanjiMasteredCount.toString(),
                        accent = colors.matchaPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "backup_section") {
                Text(
                    text = if (isId) "Cadangan Progres Lokal (.json)" else "Local Progress Backup (.json)",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Fuwari3DButton(
                        onClick = { exportLauncher.launch("fuwari_backup.json") },
                        containerColor = colors.skyPrimary,
                        shadowColor = colors.skyShadow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isId) "Ekspor" else "Export", style = MaterialTheme.typography.labelLarge)
                    }
                    Fuwari3DButton(
                        onClick = { importLauncher.launch(arrayOf("application/json")) },
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isId) "Impor" else "Import", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item(key = "settings_section") {
                Text(
                    text = if (isId) "Pengaturan" else "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingToggleRow(
                            title = if (isId) "Mode Zen (Nyawa Tak Terbatas)" else "Zen Mode (Unlimited Hearts)",
                            checked = uiState.zenMode,
                            onCheckedChange = onSetZenMode
                        )
                        SettingToggleRow(
                            title = if (isId) "Tampilkan Furigana" else "Show Furigana",
                            checked = uiState.showFurigana,
                            onCheckedChange = onSetShowFurigana
                        )
                        SettingToggleRow(
                            title = if (isId) "Tampilkan Romaji" else "Show Romaji",
                            checked = uiState.showRomaji,
                            onCheckedChange = onSetShowRomaji
                        )
                        SettingToggleRow(
                            title = if (isId) "Panduan Goresan Kanji" else "Kanji Stroke Guide",
                            checked = uiState.showStrokeGuide,
                            onCheckedChange = onSetShowStrokeGuide
                        )

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isId) "Bahasa Antarmuka" else "Interface Language",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = uiState.language == lang
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.skyPrimary else colors.background,
                                    border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                    modifier = Modifier.clickable { onSetLanguage(lang) }
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.ID) "Indonesia" else "English",
                                        color = if (selected) Color.White else colors.textPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isId) "Tema Tampilan" else "Theme",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = uiState.themeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.skyPrimary else colors.background,
                                    border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                    modifier = Modifier.clickable { onSetThemeMode(mode) }
                                ) {
                                    Text(
                                        text = mode.name,
                                        color = if (selected) Color.White else colors.textPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "${if (isId) "Kecepatan Suara TTS" else "TTS Speech Speed"}: ${String.format("%.1fx", uiState.ttsSpeed)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Slider(
                            value = uiState.ttsSpeed,
                            onValueChange = onSetTtsSpeed,
                            valueRange = 0.6f..1.4f
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(uiState.displayName) }
        var colorInput by remember { mutableStateOf(uiState.avatarColorHex) }

        Dialog(onDismissRequest = { showEditDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = colors.background) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = if (isId) "Edit Profil Lokal" else "Edit Local Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text(if (isId) "Nama Panggilan" else "Display Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isId) "Warna Aksesori Fuwa" else "Fuwa Accent Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AVATAR_COLORS.forEach { hex ->
                            val c = Color(android.graphics.Color.parseColor(hex))
                            Surface(
                                shape = CircleShape,
                                color = c,
                                border = if (colorInput == hex) BorderStroke(3.dp, colors.textPrimary) else null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { colorInput = hex }
                            ) {}
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Fuwari3DButton(
                        onClick = {
                            onUpdateProfile(nameInput, colorInput)
                            showEditDialog = false
                        },
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isId) "SIMPAN" else "SAVE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Fuwari3DCard(
        borderColor = accent.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(title, style = MaterialTheme.typography.labelMedium, color = FuwariTheme.colors.textSecondary)
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = FuwariTheme.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
