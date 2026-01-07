package com.disciplin.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disciplin.app.data.DisciplineScoreManager
import kotlinx.coroutines.delay

/**
 * Home Dashboard - Core Hub (Section 3 of spec)
 * Contains: Discipline Score Ring, Today Summary, Quick Actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    onStartFocus: () -> Unit = {},
    onQuickBlock: () -> Unit = {},
    onSchedule: () -> Unit = {},
    onViewStats: () -> Unit = {},
    onSettings: () -> Unit = {},
    isStrictMode: Boolean = false
) {
    val context = LocalContext.current
    
    // Simulated data - in production, collect from managers
    var disciplineScore by remember { mutableStateOf(72f) }
    var focusMinutesToday by remember { mutableStateOf(127) }
    var distractionsBlocked by remember { mutableStateOf(14) }
    var appsAttempted by remember { mutableStateOf(8) }
    var hasActiveSession by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Discipline",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (isStrictMode) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ) {
                            Text("STRICT", fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Discipline Score Ring - Top Section
            item {
                DisciplineScoreRing(
                    score = disciplineScore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )
            }
            
            // Today Summary
            item {
                TodaySummaryCard(
                    focusMinutes = focusMinutesToday,
                    distractionsBlocked = distractionsBlocked,
                    appsAttempted = appsAttempted
                )
            }
            
            // Main Action Button
            item {
                MainActionButton(
                    hasActiveSession = hasActiveSession,
                    onStartFocus = onStartFocus,
                    onResume = { /* Resume session */ }
                )
            }
            
            // Quick Actions Bar
            item {
                QuickActionsBar(
                    onQuickBlock = onQuickBlock,
                    onSchedule = onSchedule,
                    onViewStats = onViewStats,
                    isStrictMode = isStrictMode
                )
            }
            
            // Recent Activity (optional)
            item {
                RecentActivityCard()
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

/**
 * Discipline Score Ring - Circular progress with color shift
 * Red (0-40) → Orange (40-70) → Green (70-100)
 */
@Composable
fun DisciplineScoreRing(
    score: Float,
    modifier: Modifier = Modifier
) {
    // Animate score changes
    val animatedScore by animateFloatAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "scoreAnimation"
    )
    
    // Color based on score
    val scoreColor by animateColorAsState(
        targetValue = when {
            score < 40f -> Color(0xFFE53935) // Red
            score < 70f -> Color(0xFFFF9800) // Orange
            else -> Color(0xFF43A047) // Green
        },
        animationSpec = tween(500),
        label = "colorAnimation"
    )
    
    // Pulse animation for active state
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Today's Discipline",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // Background ring
                Canvas(modifier = Modifier.size(200.dp)) {
                    drawArc(
                        color = Color.Gray.copy(alpha = 0.2f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round),
                        size = Size(size.width, size.height)
                    )
                }
                
                // Progress ring with gradient
                Canvas(modifier = Modifier.size(200.dp)) {
                    val sweepAngle = (animatedScore / 100f) * 270f
                    
                    // Glow effect
                    drawArc(
                        color = scoreColor.copy(alpha = pulseAlpha),
                        startAngle = 135f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round),
                        size = Size(size.width, size.height)
                    )
                    
                    // Main arc
                    drawArc(
                        color = scoreColor,
                        startAngle = 135f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round),
                        size = Size(size.width, size.height)
                    )
                }
                
                // Score text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${animatedScore.toInt()}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor
                    )
                    Text(
                        text = "Score",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Score level text
            Text(
                text = when {
                    score < 40f -> "Needs improvement"
                    score < 70f -> "Building discipline"
                    score < 90f -> "Disciplined"
                    else -> "Master of focus"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = scoreColor
            )
        }
    }
}

/**
 * Today's Summary Card - Focus minutes, blocks, attempts
 */
@Composable
fun TodaySummaryCard(
    focusMinutes: Int,
    distractionsBlocked: Int,
    appsAttempted: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                value = "${focusMinutes / 60}h ${focusMinutes % 60}m",
                label = "Focus Time",
                icon = Icons.Default.AccessTime
            )
            
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(50.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            
            StatItem(
                value = "$distractionsBlocked",
                label = "Blocked",
                icon = Icons.Default.Block
            )
            
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(50.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            
            StatItem(
                value = "$appsAttempted",
                label = "Attempts",
                icon = Icons.Default.TouchApp
            )
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Main Action Button - Start Focus / Resume Session
 */
@Composable
fun MainActionButton(
    hasActiveSession: Boolean,
    onStartFocus: () -> Unit,
    onResume: () -> Unit
) {
    Button(
        onClick = if (hasActiveSession) onResume else onStartFocus,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (hasActiveSession) 
                MaterialTheme.colorScheme.secondary 
            else 
                MaterialTheme.colorScheme.primary
        )
    ) {
        Icon(
            imageVector = if (hasActiveSession) Icons.Default.PlayArrow else Icons.Default.Timer,
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = if (hasActiveSession) "Resume Session" else "Start Focus",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Quick Actions Bar - Quick Block, Schedule, Emergency
 */
@Composable
fun QuickActionsBar(
    onQuickBlock: () -> Unit,
    onSchedule: () -> Unit,
    onViewStats: () -> Unit,
    isStrictMode: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            icon = Icons.Default.Block,
            label = "Quick Block",
            onClick = onQuickBlock,
            modifier = Modifier.weight(1f)
        )
        
        QuickActionCard(
            icon = Icons.Default.Schedule,
            label = "Schedule",
            onClick = onSchedule,
            modifier = Modifier.weight(1f)
        )
        
        if (!isStrictMode) {
            QuickActionCard(
                icon = Icons.Default.Analytics,
                label = "Stats",
                onClick = onViewStats,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(80.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/**
 * Recent Activity Card
 */
@Composable
fun RecentActivityCard() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            ActivityItem(
                emoji = "🔒",
                text = "Blocked Instagram (3 attempts)",
                time = "2m ago"
            )
            
            ActivityItem(
                emoji = "✅",
                text = "Completed 25min focus session",
                time = "15m ago"
            )
            
            ActivityItem(
                emoji = "🎯",
                text = "Study schedule activated",
                time = "1h ago"
            )
        }
    }
}

@Composable
private fun ActivityItem(
    emoji: String,
    text: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}




