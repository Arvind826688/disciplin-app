package com.disciplin.app.ui.dialogs

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Scheduler Conflict Dialog
 * Shown when schedule blocks overlap
 */
@Composable
fun SchedulerConflictDialog(
    existingBlockName: String,
    existingBlockTime: String,
    newBlockName: String,
    newBlockTime: String,
    onReplace: () -> Unit,
    onMerge: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        icon = {
            Icon(
                Icons.Default.Schedule,
                null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Schedule Conflict") },
        text = {
            Column {
                Text("The new schedule overlaps with an existing one:")
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Existing block
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📅", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Existing: $existingBlockName", fontWeight = FontWeight.Bold)
                            Text(existingBlockTime, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text("⚡", fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // New block
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📅", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("New: $newBlockName", fontWeight = FontWeight.Bold)
                            Text(newBlockTime, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column {
                Button(
                    onClick = onReplace,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Replace Existing")
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onMerge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Merge Both")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Auto-Start Consent Dialog
 * Confirmation for auto-starting sessions (especially for strict mode)
 */
@Composable
fun AutoStartConsentDialog(
    scheduleName: String,
    scheduleTime: String,
    isStrictMode: Boolean,
    onConfirm: () -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Text(if (isStrictMode) "🔒" else "⏰", fontSize = 32.sp)
        },
        title = { Text("Auto-Start Session?") },
        text = {
            Column {
                Text("Your scheduled focus session is about to start automatically:")
                
                Spacer(modifier = Modifier.height(16.dp))
                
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
                            scheduleName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(scheduleTime)
                    }
                }
                
                if (isStrictMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Strict Mode is ON. You won't be able to exit once started.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Start Now")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDisable) {
                    Text("Disable Auto-Start")
                }
                TextButton(onClick = onDismiss) {
                    Text("Snooze 5min")
                }
            }
        }
    )
}

/**
 * Session End Confirmation Dialog
 * Two-step confirmation to end session (especially in strict mode)
 */
@Composable
fun SessionEndConfirmDialog(
    remainingTime: String,
    isStrictMode: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.Stop,
                null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("End Session Early?") },
        text = {
            Column {
                Text("You still have $remainingTime remaining.")
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    "Ending early will:",
                    fontWeight = FontWeight.Bold
                )
                Text("• Reduce your discipline score")
                Text("• Break your streak if < 10 min completed")
                Text("• Count as an incomplete session")
                
                if (isStrictMode) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Strict Mode: Long-press 'End Session' for 3 seconds to confirm",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(if (isStrictMode) "Hold to End" else "End Session")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Continue Focusing")
            }
        }
    )
}

/**
 * First Session Celebration Dialog
 * Shown after completing the first ever focus session
 */
@Composable
fun FirstSessionCelebrationDialog(
    focusMinutes: Int,
    onContinue: () -> Unit
) {
    Dialog(
        onDismissRequest = onContinue,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 64.sp)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "First Session Complete!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    "You focused for $focusMinutes minutes. This is the start of building better habits!",
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Achievement unlocked
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFD700).copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🏆", fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Achievement Unlocked!",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "First Focus - Complete your first session",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue")
                }
            }
        }
    }
}




