package com.disciplin.app.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.ScreenTimeManager
import com.disciplin.app.data.DisciplineScoreManager
import com.disciplin.app.data.RegaBuddyManager
import com.disciplin.app.data.ScheduleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * HomeViewModel - Manages home dashboard state
 */
class HomeViewModel(context: Context) : ViewModel() {
    
    private val screenTimeManager = ScreenTimeManager(context)
    private val scoreManager = DisciplineScoreManager(context)
    private val buddyManager = RegaBuddyManager(context)
    private val scheduleManager = ScheduleManager(context)
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboard()
    }
    
    fun loadDashboard() {
        viewModelScope.launch {
            val screenTime = screenTimeManager.getTodayUsage()
            val focusTime = screenTimeManager.getFocusMinutesToday()
            val blockedCount = screenTimeManager.getBlockedAttemptsToday()
            val streak = scoreManager.getStreak()
            val score = scoreManager.getCurrentScore()
            val greeting = buddyManager.getStartupMessage()
            val upcomingBlocks = scheduleManager.getUpcomingBlocks(3)
            val topApps = screenTimeManager.getTopApps(3)
            
            _uiState.value = HomeUiState(
                greetingMessage = greeting,
                screenTimeMinutes = screenTime,
                focusMinutes = focusTime,
                blockedAttempts = blockedCount,
                currentStreak = streak,
                disciplineScore = score,
                upcomingSchedules = upcomingBlocks.map { block ->
                    UpcomingSchedule(
                        id = block.id,
                        name = block.name,
                        startTime = block.startTime,
                        daysOfWeek = block.daysOfWeek
                    )
                },
                topAppsToday = topApps.map { app ->
                    TopAppInfo(
                        packageName = app.packageName,
                        name = app.name,
                        usageMinutes = app.usageMinutes
                    )
                }
            )
        }
    }
    
    fun refreshData() {
        loadDashboard()
    }
    
    fun formatDuration(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }
}

data class HomeUiState(
    val greetingMessage: String = "Ready to focus?",
    val screenTimeMinutes: Int = 0,
    val focusMinutes: Int = 0,
    val blockedAttempts: Int = 0,
    val currentStreak: Int = 0,
    val disciplineScore: Float = 0f,
    val upcomingSchedules: List<UpcomingSchedule> = emptyList(),
    val topAppsToday: List<TopAppInfo> = emptyList(),
    val isLoading: Boolean = false
)

data class UpcomingSchedule(
    val id: String,
    val name: String,
    val startTime: String,
    val daysOfWeek: List<Int>
)

data class TopAppInfo(
    val packageName: String,
    val name: String,
    val usageMinutes: Int
)




