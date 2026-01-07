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
fun AppLimitsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAppSelection: () -> Unit
) {
    val apps = remember {
        listOf(
            AppLimit("Instagram", "📸", 30, 45),
            AppLimit("TikTok", "🎵", 15, 20),
            AppLimit("YouTube", "▶️", 60, 40),
            AppLimit("Twitter", "🐦", 20, 15)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Limits") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAppSelection) {
                        Icon(Icons.Default.Add, "Add")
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
            items(apps) { app ->
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(app.icon, fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, fontWeight = FontWeight.Bold)
                                Text("${app.usedMinutes}/${app.limitMinutes} min today")
                            }
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Edit, "Edit")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = (app.usedMinutes.toFloat() / app.limitMinutes).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private data class AppLimit(val name: String, val icon: String, val limitMinutes: Int, val usedMinutes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppBlockingSettingsScreen(onNavigateBack: () -> Unit) {
    val sections = remember {
        listOf(
            BlockSection("YouTube", listOf("Shorts", "Home Feed", "Comments")),
            BlockSection("Instagram", listOf("Reels", "Explore", "Stories")),
            BlockSection("TikTok", listOf("For You", "Discover")),
            BlockSection("Twitter/X", listOf("Timeline", "Explore"))
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("In-App Blocking") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Info, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Block specific sections within apps while keeping the rest accessible.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            items(sections) { section ->
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(section.app, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        section.parts.forEach { part ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(part)
                                Switch(checked = true, onCheckedChange = {})
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class BlockSection(val app: String, val parts: List<String>)




