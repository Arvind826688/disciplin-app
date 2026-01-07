package com.disciplin.app.data

import android.content.Context
import android.media.MediaPlayer
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.audioDataStore by preferencesDataStore(name = "audio_preferences")

/**
 * Manages ambient sounds and focus music for sessions
 * Includes: Rain, Forest, Ocean, Lo-Fi, White Noise, etc.
 */
class AmbientSoundManager(private val context: Context) {
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentSound: AmbientSound? = null
    
    companion object {
        private val KEY_SELECTED_SOUND = stringPreferencesKey("selected_sound")
        private val KEY_VOLUME = floatPreferencesKey("ambient_volume")
        private val KEY_AUTO_PLAY = booleanPreferencesKey("auto_play_ambient")
        private val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }
    
    /**
     * Available ambient sounds
     */
    enum class AmbientSound(
        val id: String,
        val displayName: String,
        val emoji: String,
        val description: String,
        val category: SoundCategory
    ) {
        // Nature sounds
        RAIN("rain", "Rain", "🌧️", "Calming rain sounds", SoundCategory.NATURE),
        FOREST("forest", "Forest", "🌲", "Birds and forest ambiance", SoundCategory.NATURE),
        OCEAN("ocean", "Ocean Waves", "🌊", "Relaxing ocean waves", SoundCategory.NATURE),
        THUNDER("thunder", "Thunderstorm", "⛈️", "Distant thunder and rain", SoundCategory.NATURE),
        FIRE("fire", "Fireplace", "🔥", "Crackling fire sounds", SoundCategory.NATURE),
        WIND("wind", "Wind", "💨", "Gentle wind sounds", SoundCategory.NATURE),
        
        // Focus sounds
        WHITE_NOISE("white_noise", "White Noise", "📻", "Consistent background noise", SoundCategory.FOCUS),
        BROWN_NOISE("brown_noise", "Brown Noise", "🟤", "Deeper, rumbling noise", SoundCategory.FOCUS),
        PINK_NOISE("pink_noise", "Pink Noise", "🩷", "Balanced frequency noise", SoundCategory.FOCUS),
        BINAURAL("binaural", "Binaural Beats", "🧠", "Focus-enhancing frequencies", SoundCategory.FOCUS),
        
        // Lo-Fi / Music
        LOFI("lofi", "Lo-Fi Beats", "🎵", "Chill study music", SoundCategory.MUSIC),
        PIANO("piano", "Piano", "🎹", "Soft piano melodies", SoundCategory.MUSIC),
        AMBIENT("ambient", "Ambient", "🎧", "Atmospheric soundscapes", SoundCategory.MUSIC),
        
        // Cafe / Urban
        CAFE("cafe", "Coffee Shop", "☕", "Cafe background chatter", SoundCategory.URBAN),
        LIBRARY("library", "Library", "📚", "Quiet library ambiance", SoundCategory.URBAN),
        
        // Silence
        NONE("none", "No Sound", "🔇", "Complete silence", SoundCategory.OTHER)
    }
    
    enum class SoundCategory(val displayName: String) {
        NATURE("Nature"),
        FOCUS("Focus Sounds"),
        MUSIC("Music"),
        URBAN("Urban"),
        OTHER("Other")
    }
    
    val selectedSound: Flow<AmbientSound> = context.audioDataStore.data.map { prefs ->
        val soundId = prefs[KEY_SELECTED_SOUND] ?: AmbientSound.NONE.id
        AmbientSound.entries.find { it.id == soundId } ?: AmbientSound.NONE
    }
    
    val volume: Flow<Float> = context.audioDataStore.data.map { prefs ->
        prefs[KEY_VOLUME] ?: 0.5f
    }
    
    val autoPlay: Flow<Boolean> = context.audioDataStore.data.map { prefs ->
        prefs[KEY_AUTO_PLAY] ?: true
    }
    
    val soundEnabled: Flow<Boolean> = context.audioDataStore.data.map { prefs ->
        prefs[KEY_SOUND_ENABLED] ?: true
    }
    
    suspend fun selectSound(sound: AmbientSound) {
        context.audioDataStore.edit { prefs ->
            prefs[KEY_SELECTED_SOUND] = sound.id
        }
    }
    
    suspend fun setVolume(volume: Float) {
        context.audioDataStore.edit { prefs ->
            prefs[KEY_VOLUME] = volume.coerceIn(0f, 1f)
        }
        mediaPlayer?.setVolume(volume, volume)
    }
    
    suspend fun setAutoPlay(enabled: Boolean) {
        context.audioDataStore.edit { prefs ->
            prefs[KEY_AUTO_PLAY] = enabled
        }
    }
    
    suspend fun setSoundEnabled(enabled: Boolean) {
        context.audioDataStore.edit { prefs ->
            prefs[KEY_SOUND_ENABLED] = enabled
        }
        if (!enabled) {
            stopSound()
        }
    }
    
    /**
     * Start playing selected ambient sound
     */
    fun playSound(sound: AmbientSound, volume: Float = 0.5f) {
        if (sound == AmbientSound.NONE) {
            stopSound()
            return
        }
        
        stopSound()
        currentSound = sound
        
        // In production, load actual audio resources
        // For now, this is a placeholder that would load from res/raw
        try {
            // mediaPlayer = MediaPlayer.create(context, getResourceForSound(sound))
            // mediaPlayer?.isLooping = true
            // mediaPlayer?.setVolume(volume, volume)
            // mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Stop current sound
     */
    fun stopSound() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentSound = null
    }
    
    /**
     * Pause current sound
     */
    fun pauseSound() {
        mediaPlayer?.pause()
    }
    
    /**
     * Resume paused sound
     */
    fun resumeSound() {
        mediaPlayer?.start()
    }
    
    fun isPlaying(): Boolean = mediaPlayer?.isPlaying ?: false
    
    fun getCurrentSound(): AmbientSound? = currentSound
    
    /**
     * Get sounds by category
     */
    fun getSoundsByCategory(): Map<SoundCategory, List<AmbientSound>> {
        return AmbientSound.entries
            .filter { it != AmbientSound.NONE }
            .groupBy { it.category }
    }
}

