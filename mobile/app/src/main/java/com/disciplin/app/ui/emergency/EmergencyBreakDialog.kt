package com.disciplin.app.ui.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.disciplin.app.data.EmergencyBreakManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Emergency Break Dialog
 * Policy-safe: available but visible, logged, and penalized
 */
@Composable
fun EmergencyBreakDialog(
    strictnessLevel: Int,
    onDismiss: () -> Unit,
    onBreakConfirmed: (penalty: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { EmergencyBreakManager(context) }
    
    var breakRequest by remember { mutableStateOf<EmergencyBreakManager.BreakRequest?>(null) }
    var showPinInput by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var isLongPressing by remember { mutableStateOf(false) }
    var longPressProgress by remember { mutableStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Check if break is allowed
    LaunchedEffect(Unit) {
        breakRequest = manager.requestBreak(strictnessLevel)
    }
    
    // Long press timer
    LaunchedEffect(isLongPressing) {
        if (isLongPressing) {
            longPressProgress = 0f
            while (longPressProgress < 1f && isLongPressing) {
                delay(50)
                longPressProgress += 0.05f
            }
            if (longPressProgress >= 1f) {
                // Long press complete
                val request = breakRequest
                if (request?.requiresPin == true) {
                    showPinInput = true
                } else if (request?.allowed == true) {
                    val penalty = manager.executeBreak(strictnessLevel)
                    onBreakConfirmed(penalty)
                }
                isLongPressing = false
            }
        } else {
            longPressProgress = 0f
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f)
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Warning icon
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "Emergency Break",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Show status based on request
                when {
                    breakRequest == null -> {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                    breakRequest?.allowed == false -> {
                        // Break not allowed
                        Text(
                            breakRequest?.reason ?: "Break not available",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )
                        
                        if ((breakRequest?.cooldownRemaining ?: 0L) > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CooldownTimer(breakRequest?.cooldownRemaining ?: 0L)
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Return to Session")
                        }
                    }
                    showPinInput -> {
                        // PIN input
                        Text(
                            "Enter your emergency PIN to continue",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { 
                                pinInput = it.filter { c -> c.isDigit() }.take(4)
                                errorMessage = null
                            },
                            label = { Text("PIN") },
                            singleLine = true,
                            isError = errorMessage != null
                        )
                        
                        errorMessage?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showPinInput = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        if (manager.verifyPin(pinInput)) {
                                            val penalty = manager.executeBreak(strictnessLevel)
                                            onBreakConfirmed(penalty)
                                        } else {
                                            errorMessage = "Incorrect PIN"
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Confirm")
                            }
                        }
                    }
                    else -> {
                        // Break allowed - show consequences
                        Text(
                            "Are you sure you want to end this session early?",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Consequences
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("âš ï¸ Consequences:", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("â€¢ Discipline Score: -${breakRequest?.penalty} points")
                                if (strictnessLevel >= 2) {
                                    Text("â€¢ Cooldown: ${getCooldownText(strictnessLevel)}")
                                }
                                Text("â€¢ This break will be logged")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Long press to confirm
                        if (breakRequest?.requiresLongPress == true) {
                            Text(
                                "Hold to confirm",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            LinearProgressIndicator(
                                progress = longPressProgress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = MaterialTheme.colorScheme.error
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            
                            Button(
                                onClick = {
                                    if (breakRequest?.requiresLongPress != true) {
                                        scope.launch {
                                            val penalty = manager.executeBreak(strictnessLevel)
                                            onBreakConfirmed(penalty)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                enabled = !breakRequest!!.requiresLongPress || longPressProgress >= 1f
                            ) {
                                Text(if (breakRequest?.requiresLongPress == true) "Hold..." else "End Session")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CooldownTimer(remainingMs: Long) {
    var remaining by remember { mutableStateOf(remainingMs) }
    
    LaunchedEffect(remainingMs) {
        remaining = remainingMs
        while (remaining > 0) {
            delay(1000)
            remaining -= 1000
        }
    }
    
    val minutes = remaining / 60000
    val seconds = (remaining % 60000) / 1000
    
    Text(
        "â±ï¸ Cooldown: ${minutes}m ${seconds}s",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.error
    )
}

private fun getCooldownText(strictnessLevel: Int): String {
    return when (strictnessLevel) {
        2 -> "5 minutes"
        3 -> "15 minutes"
        4 -> "1 hour"
        else -> "None"
    }
}





