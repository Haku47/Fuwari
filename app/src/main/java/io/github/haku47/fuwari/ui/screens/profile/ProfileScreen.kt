package io.github.haku47.fuwari.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.ThemeMode
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AVATAR_COLORS = listOf("#1CB0F6", "#58CC02", "#FF9600", "#CE82FF", "#FF4B4B", "#00B4D8")
private val JLPT_TIERS = listOf(
    Triple("N5", "#1CB0F6", "Beginner / Dasar"),
    Triple("N4", "#58CC02", "Elementary / Menengah Bawah"),
    Triple("N3", "#FF9600", "Intermediate / Menengah"),
    Triple("N2", "#CE82FF", "Upper-Int / Menengah Atas"),
    Triple("N1", "#FFC800", "Executive / Tingkat Tinggi")
)

@OptIn(ExperimentalLayoutApi::class)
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
    onSetDeafFriendlyMode: (Boolean) -> Unit,
    onSetTtsSpeed: (Float) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onExportSuccess: () -> Unit,
    onClearMessage: () -> Unit,
    onLogout: () -> Unit,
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
            .getOrDefault(colors.coralPrimary)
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Duolingo-style Hero Banner & Avatar Block
            item(key = "hero_banner") {
                Fuwari3DCard(
                    containerColor = avatarColor,
                    borderColor = avatarColor,
                    shadowColor = avatarColor.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Top row: Name & Action icons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.displayName,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.25f),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = "JLPT ${uiState.currentJlpt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { showEditDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit Profile",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Large Center Fuwa Character Avatar
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            FuwaMascot(
                                mood = MascotMood.HAPPY,
                                size = 120.dp,
                                accentColor = Color.White
                            )
                        }
                    }
                }
            }

            // Sub-header Bio & Quick Stats Row
            item(key = "sub_bio_row") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "@${uiState.displayName.lowercase().replace(" ", "_")} • ${if (isId) "PROFIL OFFLINE LOKAL" else "LOCAL OFFLINE PROFILE"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🇯🇵", fontSize = 18.sp)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "N5-N1",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary
                                )
                            }
                            Text(
                                text = if (isId) "Jalur Kursus" else "Course Track",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.completedLessonsCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) "Pelajaran" else "Lessons",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.kanjiMasteredCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isId) "Kanji Dikuasai" else "Mastered Kanji",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Primary Action Card (Backup & Restore)
            item(key = "backup_action_card") {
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
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isId) "EKSPOR BACKUP" else "EXPORT BACKUP", style = MaterialTheme.typography.labelMedium)
                    }

                    Fuwari3DButton(
                        onClick = { importLauncher.launch(arrayOf("application/json")) },
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isId) "IMPOR BACKUP" else "IMPORT BACKUP", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Summary Section ("RINGKASAN" / "SUMMARY")
            item(key = "summary_section") {
                Text(
                    text = if (isId) "RINGKASAN" else "SUMMARY",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textSecondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DuolingoSummaryTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${uiState.streakDays} ${if (isId) "hari" else "days"}",
                            label = if (isId) "Runtunan Streak" else "Streak Count",
                            accent = colors.flameOrange,
                            modifier = Modifier.weight(1f)
                        )
                        DuolingoSummaryTile(
                            icon = Icons.Rounded.Bolt,
                            value = "${uiState.totalXp} XP",
                            label = if (isId) "Total XP" else "Total XP",
                            accent = colors.goldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DuolingoSummaryTile(
                            icon = Icons.Rounded.AutoStories,
                            value = "${uiState.completedLessonsCount} ${if (isId) "selesai" else "done"}",
                            label = if (isId) "Pelajaran" else "Lessons",
                            accent = colors.skyPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        DuolingoSummaryTile(
                            icon = Icons.Rounded.Translate,
                            value = "${uiState.kanjiMasteredCount} ${if (isId) "kanji" else "kanji"}",
                            label = if (isId) "Dikuasai" else "Mastered",
                            accent = colors.matchaPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // JLPT Track Progress Section
            item(key = "jlpt_track_progress") {
                Text(
                    text = if (isId) "PROGRES JALUR JLPT" else "JLPT TRACK PROGRESS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textSecondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(10.dp))

                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        JLPT_TIERS.forEach { (level, hexColor, desc) ->
                            val barColor = remember(hexColor) { Color(android.graphics.Color.parseColor(hexColor)) }
                            val isCurrentLevel = level == uiState.currentJlpt
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "JLPT $level",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = barColor
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    if (isCurrentLevel) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = barColor.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = if (isId) "AKTIFF" else "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = barColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                FuwariProgressBar(
                                    progress = if (isCurrentLevel) 0.65f else if (level < uiState.currentJlpt) 1f else 0.15f,
                                    fillColor = barColor,
                                    trackColor = colors.cardBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Settings & Preferences Section
            item(key = "app_settings_section") {
                Text(
                    text = if (isId) "PENGATURAN" else "SETTINGS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textSecondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(10.dp))

                Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingToggleRow(
                            title = if (isId) "Mode Zen (Nyawa Tak Terbatas)" else "Zen Mode (Unlimited Hearts)",
                            checked = uiState.zenMode,
                            onCheckedChange = onSetZenMode
                        )
                        SettingToggleRow(
                            title = if (isId) "Mode Ramah Tunarungu (Tanpa Audio)" else "Deaf-Friendly Mode (No Audio)",
                            checked = uiState.deafFriendlyMode,
                            onCheckedChange = onSetDeafFriendlyMode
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

                        Spacer(Modifier.height(14.dp))

                        // Language Segmented Control
                        Text(
                            text = if (isId) "Bahasa Antarmuka" else "Interface Language",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = uiState.language == lang
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) colors.skyPrimary else colors.background,
                                    border = BorderStroke(1.5.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSetLanguage(lang) }
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.ID) "🇮🇩 Indonesia" else "🇬🇧 English",
                                        color = if (selected) Color.White else colors.textPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Theme Mode Control
                        Text(
                            text = if (isId) "Tema Tampilan" else "Theme Mode",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = uiState.themeMode == mode
                                val label = when (mode) {
                                    ThemeMode.SYSTEM -> if (isId) "Sistem" else "System"
                                    ThemeMode.LIGHT -> if (isId) "Terang" else "Light"
                                    ThemeMode.DARK -> if (isId) "Gelap" else "Dark"
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) colors.skyPrimary else colors.background,
                                    border = BorderStroke(1.5.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSetThemeMode(mode) }
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else colors.textPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // TTS Speech Speed Slider (hidden in Deaf-Friendly Mode)
                        if (uiState.deafFriendlyMode) {
                            Text(
                                text = if (isId) {
                                    "Audio dinonaktifkan. Soal dengar otomatis menjadi latihan visual & getaran haptik aktif."
                                } else {
                                    "Audio disabled. Listening exercises convert to visual mode with haptic feedback."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        } else {
                            Text(
                                text = "${if (isId) "Kecepatan Suara TTS" else "TTS Speech Speed"}: ${String.format("%.1fx", uiState.ttsSpeed)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Slider(
                                value = uiState.ttsSpeed,
                                onValueChange = onSetTtsSpeed,
                                valueRange = 0.6f..1.4f,
                                steps = 7
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Fuwari3DButton(
                            onClick = onLogout,
                            containerColor = colors.coralPrimary,
                            shadowColor = colors.coralShadow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isId) "KELUAR / GANTI AKUN" else "LOGOUT / SWITCH ACCOUNT",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Modal Dialog
    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(uiState.displayName) }
        var colorInput by remember { mutableStateOf(uiState.avatarColorHex) }

        Dialog(onDismissRequest = { showEditDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.background
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isId) "Edit Profil Lokal" else "Edit Local Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(16.dp))

                    val tempColor = remember(colorInput) {
                        runCatching { Color(android.graphics.Color.parseColor(colorInput)) }
                            .getOrDefault(colors.skyPrimary)
                    }
                    FuwaMascot(mood = MascotMood.HAPPY, size = 80.dp, accentColor = tempColor)

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text(if (isId) "Nama Panggilan" else "Display Name") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.skyPrimary,
                            unfocusedBorderColor = colors.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (isId) "Warna Aksesori Fuwa" else "Fuwa Accent Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AVATAR_COLORS.forEach { hex ->
                            val c = Color(android.graphics.Color.parseColor(hex))
                            Surface(
                                shape = CircleShape,
                                color = c,
                                border = if (colorInput == hex) BorderStroke(3.dp, colors.textPrimary) else null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { colorInput = hex }
                            ) {}
                        }
                    }

                    Spacer(Modifier.height(22.dp))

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
private fun DuolingoSummaryTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    Fuwari3DCard(
        containerColor = colors.surfaceCard,
        borderColor = accent.copy(alpha = 0.45f),
        shadowColor = accent.copy(alpha = 0.25f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = FuwariTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.skyPrimary,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.background
            )
        )
    }
}
