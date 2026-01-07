package com.disciplin.app.ui.multiplayer

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disciplin.app.data.LiveRoomManager
import com.disciplin.app.data.ParticipantStatus
import com.disciplin.app.data.RoomParticipant
import com.disciplin.app.data.RoomState

/**
 * Live Room Participants Display
 * Shows real-time participant avatars with status indicators
 */
@Composable
fun LiveRoomParticipants(
    participants: List<RoomParticipant>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "👥 ${participants.size} Focusing Together",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                // Active indicator
                PulsingDot(color = Color(0xFF4CAF50))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(participants) { participant ->
                    ParticipantAvatar(participant = participant)
                }
            }
        }
    }
}

@Composable
private fun ParticipantAvatar(
    participant: RoomParticipant
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (participant.status == ParticipantStatus.FOCUSING) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(70.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.scale(breatheScale)
        ) {
            // Avatar background with status color
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(getStatusColor(participant.status).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    participant.avatarEmoji,
                    fontSize = 28.sp
                )
            }
            
            // Status indicator dot
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(getStatusColor(participant.status))
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            participant.username,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Time focused
        Text(
            "${participant.elapsedMinutes}m",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PulsingDot(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotPulse"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    
    Box(
        modifier = Modifier
            .scale(scale)
            .size(12.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

/**
 * Room header with code and controls
 */
@Composable
fun RoomHeader(
    roomCode: String,
    isHost: Boolean,
    participantCount: Int,
    onLeave: () -> Unit,
    onInvite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Room Code: ",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        roomCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                
                Text(
                    if (isHost) "👑 You're the host" else "👥 $participantCount focusing",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            OutlinedButton(
                onClick = onInvite,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("📤 Invite")
            }
            
            OutlinedButton(
                onClick = onLeave,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Leave")
            }
        }
    }
}

/**
 * Participant summary bar (compact)
 */
@Composable
fun ParticipantSummaryBar(
    participants: List<RoomParticipant>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-12).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Show first 5 avatars stacked
        participants.take(5).forEachIndexed { index, participant ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(getStatusColor(participant.status).copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(participant.avatarEmoji, fontSize = 16.sp)
            }
        }
        
        // Show +N if more
        if (participants.size > 5) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "+${participants.size - 5}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            "${participants.size} focusing",
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun getStatusColor(status: ParticipantStatus): Color {
    return when (status) {
        ParticipantStatus.FOCUSING -> Color(0xFF4CAF50) // Green
        ParticipantStatus.ON_BREAK -> Color(0xFFFF9800) // Orange
        ParticipantStatus.COMPLETED -> Color(0xFF2196F3) // Blue
        ParticipantStatus.LEFT -> Color(0xFF9E9E9E) // Gray
    }
}

private val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)




