package com.disciplin.app.ui.multiplayer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.LiveRoomManager
import com.disciplin.app.data.ParticipantStatus
import com.disciplin.app.data.RoomParticipant
import com.disciplin.app.data.RoomState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MultiplayerViewModel - Manages multiplayer focus room state
 */
class MultiplayerViewModel(context: Context) : ViewModel() {
    
    private val liveRoomManager = LiveRoomManager(context)
    
    private val _uiState = MutableStateFlow(MultiplayerUiState())
    val uiState: StateFlow<MultiplayerUiState> = _uiState.asStateFlow()
    
    init {
        // Collect room state from manager
        viewModelScope.launch {
            liveRoomManager.roomState.collect { state ->
                _uiState.value = _uiState.value.copy(
                    roomCode = state.roomCode,
                    isHost = state.isHost,
                    durationMinutes = state.durationMinutes,
                    isSessionActive = state.participants.any { it.status == ParticipantStatus.FOCUSING },
                    participants = state.participants.map { participant ->
                        Participant(
                            id = participant.id,
                            name = participant.username,
                            avatarUrl = participant.avatarEmoji,
                            isHost = state.isHost && participant.id == "self",
                            isReady = participant.status == ParticipantStatus.FOCUSING,
                            focusScore = 0
                        )
                    }
                )
            }
        }
    }
    
    fun createRoom(name: String, durationMinutes: Int, isPrivate: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val roomCode = liveRoomManager.createRoom(durationMinutes, name)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    roomCode = roomCode,
                    currentRoom = FocusRoom(
                        code = roomCode,
                        name = name,
                        hostId = "self",
                        hostName = name,
                        durationMinutes = durationMinutes,
                        isPrivate = isPrivate
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to create room"
                )
            }
        }
    }
    
    fun joinRoom(code: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val username = _uiState.value.username ?: "Guest"
                liveRoomManager.joinRoom(code, username)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    roomCode = code,
                    currentRoom = FocusRoom(
                        code = code,
                        name = "Focus Room",
                        hostId = "host",
                        hostName = "Host",
                        durationMinutes = 25
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to join room"
                )
            }
        }
    }
    
    fun startSession() {
        viewModelScope.launch {
            // Update own status to focusing
            liveRoomManager.updateParticipantStatus("self", ParticipantStatus.FOCUSING)
            _uiState.value = _uiState.value.copy(isSessionActive = true)
        }
    }
    
    fun leaveRoom() {
        viewModelScope.launch {
            liveRoomManager.leaveRoom()
            _uiState.value = _uiState.value.copy(
                currentRoom = null,
                roomCode = null,
                isSessionActive = false,
                participants = emptyList()
            )
        }
    }
    
    fun setUsername(username: String) {
        _uiState.value = _uiState.value.copy(username = username)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun addDemoParticipants() {
        viewModelScope.launch {
            liveRoomManager.addSimulatedParticipants(2)
        }
    }
}

data class MultiplayerUiState(
    val recentRooms: List<FocusRoom> = emptyList(),
    val currentRoom: FocusRoom? = null,
    val roomCode: String? = null,
    val username: String? = null,
    val isHost: Boolean = false,
    val durationMinutes: Int = 25,
    val participants: List<Participant> = emptyList(),
    val isLoading: Boolean = false,
    val isSessionActive: Boolean = false,
    val error: String? = null
)

data class FocusRoom(
    val code: String,
    val name: String,
    val hostId: String,
    val hostName: String,
    val durationMinutes: Int,
    val participants: List<Participant> = emptyList(),
    val isPrivate: Boolean = false,
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class Participant(
    val id: String,
    val name: String,
    val avatarUrl: String? = null,
    val isHost: Boolean = false,
    val isReady: Boolean = false,
    val focusScore: Int = 0
)
