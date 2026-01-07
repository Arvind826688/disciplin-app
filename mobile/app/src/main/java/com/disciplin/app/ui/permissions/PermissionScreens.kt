package com.disciplin.app.ui.permissions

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.PermissionHealthManager

/**
 * Permission Rationale Screen
 * Shows before system permission dialogs with clear explanations
 * Required for Play Store policy compliance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionRationaleScreen(
    permissionType: PermissionHealthManager.PermissionType,
    onGrantClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permission Required") }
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
            // Icon
            Text(
                getPermissionIcon(permissionType),
                fontSize = 64.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Title
            Text(
                permissionType.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Explanation card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Why Discipline needs this:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    getPermissionRationale(permissionType).forEach { point ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("• ", fontWeight = FontWeight.Bold)
                            Text(point, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Privacy assurance
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, "Privacy", tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Your Privacy is Protected",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "All processing happens locally on your device. We do NOT send screenshots, keystrokes, or personal data to our servers.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Buttons
            Button(
                onClick = onGrantClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Grant ${permissionType.displayName}")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(
                onClick = onSkipClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip (reduced functionality)")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "You can revoke this permission anytime in Settings",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Permission Verification Screen
 * Shows after granting to confirm success
 */
@Composable
fun PermissionVerificationScreen(
    permissionType: PermissionHealthManager.PermissionType,
    isGranted: Boolean,
    onContinue: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isGranted) {
            Text("✅", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Permission Granted!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "${permissionType.displayName} is now active",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                Text("Continue")
            }
        } else {
            Text("⚠️", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Permission Not Granted",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Some features won't work without this permission",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text("Try Again")
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                Text("Continue Anyway")
            }
        }
    }
}

/**
 * Reduced Functionality Screen
 * Shows what user loses by denying permissions
 */
@Composable
fun ReducedFunctionalityScreen(
    deniedPermissions: List<PermissionHealthManager.PermissionType>,
    onContinue: () -> Unit,
    onGrantAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("⚠️", fontSize = 48.sp)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Limited Protection Mode",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "Without these permissions, some features won't work:",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // List denied permissions and their impact
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(deniedPermissions) { permission ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(getPermissionIcon(permission), fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                permission.displayName,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            getPermissionImpact(permission),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = onGrantAll, modifier = Modifier.fillMaxWidth()) {
            Text("Grant All Permissions")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Continue with Limited Features")
        }
    }
}

/**
 * Permission Health Screen
 * Shows current permission status with fix buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionHealthScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val manager = remember { PermissionHealthManager(context) }
    var permissions by remember { mutableStateOf<List<PermissionHealthManager.PermissionState>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        val report = manager.checkAllPermissions()
        permissions = report.permissions
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permission Health") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Health score
            item {
                val grantedCount = permissions.count { it.status == PermissionHealthManager.PermissionStatus.GRANTED }
                val totalCount = permissions.size
                val healthPercent = if (totalCount > 0) (grantedCount * 100) / totalCount else 0
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            healthPercent >= 80 -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                            healthPercent >= 50 -> Color(0xFFFF9800).copy(alpha = 0.2f)
                            else -> Color(0xFFF44336).copy(alpha = 0.2f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "$healthPercent%",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Protection Level")
                        Text(
                            "$grantedCount of $totalCount permissions granted",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // Permission list
            items(permissions) { permState ->
                val isGranted = permState.status == PermissionHealthManager.PermissionStatus.GRANTED
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isGranted) "✅" else "❌",
                            fontSize = 24.sp
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                permState.type.displayName,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isGranted) "Granted" else "Not granted",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isGranted) 
                                    Color(0xFF4CAF50) 
                                else MaterialTheme.colorScheme.error
                            )
                        }
                        
                        if (!isGranted) {
                            Button(onClick = {
                                val intent = manager.getSettingsIntent(permState.type)
                                context.startActivity(intent)
                            }) {
                                Text("Fix")
                            }
                        }
                    }
                }
            }
        }
    }
}


// Helper functions
private fun getPermissionIcon(type: PermissionHealthManager.PermissionType): String {
    return when (type) {
        PermissionHealthManager.PermissionType.USAGE_STATS,
        PermissionHealthManager.PermissionType.USAGE_ACCESS -> "📊"
        PermissionHealthManager.PermissionType.ACCESSIBILITY -> "♿"
        PermissionHealthManager.PermissionType.OVERLAY -> "🔲"
        PermissionHealthManager.PermissionType.NOTIFICATION_LISTENER,
        PermissionHealthManager.PermissionType.NOTIFICATION_ACCESS -> "🔔"
        PermissionHealthManager.PermissionType.BATTERY_OPTIMIZATION -> "🔋"
    }
}

private fun getPermissionRationale(type: PermissionHealthManager.PermissionType): List<String> {
    return when (type) {
        PermissionHealthManager.PermissionType.USAGE_STATS,
        PermissionHealthManager.PermissionType.USAGE_ACCESS -> listOf(
            "Track which apps you use and for how long",
            "Detect when blocked apps are opened",
            "Generate screen time insights and reports"
        )
        PermissionHealthManager.PermissionType.ACCESSIBILITY -> listOf(
            "Detect specific UI elements (like Shorts, Reels) within apps",
            "Block in-app sections without blocking the entire app",
            "All detection happens locally - no data is sent anywhere"
        )
        PermissionHealthManager.PermissionType.OVERLAY -> listOf(
            "Show blocking overlay when you try to open blocked apps",
            "Display focus timer over other apps",
            "Required for effective distraction blocking"
        )
        PermissionHealthManager.PermissionType.NOTIFICATION_LISTENER,
        PermissionHealthManager.PermissionType.NOTIFICATION_ACCESS -> listOf(
            "Hide notifications from blocked/distracting apps",
            "Reduce interruptions during focus sessions",
            "We never read notification content"
        )
        PermissionHealthManager.PermissionType.BATTERY_OPTIMIZATION -> listOf(
            "Keep focus timer running reliably in background",
            "Prevent system from killing blocking service",
            "Ensure scheduled sessions start on time"
        )
    }
}

private fun getPermissionImpact(type: PermissionHealthManager.PermissionType): String {
    return when (type) {
        PermissionHealthManager.PermissionType.USAGE_STATS,
        PermissionHealthManager.PermissionType.USAGE_ACCESS -> 
            "Screen time tracking, app limits, and usage insights won't work."
        PermissionHealthManager.PermissionType.ACCESSIBILITY -> 
            "In-app section blocking (Shorts, Reels) won't work. Only full app blocking available."
        PermissionHealthManager.PermissionType.OVERLAY -> 
            "Blocking overlay won't appear. Apps can still be opened during sessions."
        PermissionHealthManager.PermissionType.NOTIFICATION_LISTENER,
        PermissionHealthManager.PermissionType.NOTIFICATION_ACCESS -> 
            "Distracting notifications will still appear during focus sessions."
        PermissionHealthManager.PermissionType.BATTERY_OPTIMIZATION -> 
            "Focus timer may stop unexpectedly. Scheduled sessions may not start."
    }
}




