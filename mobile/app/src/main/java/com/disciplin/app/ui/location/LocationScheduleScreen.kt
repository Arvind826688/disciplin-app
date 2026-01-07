package com.disciplin.app.ui.location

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScheduleScreen(onNavigateBack: () -> Unit) {
    val locations = remember {
        listOf(
            LocationTrigger("🏠", "Home", "Auto-block Shorts when home", true),
            LocationTrigger("📚", "Library", "Deep Focus when at library", true),
            LocationTrigger("🏢", "Office", "Work mode during office hours", false)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Location Triggers") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {}) {
                Icon(Icons.Default.Add, "Add Location")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.LocationOn, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Automatically start focus sessions when you arrive at saved locations.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            items(locations) { location ->
                Card {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(location.emoji, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(location.name, fontWeight = FontWeight.Bold)
                            Text(location.action, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = location.enabled, onCheckedChange = {})
                    }
                }
            }
        }
    }
}

private data class LocationTrigger(val emoji: String, val name: String, val action: String, val enabled: Boolean)




