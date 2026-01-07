package com.disciplin.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.disciplin.app.ui.theme.SessionColors
import com.disciplin.timer.PomodoroSessionType

/**
 * Circular progress ring for timer display
 */
@Composable
fun CircularProgressRing(
    progress: Float,
    sessionType: PomodoroSessionType,
    remainingTime: String,
    sessionLabel: String,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 24f,
    animationDuration: Int = 300
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "progress"
    )
    
    val progressColor = when (sessionType) {
        PomodoroSessionType.WORK -> SessionColors.work
        PomodoroSessionType.SHORT_BREAK -> SessionColors.shortBreak
        PomodoroSessionType.LONG_BREAK -> SessionColors.longBreak
    }
    
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw the circular progress
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = size.minDimension
            val radius = diameter / 2
            val topLeft = Offset(
                (size.width - diameter) / 2,
                (size.height - diameter) / 2
            )
            
            // Background track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Progress arc
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        
        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = remainingTime,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sessionLabel,
                style = MaterialTheme.typography.titleMedium,
                color = progressColor
            )
        }
    }
}

/**
 * Simple linear progress indicator with label
 */
@Composable
fun LinearProgressWithLabel(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "linearProgress"
    )
    
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp)
        ) {
            val width = size.width
            val height = 8.dp.toPx()
            
            // Track
            drawRoundRect(
                color = color.copy(alpha = 0.2f),
                size = Size(width, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(height / 2)
            )
            
            // Progress
            drawRoundRect(
                color = color,
                size = Size(width * animatedProgress, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(height / 2)
            )
        }
    }
}




