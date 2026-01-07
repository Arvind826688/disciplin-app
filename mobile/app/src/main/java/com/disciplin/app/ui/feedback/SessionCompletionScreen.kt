package com.disciplin.app.ui.feedback

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionCompletionScreen(
    onComplete: () -> Unit,
    onShare: () -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var mood by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    val moods = listOf("😊" to "Great", "😐" to "Okay", "😓" to "Hard", "😤" to "Struggled")
    
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🎉", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Session Complete!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("25", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("minutes")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("blocked")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+15", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("score")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("How was your session?", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                moods.forEach { (emoji, label) ->
                    FilterChip(
                        selected = mood == label,
                        onClick = { mood = label },
                        label = { Text("$emoji $label") }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Share, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share")
                }
                Button(onClick = onComplete, modifier = Modifier.weight(1f)) {
                    Text("Done")
                }
            }
        }
    }
}




