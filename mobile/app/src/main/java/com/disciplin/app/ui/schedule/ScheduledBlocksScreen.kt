package com.disciplin.app.ui.schedule

import androidx.compose.foundation.clickable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disciplin.app.data.AppLimitsManager
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Scheduled Blocks screen for setting up automatic focus times
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledBlocksScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLimitsManager = remember { AppLimitsManager(context) }
    
    val scheduledBlocks by appLimitsManager.scheduledBlocks.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )
    
    var showAddScheduleDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scheduled Blocks") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddScheduleDialog = true }
            ) {
                Icon(Icons.Default.Add, "Add Schedule")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Info card
            item {
                InfoCard()
            }
            
            // Preset schedules
            item {
                Text(
                    text = "Quick Presets",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetChip(
                        label = "Study Hours",
                        onClick = {
                            scope.launch {
                                appLimitsManager.addScheduledBlock(
                                    AppLimitsManager.ScheduledBlock(
                                        id = UUID.randomUUID().toString(),
                                        name = "Study Hours",
                                        startTimeMinutes = 9 * 60, // 9:00 AM
                                        endTimeMinutes = 17 * 60, // 5:00 PM  
                                        daysOfWeek = setOf(2, 3, 4, 5, 6), // Mon-Fri (2=Mon, 6=Fri)
                                        blockedApps = emptySet()
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PresetChip(
                        label = "Bedtime",
                        onClick = {
                            scope.launch {
                                appLimitsManager.addScheduledBlock(
                                    AppLimitsManager.ScheduledBlock(
                                        id = UUID.randomUUID().toString(),
                                        name = "Bedtime",
                                        startTimeMinutes = 22 * 60, // 10:00 PM
                                        endTimeMinutes = 7 * 60, // 7:00 AM
                                        daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7), // All week
                                        blockedApps = emptySet()
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Active schedules
            if (scheduledBlocks.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Schedules",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                items(scheduledBlocks) { schedule ->
                    ScheduleCard(
                        schedule = schedule,
                        onToggle = { enabled ->
                            scope.launch {
                                appLimitsManager.toggleScheduledBlock(schedule.id, enabled)
                            }
                        },
                        onDelete = {
                            scope.launch {
                                appLimitsManager.removeScheduledBlock(schedule.id)
                            }
                        }
                    )
                }
            } else {
                item {
                    EmptyScheduleCard()
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
    
    // Add Schedule Dialog
    if (showAddScheduleDialog) {
        AddScheduleDialog(
            onDismiss = { showAddScheduleDialog = false },
            onConfirm = { name, startMinutes, endMinutes, days ->
                scope.launch {
                    appLimitsManager.addScheduledBlock(
                        AppLimitsManager.ScheduledBlock(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            startTimeMinutes = startMinutes,
                            endTimeMinutes = endMinutes,
                            daysOfWeek = days,
                            blockedApps = emptySet()
                        )
                    )
                }
                showAddScheduleDialog = false
            }
        )
    }
}

@Composable
private fun InfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Automatic Focus Protection",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Schedule times when distracting apps will be automatically blocked. No willpower required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(Icons.Default.Add, null, Modifier.size(18.dp))
        },
        modifier = modifier
    )
}

@Composable
private fun ScheduleCard(
    schedule: AppLimitsManager.ScheduledBlock,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val daysText = when {
        schedule.daysOfWeek.size == 7 -> "Every day"
        schedule.daysOfWeek == setOf(1, 7) -> "Weekends"
        schedule.daysOfWeek == setOf(2, 3, 4, 5, 6) -> "Weekdays"
        else -> {
            val dayNames = listOf("", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            schedule.daysOfWeek.sorted().mapNotNull { dayNames.getOrNull(it) }.joinToString(", ")
        }
    }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schedule.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${schedule.startTimeFormatted} - ${schedule.endTimeFormatted}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = daysText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Switch(
                    checked = schedule.isEnabled,
                    onCheckedChange = onToggle
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyScheduleCard() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Schedules Set",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create schedules to automatically block distracting apps during study hours, bedtime, or work.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int, Set<Int>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf(9) }
    var endHour by remember { mutableStateOf(17) }
    var selectedDays by remember { mutableStateOf(setOf(2, 3, 4, 5, 6)) } // Mon-Fri
    
    val days = listOf("S", "M", "T", "W", "T", "F", "S")
    val dayValues = listOf(1, 2, 3, 4, 5, 6, 7) // Sun=1 to Sat=7
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Schedule") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Days of week:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    days.forEachIndexed { index, day ->
                        val dayValue = dayValues[index]
                        FilterChip(
                            selected = dayValue in selectedDays,
                            onClick = {
                                selectedDays = if (dayValue in selectedDays) {
                                    selectedDays - dayValue
                                } else {
                                    selectedDays + dayValue
                                }
                            },
                            label = { Text(day) },
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Start", style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (startHour > 0) startHour-- }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            Text(String.format("%02d:00", startHour))
                            IconButton(onClick = { if (startHour < 23) startHour++ }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }
                    Column {
                        Text("End", style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (endHour > 0) endHour-- }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            Text(String.format("%02d:00", endHour))
                            IconButton(onClick = { if (endHour < 23) endHour++ }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && selectedDays.isNotEmpty()) {
                        onConfirm(name, startHour * 60, endHour * 60, selectedDays)
                    }
                },
                enabled = name.isNotBlank() && selectedDays.isNotEmpty()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}




