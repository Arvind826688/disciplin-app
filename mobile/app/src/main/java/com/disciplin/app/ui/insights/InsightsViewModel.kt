package com.disciplin.app.ui.insights

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.ScreenTimeManager
import com.disciplin.app.data.DisciplineScoreManager
import com.disciplin.app.data.ScreenTimeGoalsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * InsightsViewModel - Manages screen time insights and statistics
 */
class InsightsViewModel(context: Context) : ViewModel() {
    
    private val screenTimeManager = ScreenTimeManager(context)
    private val scoreManager = DisciplineScoreManager(context)
    private val goalsManager = ScreenTimeGoalsManager(context)
    
    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()
    
    init {
        loadInsights()
    }
    
    fun loadInsights() {
        viewModelScope.launch {
            val todayUsage = screenTimeManager.getTodayUsage()
            val weeklyUsage = screenTimeManager.getWeeklyUsage()
            val topApps = screenTimeManager.getTopApps(5)
            val blockedAttempts = screenTimeManager.getBlockedAttemptsToday()
            val focusMinutes = screenTimeManager.getFocusMinutesToday()
            val streak = scoreManager.getStreak()
            val score = scoreManager.getCurrentScore()
            val goals = goalsManager.getGoals()
            
            _uiState.value = InsightsUiState(
                todayScreenTimeMinutes = todayUsage,
                weeklyScreenTimeMinutes = weeklyUsage,
                topApps = topApps,
                blockedAttemptsToday = blockedAttempts,
                focusMinutesToday = focusMinutes,
                currentStreak = streak,
                disciplineScore = score.toInt(),
                dailyGoalMinutes = (goals.dailyGoalHours * 60).toInt(),
                weeklyTrend = calculateTrend(todayUsage, weeklyUsage / 7)
            )
        }
    }
    
    fun loadAppDetail(packageName: String) {
        viewModelScope.launch {
            val appStats = screenTimeManager.getAppStats(packageName)
            _uiState.value = _uiState.value.copy(
                selectedAppStats = appStats
            )
        }
    }
    
    fun selectPeriod(period: String) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period)
        loadInsights()
    }
    
    private fun calculateTrend(today: Int, average: Int): Int {
        if (average == 0) return 0
        return ((today - average) * 100) / average
    }
    
    fun formatDuration(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }
}

data class InsightsUiState(
    val todayScreenTimeMinutes: Int = 0,
    val weeklyScreenTimeMinutes: Int = 0,
    val topApps: List<AppUsageInfo> = emptyList(),
    val blockedAttemptsToday: Int = 0,
    val focusMinutesToday: Int = 0,
    val currentStreak: Int = 0,
    val disciplineScore: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val weeklyTrend: Int = 0,
    val selectedPeriod: String = "Day",
    val selectedAppStats: AppDetailStats? = null
)

data class AppUsageInfo(
    val packageName: String,
    val name: String,
    val usageMinutes: Int,
    val blockedAttempts: Int,
    val icon: Any? = null
)

data class AppDetailStats(
    val packageName: String,
    val name: String,
    val todayMinutes: Int,
    val weekMinutes: Int,
    val monthMinutes: Int,
    val blockedAttempts: Int,
    val hourlyUsage: List<Int>,
    val dailyLimit: Int?
)




