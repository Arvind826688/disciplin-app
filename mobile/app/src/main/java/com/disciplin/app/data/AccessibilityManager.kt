package com.disciplin.app.data

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.accessibilityDataStore by preferencesDataStore(name = "accessibility_settings")

/**
 * Accessibility Manager
 * Voice prompts, reduced motion, large touch targets, haptic feedback
 */
class AccessibilityManager(private val context: Context) {
    
    companion object {
        private val KEY_VOICE_PROMPTS = booleanPreferencesKey("voice_prompts_enabled")
        private val KEY_REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        private val KEY_LARGE_TOUCH = booleanPreferencesKey("large_touch_targets")
        private val KEY_HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        private val KEY_HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        private val KEY_SPEECH_RATE = floatPreferencesKey("speech_rate")
        private val KEY_SCREEN_READER_MODE = booleanPreferencesKey("screen_reader_mode")
    }
    
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false
    
    data class AccessibilitySettings(
        val voicePromptsEnabled: Boolean = false,
        val reducedMotion: Boolean = false,
        val largeTouchTargets: Boolean = false,
        val hapticFeedback: Boolean = true,
        val highContrast: Boolean = false,
        val speechRate: Float = 1.0f,
        val screenReaderMode: Boolean = false
    )
    
    val settings: Flow<AccessibilitySettings> = context.accessibilityDataStore.data.map { prefs ->
        AccessibilitySettings(
            voicePromptsEnabled = prefs[KEY_VOICE_PROMPTS] ?: false,
            reducedMotion = prefs[KEY_REDUCED_MOTION] ?: false,
            largeTouchTargets = prefs[KEY_LARGE_TOUCH] ?: false,
            hapticFeedback = prefs[KEY_HAPTIC_FEEDBACK] ?: true,
            highContrast = prefs[KEY_HIGH_CONTRAST] ?: false,
            speechRate = prefs[KEY_SPEECH_RATE] ?: 1.0f,
            screenReaderMode = prefs[KEY_SCREEN_READER_MODE] ?: false
        )
    }
    
    /**
     * Initialize Text-to-Speech
     */
    fun initTts(onReady: () -> Unit = {}) {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
                isTtsReady = true
                onReady()
            }
        }
    }
    
    /**
     * Speak text (voice prompt)
     */
    fun speak(text: String, queueMode: Int = TextToSpeech.QUEUE_FLUSH) {
        if (!isTtsReady) return
        textToSpeech?.speak(text, queueMode, null, "utterance_${System.currentTimeMillis()}")
    }
    
    /**
     * Voice prompts for common actions
     */
    object VoicePrompts {
        const val SESSION_STARTED = "Focus session started"
        const val SESSION_PAUSED = "Session paused"
        const val SESSION_RESUMED = "Session resumed"
        const val SESSION_COMPLETED = "Congratulations! Focus session completed"
        const val APP_BLOCKED = "App blocked during focus session"
        const val BREAK_TIME = "Time for a break"
        const val STREAK_REMINDER = "Don't forget your daily focus session"
        const val ACHIEVEMENT_UNLOCKED = "Achievement unlocked"
        
        fun timerUpdate(minutesRemaining: Int): String {
            return when {
                minutesRemaining == 1 -> "One minute remaining"
                minutesRemaining == 5 -> "Five minutes remaining"
                minutesRemaining == 10 -> "Ten minutes remaining"
                minutesRemaining % 15 == 0 -> "$minutesRemaining minutes remaining"
                else -> ""
            }
        }
    }
    
    /**
     * Announce session start
     */
    fun announceSessionStart(durationMinutes: Int) {
        speak("Focus session started. Duration: $durationMinutes minutes.")
    }
    
    /**
     * Announce session complete
     */
    fun announceSessionComplete(focusMinutes: Int) {
        speak("Congratulations! You focused for $focusMinutes minutes.")
    }
    
    /**
     * Announce time remaining
     */
    fun announceTimeRemaining(minutes: Int) {
        val prompt = VoicePrompts.timerUpdate(minutes)
        if (prompt.isNotEmpty()) {
            speak(prompt)
        }
    }
    
    /**
     * Play haptic feedback
     */
    fun playHaptic(type: HapticType) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (type) {
                HapticType.LIGHT_TAP -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticType.MEDIUM_TAP -> VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticType.HEAVY_TAP -> VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticType.SUCCESS -> VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1)
                HapticType.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 200, 100, 200), -1)
                HapticType.WARNING -> VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            when (type) {
                HapticType.LIGHT_TAP -> vibrator.vibrate(50)
                HapticType.MEDIUM_TAP -> vibrator.vibrate(100)
                HapticType.HEAVY_TAP -> vibrator.vibrate(200)
                HapticType.SUCCESS -> vibrator.vibrate(longArrayOf(0, 100, 50, 100), -1)
                HapticType.ERROR -> vibrator.vibrate(longArrayOf(0, 200, 100, 200, 100, 200), -1)
                HapticType.WARNING -> vibrator.vibrate(300)
            }
        }
    }
    
    enum class HapticType {
        LIGHT_TAP,
        MEDIUM_TAP,
        HEAVY_TAP,
        SUCCESS,
        ERROR,
        WARNING
    }
    
    /**
     * Get touch target size modifier
     */
    fun getTouchTargetSize(settings: AccessibilitySettings): Int {
        return if (settings.largeTouchTargets) 56 else 48 // dp
    }
    
    /**
     * Get animation duration modifier
     */
    fun getAnimationDuration(settings: AccessibilitySettings, baseDuration: Int): Int {
        return if (settings.reducedMotion) 0 else baseDuration
    }
    
    /**
     * Update settings
     */
    suspend fun updateSettings(newSettings: AccessibilitySettings) {
        context.accessibilityDataStore.edit { prefs ->
            prefs[KEY_VOICE_PROMPTS] = newSettings.voicePromptsEnabled
            prefs[KEY_REDUCED_MOTION] = newSettings.reducedMotion
            prefs[KEY_LARGE_TOUCH] = newSettings.largeTouchTargets
            prefs[KEY_HAPTIC_FEEDBACK] = newSettings.hapticFeedback
            prefs[KEY_HIGH_CONTRAST] = newSettings.highContrast
            prefs[KEY_SPEECH_RATE] = newSettings.speechRate
            prefs[KEY_SCREEN_READER_MODE] = newSettings.screenReaderMode
        }
        
        // Update TTS rate
        textToSpeech?.setSpeechRate(newSettings.speechRate)
    }
    
    /**
     * Clean up TTS
     */
    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isTtsReady = false
    }
}

