package io.github.haku47.fuwari.data.repository

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.haku47.fuwari.core.stroke.StrokeSensitivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fuwari_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { EN, ID }
enum class LearningCourse(
    val code: String,
    val titleEn: String,
    val titleId: String,
    val subtitleEn: String,
    val subtitleId: String,
    val defaultTrack: String,
    val tracks: List<Pair<String, String>>
) {
    JAPANESE(
        code = "JP",
        titleEn = "Japanese",
        titleId = "Japanese (EN)",
        subtitleEn = "JLPT N5–N1 • From English (100% EN)",
        subtitleId = "JLPT N5–N1 • Dari Bahasa Inggris (100% EN)",
        defaultTrack = "N5",
        tracks = listOf("N5" to "N5", "N4" to "N4", "N3" to "N3", "N2" to "N2", "N1" to "N1")
    ),
    JAPANESE_ID(
        code = "JP",
        titleEn = "Japanese (ID)",
        titleId = "Bahasa Jepang",
        subtitleEn = "JLPT N5–N1 • From Indonesian",
        subtitleId = "JLPT N5–N1 • Dari Bahasa Indonesia",
        defaultTrack = "N5",
        tracks = listOf("N5" to "N5", "N4" to "N4", "N3" to "N3", "N2" to "N2", "N1" to "N1")
    ),
    ENGLISH(
        code = "EN",
        titleEn = "English (from Indonesian)",
        titleId = "Bahasa Inggris (dari Indonesia)",
        subtitleEn = "CEFR A1–B1 • Daily, Travel & Work",
        subtitleId = "CEFR A1–B1 • Harian, Wisata & Kerja",
        defaultTrack = "EN_A1",
        tracks = listOf("EN_A1" to "A1", "EN_A2" to "A2", "EN_B1" to "B1")
    ),
    JAVANESE(
        code = "JV",
        titleEn = "Javanese (from Indonesian)",
        titleId = "Basa Jawa (dari Indonesia)",
        subtitleEn = "Ngoko • Krama Inggil • Aksara Jawa",
        subtitleId = "Ngoko • Krama Inggil • Aksara Jawa",
        defaultTrack = "JV_NGOKO",
        tracks = listOf("JV_NGOKO" to "Ngoko", "JV_KRAMA" to "Krama", "JV_AKSARA" to "Aksara")
    ),
    KOREAN(
        code = "KR",
        titleEn = "Korean (from Indonesian)",
        titleId = "Bahasa Korea (dari Indonesia)",
        subtitleEn = "Hangul • TOPIK I • TOPIK II",
        subtitleId = "Hangul • TOPIK I • TOPIK II",
        defaultTrack = "KO_HANGUL",
        tracks = listOf("KO_HANGUL" to "Hangul", "KO_TOPIK1" to "TOPIK I", "KO_TOPIK2" to "TOPIK II")
    );

    val isJapaneseTrack: Boolean
        get() = this == JAPANESE || this == JAPANESE_ID

    val isIndonesianUi: Boolean
        get() = this != JAPANESE
}
enum class JapaneseFontScale(val multiplier: Float) {
    NORMAL(1.0f),
    LARGE(1.15f),
    EXTRA_LARGE(1.30f)
}

@Immutable
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.EN,
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val strokeSensitivity: StrokeSensitivity = StrokeSensitivity.NORMAL,
    val ttsSpeed: Float = 1.0f,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val fontScale: JapaneseFontScale = JapaneseFontScale.NORMAL,
    val highContrast: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    val defaultPreferences = UserPreferences()

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val ACTIVE_COURSE = stringPreferencesKey("active_course")
        val SHOW_FURIGANA = booleanPreferencesKey("show_furigana")
        val SHOW_ROMAJI = booleanPreferencesKey("show_romaji")
        val SHOW_STROKE_GUIDE = booleanPreferencesKey("show_stroke_guide")
        val STROKE_SENSITIVITY = stringPreferencesKey("stroke_sensitivity")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val ZEN_MODE = booleanPreferencesKey("zen_mode")
        val DEAF_FRIENDLY_MODE = booleanPreferencesKey("deaf_friendly_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val FONT_SCALE = stringPreferencesKey("japanese_font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val KANJI_SEED_VERSION = intPreferencesKey("kanji_seed_version")
        val DICTIONARY_SEED_VERSION = intPreferencesKey("dictionary_seed_version")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.EN,
            activeCourse = prefs[Keys.ACTIVE_COURSE]?.let { runCatching { LearningCourse.valueOf(it) }.getOrNull() } ?: LearningCourse.JAPANESE,
            showFurigana = prefs[Keys.SHOW_FURIGANA] ?: true,
            showRomaji = prefs[Keys.SHOW_ROMAJI] ?: true,
            showStrokeGuide = prefs[Keys.SHOW_STROKE_GUIDE] ?: true,
            strokeSensitivity = prefs[Keys.STROKE_SENSITIVITY]?.let {
                runCatching { StrokeSensitivity.valueOf(it) }.getOrNull()
            } ?: StrokeSensitivity.NORMAL,
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            zenMode = prefs[Keys.ZEN_MODE] ?: false,
            deafFriendlyMode = prefs[Keys.DEAF_FRIENDLY_MODE] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 20).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            fontScale = prefs[Keys.FONT_SCALE]?.let {
                runCatching { JapaneseFontScale.valueOf(it) }.getOrNull()
            } ?: JapaneseFontScale.NORMAL,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setActiveCourse(course: LearningCourse) {
        context.dataStore.edit { it[Keys.ACTIVE_COURSE] = course.name }
    }

    suspend fun setShowFurigana(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_FURIGANA] = enabled }
    }

    suspend fun setShowRomaji(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ROMAJI] = enabled }
    }

    suspend fun setShowStrokeGuide(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_STROKE_GUIDE] = enabled }
    }

    suspend fun setStrokeSensitivity(sensitivity: StrokeSensitivity) {
        context.dataStore.edit { it[Keys.STROKE_SENSITIVITY] = sensitivity.name }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setZenMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ZEN_MODE] = enabled }
    }

    suspend fun setDeafFriendlyMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEAF_FRIENDLY_MODE] = enabled }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            if (hour != null) prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            if (minute != null) prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setFontScale(scale: JapaneseFontScale) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.name }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun getKanjiSeedVersion(): Int =
        context.dataStore.data.first()[Keys.KANJI_SEED_VERSION] ?: 0

    suspend fun setKanjiSeedVersion(version: Int) {
        context.dataStore.edit { it[Keys.KANJI_SEED_VERSION] = version }
    }

    suspend fun getDictionarySeedVersion(): Int =
        context.dataStore.data.first()[Keys.DICTIONARY_SEED_VERSION] ?: 0

    suspend fun setDictionarySeedVersion(version: Int) {
        context.dataStore.edit { it[Keys.DICTIONARY_SEED_VERSION] = version }
    }

    suspend fun getCurriculumSeedVersion(level: String): Int =
        context.dataStore.data.first()[intPreferencesKey("curriculum_seed_${level.lowercase()}")] ?: 0

    suspend fun setCurriculumSeedVersion(level: String, version: Int) {
        context.dataStore.edit { it[intPreferencesKey("curriculum_seed_${level.lowercase()}")] = version }
    }

    suspend fun getAccountSnapshot(userId: String): String? =
        context.dataStore.data.first()[stringPreferencesKey("account_snapshot_$userId")]

    suspend fun saveAccountSnapshot(userId: String, backupJson: String) {
        context.dataStore.edit { it[stringPreferencesKey("account_snapshot_$userId")] = backupJson }
    }
}
