package com.disciplin.app.ui.limits

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disciplin.app.data.AppLimitsManager
import kotlinx.coroutines.launch

/**
 * App Limits screen for managing per-app usage limits
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLimitsScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLimitsManager = remember { AppLimitsManager(context) }
    
    val appLimits by appLimitsManager.appLimits.collectAsStateWithLifecycle(
        initialValue = emptyMap()
    )
    val blockedApps by appLimitsManager.blockedApps.collectAsStateWithLifecycle(
        initialValue = emptySet()
    )
    
    var showAddLimitDialog by remember { mutableStateOf(false) }
    var showBlockAppsDialog by remember { mutableStateOf(false) }
    var selectedPackage by remember { mutableStateOf<String?>(null) }
    
    // Get installed apps
    val installedApps = remember {
        val pm = context.packageManager
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString() }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Limits") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showBlockAppsDialog = true }) {
                        Icon(Icons.Default.Block, "Block Apps")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddLimitDialog = true }
            ) {
                Icon(Icons.Default.Add, "Add Limit")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick actions
            item {
                QuickActionsCard(
                    blockedAppsCount = blockedApps.size,
                    limitsCount = appLimits.size,
                    onBlockAll = {
                        // Block common distracting apps
                        scope.launch {
                            val distractingApps = listOf(
                                "com.instagram.android",
                                "com.zhiliaoapp.musically", // TikTok
                                "com.twitter.android",
                                "com.facebook.katana",
                                "com.snapchat.android"
                            )
                            distractingApps.forEach { pkg ->
                                appLimitsManager.addBlockedApp(pkg)
                            }
                        }
                    }
                )
            }
            
            // Active limits section
            if (appLimits.isNotEmpty()) {
                item {
                    Text(
                        text = "Daily Limits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                items(appLimits.toList()) { (packageName, limit) ->
                    AppLimitCard(
                        packageName = packageName,
                        limit = limit,
                        onEdit = { selectedPackage = packageName },
                        onRemove = {
                            scope.launch {
                                appLimitsManager.removeAppLimit(packageName)
                            }
                        }
                    )
                }
            }
            
            // Blocked apps section
            if (blockedApps.isNotEmpty()) {
                item {
                    Text(
                        text = "Blocked Apps",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                items(blockedApps.toList()) { packageName ->
                    BlockedAppCard(
                        packageName = packageName,
                        onUnblock = {
                            scope.launch {
                                appLimitsManager.removeBlockedApp(packageName)
                            }
                        }
                    )
                }
            }
            
            // Empty state
            if (appLimits.isEmpty() && blockedApps.isEmpty()) {
                item {
                    EmptyStateCard()
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
    
    // Add Limit Dialog
    if (showAddLimitDialog) {
        AddLimitDialog(
            installedApps = installedApps,
            existingLimits = appLimits.keys,
            onDismiss = { showAddLimitDialog = false },
            onConfirm = { packageName, limitMinutes ->
                scope.launch {
                    appLimitsManager.setAppLimit(
                        AppLimitsManager.AppLimit(
                            packageName = packageName,
                            appName = try {
                                context.packageManager.getApplicationLabel(
                                    context.packageManager.getApplicationInfo(packageName, 0)
                                ).toString()
                            } catch (e: Exception) { packageName },
                            dailyLimitMinutes = limitMinutes
                        )
                    )
                }
                showAddLimitDialog = false
            }
        )
    }
    
    // Block Apps Dialog
    if (showBlockAppsDialog) {
        BlockAppsDialog(
            installedApps = installedApps,
            blockedApps = blockedApps,
            onDismiss = { showBlockAppsDialog = false },
            onToggleBlock = { packageName, block ->
                scope.launch {
                    if (block) {
                        appLimitsManager.addBlockedApp(packageName)
                    } else {
                        appLimitsManager.removeBlockedApp(packageName)
                    }
                }
            }
        )
    }
}

@Composable
private fun QuickActionsCard(
    blockedAppsCount: Int,
    limitsCount: Int,
    onBlockAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$blockedAppsCount",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Blocked Apps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$limitsCount",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Daily Limits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = onBlockAll,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Block, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Block Common Distracting Apps")
            }
        }
    }
}

@Composable
private fun AppLimitCard(
    packageName: String,
    limit: AppLimitsManager.AppLimit,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val appName = remember(packageName) {
        try {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0)
            ).toString()
        } catch (e: Exception) { packageName }
    }
    
    val usagePercent = if (limit.dailyLimitMinutes > 0) {
        (limit.usedTodayMinutes.toFloat() / limit.dailyLimitMinutes).coerceIn(0f, 1f)
    } else 0f
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon placeholder
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                LinearProgressIndicator(
                    progress = usagePercent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (usagePercent >= 1f) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${limit.usedTodayMinutes}m / ${limit.dailyLimitMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun BlockedAppCard(
    packageName: String,
    onUnblock: () -> Unit
) {
    val context = LocalContext.current
    val appName = remember(packageName) {
        try {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0)
            ).toString()
        } catch (e: Exception) { packageName }
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Block,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = appName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            
            TextButton(onClick = onUnblock) {
                Text("Unblock", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun EmptyStateCard() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No App Limits Set",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap + to add daily usage limits for apps, or block apps entirely during focus sessions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLimitDialog(
    installedApps: List<ApplicationInfo>,
    existingLimits: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    val context = LocalContext.current
    var selectedApp by remember { mutableStateOf<ApplicationInfo?>(null) }
    var limitMinutes by remember { mutableStateOf(60f) }
    
    val filteredApps = installedApps.filter { it.packageName !in existingLimits }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Daily Limit") },
        text = {
            Column {
                if (selectedApp == null) {
                    Text(
                        "Select an app:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyColumn(
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(filteredApps.take(20)) { app ->
                            val appName = context.packageManager.getApplicationLabel(app).toString()
                            ListItem(
                                headlineContent = { Text(appName) },
                                modifier = Modifier.clickable {
                                    selectedApp = app
                                }
                            )
                        }
                    }
                } else {
                    val appName = context.packageManager.getApplicationLabel(selectedApp!!).toString()
                    Text("App: $appName")
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Daily limit: ${limitMinutes.toInt()} minutes")
                    Slider(
                        value = limitMinutes,
                        onValueChange = { limitMinutes = it },
                        valueRange = 5f..240f,
                        steps = 46
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    selectedApp?.let { app ->
                        onConfirm(app.packageName, limitMinutes.toInt())
                    }
                },
                enabled = selectedApp != null
            ) {
                Text("Add Limit")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (selectedApp != null) {
                    selectedApp = null
                } else {
                    onDismiss()
                }
            }) {
                Text(if (selectedApp != null) "Back" else "Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlockAppsDialog(
    installedApps: List<ApplicationInfo>,
    blockedApps: Set<String>,
    onDismiss: () -> Unit,
    onToggleBlock: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Block Apps") },
        text = {
            LazyColumn(
                modifier = Modifier.height(300.dp)
            ) {
                items(installedApps.take(30)) { app ->
                    val appName = context.packageManager.getApplicationLabel(app).toString()
                    val isBlocked = app.packageName in blockedApps
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleBlock(app.packageName, !isBlocked) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isBlocked,
                            onCheckedChange = { onToggleBlock(app.packageName, it) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(appName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}




