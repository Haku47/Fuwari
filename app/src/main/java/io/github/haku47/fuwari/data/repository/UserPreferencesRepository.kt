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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fuwari_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { EN, ID }

@Immutable
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.EN,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val showStrokeGuide: Boolean = true,
    val ttsSpeed: Float = 1.0f,
    val zenMode: Boolean = false,
    val deafFriendlyMode: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    val defaultPreferences = UserPreferences()

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_FURIGANA = booleanPreferencesKey("show_furigana")
        val SHOW_ROMAJI = booleanPreferencesKey("show_romaji")
        val SHOW_STROKE_GUIDE = booleanPreferencesKey("show_stroke_guide")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val ZEN_MODE = booleanPreferencesKey("zen_mode")
        val DEAF_FRIENDLY_MODE = booleanPreferencesKey("deaf_friendly_mode")
        val KANJI_SEED_VERSION = intPreferencesKey("kanji_seed_version")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.EN,
            showFurigana = prefs[Keys.SHOW_FURIGANA] ?: true,
            showRomaji = prefs[Keys.SHOW_ROMAJI] ?: true,
            showStrokeGuide = prefs[Keys.SHOW_STROKE_GUIDE] ?: true,
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            zenMode = prefs[Keys.ZEN_MODE] ?: false,
            deafFriendlyMode = prefs[Keys.DEAF_FRIENDLY_MODE] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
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

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setZenMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ZEN_MODE] = enabled }
    }

    suspend fun setDeafFriendlyMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEAF_FRIENDLY_MODE] = enabled }
    }

    suspend fun getKanjiSeedVersion(): Int =
        context.dataStore.data.first()[Keys.KANJI_SEED_VERSION] ?: 0

    suspend fun setKanjiSeedVersion(version: Int) {
        context.dataStore.edit { it[Keys.KANJI_SEED_VERSION] = version }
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
