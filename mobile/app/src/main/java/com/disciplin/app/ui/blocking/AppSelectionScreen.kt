package com.disciplin.app.ui.blocking

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disciplin.app.data.AppLimitsManager
import kotlinx.coroutines.launch

/**
 * Block Profiles (Section 5.3 of spec)
 */
enum class BlockProfile(
    val displayName: String,
    val emoji: String,
    val description: String,
    val defaultBlockedCategories: Set<AppCategory>
) {
    STUDY(
        "Study",
        "📚",
        "Block social media and entertainment",
        setOf(AppCategory.SOCIAL, AppCategory.ENTERTAINMENT, AppCategory.GAMES)
    ),
    WORK(
        "Work",
        "💼",
        "Block distractions during work hours",
        setOf(AppCategory.SOCIAL, AppCategory.GAMES, AppCategory.ENTERTAINMENT)
    ),
    DEEP_FOCUS(
        "Deep Focus",
        "🎯",
        "Maximum blocking - only essential apps allowed",
        setOf(AppCategory.SOCIAL, AppCategory.ENTERTAINMENT, AppCategory.GAMES, AppCategory.SHOPPING, AppCategory.NEWS)
    ),
    CUSTOM(
        "Custom",
        "⚙️",
        "Create your own blocking profile",
        emptySet()
    )
}

/**
 * App Categories for grouping
 */
enum class AppCategory(val displayName: String, val emoji: String) {
    SOCIAL("Social Media", "📱"),
    ENTERTAINMENT("Entertainment", "🎬"),
    GAMES("Games", "🎮"),
    SHOPPING("Shopping", "🛒"),
    NEWS("News", "📰"),
    PRODUCTIVITY("Productivity", "📊"),
    COMMUNICATION("Communication", "💬"),
    UTILITIES("Utilities", "🔧"),
    OTHER("Other", "📦")
}

/**
 * Block status for each app
 */
enum class BlockStatus {
    FULLY_BLOCKED,
    LIMITED,       // e.g., time limit
    ALLOWED
}

data class AppBlockInfo(
    val packageName: String,
    val appName: String,
    val category: AppCategory,
    var blockStatus: BlockStatus,
    val hasShorts: Boolean = false  // For Shorts/Reels toggle
)

