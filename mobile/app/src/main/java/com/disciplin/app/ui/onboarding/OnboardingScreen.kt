package com.disciplin.app.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.disciplin.app.util.PermissionUtils
import kotlinx.coroutines.launch

/**
 * Onboarding screen with permission setup
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val pages = listOf(
        OnboardingPage(
            icon = Icons.Default.Timer,
            title = "Focus Better",
            description = "Use the Pomodoro technique to improve concentration. Work in focused intervals with breaks to stay fresh and productive.",
            color = MaterialTheme.colorScheme.primary
        ),
        OnboardingPage(
            icon = Icons.Default.Block,
            title = "Block Distractions",
            description = "Automatically block social media and time-wasting apps during focus sessions. Stay on task without willpower.",
            color = MaterialTheme.colorScheme.secondary
        ),
        OnboardingPage(
            icon = Icons.Default.Insights,
            title = "Track Progress",
            description = "See your focus habits, build streaks, and unlock achievements. Gamify your productivity journey.",
            color = MaterialTheme.colorScheme.tertiary
        ),
        OnboardingPage(
            icon = Icons.Default.Security,
            title = "Setup Permissions",
            description = "To block distracting apps, we need a few permissions. Your data stays on your device - we never collect or share it.",
            color = MaterialTheme.colorScheme.primary,
            isPermissionPage = true
        )
    )
    
    val pagerState = rememberPagerState(pageCount = { pages.size })
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Skip button (first 3 pages)
        AnimatedVisibility(
            visible = pagerState.currentPage < pages.size - 1
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pages.size - 1)
                        }
                    }
                ) {
                    Text("Skip")
                }
            }
        }
        
        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnboardingPageContent(
                page = pages[page],
                onRequestPermissions = {
                    // This would be handled by the page content
                }
            )
        }
        
        // Page indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pages.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (index == pagerState.currentPage) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                )
            }
        }
        
        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back button
            AnimatedVisibility(visible = pagerState.currentPage > 0) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                ) {
                    Icon(Icons.Default.ArrowBack, "Back")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Back")
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Next / Get Started button
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onComplete()
                    }
                }
            ) {
                Text(
                    if (pagerState.currentPage < pages.size - 1) "Next" else "Get Started"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    if (pagerState.currentPage < pages.size - 1) 
                        Icons.Default.ArrowForward 
                    else 
                        Icons.Default.Check,
                    "Continue"
                )
            }
        }
    }
}

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val color: androidx.compose.ui.graphics.Color,
    val isPermissionPage: Boolean = false
)

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    var permissionStatus by remember {
        mutableStateOf(PermissionUtils.checkAllPermissions(context, null))
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = page.color.copy(alpha = 0.15f)
        ) {
            Icon(
                imageVector = page.icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxSize(),
                tint = page.color
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Title
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Description
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        // Permission buttons on last page
        if (page.isPermissionPage) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Notification permission
            PermissionButton(
                title = "Notifications",
                description = "For timer alerts and reminders",
                isGranted = permissionStatus.hasNotification,
                onClick = {
                    PermissionUtils.openNotificationSettings(context)
                }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Usage stats permission
            PermissionButton(
                title = "Usage Access",
                description = "To track screen time and app limits",
                isGranted = permissionStatus.hasUsageStats,
                onClick = {
                    PermissionUtils.openUsageStatsSettings(context)
                }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Battery optimization
            PermissionButton(
                title = "Battery Optimization",
                description = "To keep timer running in background",
                isGranted = permissionStatus.hasBatteryOptimization,
                onClick = {
                    PermissionUtils.requestDisableBatteryOptimization(context)
                }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Accessibility (optional)
            PermissionButton(
                title = "Accessibility (Optional)",
                description = "For blocking apps during focus",
                isGranted = permissionStatus.hasAccessibility,
                onClick = {
                    PermissionUtils.openAccessibilitySettings(context)
                }
            )
        }
    }
}

@Composable
private fun PermissionButton(
    title: String,
    description: String,
    isGranted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!isGranted) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                contentDescription = if (isGranted) "Granted" else "Set up",
                tint = if (isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}




