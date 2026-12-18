package com.dinesh.arc.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dinesh.arc.data.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lumina_settings")

data class UserReaderSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appFont: String = "Space Grotesk",
    val headingFont: String = "Space Grotesk",
    val readingFont: String = "Inter",
    val appScale: Float = 1.0f,
    val hapticsIntensity: Float = 0.33f,
    val fontSize: Float = 18f,
    val lineSpacingMultiplier: Float = 1.6f,
    val letterSpacingSp: Float = 0.0f,
    val customFontColorHex: String = "",
    val customBackgroundColorHex: String = "",
    val offlineDownloads: Boolean = true
)

class SettingsRepository(private val context: Context) {
    private val THEME_KEY = stringPreferencesKey("app_theme")
    private val APP_FONT_KEY = stringPreferencesKey("app_font")
    private val HEADING_FONT_KEY = stringPreferencesKey("heading_font")
    private val READING_FONT_KEY = stringPreferencesKey("reading_font")
    private val APP_SCALE_KEY = floatPreferencesKey("app_scale")
    private val HAPTICS_INTENSITY_KEY = floatPreferencesKey("haptics_intensity")
    private val FONT_SIZE_KEY = floatPreferencesKey("font_size")
    private val LINE_SPACING_KEY = floatPreferencesKey("line_spacing")
    private val LETTER_SPACING_KEY = floatPreferencesKey("letter_spacing")
    private val CUSTOM_FONT_COLOR_KEY = stringPreferencesKey("custom_font_color")
    private val CUSTOM_BG_COLOR_KEY = stringPreferencesKey("custom_bg_color")
    private val OFFLINE_DOWNLOADS_KEY = booleanPreferencesKey("offline_downloads")

    val settingsFlow: Flow<UserReaderSettings> = context.dataStore.data.map { preferences ->
        val themeStr = preferences[THEME_KEY] ?: AppThemeMode.SYSTEM.name
        val theme = try {
            AppThemeMode.valueOf(themeStr)
        } catch (e: Exception) {
            AppThemeMode.SYSTEM
        }
        UserReaderSettings(
            themeMode = theme,
            appFont = preferences[APP_FONT_KEY] ?: "Space Grotesk",
            headingFont = preferences[HEADING_FONT_KEY] ?: "Space Grotesk",
            readingFont = preferences[READING_FONT_KEY] ?: "Inter",
            appScale = preferences[APP_SCALE_KEY] ?: 1.0f,
            hapticsIntensity = preferences[HAPTICS_INTENSITY_KEY] ?: 0.33f,
            fontSize = preferences[FONT_SIZE_KEY] ?: 18f,
            lineSpacingMultiplier = preferences[LINE_SPACING_KEY] ?: 1.6f,
            letterSpacingSp = preferences[LETTER_SPACING_KEY] ?: 0.0f,
            customFontColorHex = preferences[CUSTOM_FONT_COLOR_KEY] ?: "",
            customBackgroundColorHex = preferences[CUSTOM_BG_COLOR_KEY] ?: "",
            offlineDownloads = preferences[OFFLINE_DOWNLOADS_KEY] ?: true
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = mode.name
        }
    }

    suspend fun setAppFont(fontName: String) {
        context.dataStore.edit { preferences ->
            preferences[APP_FONT_KEY] = fontName
        }
    }

    suspend fun setHeadingFont(fontName: String) {
        context.dataStore.edit { preferences ->
            preferences[HEADING_FONT_KEY] = fontName
        }
    }

    suspend fun setReadingFont(fontName: String) {
        context.dataStore.edit { preferences ->
            preferences[READING_FONT_KEY] = fontName
        }
    }

    suspend fun setAppScale(scale: Float) {
        context.dataStore.edit { preferences ->
            preferences[APP_SCALE_KEY] = scale
        }
    }

    suspend fun setHapticsIntensity(intensity: Float) {
        context.dataStore.edit { preferences ->
            preferences[HAPTICS_INTENSITY_KEY] = intensity
        }
    }

    suspend fun setCustomFontColor(colorHex: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_FONT_COLOR_KEY] = colorHex
        }
    }

    suspend fun setCustomBackgroundColor(colorHex: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_BG_COLOR_KEY] = colorHex
        }
    }

    suspend fun resetCustomColors() {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_FONT_COLOR_KEY] = ""
            preferences[CUSTOM_BG_COLOR_KEY] = ""
        }
    }

    suspend fun setFontSize(size: Float) {
        context.dataStore.edit { preferences ->
            preferences[FONT_SIZE_KEY] = size
        }
    }

    suspend fun setLineSpacing(spacing: Float) {
        context.dataStore.edit { preferences ->
            preferences[LINE_SPACING_KEY] = spacing
        }
    }

    suspend fun setLetterSpacing(spacing: Float) {
        context.dataStore.edit { preferences ->
            preferences[LETTER_SPACING_KEY] = spacing
        }
    }

    suspend fun setOfflineDownloads(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[OFFLINE_DOWNLOADS_KEY] = enabled
        }
    }
}