/**
 * App Selection Screen (Section 5.1 of spec)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionScreen(
    onNavigateBack: () -> Unit = {},
    onSaveProfile: (BlockProfile, Map<String, BlockStatus>) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var selectedProfile by remember { mutableStateOf(BlockProfile.STUDY) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    
    // Get installed apps
    val installedApps = remember {
        val pm = context.packageManager
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .map { appInfo ->
                AppBlockInfo(
                    packageName = appInfo.packageName,
                    appName = pm.getApplicationLabel(appInfo).toString(),
                    category = categorizeApp(appInfo.packageName),
                    blockStatus = BlockStatus.ALLOWED,
                    hasShorts = hasShortFormContent(appInfo.packageName)
                )
            }
            .sortedBy { it.appName }
    }
    
    var appBlockStates by remember { 
        mutableStateOf(installedApps.associate { it.packageName to it.blockStatus })
    }
    
    // Apply profile defaults when changed
    LaunchedEffect(selectedProfile) {
        if (selectedProfile != BlockProfile.CUSTOM) {
            appBlockStates = installedApps.associate { app ->
                app.packageName to if (app.category in selectedProfile.defaultBlockedCategories) {
                    BlockStatus.FULLY_BLOCKED
                } else {
                    BlockStatus.ALLOWED
                }
            }
        }
    }
    
    val filteredApps = installedApps.filter { app ->
        (searchQuery.isEmpty() || app.appName.contains(searchQuery, ignoreCase = true)) &&
        (selectedCategory == null || app.category == selectedCategory)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Apps to Block") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onSaveProfile(selectedProfile, appBlockStates) }
                    ) {
                        Text("Save")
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
            // Profile selector
            item {
                ProfileSelector(
                    selectedProfile = selectedProfile,
                    onProfileSelected = { selectedProfile = it }
                )
            }
            
            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search apps...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, null)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            // Category filter chips
            item {
                CategoryFilterRow(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { 
                        selectedCategory = if (selectedCategory == it) null else it 
                    }
                )
            }
            
            // Special toggles (Shorts/Reels)
            item {
                SpecialBlocksCard()
            }
            
            // App list
            items(filteredApps) { app ->
                AppBlockItem(
                    app = app.copy(blockStatus = appBlockStates[app.packageName] ?: BlockStatus.ALLOWED),
                    onStatusChanged = { status ->
                        appBlockStates = appBlockStates + (app.packageName to status)
                    }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ProfileSelector(
    selectedProfile: BlockProfile,
    onProfileSelected: (BlockProfile) -> Unit
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Block Profile",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BlockProfile.entries.forEach { profile ->
                ProfileChip(
                    profile = profile,
                    isSelected = profile == selectedProfile,
                    onClick = { onProfileSelected(profile) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileChip(
    profile: BlockProfile,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer 
        else 
            MaterialTheme.colorScheme.surfaceVariant,
        label = "profileBg"
    )
    
    Card(
        modifier = modifier.height(72.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(profile.emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                profile.displayName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFilterRow(
    selectedCategory: AppCategory?,
    onCategorySelected: (AppCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier.padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(AppCategory.entries.toList()) { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                label = { Text("${category.emoji} ${category.displayName}") }
            )
        }
    }
}

@Composable
private fun SpecialBlocksCard() {
    var blockShorts by remember { mutableStateOf(true) }
    var blockReels by remember { mutableStateOf(true) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "🎬 Special Content Blocks",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Block YouTube Shorts")
                Switch(checked = blockShorts, onCheckedChange = { blockShorts = it })
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Block Instagram Reels")
                Switch(checked = blockReels, onCheckedChange = { blockReels = it })
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Requires Accessibility permission for in-app detection",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun AppBlockItem(
    app: AppBlockInfo,
    onStatusChanged: (BlockStatus) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val statusColor = when (app.blockStatus) {
        BlockStatus.FULLY_BLOCKED -> MaterialTheme.colorScheme.error
        BlockStatus.LIMITED -> MaterialTheme.colorScheme.tertiary
        BlockStatus.ALLOWED -> MaterialTheme.colorScheme.primary
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (app.blockStatus == BlockStatus.FULLY_BLOCKED)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category emoji as placeholder for app icon
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(app.category.emoji)
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = app.category.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Status selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatusButton(
                    status = BlockStatus.FULLY_BLOCKED,
                    isSelected = app.blockStatus == BlockStatus.FULLY_BLOCKED,
                    onClick = { onStatusChanged(BlockStatus.FULLY_BLOCKED) }
                )
                StatusButton(
                    status = BlockStatus.LIMITED,
                    isSelected = app.blockStatus == BlockStatus.LIMITED,
                    onClick = { onStatusChanged(BlockStatus.LIMITED) }
                )
                StatusButton(
                    status = BlockStatus.ALLOWED,
                    isSelected = app.blockStatus == BlockStatus.ALLOWED,
                    onClick = { onStatusChanged(BlockStatus.ALLOWED) }
                )
            }
        }
    }
}

@Composable
private fun StatusButton(
    status: BlockStatus,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (status) {
        BlockStatus.FULLY_BLOCKED -> Icons.Default.Block
        BlockStatus.LIMITED -> Icons.Default.Timer
        BlockStatus.ALLOWED -> Icons.Default.Check
    }
    
    val color = when (status) {
        BlockStatus.FULLY_BLOCKED -> MaterialTheme.colorScheme.error
        BlockStatus.LIMITED -> MaterialTheme.colorScheme.tertiary
        BlockStatus.ALLOWED -> MaterialTheme.colorScheme.primary
    }
    
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.name,
            tint = if (isSelected) color else color.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp)
        )
    }
}

// Helper functions
private fun categorizeApp(packageName: String): AppCategory {
    return when {
        packageName.contains("instagram") || 
        packageName.contains("facebook") || 
        packageName.contains("twitter") ||
        packageName.contains("tiktok") ||
        packageName.contains("snapchat") ||
        packageName.contains("reddit") -> AppCategory.SOCIAL
        
        packageName.contains("youtube") ||
        packageName.contains("netflix") ||
        packageName.contains("spotify") ||
        packageName.contains("twitch") -> AppCategory.ENTERTAINMENT
        
        packageName.contains("game") -> AppCategory.GAMES
        
        packageName.contains("shop") ||
        packageName.contains("amazon") ||
        packageName.contains("ebay") -> AppCategory.SHOPPING
        
        packageName.contains("news") -> AppCategory.NEWS
        
        packageName.contains("whatsapp") ||
        packageName.contains("telegram") ||
        packageName.contains("messenger") -> AppCategory.COMMUNICATION
        
        else -> AppCategory.OTHER
    }
}

private fun hasShortFormContent(packageName: String): Boolean {
    return packageName.contains("youtube") ||
           packageName.contains("instagram") ||
           packageName.contains("tiktok") ||
           packageName.contains("facebook")
}




