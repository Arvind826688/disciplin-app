package com.disciplin.app.ui.multiplayer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Room Create Screen - Host creates a new focus room
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomCreateScreen(
    onRoomCreated: (String) -> Unit,
    onCancel: () -> Unit
) {
    var roomName by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf(25) }
    var maxParticipants by remember { mutableStateOf(10) }
    var isPrivate by remember { mutableStateOf(true) }
    var isCreating by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Room") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, "Cancel")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            OutlinedTextField(
                value = roomName,
                onValueChange = { roomName = it },
                label = { Text("Room Name") },
                placeholder = { Text("e.g., Study Session") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Session Duration", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 25, 45, 60).forEach { mins ->
                    FilterChip(
                        selected = duration == mins,
                        onClick = { duration = mins },
                        label = { Text("${mins}m") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Max Participants: $maxParticipants", fontWeight = FontWeight.Bold)
            Slider(
                value = maxParticipants.toFloat(),
                onValueChange = { maxParticipants = it.toInt() },
                valueRange = 2f..20f,
                steps = 17
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Private Room", fontWeight = FontWeight.Bold)
                    Text(
                        "Only people with code can join",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    isCreating = true
                    // Generate room code and create
                    val code = generateRoomCode()
                    onRoomCreated(code)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = roomName.isNotBlank() && !isCreating
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Add, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Room")
                }
            }
        }
    }
}

/**
 * Room Join Screen - Enter code to join a room
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomJoinScreen(
    prefilledCode: String? = null,
    onJoined: (String) -> Unit,
    onCancel: () -> Unit
) {
    var code by remember { mutableStateOf(prefilledCode ?: "") }
    var isJoining by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Join Room") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, "Cancel")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            Text("👥", fontSize = 64.sp)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Enter Room Code",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Ask the host for the 6-character code",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            OutlinedTextField(
                value = code,
                onValueChange = { 
                    if (it.length <= 6) {
                        code = it.uppercase()
                        error = null
                    }
                },
                label = { Text("Room Code") },
                placeholder = { Text("ABC123") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters
                ),
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    textAlign = TextAlign.Center,
                    letterSpacing = 8.sp
                )
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    if (code.length == 6) {
                        isJoining = true
                        onJoined(code)
                    } else {
                        error = "Please enter a 6-character code"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = code.length == 6 && !isJoining
            ) {
                if (isJoining) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Join Room")
                }
            }
        }
    }
}

/**
 * Room Live Screen - Active focus room session
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomLiveScreen(
    roomCode: String,
    onSessionEnd: () -> Unit,
    onEmergencyExit: () -> Unit
) {
    var remainingSeconds by remember { mutableStateOf(25 * 60) }
    
    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            remainingSeconds--
        }
        onSessionEnd()
    }
    
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Timer
            Text(
                String.format("%02d:%02d", minutes, seconds),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Focusing together",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Participants avatars
            Row(
                horizontalArrangement = Arrangement.spacedBy((-8).dp)
            ) {
                listOf("😊", "🎯", "📚", "💪").forEach { emoji ->
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            emoji,
                            fontSize = 32.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "4 people focusing",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Room code
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Room: ")
                    Text(roomCode, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Room Summary Screen - Session complete summary
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomSummaryScreen(
    roomCode: String,
    onDone: () -> Unit
) {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎉", fontSize = 80.sp)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Session Complete!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("25", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Text("minutes")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("4", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Text("participants")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                "Everyone stayed focused! Great teamwork! 💪",
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Done")
            }
        }
    }
}

private fun generateRoomCode(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return (1..6).map { chars.random() }.joinToString("")
}




