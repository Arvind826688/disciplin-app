package com.disciplin.app.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EmergencyBreakDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var isLongPressed by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text("🚨", fontSize = 32.sp) },
        title = { Text("Emergency Break") },
        text = {
            Column {
                Text("Are you sure you need to end this session early?")
                Spacer(modifier = Modifier.height(8.dp))
                Text("This will:", fontWeight = FontWeight.Bold)
                Text("• Reduce your discipline score")
                Text("• Apply a 5-minute cooldown penalty")
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Confirm Break")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Continue Focusing") }
        }
    )
}

@Composable
fun SessionRecoveryDialog(
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        icon = { Text("⏸️", fontSize = 32.sp) },
        title = { Text("Session Interrupted") },
        text = { Text("Your focus session was interrupted. Would you like to resume?") },
        confirmButton = {
            Button(onClick = onResume) { Text("Resume Session") }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) { Text("Discard") }
        }
    )
}




