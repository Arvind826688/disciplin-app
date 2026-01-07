package com.disciplin.app.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.disciplin.app.data.PermissionHealthManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Permission Setup Screen for Onboarding
 * Guides users through granting required permissions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionSetupScreen(
    onComplete: () -> Unit,
    onSkip: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val permissionManager = remember { PermissionHealthManager(context) }
    
    // Permission states
    var usageStatsGranted by remember { mutableStateOf(false) }
    var accessibilityGranted by remember { mutableStateOf(false) }
    var overlayGranted by remember { mutableStateOf(false) }
    var batteryOptGranted by remember { mutableStateOf(false) }
    
    // Check permissions on resume
    LaunchedEffect(Unit) {
        while (true) {
            val report = permissionManager.checkAllPermissions()
            report.permissions.forEach { state ->
                val isGranted = state.status == PermissionHealthManager.PermissionStatus.GRANTED
                when {
                    state.type.name.contains("USAGE") -> usageStatsGranted = isGranted
                    state.type.name.contains("ACCESSIBILITY") -> accessibilityGranted = isGranted
                    state.type.name.contains("OVERLAY") -> overlayGranted = isGranted
                    state.type.name.contains("BATTERY") -> batteryOptGranted = isGranted
                }
            }
            delay(1000) // Check every second while screen is visible
        }
    }
    
    val allCriticalGranted = usageStatsGranted && overlayGranted
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Setup Permissions") },
                actions = {
                    TextButton(onClick = onSkip) {
                        Text("Skip for now")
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
            // Header
            Text(
                "🔐 Permissions Required",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Discipline needs these permissions to block distracting apps and track your focus sessions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Permission cards
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Usage Stats - Critical
                item {
                    PermissionCard(
                        icon = "📊",
                        title = "Usage Access",
                        description = "Track screen time and detect when blocked apps are opened",
                        isGranted = usageStatsGranted,
                        isRequired = true,
                        onGrantClick = {
                            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
                
                // Overlay - Critical
                item {
                    PermissionCard(
                        icon = "🔲",
                        title = "Display Over Apps",
                        description = "Show blocking overlay when you try to open blocked apps",
                        isGranted = overlayGranted,
                        isRequired = true,
                        onGrantClick = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
                
                // Accessibility - Optional
                item {
                    PermissionCard(
                        icon = "♿",
                        title = "Accessibility Service",
                        description = "Block specific sections like Shorts and Reels within apps",
                        isGranted = accessibilityGranted,
                        isRequired = false,
                        onGrantClick = {
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
                
                // Battery Optimization - Optional
                item {
                    PermissionCard(
                        icon = "🔋",
                        title = "Battery Optimization",
                        description = "Keep focus sessions running reliably in background",
                        isGranted = batteryOptGranted,
                        isRequired = false,
                        onGrantClick = {
                            val intent = Intent(
                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${context.packageName}")
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                val grantedCount = listOf(usageStatsGranted, overlayGranted, accessibilityGranted, batteryOptGranted).count { it }
                Text(
                    "$grantedCount/4 permissions granted",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Continue button
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth(),
                enabled = allCriticalGranted
            ) {
                if (allCriticalGranted) {
                    Icon(Icons.Default.Check, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue")
                } else {
                    Text("Grant Required Permissions to Continue")
                }
            }
            
            if (!allCriticalGranted) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Usage Access and Display Over Apps are required",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: String,
    title: String,
    description: String,
    isGranted: Boolean,
    isRequired: Boolean,
    onGrantClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isGranted -> MaterialTheme.colorScheme.primaryContainer
            isRequired -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "permBg"
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, style = MaterialTheme.typography.headlineMedium)
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isRequired) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Required",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            if (isGranted) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Granted",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                FilledTonalButton(onClick = onGrantClick) {
                    Text("Grant")
                }
            }
        }
    }
}
