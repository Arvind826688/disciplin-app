package com.disciplin.app.ui.failsafe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.window.Dialog
import com.disciplin.app.data.CrashRecoveryManager

/**
 * Session Recovery Dialog
 * Shown when app detects an interrupted session
 * Allows user to resume or discard the session
 */
@Composable
fun SessionRecoveryDialog(
    recoveryResult: CrashRecoveryManager.RecoveryResult,
    remainingMinutes: Int,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    Dialog(onDismissRequest = { /* Prevent dismiss */ }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Recovery icon
                Text("🔄", fontSize = 56.sp)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "Session Interrupted",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    recoveryResult.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Session info card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Time Remaining",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            formatTime(remainingMinutes),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        recoveryResult.sessionState?.let { state ->
                            if (state.profileId?.isNotEmpty() == true) {
                                Text(
                                    "Profile: ${state.profileId}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                "Strictness: Level ${state.strictnessLevel}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Resume button
                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Resume Session")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Discard button
                OutlinedButton(
                    onClick = onDiscard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Discard Session")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Info text
                Text(
                    "Resuming will continue with your blocked apps and timer.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Quick recovery banner (less intrusive)
 */
@Composable
fun SessionRecoveryBanner(
    remainingMinutes: Int,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔄", fontSize = 28.sp)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Session Interrupted",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${formatTime(remainingMinutes)} remaining",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
            
            Button(onClick = onResume) {
                Text("Resume")
            }
        }
    }
}

private fun formatTime(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) {
        "${hours}h ${mins}m"
    } else {
        "${mins}m"
    }
}




