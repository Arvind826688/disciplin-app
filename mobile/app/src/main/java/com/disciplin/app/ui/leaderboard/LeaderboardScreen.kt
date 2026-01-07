package com.disciplin.app.ui.leaderboard

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.LeaderboardManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Global Leaderboard Screen
 * Shows rankings, user position, weekly stats
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { LeaderboardManager(context) }
    
    var userStats by remember { mutableStateOf(LeaderboardManager.UserStats()) }
    var leaderboard by remember { mutableStateOf<List<LeaderboardManager.LeaderboardEntry>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        userStats = manager.userStats.first()
        leaderboard = manager.cachedLeaderboard.first()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏆 Leaderboard") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // User stats card
            UserStatsCard(
                stats = userStats,
                modifier = Modifier.padding(16.dp)
            )
            
            // Tab row
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Weekly") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("All Time") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Friends") }
                )
            }
            
            // Leaderboard list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(leaderboard) { entry ->
                    LeaderboardEntryCard(entry = entry)
                }
                
                // Show user's position if not in top 10
                if (userStats.rank > 10) {
                    item {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            "Your Position",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        LeaderboardEntryCard(
                            entry = LeaderboardManager.LeaderboardEntry(
                                rank = userStats.rank,
                                username = userStats.username,
                                focusMinutesThisWeek = userStats.weeklyFocusMinutes,
                                streak = userStats.currentStreak,
                                disciplineScore = userStats.score,
                                isCurrentUser = true,
                                avatarEmoji = "⭐"
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserStatsCard(
    stats: LeaderboardManager.UserStats,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Your Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    label = "Rank",
                    value = if (stats.rank > 0) "#${stats.rank}" else "-",
                    icon = "🏅"
                )
                StatItem(
                    label = "Score",
                    value = stats.score.toString(),
                    icon = "⭐"
                )
                StatItem(
                    label = "This Week",
                    value = formatMinutes(stats.weeklyFocusMinutes),
                    icon = "📊"
                )
                StatItem(
                    label = "Streak",
                    value = "${stats.currentStreak}d",
                    icon = "🔥"
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    icon: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LeaderboardEntryCard(
    entry: LeaderboardManager.LeaderboardEntry
) {
    // Separator row
    if (entry.rank == -1) {
        Text(
            "• • •",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isCurrentUser) 
                MaterialTheme.colorScheme.primaryContainer 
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
            // Rank
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(getRankColor(entry.rank)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when (entry.rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#${entry.rank}"
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (entry.rank <= 3) Color.Unspecified else Color.White,
                    fontSize = if (entry.rank <= 3) 20.sp else 14.sp
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Avatar
            Text(entry.avatarEmoji, fontSize = 32.sp)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Name and streak
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entry.username,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    "🔥 ${entry.streak} day streak",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Stats
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatMinutes(entry.focusMinutesThisWeek),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${entry.disciplineScore} pts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getRankColor(rank: Int): Color {
    return when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> Color(0xFF6200EE) // Primary
    }
}

private fun formatMinutes(minutes: Long): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}




