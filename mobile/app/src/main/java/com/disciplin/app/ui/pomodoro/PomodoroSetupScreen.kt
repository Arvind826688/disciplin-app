package com.disciplin.app.ui.pomodoro

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.disciplin.app.data.PomodoroManager
import com.disciplin.app.data.PomodoroManager.PomodoroSettings
import kotlinx.coroutines.launch

/**
 * Pomodoro Setup Screen
 * Configure work/break intervals with 4 presets
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroSetupScreen(
    onNavigateBack: () -> Unit = {},
    onStartPomodoro: (PomodoroSettings) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { PomodoroManager(context) }
    
    var isEnabled by remember { mutableStateOf(false) }
    var workDuration by remember { mutableStateOf(25) }
    var shortBreak by remember { mutableStateOf(5) }
    var longBreak by remember { mutableStateOf(15) }
    var sessionsBeforeLong by remember { mutableStateOf(4) }
    var autoStartBreaks by remember { mutableStateOf(true) }
    var autoStartWork by remember { mutableStateOf(false) }
    
    var showCustomDialog by remember { mutableStateOf(false) }
    
    val presets = remember { manager.getPresets() }
    
    // Load settings
    LaunchedEffect(Unit) {
        manager.settings.collect { settings ->
            workDuration = settings.workDuration
            shortBreak = settings.shortBreak
            longBreak = settings.longBreak
            sessionsBeforeLong = settings.sessionsBeforeLong
            autoStartBreaks = settings.autoStartBreaks
            autoStartWork = settings.autoStartWork
        }
    }
    
    LaunchedEffect(Unit) {
        manager.pomodoroEnabled.collect { enabled ->
            isEnabled = enabled
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pomodoro Timer") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp
            ) {
                Button(
                    onClick = {
                        val settings = PomodoroSettings(
                            workDuration = workDuration,
                            shortBreak = shortBreak,
                            longBreak = longBreak,
                            sessionsBeforeLong = sessionsBeforeLong,
                            autoStartBreaks = autoStartBreaks,
                            autoStartWork = autoStartWork
                        )
                        scope.launch { manager.updateSettings(settings) }
                        onStartPomodoro(settings)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Pomodoro", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // What is Pomodoro
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("🍅", modifier = Modifier.padding(end = 12.dp))
                        Column {
                            Text(
                                "The Pomodoro Technique",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Work in focused intervals with short breaks. After 4 work sessions, take a longer break.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            
            // Presets
            item {
                Text(
                    "⚡ Quick Presets",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                )
            }
            
            items(presets) { preset ->
                PresetCard(
                    preset = preset,
                    isSelected = workDuration == preset.settings.workDuration &&
                                 shortBreak == preset.settings.shortBreak,
                    onClick = {
                        workDuration = preset.settings.workDuration
                        shortBreak = preset.settings.shortBreak
                        longBreak = preset.settings.longBreak
                        sessionsBeforeLong = preset.settings.sessionsBeforeLong
                    }
                )
            }
            
            // Custom settings
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 24.dp, 16.dp, 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "⚙️ Custom Settings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showCustomDialog = true }) {
                        Text("Edit")
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingRow("Work Duration", "${workDuration} min")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        SettingRow("Short Break", "${shortBreak} min")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        SettingRow("Long Break", "${longBreak} min")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        SettingRow("Sessions before long break", "$sessionsBeforeLong")
                    }
                }
            }
            
            // Automation settings
            item {
                Text(
                    "🔄 Automation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Auto-start breaks",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    "Start break timer automatically",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoStartBreaks,
                                onCheckedChange = { autoStartBreaks = it }
                            )
                        }
                        
                        Divider()
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Auto-start work",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    "Start work timer after break",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoStartWork,
                                onCheckedChange = { autoStartWork = it }
                            )
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
    
    // Custom settings dialog
    if (showCustomDialog) {
        CustomSettingsDialog(
            workDuration = workDuration,
            shortBreak = shortBreak,
            longBreak = longBreak,
            sessionsBeforeLong = sessionsBeforeLong,
            onDismiss = { showCustomDialog = false },
            onConfirm = { work, short, long, sessions ->
                workDuration = work
                shortBreak = short
                longBreak = long
                sessionsBeforeLong = sessions
                showCustomDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PresetCard(
    preset: PomodoroManager.PomodoroPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(preset.emoji, modifier = Modifier.padding(end = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    preset.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    "${preset.settings.workDuration}/${preset.settings.shortBreak}/${preset.settings.longBreak} • ${preset.description}",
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

@Composable
private fun SettingRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun CustomSettingsDialog(
    workDuration: Int,
    shortBreak: Int,
    longBreak: Int,
    sessionsBeforeLong: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int, Int) -> Unit
) {
    var work by remember { mutableStateOf(workDuration.toString()) }
    var short by remember { mutableStateOf(shortBreak.toString()) }
    var long by remember { mutableStateOf(longBreak.toString()) }
    var sessions by remember { mutableStateOf(sessionsBeforeLong.toString()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = work,
                    onValueChange = { work = it.filter { c -> c.isDigit() } },
                    label = { Text("Work (minutes)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = short,
                    onValueChange = { short = it.filter { c -> c.isDigit() } },
                    label = { Text("Short break (minutes)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = long,
                    onValueChange = { long = it.filter { c -> c.isDigit() } },
                    label = { Text("Long break (minutes)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = sessions,
                    onValueChange = { sessions = it.filter { c -> c.isDigit() } },
                    label = { Text("Sessions before long break") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        work.toIntOrNull() ?: 25,
                        short.toIntOrNull() ?: 5,
                        long.toIntOrNull() ?: 15,
                        sessions.toIntOrNull() ?: 4
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}




