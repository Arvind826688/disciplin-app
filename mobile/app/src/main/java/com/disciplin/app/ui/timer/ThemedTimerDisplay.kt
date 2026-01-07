package com.disciplin.app.ui.timer

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.FocusThemesManager

/**
 * Themed Timer Component
 * Applies visual themes to the timer display during focus sessions
 */
@Composable
fun ThemedTimerDisplay(
    remainingSeconds: Int,
    totalSeconds: Int,
    theme: FocusThemesManager.FocusTheme,
    timerStyle: FocusThemesManager.TimerStyle,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()
    
    // Breathing animation for active sessions
    val infiniteTransition = rememberInfiniteTransition(label = "timer")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.02f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    
    // Glow animation
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = if (isActive) 0.7f else 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        theme.accent.copy(alpha = glowAlpha * 0.3f),
                        Color.Transparent
                    )
                ),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        when (timerStyle) {
            FocusThemesManager.TimerStyle.CIRCULAR,
            FocusThemesManager.TimerStyle.CIRCLE_FULL -> CircularTimer(
                progress = progress,
                theme = theme,
                remainingSeconds = remainingSeconds,
                breatheScale = breatheScale
            )
            FocusThemesManager.TimerStyle.MINIMAL,
            FocusThemesManager.TimerStyle.CIRCLE_MINIMAL -> MinimalTimer(
                remainingSeconds = remainingSeconds,
                theme = theme,
                breatheScale = breatheScale
            )
            FocusThemesManager.TimerStyle.DIGITAL,
            FocusThemesManager.TimerStyle.FLIP_CLOCK -> DigitalTimer(
                remainingSeconds = remainingSeconds,
                theme = theme
            )
            FocusThemesManager.TimerStyle.ANALOG -> AnalogTimer(
                progress = progress,
                theme = theme,
                remainingSeconds = remainingSeconds
            )
            FocusThemesManager.TimerStyle.PROGRESS_BAR -> ProgressBarTimer(
                progress = progress,
                theme = theme,
                remainingSeconds = remainingSeconds
            )
        }
    }
}

@Composable
private fun CircularTimer(
    progress: Float,
    theme: FocusThemesManager.FocusTheme,
    remainingSeconds: Int,
    breatheScale: Float
) {
    Box(contentAlignment = Alignment.Center) {
        // Background ring
        Canvas(
            modifier = Modifier
                .size(280.dp)
                .aspectRatio(1f)
        ) {
            val strokeWidth = 16.dp.toPx()
            
            // Track
            drawArc(
                color = theme.accent.copy(alpha = 0.2f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Progress
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        theme.accent,
                        theme.accent.copy(alpha = 0.6f),
                        theme.accent
                    )
                ),
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        
        // Time display
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                formatTime(remainingSeconds),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 56.sp
            )
            Text(
                "remaining",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun MinimalTimer(
    remainingSeconds: Int,
    theme: FocusThemesManager.FocusTheme,
    breatheScale: Float
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            formatTime(remainingSeconds),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.ExtraBold,
            color = theme.accent,
            fontSize = 72.sp
        )
    }
}

@Composable
private fun DigitalTimer(
    remainingSeconds: Int,
    theme: FocusThemesManager.FocusTheme
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DigitCard(value = minutes / 10, color = theme.accent)
        DigitCard(value = minutes % 10, color = theme.accent)
        Text(
            ":",
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = theme.accent
        )
        DigitCard(value = seconds / 10, color = theme.accent)
        DigitCard(value = seconds % 10, color = theme.accent)
    }
}

@Composable
private fun DigitCard(value: Int, color: Color) {
    Card(
        modifier = Modifier
            .size(60.dp, 80.dp)
            .padding(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.2f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                value.toString(),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun AnalogTimer(
    progress: Float,
    theme: FocusThemesManager.FocusTheme,
    remainingSeconds: Int
) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .size(280.dp)
                .aspectRatio(1f)
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2 - 20
            
            // Clock face
            drawCircle(
                color = theme.accent.copy(alpha = 0.1f),
                radius = radius,
                center = center
            )
            
            // Hour marks
            for (i in 0..11) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val startRadius = radius - 15
                val endRadius = radius - 5
                
                drawLine(
                    color = theme.accent.copy(alpha = 0.5f),
                    start = Offset(
                        center.x + (startRadius * kotlin.math.cos(angle)).toFloat(),
                        center.y + (startRadius * kotlin.math.sin(angle)).toFloat()
                    ),
                    end = Offset(
                        center.x + (endRadius * kotlin.math.cos(angle)).toFloat(),
                        center.y + (endRadius * kotlin.math.sin(angle)).toFloat()
                    ),
                    strokeWidth = 4f
                )
            }
            
            // Progress hand
            val handAngle = Math.toRadians((-90 + (1 - progress) * 360).toDouble())
            val handLength = radius - 40
            
            drawLine(
                color = theme.accent,
                start = center,
                end = Offset(
                    center.x + (handLength * kotlin.math.cos(handAngle)).toFloat(),
                    center.y + (handLength * kotlin.math.sin(handAngle)).toFloat()
                ),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            
            // Center dot
            drawCircle(
                color = theme.accent,
                radius = 8f,
                center = center
            )
        }
        
        // Digital time below
        Text(
            formatTime(remainingSeconds),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun ProgressBarTimer(
    progress: Float,
    theme: FocusThemesManager.FocusTheme,
    remainingSeconds: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(32.dp)
    ) {
        Text(
            formatTime(remainingSeconds),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape),
            color = theme.accent,
            trackColor = theme.accent.copy(alpha = 0.2f)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "${(progress * 100).toInt()}% remaining",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(minutes, secs)
}

private val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)






