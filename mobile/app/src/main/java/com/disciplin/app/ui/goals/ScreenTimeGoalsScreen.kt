package com.disciplin.app.ui.goals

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.ScreenTimeGoalsManager
import com.disciplin.app.data.ScreenTimeGoalsManager.GoalType
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Screen Time Goals Screen
 * Set weekly reduction targets with progress tracking
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTimeGoalsScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { ScreenTimeGoalsManager(context) }
    
    var currentGoal by remember { mutableStateOf(ScreenTimeGoalsManager.ScreenTimeGoal()) }
    var selectedGoalType by remember { mutableStateOf(GoalType.REDUCE_OVERALL) }
    var reductionPercent by remember { mutableStateOf(25) }
    var baselineHours by remember { mutableStateOf(5f) }
    var showSetGoalDialog by remember { mutableStateOf(false) }
    
    // Load current goal
    LaunchedEffect(Unit) {
        manager.goal.collect { goal ->
            currentGoal = goal
            selectedGoalType = goal.type
            reductionPercent = goal.reductionPercent
            baselineHours = goal.baselineHours
        }
    }
    
    val dayOfWeek = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }
    val progress = remember(currentGoal) { manager.getProgress(currentGoal, dayOfWeek) }
    val reductionOptions = remember(baselineHours) {
        manager.getSuggestedReduction(baselineHours)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Screen Time Goals") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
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
            // Goal Progress Card
            item {
                GoalProgressCard(
                    goal = currentGoal,
                    progress = progress
                )
            }
            
            // Weekly Progress
            item {
                Text(
                    "ðŸ“Š This Week",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                WeekProgressCard(
                    currentUsage = currentGoal.currentWeekUsage,
                    weeklyGoal = currentGoal.weeklyGoalHours,
                    progress = progress
                )
            }
            
            // Goal Type Selection
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 24.dp, 16.dp, 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "ðŸŽ¯ Goal Type",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showSetGoalDialog = true }) {
                        Text("Change Goal")
                    }
                }
            }
            
            item {
                GoalTypeCard(
                    currentType = currentGoal.type,
                    dailyGoal = currentGoal.dailyGoalHours,
                    weeklyGoal = currentGoal.weeklyGoalHours,
                    reduction = currentGoal.reductionPercent
                )
            }
            
            // Reduction Options
            item {
                Text(
                    "ðŸ“‰ Reduction Options",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            items(reductionOptions) { option ->
                ReductionOptionCard(
                    option = option,
                    isSelected = option.percent == currentGoal.reductionPercent,
                    onClick = {
                        scope.launch {
                            val newGoal = manager.calculateGoalFromBaseline(baselineHours, option.percent)
                            manager.setGoal(newGoal.copy(type = currentGoal.type))
                        }
                    }
                )
            }
            
            // Streak
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ðŸ”¥", fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "${currentGoal.streakDays} Day Streak",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Keep hitting your daily goals!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            
            // Tips
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tips for Success", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("â€¢ Start with the 25% reduction - it's proven effective", style = MaterialTheme.typography.bodySmall)
                        Text("â€¢ Use scheduled blocks during your peak usage hours", style = MaterialTheme.typography.bodySmall)
                        Text("â€¢ Enable strict mode for social media apps", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
    
    // Set Goal Dialog
    if (showSetGoalDialog) {
        SetGoalDialog(
            currentType = selectedGoalType,
            currentBaseline = baselineHours,
            currentReduction = reductionPercent,
            onDismiss = { showSetGoalDialog = false },
            onConfirm = { type, baseline, reduction ->
                scope.launch {
                    val newGoal = manager.calculateGoalFromBaseline(baseline, reduction)
                    manager.setGoal(newGoal.copy(type = type))
                }
                showSetGoalDialog = false
            }
        )
    }
}

@Composable
private fun GoalProgressCard(
    goal: ScreenTimeGoalsManager.ScreenTimeGoal,
    progress: ScreenTimeGoalsManager.GoalProgress
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (progress.isOnTrack)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (progress.isOnTrack) "âœ…" else "âš ï¸",
                fontSize = 48.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                progress.message,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            LinearProgressIndicator(
                progress = (1 - progress.progressPercent / 100f).coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    String.format("%.1fh used", goal.currentWeekUsage),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    String.format("%.1fh goal", goal.weeklyGoalHours),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun WeekProgressCard(
    currentUsage: Float,
    weeklyGoal: Float,
    progress: ScreenTimeGoalsManager.GoalProgress
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatColumn(
                label = "Used",
                value = String.format("%.1fh", currentUsage),
                color = MaterialTheme.colorScheme.primary
            )
            StatColumn(
                label = "Remaining",
                value = String.format("%.1fh", progress.hoursRemaining),
                color = MaterialTheme.colorScheme.secondary
            )
            StatColumn(
                label = "Days Left",
                value = "${progress.daysRemaining}",
                color = MaterialTheme.colorScheme.tertiary
            )
            StatColumn(
                label = "Projected",
                value = String.format("%.1fh", progress.projectedWeeklyTotal),
                color = if (progress.projectedWeeklyTotal <= weeklyGoal)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GoalTypeCard(
    currentType: GoalType,
    dailyGoal: Float,
    weeklyGoal: Float,
    reduction: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Flag, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    currentType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                currentType.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Daily: ${String.format("%.1f", dailyGoal)}h")
                Text("Weekly: ${String.format("%.1f", weeklyGoal)}h")
                Text("$reduction% reduction")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReductionOptionCard(
    option: ScreenTimeGoalsManager.ReductionOption,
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
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${option.percent}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    option.difficulty,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    "${option.description} â†’ ${String.format("%.1f", option.targetHours)}h/day",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SetGoalDialog(
    currentType: GoalType,
    currentBaseline: Float,
    currentReduction: Int,
    onDismiss: () -> Unit,
    onConfirm: (GoalType, Float, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(currentType) }
    var baseline by remember { mutableStateOf(currentBaseline.toString()) }
    var reduction by remember { mutableStateOf(currentReduction) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Your Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Goal Type", fontWeight = FontWeight.Bold)
                GoalType.entries.forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = type == selectedType,
                            onClick = { selectedType = type }
                        )
                        Text(type.displayName)
                    }
                }
                
                OutlinedTextField(
                    value = baseline,
                    onValueChange = { baseline = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Current daily hours") },
                    singleLine = true
                )
                
                Text("Reduction Target: $reduction%", fontWeight = FontWeight.Bold)
                Slider(
                    value = reduction.toFloat(),
                    onValueChange = { reduction = it.toInt() },
                    valueRange = 10f..50f,
                    steps = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(selectedType, baseline.toFloatOrNull() ?: 5f, reduction)
            }) {
                Text("Set Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}





