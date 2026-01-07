package com.disciplin.app.ui.permissions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Prominent Disclosure Screens (Play Store Compliance)
 * 
 * Per Google policy: Show full-screen modal BEFORE system permission dialog
 * explaining what, why, and data handling.
 */

enum class PermissionType {
    USAGE_ACCESS,
    ACCESSIBILITY,
    OVERLAY,
    BATTERY_OPTIMIZATION,
    NOTIFICATION_ACCESS
}

data class PermissionInfo(
    val type: PermissionType,
    val title: String,
    val icon: ImageVector,
    val explanation: String,
    val bulletPoints: List<String>,
    val whyRequired: String,
    val isOptional: Boolean = false
)

val PERMISSION_INFO_MAP = mapOf(
    PermissionType.USAGE_ACCESS to PermissionInfo(
        type = PermissionType.USAGE_ACCESS,
        title = "Usage Access Permission",
        icon = Icons.Default.BarChart,
        explanation = "Discipline needs to see which apps you use so it can track your focus sessions and block distracting apps.",
        bulletPoints = listOf(
            "See when you open blocked apps during focus sessions",
            "Track your daily screen time for insights",
            "All data stays on your device — never uploaded"
        ),
        whyRequired = "Without this permission, Discipline cannot detect when you open a blocked app and won't be able to enforce focus sessions effectively."
    ),
    PermissionType.ACCESSIBILITY to PermissionInfo(
        type = PermissionType.ACCESSIBILITY,
        title = "Accessibility Permission",
        icon = Icons.Default.Accessibility,
        explanation = "This permission allows Discipline to detect in-app content like YouTube Shorts or Instagram Reels to block them during focus.",
        bulletPoints = listOf(
            "Detect specific UI elements (e.g., short-form video feeds)",
            "Block distracting content within apps, not just whole apps",
            "Processing happens locally — we do NOT read or send your screen content anywhere"
        ),
        whyRequired = "Some apps hide addictive content inside them (like Shorts inside YouTube). Without Accessibility, Discipline can only block entire apps, not specific sections. If you decline, Discipline will still work but some automatic in-app blocks won't be available."
    ),
    PermissionType.OVERLAY to PermissionInfo(
        type = PermissionType.OVERLAY,
        title = "Display Over Other Apps",
        icon = Icons.Default.Layers,
        explanation = "This permission lets Discipline show a blocking screen when you try to open a blocked app.",
        bulletPoints = listOf(
            "Show a \"Stay Focused\" overlay when you try to access blocked apps",
            "Display timer and session info over your screen",
            "Only appears during active focus sessions"
        ),
        whyRequired = "Without this permission, Discipline cannot show blocking screens and you'll be able to access blocked apps during focus."
    ),
    PermissionType.BATTERY_OPTIMIZATION to PermissionInfo(
        type = PermissionType.BATTERY_OPTIMIZATION,
        title = "Ignore Battery Optimizations",
        icon = Icons.Default.BatteryChargingFull,
        explanation = "This prevents Android from stopping Discipline while you're focused. Essential for reliable blocking.",
        bulletPoints = listOf(
            "Keep Discipline running during focus sessions",
            "Prevent Android from killing the blocking service",
            "Minimal battery impact — service only runs when needed"
        ),
        whyRequired = "Android aggressively kills background apps to save battery. Without this exception, your focus sessions may be interrupted and blocking may fail. This is especially important on Samsung, Xiaomi, and other OEM devices."
    ),
    PermissionType.NOTIFICATION_ACCESS to PermissionInfo(
        type = PermissionType.NOTIFICATION_ACCESS,
        title = "Notification Access",
        icon = Icons.Default.Notifications,
        explanation = "Optionally let Discipline manage notifications from blocked apps during focus sessions.",
        bulletPoints = listOf(
            "Hide notifications from blocked apps during focus",
            "Show summary after session ends",
            "You control exactly which apps are affected"
        ),
        whyRequired = "This is optional. Without it, you'll still receive notifications from blocked apps during focus, which may be distracting.",
        isOptional = true
    )
)

/**
 * Full-screen Prominent Disclosure Screen
 * Must be shown BEFORE the system permission dialog
 */
@Composable
fun ProminentDisclosureScreen(
    permissionType: PermissionType,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onLearnMore: () -> Unit = {}
) {
    val info = PERMISSION_INFO_MAP[permissionType] ?: return
    
    var showWhyRequired by remember { mutableStateOf(false) }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Icon
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = info.icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Title
            Text(
                text = info.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            if (info.isOptional) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "OPTIONAL",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Explanation
            Text(
                text = info.explanation,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Bullet points
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    info.bulletPoints.forEach { point ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // "Why is this required?" expandable
            TextButton(
                onClick = { showWhyRequired = !showWhyRequired }
            ) {
                Icon(
                    if (showWhyRequired) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Why is this required?")
            }
            
            if (showWhyRequired) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = info.whyRequired,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Privacy assurance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Your data stays on your device",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action buttons
            Button(
                onClick = onAccept,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Grant ${info.title.replace(" Permission", "")}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (info.isOptional) "Skip for now" else "Continue with reduced protection",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Permission Success Screen
 * Shown after permission is granted
 */
@Composable
fun PermissionGrantedScreen(
    permissionType: PermissionType,
    onContinue: () -> Unit
) {
    val info = PERMISSION_INFO_MAP[permissionType] ?: return
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Success icon
            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Permission Granted!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "${info.title.replace(" Permission", "")} is now enabled. You're protected.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Continue", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/**
 * Permission Denied/Degraded Screen
 * Shows what functionality is reduced
 */
@Composable
fun PermissionDeniedScreen(
    permissionType: PermissionType,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    val info = PERMISSION_INFO_MAP[permissionType] ?: return
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Warning icon
            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Protection Reduced",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = info.whyRequired,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Try Again", style = MaterialTheme.typography.titleMedium)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            TextButton(onClick = onContinue) {
                Text("Continue anyway")
            }
        }
    }
}




