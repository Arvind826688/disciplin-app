package com.disciplin.app.ui.multiplayer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.LiveRoomManager
import com.disciplin.app.data.ParticipantStatus
import com.disciplin.app.data.RoomParticipant
import com.disciplin.app.data.RoomState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Room Lobby Screen
 * Pre-session waiting room with participant list and host controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomLobbyScreen(
    roomCode: String,
    onStartSession: () -> Unit,
    onLeaveRoom: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { LiveRoomManager(context) }
    val clipboardManager = LocalClipboardManager.current
    
    var roomState by remember { mutableStateOf(RoomState()) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        roomState = manager.roomState.first()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Room") },
                navigationIcon = {
                    IconButton(onClick = { showLeaveDialog = true }) {
                        Icon(Icons.Default.Close, "Leave")
                    }
                },
                actions = {
                    if (roomState.isHost) {
                        IconButton(onClick = { /* Room settings */ }) {
                            Icon(Icons.Default.Settings, "Settings")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Room code card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Room Code",
                        style = MaterialTheme.typography.labelMedium
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        roomCode,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 8.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(roomCode))
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, null, Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                        
                        OutlinedButton(onClick = { /* Share */ }) {
                            Icon(Icons.Default.Share, null, Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Participants section
            Text(
                "Participants (${roomState.participants.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(roomState.participants) { participant ->
                    ParticipantCard(
                        participant = participant,
                        isHost = roomState.isHost,
                        onKick = {
                            // Kick participant (host only)
                        }
                    )
                }
                
                // Waiting for more
                if (roomState.participants.size < 2) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    "Waiting for others to join...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Session settings (host only)
            if (roomState.isHost) {
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Session Settings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Duration")
                            Text(
                                "${roomState.durationMinutes} minutes",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Start button (host) or waiting message
            if (roomState.isHost) {
                Button(
                    onClick = onStartSession,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = roomState.participants.isNotEmpty()
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Session")
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Waiting for host to start...")
                    }
                }
            }
        }
    }
    
    // Leave confirmation dialog
    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            icon = { Icon(Icons.Default.ExitToApp, null) },
            title = { Text("Leave Room?") },
            text = {
                Text(
                    if (roomState.isHost) 
                        "As the host, leaving will end the room for everyone."
                    else 
                        "Are you sure you want to leave this focus room?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        onLeaveRoom()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text("Stay")
                }
            }
        )
    }
}

@Composable
private fun ParticipantCard(
    participant: RoomParticipant,
    isHost: Boolean,
    onKick: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Text(participant.avatarEmoji, fontSize = 32.sp)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Name and status
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        participant.username,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (participant.id == "host") {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("👑", fontSize = 16.sp)
                    }
                }
                Text(
                    "Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Kick button (host only, not self)
            if (isHost && participant.id != "host") {
                IconButton(onClick = onKick) {
                    Icon(
                        Icons.Default.PersonRemove,
                        "Remove",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Room Host Controls
 * Settings and moderation for room host
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomHostControlsSheet(
    roomState: RoomState,
    onDurationChange: (Int) -> Unit,
    onLockRoom: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var duration by remember { mutableStateOf(roomState.durationMinutes) }
    var isLocked by remember { mutableStateOf(false) }
    
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                "Room Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Duration slider
            Text("Session Duration: $duration min")
            Slider(
                value = duration.toFloat(),
                onValueChange = { duration = it.toInt() },
                valueRange = 10f..120f,
                steps = 10,
                onValueChangeFinished = { onDurationChange(duration) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Lock room toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Lock Room", fontWeight = FontWeight.Bold)
                    Text(
                        "Prevent new participants from joining",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = isLocked,
                    onCheckedChange = {
                        isLocked = it
                        onLockRoom(it)
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}




