package com.disciplin.app.ui.settings

import android.os.Build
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
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.OemCompatibilityManager

/**
 * OEM Guides Screen
 * Device-specific setup instructions for battery optimization, autostart
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OEMGuidesScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val manager = remember { OemCompatibilityManager(context) }
    
    val oemType = remember { manager.detectOem() }
    val oemInfo = remember { manager.getOemInfo() }
    val setupSteps = remember { oemInfo.setupSteps }
    val deviceInfo = remember {
        "${Build.MANUFACTURER} ${Build.MODEL}"
    }
    
    var completedSteps by remember { mutableStateOf<Set<Int>>(emptySet()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Setup") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Device info
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ðŸ“±", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    deviceInfo,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        
                        if (oemType != OemCompatibilityManager.OemType.OTHER) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AssistChip(
                                onClick = {},
                                label = { Text(oemType.displayName) },
                                leadingIcon = { 
                                    Text(getOemEmoji(oemType))
                                }
                            )
                        }
                    }
                }
            }
            
            // Why this matters
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("âš ï¸", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Why These Steps Matter",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Many Android devices aggressively kill background apps to save battery. " +
                                "Without these settings, Discipline may stop working when your screen is off " +
                                "or after a while in the background.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            
            // Setup steps
            item {
                Text(
                    "Setup Steps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            items(setupSteps.withIndex().toList()) { (index, step) ->
                val isCompleted = completedSteps.contains(index)
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCompleted) 
                            Color(0xFF4CAF50).copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (isCompleted) "âœ…" else "${index + 1}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                step.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            step.description,
                            style = MaterialTheme.typography.bodySmall
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (step.intentAction != null) {
                                Button(
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(step.intentAction)
                                            intent.setPackage(context.packageName)
                                            intent.data = android.net.Uri.parse("package:${context.packageName}")
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            // Fallback to generic settings
                                            try {
                                                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = android.net.Uri.parse("package:${context.packageName}")
                                                })
                                            } catch (e2: Exception) { }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Settings, null, Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open Settings")
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            
                            TextButton(
                                onClick = {
                                    completedSteps = if (isCompleted) {
                                        completedSteps - index
                                    } else {
                                        completedSteps + index
                                    }
                                }
                            ) {
                                Text(if (isCompleted) "Undo" else "Mark Done")
                            }
                        }
                    }
                }
            }
            
            // Progress
            item {
                val progress = completedSteps.size.toFloat() / setupSteps.size.coerceAtLeast(1)
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "${(progress * 100).toInt()}% Complete",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${completedSteps.size} of ${setupSteps.size} steps done",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // Help link
            item {
                OutlinedCard(
                    onClick = { /* Open help website */ }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Help, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Need More Help?",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Visit dontkillmyapp.com for detailed guides",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.Default.OpenInNew, null)
                    }
                }
            }
        }
    }
}

private fun getOemEmoji(oemType: OemCompatibilityManager.OemType): String {
    return when (oemType) {
        OemCompatibilityManager.OemType.XIAOMI -> "ðŸ”´"
        OemCompatibilityManager.OemType.SAMSUNG -> "ðŸ”µ"
        OemCompatibilityManager.OemType.ONEPLUS -> "ðŸ”´"
        OemCompatibilityManager.OemType.OPPO -> "ðŸŸ¢"
        OemCompatibilityManager.OemType.VIVO -> "ðŸ”µ"
        OemCompatibilityManager.OemType.HUAWEI -> "ðŸ”´"
        OemCompatibilityManager.OemType.REALME -> "ðŸŸ¡"
        OemCompatibilityManager.OemType.ASUS -> "âš«"
        OemCompatibilityManager.OemType.STOCK -> "🟢"
        OemCompatibilityManager.OemType.GOOGLE -> "🟢"
        OemCompatibilityManager.OemType.OTHER -> "⚪"
    }
}





