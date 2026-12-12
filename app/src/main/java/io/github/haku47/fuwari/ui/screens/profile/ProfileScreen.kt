package io.github.haku47.fuwari.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.material3.VerticalDivider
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
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.JapaneseFontScale
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ThemeMode
import java.time.LocalDate
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AVATAR_COLORS = listOf("#6C7BFF", "#2EC4B6", "#FF6B8B", "#FFA94D", "#B388FF", "#F4C430")
private data class CourseTierInfo(
    val trackId: String,
    val label: String,
    val hexColor: String,
    val descEn: String,
    val descId: String
)

private val JP_TIERS = listOf(
    CourseTierInfo("N5", "JLPT N5", "#6C7BFF", "Beginner", "Dasar"),
    CourseTierInfo("N4", "JLPT N4", "#2EC4B6", "Elementary", "Menengah Bawah"),
    CourseTierInfo("N3", "JLPT N3", "#FFA94D", "Intermediate", "Menengah"),
    CourseTierInfo("N2", "JLPT N2", "#B388FF", "Upper-Intermediate", "Menengah Atas"),
    CourseTierInfo("N1", "JLPT N1", "#F4C430", "Advanced", "Tingkat Tinggi")
)

private val EN_TIERS = listOf(
    CourseTierInfo("EN_A1", "CEFR A1", "#6C7BFF", "Beginner", "Dasar"),
    CourseTierInfo("EN_A2", "CEFR A2", "#2EC4B6", "Elementary", "Menengah Bawah"),
    CourseTierInfo("EN_B1", "CEFR B1", "#B388FF", "Intermediate", "Menengah")
)

private val JV_TIERS = listOf(
    CourseTierInfo("JV_NGOKO", "Ngoko", "#F4C430", "Everyday Casual", "Percakapan Akrab"),
    CourseTierInfo("JV_KRAMA", "Krama Inggil", "#6C7BFF", "Polite Honorifics", "Unggah-Ungguh Halus"),
    CourseTierInfo("JV_AKSARA", "Aksara Jawa", "#2EC4B6", "Hanacaraka Script", "Hanacaraka & Sandhangan")
)

private val KO_TIERS = listOf(
    CourseTierInfo("KO_HANGUL", "Hangul (한글)", "#FB7185", "Alphabet & Batchim", "Abjad & Batchim"),
    CourseTierInfo("KO_TOPIK1", "TOPIK I", "#38BDF8", "Beginner Daily", "Dasar Sehari-hari"),
    CourseTierInfo("KO_TOPIK2", "TOPIK II", "#B388FF", "Intermediate & Work", "Menengah & Kerja")
)

