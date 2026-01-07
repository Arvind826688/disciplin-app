package com.disciplin.app.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Splash Screen with breathing animation
 * Dark mode by default, minimal design
 */
@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    // Breathing animation
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathingScale"
    )
    
    // Fade in animation
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(300),
        label = "fadeIn"
    )
    
    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2000) // Show splash for 2 seconds
        onSplashComplete()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        ) {
            // App icon/logo
            Text(
                "🎯",
                fontSize = 80.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // App name
            Text(
                "Discipline",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Tagline
            Text(
                "Control your time. Control yourself.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Animated splash with logo reveal
 */
@Composable
fun AnimatedSplashScreen(
    onSplashComplete: () -> Unit
) {
    var animationPhase by remember { mutableStateOf(0) }
    
    // Phase 0: Initial fade in
    // Phase 1: Breathing active
    // Phase 2: Fade out
    
    val alpha by animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> 0f
            1 -> 1f
            2 -> 0f
            else -> 0f
        },
        animationSpec = tween(300),
        label = "splashAlpha"
    )
    
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )
    
    LaunchedEffect(Unit) {
        // Phase 0 → 1: Fade in
        animationPhase = 1
        delay(1800)
        
        // Phase 1 → 2: Fade out
        animationPhase = 2
        delay(300)
        
        onSplashComplete()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0D)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha)
                .scale(if (animationPhase == 1) breatheScale else 1f)
        ) {
            // Lock icon with glow effect
            Box(contentAlignment = Alignment.Center) {
                // Glow
                if (animationPhase == 1) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .alpha(0.3f)
                            .background(
                                Color(0xFF6200EE),
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                    )
                }
                
                Text(
                    "🔒",
                    fontSize = 72.sp
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "DISCIPLINE",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "FOCUS • BLOCK • ACHIEVE",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

private val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)




