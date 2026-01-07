package com.disciplin.app.ui.timer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    preselectedProfile: String? = null,
    preselectedDuration: Int? = null,
    isLive: Boolean = false,
    onStartSession: (() -> Unit)? = null,
    onScheduleSession: (() -> Unit)? = null,
    onSessionComplete: (() -> Unit)? = null,
    onEmergencyBreak: (() -> Unit)? = null,
    onNavigateBack: () -> Unit
) {
    var selectedProfile by remember { mutableStateOf(preselectedProfile ?: "Study") }
    var duration by remember { mutableStateOf(preselectedDuration ?: 25) }
    var strictness by remember { mutableStateOf(1) }
    var remainingSeconds by remember { mutableStateOf(duration * 60) }
    
    val profiles = listOf("Study", "Work", "Deep Focus", "Custom")
    
    if (isLive) {
        LaunchedEffect(Unit) {
            while (remainingSeconds > 0) {
                delay(1000)
                remainingSeconds--
            }
            onSessionComplete?.invoke()
        }
    }
    
    Scaffold(
        topBar = {
            if (!isLive) {
                TopAppBar(
                    title = { Text("Focus Session") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, "Back")
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLive) {
                // Live session UI
                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 72.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Text(selectedProfile, style = MaterialTheme.typography.titleMedium)
                
                Spacer(modifier = Modifier.weight(1f))
                
                TextButton(onClick = { onEmergencyBreak?.invoke() }) {
                    Text("Emergency Break", color = MaterialTheme.colorScheme.error)
                }
            } else {
                // Setup UI
                Text("Quick Presets", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    profiles.forEach { profile ->
                        FilterChip(
                            selected = selectedProfile == profile,
                            onClick = { selectedProfile = profile },
                            label = { Text(profile) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text("Duration: $duration min", fontWeight = FontWeight.Bold)
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = it.toInt() },
                    valueRange = 5f..120f,
                    steps = 22
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("+5", "+10", "+25").forEach { add ->
                        OutlinedButton(onClick = { 
                            duration = (duration + add.drop(1).toInt()).coerceAtMost(120)
                        }) { Text(add) }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text("Strictness: Level $strictness", fontWeight = FontWeight.Bold)
                Slider(
                    value = strictness.toFloat(),
                    onValueChange = { strictness = it.toInt() },
                    valueRange = 0f..3f,
                    steps = 2
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = { onStartSession?.invoke() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Focus")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedButton(
                    onClick = { onScheduleSession?.invoke() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Schedule, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Schedule for Later")
                }
            }
        }
    }
}




