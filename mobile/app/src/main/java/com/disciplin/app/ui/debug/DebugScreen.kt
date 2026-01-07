package com.disciplin.app.ui.debug

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugScreen(onNavigateBack: () -> Unit) {
    val statuses = remember {
        listOf(
            DebugItem("Usage Stats Permission", true),
            DebugItem("Accessibility Service", true),
            DebugItem("Overlay Permission", false),
            DebugItem("Battery Optimization", true),
            DebugItem("Timer Service Running", true),
            DebugItem("Blocker Service Running", true),
            DebugItem("Active Session", false)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Debug") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Device Info", fontWeight = FontWeight.Bold)
                        Text("Model: ${Build.MANUFACTURER} ${Build.MODEL}")
                        Text("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    }
                }
            }
            
            item { Text("Manager Status", fontWeight = FontWeight.Bold) }
            
            statuses.forEach { item ->
                item {
                    Card {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(if (item.active) "✅" else "❌")
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(item.name, modifier = Modifier.weight(1f))
                            Text(if (item.active) "Active" else "Inactive", color = if (item.active) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
            
            item {
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Force Refresh All") }
            }
            
            item {
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Simulate Block Event") }
            }
            
            item {
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Clear All Data") }
            }
        }
    }
}

private data class DebugItem(val name: String, val active: Boolean)




