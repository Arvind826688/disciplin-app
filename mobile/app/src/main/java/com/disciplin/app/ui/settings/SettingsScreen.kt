package com.disciplin.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.disciplin.core.preferences.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preferences by viewModel.preferences.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Timer Settings Section
            SettingsSection(title = "Timer") {
                // Work duration
                SliderSetting(
                    title = "Work Duration",
                    value = preferences.workDurationMinutes.toFloat(),
                    valueRange = 1f..120f,
                    steps = 119,
                    valueLabel = "${preferences.workDurationMinutes} min",
                    onValueChange = { viewModel.updateWorkDuration(it.toInt()) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Short break
                SliderSetting(
                    title = "Short Break",
                    value = preferences.shortBreakMinutes.toFloat(),
                    valueRange = 1f..30f,
                    steps = 29,
                    valueLabel = "${preferences.shortBreakMinutes} min",
                    onValueChange = { viewModel.updateShortBreakDuration(it.toInt()) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Long break
                SliderSetting(
                    title = "Long Break",
                    value = preferences.longBreakMinutes.toFloat(),
                    valueRange = 5f..60f,
                    steps = 55,
                    valueLabel = "${preferences.longBreakMinutes} min",
                    onValueChange = { viewModel.updateLongBreakDuration(it.toInt()) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Long break interval
                SliderSetting(
                    title = "Long Break After",
                    value = preferences.longBreakInterval.toFloat(),
                    valueRange = 1f..10f,
                    steps = 9,
                    valueLabel = "${preferences.longBreakInterval} sessions",
                    onValueChange = { viewModel.updateLongBreakInterval(it.toInt()) }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Behavior Section
            SettingsSection(title = "Behavior") {
                SwitchSetting(
                    title = "Auto-start Break",
                    subtitle = "Automatically start break after work session",
                    checked = preferences.autoStartBreak,
                    onCheckedChange = { viewModel.updateAutoStartBreak(it) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                SwitchSetting(
                    title = "Auto-start Work",
                    subtitle = "Automatically start work after break",
                    checked = preferences.autoStartWork,
                    onCheckedChange = { viewModel.updateAutoStartWork(it) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                SwitchSetting(
                    title = "Strict Mode",
                    subtitle = "Prevent pausing or stopping during sessions",
                    checked = preferences.strictModeEnabled,
                    onCheckedChange = { viewModel.updateStrictMode(it) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                SwitchSetting(
                    title = "Keep Screen On",
                    subtitle = "Prevent screen from turning off during focus",
                    checked = preferences.keepScreenOn,
                    onCheckedChange = { viewModel.updateKeepScreenOn(it) }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Goals Section
            SettingsSection(title = "Goals") {
                SliderSetting(
                    title = "Daily Focus Goal",
                    value = preferences.dailyGoalMinutes.toFloat(),
                    valueRange = 30f..480f,
                    steps = 17, // 30 min increments
                    valueLabel = "${preferences.dailyGoalMinutes / 60}h ${preferences.dailyGoalMinutes % 60}m",
                    onValueChange = { 
                        // Round to nearest 30 minutes
                        val rounded = (it / 30).toInt() * 30
                        viewModel.updateDailyGoal(rounded.coerceIn(30, 480))
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Notifications Section
            SettingsSection(title = "Notifications") {
                SwitchSetting(
                    title = "Sound",
                    subtitle = "Play sound when session ends",
                    checked = preferences.enableSound,
                    onCheckedChange = { viewModel.updateSound(it) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                SwitchSetting(
                    title = "Vibration",
                    subtitle = "Vibrate when session ends",
                    checked = preferences.enableVibration,
                    onCheckedChange = { viewModel.updateVibration(it) }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Theme Section
            SettingsSection(title = "Appearance") {
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.themeMode == mode,
                            onClick = { viewModel.updateThemeMode(mode) },
                            label = {
                                Text(
                                    text = when (mode) {
                                        ThemeMode.LIGHT -> "Light"
                                        ThemeMode.DARK -> "Dark"
                                        ThemeMode.SYSTEM -> "System"
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // About Section
            SettingsSection(title = "About") {
                Text(
                    text = "Discipline",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Version 0.1.0-alpha",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A distraction-free focus timer for building sustainable habits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SliderSetting(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    var sliderValue by remember(value) { mutableFloatStateOf(value) }
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
        
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onValueChange(sliderValue) },
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SwitchSetting(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}




