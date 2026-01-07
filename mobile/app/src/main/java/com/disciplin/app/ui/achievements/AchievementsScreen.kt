package com.disciplin.app.ui.achievements

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(onNavigateBack: () -> Unit) {
    val achievements = remember {
        listOf(
            Achievement("🎯", "First Focus", "Complete first session", true),
            Achievement("🔥", "7-Day Streak", "Focus 7 days in a row", true),
            Achievement("⏰", "Hour Hero", "1 hour total focus", true),
            Achievement("🏃", "30-Day Streak", "Focus 30 days", false),
            Achievement("🎓", "Study Master", "100 study sessions", false),
            Achievement("🛡️", "Distraction Slayer", "Block 1000 attempts", false)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Achievements") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Level 5", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Focus Expert")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("1,250", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("XP")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(achievements) { achievement ->
                    Card(colors = CardDefaults.cardColors(containerColor = if (achievement.unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(achievement.emoji, fontSize = 40.sp, color = if (achievement.unlocked) Color.Unspecified else Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(achievement.title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(achievement.description, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

private data class Achievement(val emoji: String, val title: String, val description: String, val unlocked: Boolean)




