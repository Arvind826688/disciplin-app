package com.disciplin.app.ui.timer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.PomodoroManager
import com.disciplin.app.data.StrictModeManager
import com.disciplin.app.data.SessionFeedbackManager
import com.disciplin.app.data.DisciplineScoreManager
import com.disciplin.app.data.RegaBuddyManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * TimerViewModel - Manages focus session state and coordinates all session-related managers
 */
class TimerViewModel(context: Context) : ViewModel() {
    
    private val pomodoroManager = PomodoroManager(context)
    private val strictModeManager = StrictModeManager(context)
    private val feedbackManager = SessionFeedbackManager(context)
    private val scoreManager = DisciplineScoreManager(context)
    private val buddyManager = RegaBuddyManager(context)
    
    // Session State
    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()
    
    private var timerJob: Job? = null
    
    init {
        loadProfiles()
        updateMotivationalMessage()
    }
    
    private fun loadProfiles() {
        _uiState.value = _uiState.value.copy(
            profiles = listOf(
                FocusProfile("study", "📚", "Study", "Block social media & games"),
                FocusProfile("work", "💼", "Work", "Block entertainment apps"),
                FocusProfile("deep", "🧘", "Deep Focus", "Block all distractions"),
                FocusProfile("custom", "⚙️", "Custom", "Your custom blocklist")
            ),
            pomodoroPresets = pomodoroManager.getPresets(),
            currentStrictLevel = strictModeManager.getCurrentLevel()
        )
    }
    
    private fun updateMotivationalMessage() {
        val message = if (_uiState.value.isSessionActive) {
            buddyManager.getSessionMessage(_uiState.value.remainingSeconds, _uiState.value.totalSeconds)
        } else {
            buddyManager.getStartupMessage()
        }
        _uiState.value = _uiState.value.copy(motivationalMessage = message)
    }
    
    fun selectProfile(profileId: String) {
        _uiState.value = _uiState.value.copy(selectedProfileId = profileId)
    }
    
    fun setDuration(minutes: Int) {
        _uiState.value = _uiState.value.copy(
            durationMinutes = minutes,
            totalSeconds = minutes * 60,
            remainingSeconds = minutes * 60
        )
    }
    
    fun setStrictLevel(level: Int) {
        strictModeManager.setLevel(level)
        _uiState.value = _uiState.value.copy(currentStrictLevel = level)
    }
    
    fun selectTag(tag: String) {
        val currentTags = _uiState.value.selectedTags.toMutableList()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        _uiState.value = _uiState.value.copy(selectedTags = currentTags)
    }
    
    fun startSession() {
        if (_uiState.value.selectedProfileId == null) return
        
        val totalSec = _uiState.value.durationMinutes * 60
        _uiState.value = _uiState.value.copy(
            isSessionActive = true,
            totalSeconds = totalSec,
            remainingSeconds = totalSec,
            blockedAttempts = 0,
            sessionStartTime = System.currentTimeMillis()
        )
        
        updateMotivationalMessage()
        startTimer()
    }
    
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && _uiState.value.isSessionActive) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    remainingSeconds = _uiState.value.remainingSeconds - 1
                )
                
                // Update message every 5 minutes
                if (_uiState.value.remainingSeconds % 300 == 0) {
                    updateMotivationalMessage()
                }
            }
            
            if (_uiState.value.remainingSeconds <= 0) {
                completeSession()
            }
        }
    }
    
    fun pauseSession() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(isPaused = true)
    }
    
    fun resumeSession() {
        _uiState.value = _uiState.value.copy(isPaused = false)
        startTimer()
    }
    
    fun requestEmergencyBreak(): Boolean {
        val canBreak = strictModeManager.canUseEmergencyBreak()
        if (canBreak) {
            strictModeManager.useEmergencyBreak()
            endSession(wasEmergency = true)
        }
        return canBreak
    }
    
    fun endSession(wasEmergency: Boolean = false) {
        timerJob?.cancel()
        
        val elapsed = _uiState.value.totalSeconds - _uiState.value.remainingSeconds
        val elapsedMinutes = elapsed / 60
        
        // Calculate score
        val scoreChange = scoreManager.calculateSessionScore(
            durationMinutes = elapsedMinutes,
            blockedAttempts = _uiState.value.blockedAttempts,
            wasCompleted = !wasEmergency && _uiState.value.remainingSeconds <= 0,
            strictLevel = _uiState.value.currentStrictLevel
        )
        
        _uiState.value = _uiState.value.copy(
            isSessionActive = false,
            isPaused = false,
            sessionComplete = true,
            earnedScore = scoreChange,
            completedMinutes = elapsedMinutes
        )
    }
    
    private fun completeSession() {
        endSession(wasEmergency = false)
        val celebration = buddyManager.getCompletionMessage()
        _uiState.value = _uiState.value.copy(motivationalMessage = celebration)
    }
    
    fun recordBlockedAttempt() {
        _uiState.value = _uiState.value.copy(
            blockedAttempts = _uiState.value.blockedAttempts + 1
        )
    }
    
    fun submitFeedback(rating: Int, mood: String, notes: String) {
        viewModelScope.launch {
            feedbackManager.recordFeedback(
                sessionMinutes = _uiState.value.completedMinutes,
                rating = rating,
                mood = mood,
                notes = notes
            )
        }
        resetSession()
    }
    
    fun resetSession() {
        _uiState.value = TimerUiState()
        loadProfiles()
        updateMotivationalMessage()
    }
    
    fun formatTime(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%02d:%02d".format(mins, secs)
    }
    
    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

data class TimerUiState(
    val profiles: List<FocusProfile> = emptyList(),
    val selectedProfileId: String? = null,
    val durationMinutes: Int = 25,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val currentStrictLevel: Int = 1,
    val selectedTags: List<String> = emptyList(),
    val pomodoroPresets: List<PomodoroManager.PomodoroPreset> = emptyList(),
    val isSessionActive: Boolean = false,
    val isPaused: Boolean = false,
    val sessionComplete: Boolean = false,
    val blockedAttempts: Int = 0,
    val sessionStartTime: Long = 0,
    val earnedScore: Int = 0,
    val completedMinutes: Int = 0,
    val motivationalMessage: String = ""
)

data class FocusProfile(
    val id: String,
    val emoji: String,
    val name: String,
    val description: String
)




