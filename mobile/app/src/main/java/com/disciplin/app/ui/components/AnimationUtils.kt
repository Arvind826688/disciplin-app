package com.disciplin.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animation utilities for Discipline App
 * Purpose-driven, non-playful animations
 */

/**
 * Breathing animation (scale 0.98 → 1.0)
 * Used for splash screen and focus indicators
 */
@Composable
fun BreathingAnimation(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathingScale"
    )
    
    Box(
        modifier = modifier.scale(scale),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Pulse animation for active focus sessions
 */
@Composable
fun PulseAnimation(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 200.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )
    
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .graphicsLayer { this.alpha = alpha }
            .background(color, CircleShape)
    )
}

/**
 * Glow animation for session completion
 */
@Composable
fun GlowAnimation(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Box(modifier = modifier) {
        // Glow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { 
                    this.alpha = glowAlpha 
                    shadowElevation = 20f
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.4f), Color.Transparent)
                    )
                )
        )
        // Content
        content()
    }
}

/**
 * Shake animation for violation attempts
 */
@Composable
fun rememberShakeAnimation(): Animatable<Float, AnimationVector1D> {
    return remember { Animatable(0f) }
}

suspend fun Animatable<Float, AnimationVector1D>.shake() {
    for (i in 0..3) {
        animateTo(
            targetValue = if (i % 2 == 0) 10f else -10f,
            animationSpec = tween(50, easing = LinearEasing)
        )
    }
    animateTo(0f, animationSpec = tween(50))
}

/**
 * Lock-in animation for session start
 */
@Composable
fun LockInAnimation(
    isLocking: Boolean,
    onComplete: () -> Unit,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isLocking) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        finishedListener = { if (isLocking) onComplete() },
        label = "lockIn"
    )
    
    Box(modifier = Modifier.scale(scale)) {
        content()
    }
}

/**
 * Progress ring animation
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    strokeWidth: Dp = 12.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300, easing = EaseInOutCubic),
        label = "ringProgress"
    )
    
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val sweepAngle = animatedProgress * 360f
        
        // Track
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
        
        // Progress
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

/**
 * Countdown number animation
 */
@Composable
fun AnimatedCountdown(
    value: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit
) {
    var previousValue by remember { mutableStateOf(value) }
    var currentValue by remember { mutableStateOf(value) }
    
    LaunchedEffect(value) {
        previousValue = currentValue
        currentValue = value
    }
    
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "countdownScale"
    )
    
    Box(modifier = modifier.scale(scale)) {
        content(currentValue)
    }
}

/**
 * Button press compression animation
 */
@Composable
fun CompressibleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "buttonPress"
    )
    
    Box(
        modifier = modifier
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        isPressed = true
                        try {
                            awaitRelease()
                        } finally {
                            isPressed = false
                        }
                    },
                    onTap = {
                        onClick()
                    }
                )
            }
    ) {
        content()
    }
}

// Custom easing curves
private val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
private val EaseInOutCubic = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
private val EaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)





