package com.disciplin.app.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.disciplin.core.data.SessionEntity
import com.disciplin.core.data.SessionRepository
import com.disciplin.core.data.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * UI state for Statistics screen
 */
data class StatisticsUiState(
    val todayFocusMinutes: Int = 0,
    val weekFocusMinutes: Int = 0,
    val totalSessions: Int = 0,
    val completedSessions: Int = 0,
    val abandonedSessions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val weeklyData: List<DayFocusData> = emptyList(),
    val recentSessions: List<SessionEntity> = emptyList(),
    val isLoading: Boolean = true
)

data class DayFocusData(
    val dayName: String,
    val focusMinutes: Int,
    val date: Long
)

/**
 * ViewModel for Statistics screen
 */
class StatisticsViewModel(
    private val repository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            // Today's stats
            val todaySeconds = repository.getTodayFocusTimeSeconds()
            val weekSeconds = repository.getWeekFocusTimeSeconds()
            val completed = repository.getCompletedSessionsCount()
            val abandoned = repository.getAbandonedSessionsCount()
            val streak = repository.calculateCurrentStreak()
            
            // Weekly breakdown
            val weeklyData = calculateWeeklyData()
            
            _uiState.value = _uiState.value.copy(
                todayFocusMinutes = todaySeconds / 60,
                weekFocusMinutes = weekSeconds / 60,
                completedSessions = completed,
                abandonedSessions = abandoned,
                totalSessions = completed + abandoned,
                currentStreak = streak,
                weeklyData = weeklyData,
                isLoading = false
            )
        }
        
        // Observe recent sessions
        viewModelScope.launch {
            repository.getRecentSessions(10).collect { sessions ->
                _uiState.value = _uiState.value.copy(recentSessions = sessions)
            }
        }
    }

    private suspend fun calculateWeeklyData(): List<DayFocusData> {
        val calendar = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val weekData = mutableListOf<DayFocusData>()
        
        // Get start of current week
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // Go back to first day of week
        val firstDayOfWeek = calendar.firstDayOfWeek
        while (calendar.get(Calendar.DAY_OF_WEEK) != firstDayOfWeek) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // Generate data for each day
        repeat(7) {
            val startOfDay = calendar.timeInMillis
            val endOfDay = startOfDay + (24 * 60 * 60 * 1000)
            
            // For now, we'll populate this with 0 - actual data from repository would need a new query
            weekData.add(
                DayFocusData(
                    dayName = dayFormat.format(calendar.time),
                    focusMinutes = 0, // Will be updated from sessions
                    date = startOfDay
                )
            )
            
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        return weekData
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadStatistics()
    }

    class Factory(
        private val repository: SessionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
                return StatisticsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}




