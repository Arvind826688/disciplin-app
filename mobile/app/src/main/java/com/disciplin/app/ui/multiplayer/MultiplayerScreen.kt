package com.disciplin.app.ui.multiplayer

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
fun MultiplayerScreen(
    onCreateRoom: () -> Unit,
    onJoinRoom: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val recentRooms = remember {
        listOf(
            Room("Study Group", "ABC123", 4),
            Room("Work Focus", "XYZ789", 2)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Rooms") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onCreateRoom, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Add, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Room")
                }
                OutlinedButton(onClick = onJoinRoom, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Login, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Join Room")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Recent Rooms", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentRooms) { room ->
                    Card(onClick = {}) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("👥", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.name, fontWeight = FontWeight.Bold)
                                Text("Code: ${room.code}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${room.participants} online")
                        }
                    }
                }
            }
        }
    }
}

private data class Room(val name: String, val code: String, val participants: Int)




