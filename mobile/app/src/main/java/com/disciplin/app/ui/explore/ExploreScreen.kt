package com.disciplin.app.ui.explore

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.ui.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onNavigateToFeature: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val features = remember {
        listOf(
            Feature("🍅", "Pomodoro", "Work in focused intervals", Routes.POMODORO),
            Feature("🎵", "Ambient Sounds", "Focus with background sounds", Routes.AMBIENT_SOUNDS),
            Feature("🎨", "Themes", "Customize your timer", Routes.FOCUS_THEMES),
            Feature("📺", "Study YouTube", "Educational content only", Routes.STUDY_YOUTUBE),
            Feature("🎯", "Goals", "Set screen time targets", Routes.SCREEN_TIME_GOALS),
            Feature("🏷️", "Tags", "Categorize your sessions", Routes.FOCUS_TAGS),
            Feature("📍", "Location Triggers", "Auto-focus by location", Routes.LOCATION_TRIGGERS),
            Feature("📶", "WiFi Triggers", "Auto-focus by network", Routes.WIFI_TRIGGERS)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore Features") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(features) { feature ->
                Card(onClick = { onNavigateToFeature(feature.route) }) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(feature.emoji, fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(feature.title, fontWeight = FontWeight.Bold)
                        Text(feature.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private data class Feature(val emoji: String, val title: String, val description: String, val route: String)




