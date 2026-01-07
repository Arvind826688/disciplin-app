package com.disciplin.app.ui.blocking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.InAppSectionBlocker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * In-App Section Blocking Configuration Screen
 * Allows granular control over which sections within apps to block
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppBlockingScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val blocker = remember { InAppSectionBlocker(context) }
    
    var blockerState by remember { mutableStateOf(InAppSectionBlocker.BlockerState()) }
    var expandedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    
    LaunchedEffect(Unit) {
        blockerState = blocker.state.first()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📱 In-App Blocking") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    Switch(
                        checked = blockerState.enabled,
                        onCheckedChange = {
                            scope.launch {
                                blocker.setEnabled(it)
                                blockerState = blockerState.copy(enabled = it)
                            }
                        }
                    )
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
            // Info card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "🎯 Block Specific Sections",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Block distracting sections like Shorts, Reels, and Explore tabs while keeping the rest of the app accessible.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Group sections by app
            val sectionsByApp = blocker.getSectionsByApp()
            
            sectionsByApp.forEach { (packageName, sections) ->
                item {
                    AppSectionCard(
                        packageName = packageName,
                        appName = blocker.getAppDisplayName(packageName),
                        sections = sections,
                        blockedSections = blockerState.blockedSections,
                        isExpanded = expandedApps.contains(packageName),
                        onExpandToggle = {
                            expandedApps = if (expandedApps.contains(packageName)) {
                                expandedApps - packageName
                            } else {
                                expandedApps + packageName
                            }
                        },
                        onSectionToggle = { section, enabled ->
                            scope.launch {
                                blocker.toggleSection(section, enabled)
                                blockerState = blocker.state.first()
                            }
                        },
                        enabled = blockerState.enabled
                    )
                }
            }
            
            // Accessibility note
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ℹ️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Requires Accessibility Service",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "In-app blocking uses Accessibility to detect and block specific UI elements. All processing is local.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppSectionCard(
    packageName: String,
    appName: String,
    sections: List<InAppSectionBlocker.AppSection>,
    blockedSections: List<InAppSectionBlocker.BlockedSection>,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    onSectionToggle: (InAppSectionBlocker.AppSection, Boolean) -> Unit,
    enabled: Boolean
) {
    val blockedCount = sections.count { section ->
        blockedSections.any { it.appSection == section && it.enabled }
    }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // App header
            ListItem(
                headlineContent = {
                    Text(appName, fontWeight = FontWeight.Bold)
                },
                supportingContent = {
                    Text("$blockedCount/${sections.size} sections blocked")
                },
                leadingContent = {
                    Text(getAppIcon(packageName), fontSize = 28.sp)
                },
                trailingContent = {
                    IconButton(onClick = onExpandToggle) {
                        Icon(
                            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            "Expand"
                        )
                    }
                }
            )
            
            // Sections (expandable)
            if (isExpanded) {
                Divider()
                
                sections.forEach { section ->
                    val isBlocked = blockedSections.any { it.appSection == section && it.enabled }
                    
                    ListItem(
                        headlineContent = {
                            Text(section.displayName)
                        },
                        supportingContent = {
                            Text(section.description)
                        },
                        leadingContent = {
                            Text(section.icon)
                        },
                        trailingContent = {
                            Switch(
                                checked = isBlocked,
                                onCheckedChange = { onSectionToggle(section, it) },
                                enabled = enabled
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun getAppIcon(packageName: String): String {
    return when (packageName) {
        "com.google.android.youtube" -> "📺"
        "com.instagram.android" -> "📸"
        "com.zhiliaoapp.musically" -> "🎵"
        "com.twitter.android" -> "🐦"
        "com.facebook.katana" -> "📘"
        "com.snapchat.android" -> "👻"
        "com.reddit.frontpage" -> "📖"
        else -> "📱"
    }
}




