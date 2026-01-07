package com.disciplin.app.ui.sounds

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.AmbientSoundManager
import com.disciplin.app.data.AmbientSoundManager.AmbientSound
import com.disciplin.app.data.AmbientSoundManager.SoundCategory
import kotlinx.coroutines.launch

/**
 * Ambient Sounds Selection Screen
 * 16 sounds across 5 categories: Nature, Focus, Music, Urban, Other
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbientSoundsScreen(
    onNavigateBack: () -> Unit = {},
    onSoundSelected: (AmbientSound) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val soundManager = remember { AmbientSoundManager(context) }
    
    var selectedSound by remember { mutableStateOf(AmbientSound.NONE) }
    var volume by remember { mutableStateOf(0.5f) }
    var isPlaying by remember { mutableStateOf(false) }
    
    val soundsByCategory = remember { soundManager.getSoundsByCategory() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ambient Sounds") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (selectedSound != AmbientSound.NONE) {
                        TextButton(onClick = { onSoundSelected(selectedSound) }) {
                            Text("Apply")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Currently playing indicator
            if (selectedSound != AmbientSound.NONE) {
                item {
                    NowPlayingCard(
                        sound = selectedSound,
                        volume = volume,
                        isPlaying = isPlaying,
                        onVolumeChange = { 
                            volume = it
                            scope.launch { soundManager.setVolume(it) }
                        },
                        onPlayPause = {
                            isPlaying = !isPlaying
                            if (isPlaying) {
                                soundManager.playSound(selectedSound, volume)
                            } else {
                                soundManager.pauseSound()
                            }
                        },
                        onStop = {
                            soundManager.stopSound()
                            selectedSound = AmbientSound.NONE
                            isPlaying = false
                        }
                    )
                }
            }
            
            // Sound categories
            soundsByCategory.forEach { (category, sounds) ->
                item {
                    Text(
                        text = "${getCategoryEmoji(category)} ${category.displayName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                    )
                }
                
                items(sounds) { sound ->
                    SoundItem(
                        sound = sound,
                        isSelected = sound == selectedSound,
                        onClick = {
                            if (selectedSound == sound) {
                                // Toggle play/pause
                                isPlaying = !isPlaying
                                if (isPlaying) {
                                    soundManager.playSound(sound, volume)
                                } else {
                                    soundManager.pauseSound()
                                }
                            } else {
                                // Select new sound
                                soundManager.stopSound()
                                selectedSound = sound
                                isPlaying = true
                                soundManager.playSound(sound, volume)
                            }
                        }
                    )
                }
            }
            
            // No sound option
            item {
                Text(
                    text = "🔇 Other",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                SoundItem(
                    sound = AmbientSound.NONE,
                    isSelected = selectedSound == AmbientSound.NONE,
                    onClick = {
                        soundManager.stopSound()
                        selectedSound = AmbientSound.NONE
                        isPlaying = false
                    }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun NowPlayingCard(
    sound: AmbientSound,
    volume: Float,
    isPlaying: Boolean,
    onVolumeChange: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sound.emoji,
                    fontSize = 32.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Now Playing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = sound.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                IconButton(onClick = onPlayPause) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }
                
                IconButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, "Stop")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Volume slider
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.VolumeDown,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Icon(
                    Icons.Default.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SoundItem(
    sound: AmbientSound,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer 
        else 
            MaterialTheme.colorScheme.surface,
        label = "soundBg"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji icon
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (isSelected) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(sound.emoji, fontSize = 24.sp)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sound.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    text = sound.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun getCategoryEmoji(category: SoundCategory): String {
    return when (category) {
        SoundCategory.NATURE -> "🌿"
        SoundCategory.FOCUS -> "🧠"
        SoundCategory.MUSIC -> "🎵"
        SoundCategory.URBAN -> "🏙️"
        SoundCategory.OTHER -> "📦"
    }
}




