package com.disciplin.app.ui.blocking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledBlocksScreen(
    onAddBlock: () -> Unit,
    onEditBlock: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val blocks = remember {
        listOf(
            ScheduleBlock("1", "Morning Study", "9:00 - 12:00", "Mon-Fri", true),
            ScheduleBlock("2", "Evening Focus", "18:00 - 20:00", "Daily", false)
        )
    }
    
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
            FloatingActionButton(onClick = onAddBlock) {
                Icon(Icons.Default.Add, "Add")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(blocks) { block ->
                Card(onClick = { onEditBlock(block.id) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(block.name, fontWeight = FontWeight.Bold)
                            Text(block.time, style = MaterialTheme.typography.bodyMedium)
                            Text(block.days, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Switch(checked = block.enabled, onCheckedChange = {})
                            if (block.autoStart) {
                                Text("Auto-start", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ScheduleBlock(val id: String, val name: String, val time: String, val days: String, val autoStart: Boolean, val enabled: Boolean = true)