private enum class ProfileSectionTab { OVERVIEW, SETTINGS }

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onUpdateProfile: (String, String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetShowFurigana: (Boolean) -> Unit,
    onSetShowRomaji: (Boolean) -> Unit,
    onSetShowStrokeGuide: (Boolean) -> Unit,
    onSetStrokeSensitivity: (StrokeSensitivity) -> Unit = {},
    onSetZenMode: (Boolean) -> Unit,
    onSetDeafFriendlyMode: (Boolean) -> Unit,
    onSetTtsSpeed: (Float) -> Unit,
    onSetReminder: (Boolean, Int?, Int?) -> Unit = { _, _, _ -> },
    onSetFontScale: (JapaneseFontScale) -> Unit = {},
    onSetHighContrast: (Boolean) -> Unit = {},
    onGenerateBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onExportSuccess: () -> Unit,
    onClearMessage: () -> Unit,
    onOpenAbout: () -> Unit = {},
    onLogout: () -> Unit,
    openSettingsDirectly: Boolean = false,
    tabRequestNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    val isId = uiState.activeCourse.isIndonesianUi
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditDialog by remember { mutableStateOf(false) }
    var activeTab by remember {
        mutableStateOf(if (openSettingsDirectly) ProfileSectionTab.SETTINGS else ProfileSectionTab.OVERVIEW)
    }

    LaunchedEffect(openSettingsDirectly, tabRequestNonce) {
        activeTab = if (openSettingsDirectly) ProfileSectionTab.SETTINGS else ProfileSectionTab.OVERVIEW
    }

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
        topBar = {
            Surface(
                color = colors.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = avatarColor.copy(alpha = 0.16f),
                            border = BorderStroke(2.dp, avatarColor),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FuwaMascot(
                                    mood = MascotMood.HAPPY,
                                    size = 40.dp,
                                    accentColor = avatarColor
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "@${uiState.displayName.lowercase().replace(" ", "_")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.skyContainer
                                ) {
                                    Text(
                                        text = "JLPT ${uiState.currentJlpt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyPrimary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = colors.textSecondary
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
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Single Unified Stats Strip (No Bento Overload)
            item(key = "stats_strip") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatStripItem(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${uiState.streakDays}",
                            label = if (isId) "Streak" else "Streak",
                            tint = colors.flameOrange,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = colors.cardBorder)
                        StatStripItem(
                            icon = Icons.Rounded.Bolt,
                            value = "${uiState.totalXp}",
                            label = "XP",
                            tint = colors.goldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = colors.cardBorder)
                        StatStripItem(
                            icon = Icons.Rounded.AutoStories,
                            value = "${uiState.completedLessonsCount}",
                            label = if (isId) "Pelajaran" else "Lessons",
                            tint = colors.skyPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = colors.cardBorder)
                        StatStripItem(
                            icon = Icons.Rounded.Translate,
                            value = "${uiState.kanjiMasteredCount}",
                            label = when (uiState.activeCourse) {
                                LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> "Kanji"
                                LearningCourse.ENGLISH -> if (isId) "Kata" else "Words"
                                LearningCourse.JAVANESE -> "Aksara"
                                LearningCourse.KOREAN -> "Hangul"
                            },
                            tint = colors.matchaPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Clean 2-Tab Segmented Switcher (Overview | Settings)
            item(key = "profile_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        ProfileSectionTab.OVERVIEW to (if (isId) "Ringkasan" else "Overview"),
                        ProfileSectionTab.SETTINGS to (if (isId) "Pengaturan" else "Settings")
                    )
                    tabs.forEach { (tab, label) ->
                        val selected = activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) colors.skyPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = tab }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            if (activeTab == ProfileSectionTab.OVERVIEW) {
                // Dynamic Course Track Progress List (JLPT / CEFR English / Basa Jawa)
                item(key = "jlpt_track_progress") {
                    val trackTitle = when (uiState.activeCourse) {
                        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> if (isId) "JALUR JLPT (BAHASA JEPANG)" else "JLPT TRACK (JAPANESE)"
                        LearningCourse.ENGLISH -> if (isId) "JALUR CEFR (BAHASA INGGRIS)" else "ENGLISH CEFR TRACK"
                        LearningCourse.JAVANESE -> if (isId) "JALUR BASA JAWA" else "JAVANESE TRACK (BASA JAWA)"
                        LearningCourse.KOREAN -> if (isId) "JALUR TOPIK (BAHASA KOREA)" else "TOPIK TRACK (KOREAN)"
                    }
                    val activeTiers = when (uiState.activeCourse) {
                        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> JP_TIERS
                        LearningCourse.ENGLISH -> EN_TIERS
                        LearningCourse.JAVANESE -> JV_TIERS
                        LearningCourse.KOREAN -> KO_TIERS
                    }
                    SectionLabel(trackTitle)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            activeTiers.forEach { tier ->
                                val barColor = remember(tier.hexColor) { Color(android.graphics.Color.parseColor(tier.hexColor)) }
                                val isCurrentLevel = tier.trackId == uiState.currentJlpt
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = tier.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = barColor
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = if (isId) tier.descId else tier.descEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.textSecondary
                                            )
                                        }
                                        if (isCurrentLevel) {
                                            Text(
                                                text = if (isId) "AKTIF" else "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = barColor
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    val levelProgress = uiState.jlptProgressMap[tier.trackId] ?: 0f
                                    FuwariProgressBar(
                                        progress = levelProgress,
                                        fillColor = barColor,
                                        trackColor = colors.cardBorder,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Activity Streak Heatmap (12 Weeks / 84 Days) - v1.0.7
                item(key = "activity_heatmap") {
                    SectionLabel(if (isId) "KALENDER AKTIVITAS (12 MINGGU)" else "ACTIVITY HEATMAP (12 WEEKS)")
                    Spacer(Modifier.height(8.dp))
                    ActivityHeatmapCard(
                        streakHistoryEpochDays = uiState.streakHistoryEpochDays,
                        dailyActivityMap = uiState.dailyActivityMap,
                        isIndonesian = isId
                    )
                }

                // Local Backup & Restore (Clean Outlined Row)
                item(key = "backup_section") {
                    SectionLabel(if (isId) "DATA & BACKUP LOKAL" else "LOCAL DATA & BACKUP")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("fuwari_backup.json") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, colors.skyPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = colors.skyPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isId) "Ekspor JSON" else "Export JSON", color = colors.skyPrimary, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, colors.matchaPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = colors.matchaPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isId) "Impor JSON" else "Import JSON", color = colors.matchaPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Settings Tab: Clean Grouped Preference Lists
                item(key = "settings_learning") {
                    SectionLabel(if (isId) "PEMBELAJARAN & AKSESIBILITAS" else "LEARNING & ACCESSIBILITY")
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            SettingToggleRow(
                                title = if (isId) "Mode Zen (Nyawa Tak Terbatas)" else "Zen Mode (Unlimited Hearts)",
                                checked = uiState.zenMode,
                                onCheckedChange = onSetZenMode
                            )
                            HorizontalDivider(color = colors.cardBorder)
                            SettingToggleRow(
                                title = if (isId) "Mode Ramah Tunarungu (Tanpa Audio)" else "Deaf-Friendly Mode (No Audio)",
                                checked = uiState.deafFriendlyMode,
                                onCheckedChange = onSetDeafFriendlyMode
                            )
                            HorizontalDivider(color = colors.cardBorder)
                            if (uiState.activeCourse.isJapaneseTrack) {
                                SettingToggleRow(
                                    title = if (isId) "Tampilkan Furigana" else "Show Furigana",
                                    checked = uiState.showFurigana,
                                    onCheckedChange = onSetShowFurigana
                                )
                                HorizontalDivider(color = colors.cardBorder)
                                SettingToggleRow(
                                    title = if (isId) "Tampilkan Romaji" else "Show Romaji",
                                    checked = uiState.showRomaji,
                                    onCheckedChange = onSetShowRomaji
                                )
                                HorizontalDivider(color = colors.cardBorder)
                                SettingToggleRow(
                                    title = if (isId) "Panduan Goresan Kanji" else "Kanji Stroke Guide",
                                    checked = uiState.showStrokeGuide,
                                    onCheckedChange = onSetShowStrokeGuide
                                )
                                HorizontalDivider(color = colors.cardBorder)

                                // Stroke Sensitivity Selector (v1.0.4)
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isId) "Sensitivitas Validasi Goresan" else "Stroke Validation Sensitivity",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            StrokeSensitivity.STRICT to (if (isId) "Ketat" else "Strict"),
                                            StrokeSensitivity.NORMAL to "Normal",
                                            StrokeSensitivity.RELAXED to (if (isId) "Santai" else "Relaxed")
                                        ).forEach { (mode, label) ->
                                            val selected = uiState.strokeSensitivity == mode
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) colors.skyPrimary else colors.background,
                                                border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onSetStrokeSensitivity(mode) }
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) Color.White else colors.textSecondary,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = colors.cardBorder)
                            }

                            // Offline Daily Study Reminder (v1.0.8)
                            SettingToggleRow(
                                title = if (isId) "Pengingat Belajar Harian (Offline)" else "Daily Study Reminder (Offline)",
                                checked = uiState.reminderEnabled,
                                onCheckedChange = { enabled ->
                                    onSetReminder(enabled, uiState.reminderHour, uiState.reminderMinute)
                                }
                            )
                            if (uiState.reminderEnabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(8, 19, 20, 21).forEach { hour ->
                                        val selected = uiState.reminderHour == hour
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) colors.skyPrimary else colors.background,
                                            border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSetReminder(true, hour, 0) }
                                        ) {
                                            Text(
                                                text = String.format("%02d:00", hour),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else colors.textSecondary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.cardBorder)

                            // Japanese Font Scale & High Contrast (v1.0.9)
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isId) "Ukuran Font Teks & Aksara" else "Text & Script Font Size",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        JapaneseFontScale.NORMAL to "Normal",
                                        JapaneseFontScale.LARGE to (if (isId) "Besar" else "Large"),
                                        JapaneseFontScale.EXTRA_LARGE to "XL"
                                    ).forEach { (scale, label) ->
                                        val selected = uiState.fontScale == scale
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) colors.skyPrimary else colors.background,
                                            border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSetFontScale(scale) }
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else colors.textSecondary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.cardBorder)
                            SettingToggleRow(
                                title = if (isId) "Mode Kontras Tinggi" else "High Contrast Mode",
                                checked = uiState.highContrast,
                                onCheckedChange = onSetHighContrast
                            )
                            HorizontalDivider(color = colors.cardBorder)

                            Column(modifier = Modifier.padding(vertical = 10.dp)) {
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
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Slider(
                                        value = uiState.ttsSpeed,
                                        onValueChange = onSetTtsSpeed,
                                        valueRange = 0.6f..1.4f,
                                        steps = 7
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "settings_appearance") {
                    SectionLabel(if (isId) "TAMPILAN" else "APPEARANCE")
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isId) "Tema Tampilan" else "Theme Mode",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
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
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colors.skyPrimary else colors.background,
                                        border = BorderStroke(1.dp, if (selected) colors.skyPrimary else colors.cardBorder),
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
                        }
                    }
                }

                item(key = "settings_account") {
                    SectionLabel(if (isId) "AKUN & TENTANG" else "ACCOUNT & ABOUT")
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenAbout,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, colors.skyPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.skyPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isId) "TENTANG FUWARI & LISENSI" else "ABOUT FUWARI & LICENSES",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, colors.coralPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.coralPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isId) "KELUAR / GANTI AKUN" else "LOGOUT / SWITCH ACCOUNT",
                            fontWeight = FontWeight.Bold
                        )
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
                color = colors.background,
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (isId) "Ubah Profil" else "Edit Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(14.dp))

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
                                    .size(38.dp)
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
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = FuwariTheme.colors.textSecondary,
        letterSpacing = 1.1.sp
    )
}

