package com.disciplin.app.ui.wifi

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
fun WiFiConditionsScreen(onNavigateBack: () -> Unit) {
    val networks = remember {
        listOf(
            WiFiTrigger("📶", "Home WiFi", "Study mode when connected", true),
            WiFiTrigger("🏢", "Office Network", "Work mode", false),
            WiFiTrigger("☕", "Coffee Shop", "Deep focus", true)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WiFi Triggers") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {}) {
                Icon(Icons.Default.Add, "Add Network")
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
                        Icon(Icons.Default.Wifi, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Automatically start focus sessions when connected to saved WiFi networks.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            items(networks) { network ->
                Card {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(network.emoji, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(network.name, fontWeight = FontWeight.Bold)
                            Text(network.action, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = network.enabled, onCheckedChange = {})
                    }
                }
            }
        }
    }
}

private data class WiFiTrigger(val emoji: String, val name: String, val action: String, val enabled: Boolean)




