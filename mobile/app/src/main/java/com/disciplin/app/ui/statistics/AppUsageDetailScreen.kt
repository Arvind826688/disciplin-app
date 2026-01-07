package com.disciplin.app.ui.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * App Usage Detail Screen
 * Per-app drilldown with timeline and blocked attempts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUsageDetailScreen(
    packageName: String,
    appName: String,
    appIcon: String = "ðŸ“±",
    onNavigateBack: () -> Unit
) {
    // Sample data - would come from ScreenTimeTracker
    val todayUsage = 45 // minutes
    val weeklyUsage = 280 // minutes
    val blockedAttempts = 12
    val dailyLimit = 60 // minutes
    
    val usageByHour = remember {
        listOf(
            8 to 5, 9 to 10, 10 to 8, 11 to 3,
            12 to 15, 13 to 2, 14 to 0, 15 to 5,
            16 to 8, 17 to 12, 18 to 20, 19 to 15
        )
    }
    
    val blockedEvents = remember {
        listOf(
            BlockedEvent("Today, 3:45 PM", "During focus session", "Study Mode"),
            BlockedEvent("Today, 2:30 PM", "Daily limit reached", "App Limit"),
            BlockedEvent("Today, 11:15 AM", "During focus session", "Work Mode"),
            BlockedEvent("Yesterday, 8:00 PM", "Daily limit reached", "App Limit")
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(appName) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App header
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(appIcon, fontSize = 48.sp)
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column {
                            Text(
                                appName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            // Stats overview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Today",
                        value = "${todayUsage}m",
                        subtitle = "of ${dailyLimit}m limit",
                        progress = todayUsage.toFloat() / dailyLimit,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "This Week",
                        value = "${weeklyUsage / 60}h ${weeklyUsage % 60}m",
                        subtitle = "total usage",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Blocked",
                        value = "$blockedAttempts",
                        subtitle = "attempts",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Usage by hour
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Today's Usage by Hour",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            usageByHour.forEach { (hour, minutes) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(16.dp)
                                            .height((minutes * 3).coerceAtLeast(4).dp)
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier.fillMaxSize(),
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = MaterialTheme.shapes.small
                                        ) {}
                                    }
                                    Text(
                                        "${hour}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Limit settings
            item {
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Daily Limit",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$dailyLimit minutes per day",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = { /* Edit limit */ }) {
                            Text("Edit")
                        }
                    }
                }
            }
            
            // Blocked attempts
            item {
                Text(
                    "Blocked Attempts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            items(blockedEvents) { event ->
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Block,
                            null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                event.time,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                event.reason,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(event.profile) }
                        )
                    }
                }
            }
            
            // Quick actions
            item {
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { /* Block this app */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Block, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Block App")
                    }
                    
                    OutlinedButton(
                        onClick = { /* Uninstall */ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Delete, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Uninstall")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            if (progress != null) {
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth(),
                    color = if (progress > 1f) MaterialTheme.colorScheme.error else color
                )
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class BlockedEvent(
    val time: String,
    val reason: String,
    val profile: String
)