@Composable
private fun StatStripItem(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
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
            style = MaterialTheme.typography.bodyMedium,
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

@Composable
private fun ActivityHeatmapCard(
    streakHistoryEpochDays: List<Long>,
    dailyActivityMap: Map<Long, Int>,
    isIndonesian: Boolean
) {
    val colors = FuwariTheme.colors
    val today = remember { LocalDate.now().toEpochDay() }
    val activeDays = remember(streakHistoryEpochDays, dailyActivityMap) {
        val merged = dailyActivityMap.toMutableMap()
        streakHistoryEpochDays.forEach { day ->
            if (!merged.containsKey(day)) merged[day] = 20
        }
        merged
    }
    val weeks = 12
    val totalDays = weeks * 7
    val startDay = today - (totalDays - 1)
    val activeCount = remember(activeDays, startDay, today) {
        (startDay..today).count { (activeDays[it] ?: 0) > 0 }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isIndonesian) "$activeCount hari aktif" else "$activeCount active days",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (isIndonesian) "84 hari terakhir" else "Last 84 days",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (week in 0 until weeks) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (dayOfWeek in 0 until 7) {
                            val epochDay = startDay + (week * 7 + dayOfWeek)
                            val xp = activeDays[epochDay] ?: 0
                            val cellColor = when {
                                xp <= 0 -> colors.background
                                xp < 30 -> colors.matchaPrimary.copy(alpha = 0.35f)
                                xp < 80 -> colors.matchaPrimary.copy(alpha = 0.65f)
                                else -> colors.matchaPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .background(cellColor, RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}
