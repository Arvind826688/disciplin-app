package com.disciplin.app.ui.themes

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.FocusThemesManager
import com.disciplin.app.data.FocusThemesManager.FocusTheme
import com.disciplin.app.data.FocusThemesManager.TimerStyle
import kotlinx.coroutines.launch

/**
 * Focus Themes Screen
 * Visual ambience and timer style selection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusThemesScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { FocusThemesManager(context) }
    
    var settings by remember { mutableStateOf(FocusThemesManager.ThemeSettings()) }
    
    LaunchedEffect(Unit) {
        manager.settings.collect { s ->
            settings = s
        }
    }
    
    val themesByMood = remember { manager.getThemesByMood() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Themes") },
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
            // Current Theme Preview
            item {
                ThemePreviewCard(theme = settings.selectedTheme)
            }
            
            // Theme Categories
            themesByMood.forEach { (category, themes) ->
                item {
                    Text(
                        "$category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                    )
                }
                
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(themes) { theme ->
                            ThemeCard(
                                theme = theme,
                                isSelected = theme == settings.selectedTheme,
                                onClick = {
                                    scope.launch { manager.setTheme(theme) }
                                }
                            )
                        }
                    }
                }
            }
            
            // Timer Styles
            item {
                Text(
                    "⏱️ Timer Style",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            items(TimerStyle.entries) { style ->
                TimerStyleItem(
                    style = style,
                    isSelected = style == settings.timerStyle,
                    onClick = {
                        scope.launch { manager.setTimerStyle(style) }
                    }
                )
            }
            
            // Display Settings
            item {
                Text(
                    "🖥️ Display Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp)
                )
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        // AMOLED Mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AMOLED Dark Mode", fontWeight = FontWeight.Medium)
                                Text(
                                    "Pure black for OLED screens",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.amoledMode,
                                onCheckedChange = {
                                    scope.launch { manager.setAmoledMode(it) }
                                }
                            )
                        }
                        
                        Divider()
                        
                        // Reduce Motion
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Reduce Motion", fontWeight = FontWeight.Medium)
                                Text(
                                    "Minimize animations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.reduceMotion,
                                onCheckedChange = {
                                    scope.launch { manager.setReduceMotion(it) }
                                }
                            )
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(theme: FocusTheme) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(160.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(theme.backgroundColor)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    theme.emoji,
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    theme.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    theme.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeCard(
    theme: FocusTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(120.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(theme.backgroundColor)
        ),
        border = if (isSelected) {
            CardDefaults.outlinedCardBorder().copy(
                width = 2.dp
            )
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(theme.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                theme.displayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color(theme.accentColor),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TimerStyleItem(
    style: TimerStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surface,
        label = "timerBg"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timer style icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when (style) {
                        TimerStyle.CIRCULAR,
                        TimerStyle.CIRCLE_FULL -> "◯"
                        TimerStyle.MINIMAL,
                        TimerStyle.CIRCLE_MINIMAL -> "○"
                        TimerStyle.DIGITAL -> "88"
                        TimerStyle.ANALOG -> "🕐"
                        TimerStyle.PROGRESS_BAR -> "▬"
                        TimerStyle.FLIP_CLOCK -> "⏰"
                    },
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    style.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    style.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}




