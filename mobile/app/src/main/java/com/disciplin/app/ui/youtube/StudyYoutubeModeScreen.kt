package com.disciplin.app.ui.youtube

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.disciplin.app.data.StudyYoutubeModeManager
import com.disciplin.app.data.StudyYoutubeModeManager.StudyChannel
import kotlinx.coroutines.launch

/**
 * Study YouTube Mode Screen
 * Block Shorts, allow educational content, whitelist channels
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyYoutubeModeScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { StudyYoutubeModeManager(context) }
    
    var isEnabled by remember { mutableStateOf(false) }
    var blockShorts by remember { mutableStateOf(true) }
    var blockRecommendations by remember { mutableStateOf(true) }
    var blockComments by remember { mutableStateOf(false) }
    var strictMode by remember { mutableStateOf(false) }
    var whitelistedChannels by remember { mutableStateOf<List<String>>(emptyList()) }
    
    var showAddChannelDialog by remember { mutableStateOf(false) }
    var newChannelName by remember { mutableStateOf("") }
    
    // Load settings
    LaunchedEffect(Unit) {
        manager.settings.collect { settings ->
            isEnabled = settings.isEnabled
            blockShorts = settings.blockShorts
            blockRecommendations = settings.blockRecommendations
            blockComments = settings.blockComments
            strictMode = settings.strictMode
            whitelistedChannels = settings.whitelistedChannels
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study YouTube Mode") },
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
        ) {
            // Master toggle
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEnabled)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = if (isEnabled) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Study YouTube Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isEnabled) "Blocking distractions" else "Tap to enable",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { 
                                isEnabled = it
                                scope.launch { manager.setEnabled(it) }
                            }
                        )
                    }
                }
            }
            
            // Block settings
            item {
                Text(
                    "🚫 Content Blocking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                BlockToggleItem(
                    title = "Block Shorts",
                    description = "Hide the Shorts tab and short-form videos",
                    emoji = "🎬",
                    checked = blockShorts,
                    onCheckedChange = { 
                        blockShorts = it
                        scope.launch { 
                            manager.updateSettings(
                                StudyYoutubeModeManager.StudyYoutubeSettings(
                                    isEnabled = isEnabled,
                                    blockShorts = it,
                                    blockRecommendations = blockRecommendations,
                                    blockComments = blockComments,
                                    strictMode = strictMode,
                                    whitelistedChannels = whitelistedChannels
                                )
                            )
                        }
                    }
                )
            }
            
            item {
                BlockToggleItem(
                    title = "Block Recommendations",
                    description = "Hide suggested videos and home feed",
                    emoji = "📺",
                    checked = blockRecommendations,
                    onCheckedChange = { 
                        blockRecommendations = it
                        scope.launch { 
                            manager.updateSettings(
                                StudyYoutubeModeManager.StudyYoutubeSettings(
                                    isEnabled = isEnabled,
                                    blockShorts = blockShorts,
                                    blockRecommendations = it,
                                    blockComments = blockComments,
                                    strictMode = strictMode,
                                    whitelistedChannels = whitelistedChannels
                                )
                            )
                        }
                    }
                )
            }
            
            item {
                BlockToggleItem(
                    title = "Block Comments",
                    description = "Hide comment sections to reduce distraction",
                    emoji = "💬",
                    checked = blockComments,
                    onCheckedChange = { 
                        blockComments = it
                        scope.launch { 
                            manager.updateSettings(
                                StudyYoutubeModeManager.StudyYoutubeSettings(
                                    isEnabled = isEnabled,
                                    blockShorts = blockShorts,
                                    blockRecommendations = blockRecommendations,
                                    blockComments = it,
                                    strictMode = strictMode,
                                    whitelistedChannels = whitelistedChannels
                                )
                            )
                        }
                    }
                )
            }
            
            item {
                BlockToggleItem(
                    title = "Strict Mode",
                    description = "Block everything except subscriptions",
                    emoji = "🔒",
                    checked = strictMode,
                    onCheckedChange = { 
                        strictMode = it
                        scope.launch { 
                            manager.updateSettings(
                                StudyYoutubeModeManager.StudyYoutubeSettings(
                                    isEnabled = isEnabled,
                                    blockShorts = blockShorts,
                                    blockRecommendations = blockRecommendations,
                                    blockComments = blockComments,
                                    strictMode = it,
                                    whitelistedChannels = whitelistedChannels
                                )
                            )
                        }
                    }
                )
            }
            
            // Suggested educational channels
            item {
                Text(
                    "📚 Suggested Educational Channels",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StudyYoutubeModeManager.SUGGESTED_CHANNELS) { channel ->
                        SuggestedChannelChip(
                            channel = channel,
                            isAdded = whitelistedChannels.contains(channel.name),
                            onClick = {
                                scope.launch {
                                    if (whitelistedChannels.contains(channel.name)) {
                                        manager.removeWhitelistChannel(channel.name)
                                        whitelistedChannels = whitelistedChannels - channel.name
                                    } else {
                                        manager.addWhitelistChannel(channel.name)
                                        whitelistedChannels = whitelistedChannels + channel.name
                                    }
                                }
                            }
                        )
                    }
                }
            }
            
            // Whitelisted channels
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 24.dp, 16.dp, 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "✅ Whitelisted Channels",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(
                        onClick = { showAddChannelDialog = true }
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }
            
            if (whitelistedChannels.isEmpty()) {
                item {
                    Text(
                        "No channels whitelisted yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(whitelistedChannels) { channel ->
                    WhitelistedChannelItem(
                        channelName = channel,
                        onRemove = {
                            scope.launch {
                                manager.removeWhitelistChannel(channel)
                                whitelistedChannels = whitelistedChannels - channel
                            }
                        }
                    )
                }
            }
            
            // Info card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Study YouTube Mode requires Accessibility permission to detect and block content within the YouTube app.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
    
    // Add channel dialog
    if (showAddChannelDialog) {
        AlertDialog(
            onDismissRequest = { showAddChannelDialog = false },
            title = { Text("Add Channel") },
            text = {
                OutlinedTextField(
                    value = newChannelName,
                    onValueChange = { newChannelName = it },
                    label = { Text("Channel name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newChannelName.isNotBlank()) {
                            scope.launch {
                                manager.addWhitelistChannel(newChannelName.trim())
                                whitelistedChannels = whitelistedChannels + newChannelName.trim()
                            }
                            newChannelName = ""
                            showAddChannelDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddChannelDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun BlockToggleItem(
    title: String,
    description: String,
    emoji: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, modifier = Modifier.padding(end = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuggestedChannelChip(
    channel: StudyChannel,
    isAdded: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isAdded,
        onClick = onClick,
        label = { 
            Text("${channel.emoji} ${channel.name}") 
        },
        leadingIcon = if (isAdded) {
            { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
        } else null
    )
}

@Composable
private fun WhitelistedChannelItem(
    channelName: String,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                channelName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, "Remove")
            }
        }
    }
}




