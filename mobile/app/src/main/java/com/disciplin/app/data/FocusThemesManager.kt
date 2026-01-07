package com.disciplin.app.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.themesDataStore by preferencesDataStore(name = "focus_themes")

/**
 * Focus Themes Manager
 * Visual ambience options for focus sessions
 * Creates pleasant environment while timer runs
 */
class FocusThemesManager(private val context: Context) {
    
    companion object {
        private val KEY_SELECTED_THEME = stringPreferencesKey("selected_theme")
        private val KEY_AUTO_DARK = booleanPreferencesKey("auto_dark_mode")
        private val KEY_AMOLED_MODE = booleanPreferencesKey("amoled_mode")
        private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        private val KEY_TIMER_STYLE = stringPreferencesKey("timer_style")
        private val KEY_ACCENT_COLOR = intPreferencesKey("accent_color")
    }
    
    /**
     * Available focus themes
     */
    enum class FocusTheme(
        val id: String,
        val displayName: String,
        val emoji: String,
        val description: String,
        val backgroundColor: Long,
        val accentColor: Long
    ) {
        MIDNIGHT(
            "midnight", "Midnight", "🌙",
            "Deep dark theme for late night focus",
            0xFF121212, 0xFF6200EE
        ),
        FOREST(
            "forest", "Forest", "🌲",
            "Calming green tones for nature vibes",
            0xFF1B3D2F, 0xFF4CAF50
        ),
        OCEAN(
            "ocean", "Ocean", "🌊",
            "Soothing blue depths for deep focus",
            0xFF0D1B2A, 0xFF2196F3
        ),
        SUNSET(
            "sunset", "Sunset", "🌅",
            "Warm orange gradients for evening study",
            0xFF2D1F3D, 0xFFFF5722
        ),
        MINIMAL(
            "minimal", "Minimal", "◻️",
            "Clean pure black for maximum focus",
            0xFF000000, 0xFFFFFFFF
        ),
        FOCUS_RED(
            "focus_red", "Focus Red", "🔴",
            "Intense red accents for power sessions",
            0xFF1A0A0A, 0xFFE53935
        ),
        ZEN(
            "zen", "Zen", "☯️",
            "Balanced neutral tones for calm",
            0xFF1E1E1E, 0xFF9E9E9E
        ),
        AURORA(
            "aurora", "Aurora", "🌌",
            "Gradient purple-green like northern lights",
            0xFF0F0C29, 0xFF24C6DC
        );
        
        // Extension properties to convert Long to Compose Color
        val background: Color get() = Color(backgroundColor)
        val accent: Color get() = Color(accentColor)
    }
    
    /**
     * Timer display styles
     */
    enum class TimerStyle(val displayName: String, val description: String) {
        CIRCLE_FULL("Full Circle", "Classic circular countdown"),
        CIRCULAR("Circular", "Classic circular countdown"),  // Alias
        CIRCLE_MINIMAL("Minimal Circle", "Thin ring only"),
        MINIMAL("Minimal", "Clean text only"),  // Alias
        DIGITAL("Digital", "Large numeric display"),
        PROGRESS_BAR("Progress Bar", "Horizontal progress"),
        FLIP_CLOCK("Flip Clock", "Retro flip-style numbers"),
        ANALOG("Analog", "Classic clock face")  // New
    }
    
    data class ThemeSettings(
        val selectedTheme: FocusTheme = FocusTheme.MIDNIGHT,
        val autoDarkMode: Boolean = true,
        val amoledMode: Boolean = false,
        val reduceMotion: Boolean = false,
        val timerStyle: TimerStyle = TimerStyle.CIRCLE_FULL,
        val accentColor: Int? = null
    )
    
    val settings: Flow<ThemeSettings> = context.themesDataStore.data.map { prefs ->
        ThemeSettings(
            selectedTheme = FocusTheme.entries.find { 
                it.id == prefs[KEY_SELECTED_THEME] 
            } ?: FocusTheme.MIDNIGHT,
            autoDarkMode = prefs[KEY_AUTO_DARK] ?: true,
            amoledMode = prefs[KEY_AMOLED_MODE] ?: false,
            reduceMotion = prefs[KEY_REDUCE_MOTION] ?: false,
            timerStyle = TimerStyle.entries.find {
                it.name == prefs[KEY_TIMER_STYLE]
            } ?: TimerStyle.CIRCLE_FULL,
            accentColor = prefs[KEY_ACCENT_COLOR]
        )
    }
    
    val selectedTheme: Flow<FocusTheme> = context.themesDataStore.data.map { prefs ->
        FocusTheme.entries.find { it.id == prefs[KEY_SELECTED_THEME] } ?: FocusTheme.MIDNIGHT
    }
    
    suspend fun setTheme(theme: FocusTheme) {
        context.themesDataStore.edit { prefs ->
            prefs[KEY_SELECTED_THEME] = theme.id
        }
    }
    
    suspend fun setTimerStyle(style: TimerStyle) {
        context.themesDataStore.edit { prefs ->
            prefs[KEY_TIMER_STYLE] = style.name
        }
    }
    
    suspend fun setAmoledMode(enabled: Boolean) {
        context.themesDataStore.edit { prefs ->
            prefs[KEY_AMOLED_MODE] = enabled
        }
    }
    
    suspend fun setReduceMotion(enabled: Boolean) {
        context.themesDataStore.edit { prefs ->
            prefs[KEY_REDUCE_MOTION] = enabled
        }
    }
    
    suspend fun updateSettings(settings: ThemeSettings) {
        context.themesDataStore.edit { prefs ->
            prefs[KEY_SELECTED_THEME] = settings.selectedTheme.id
            prefs[KEY_AUTO_DARK] = settings.autoDarkMode
            prefs[KEY_AMOLED_MODE] = settings.amoledMode
            prefs[KEY_REDUCE_MOTION] = settings.reduceMotion
            prefs[KEY_TIMER_STYLE] = settings.timerStyle.name
            settings.accentColor?.let { prefs[KEY_ACCENT_COLOR] = it }
        }
    }
    
    /**
     * Get themes by category
     */
    fun getThemesByMood(): Map<String, List<FocusTheme>> {
        return mapOf(
            "Dark & Focus" to listOf(FocusTheme.MIDNIGHT, FocusTheme.MINIMAL, FocusTheme.FOCUS_RED),
            "Nature" to listOf(FocusTheme.FOREST, FocusTheme.OCEAN, FocusTheme.SUNSET),
            "Calm" to listOf(FocusTheme.ZEN, FocusTheme.AURORA)
        )
    }
}

