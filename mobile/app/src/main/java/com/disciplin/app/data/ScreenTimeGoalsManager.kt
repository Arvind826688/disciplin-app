package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.goalsDataStore by preferencesDataStore(name = "screen_time_goals")

/**
 * Screen Time Reduction Goals Manager
 * Designed to help users reduce screen time by ~25% per week
 * Uses analytics + limits + blocks to push positive behavior change
 */
class ScreenTimeGoalsManager(private val context: Context) {
    
    companion object {
        private val KEY_WEEKLY_GOAL_HOURS = floatPreferencesKey("weekly_goal_hours")
        private val KEY_DAILY_GOAL_HOURS = floatPreferencesKey("daily_goal_hours")
        private val KEY_REDUCTION_PERCENT = intPreferencesKey("reduction_percent")
        private val KEY_BASELINE_HOURS = floatPreferencesKey("baseline_hours")
        private val KEY_CURRENT_WEEK_USAGE = floatPreferencesKey("current_week_usage")
        private val KEY_GOAL_TYPE = stringPreferencesKey("goal_type")
        private val KEY_GOAL_STARTED = stringPreferencesKey("goal_started_date")
        private val KEY_STREAK_DAYS = intPreferencesKey("goal_streak_days")
        
        // Default reduction targets
        const val DEFAULT_REDUCTION_PERCENT = 25
        const val MIN_REDUCTION_PERCENT = 10
        const val MAX_REDUCTION_PERCENT = 50
    }
    
    enum class GoalType(val displayName: String, val description: String) {
        REDUCE_OVERALL("Reduce Overall", "Lower total screen time"),
        REDUCE_SOCIAL("Reduce Social Media", "Specifically cut social apps"),
        REDUCE_ENTERTAINMENT("Reduce Entertainment", "Less video/games"),
        FOCUS_INCREASE("Increase Focus Time", "More productive sessions"),
        CUSTOM("Custom Goal", "Set your own targets")
    }
    
    data class ScreenTimeGoal(
        val type: GoalType = GoalType.REDUCE_OVERALL,
        val dailyGoalHours: Float = 4f,
        val weeklyGoalHours: Float = 28f,
        val reductionPercent: Int = DEFAULT_REDUCTION_PERCENT,
        val baselineHours: Float = 5f,
        val currentWeekUsage: Float = 0f,
        val streakDays: Int = 0
    )
    
    data class GoalProgress(
        val progressPercent: Float,
        val isOnTrack: Boolean,
        val hoursRemaining: Float,
        val daysRemaining: Int,
        val projectedWeeklyTotal: Float,
        val message: String
    )
    
    val goal: Flow<ScreenTimeGoal> = context.goalsDataStore.data.map { prefs ->
        ScreenTimeGoal(
            type = GoalType.valueOf(prefs[KEY_GOAL_TYPE] ?: GoalType.REDUCE_OVERALL.name),
            dailyGoalHours = prefs[KEY_DAILY_GOAL_HOURS] ?: 4f,
            weeklyGoalHours = prefs[KEY_WEEKLY_GOAL_HOURS] ?: 28f,
            reductionPercent = prefs[KEY_REDUCTION_PERCENT] ?: DEFAULT_REDUCTION_PERCENT,
            baselineHours = prefs[KEY_BASELINE_HOURS] ?: 5f,
            currentWeekUsage = prefs[KEY_CURRENT_WEEK_USAGE] ?: 0f,
            streakDays = prefs[KEY_STREAK_DAYS] ?: 0
        )
    }
    
    /**
     * Get goals synchronously (returns default, ViewModel should use Flow for live updates)
     */
    fun getGoals(): ScreenTimeGoal = ScreenTimeGoal()
    
    /**
     * Set a new screen time goal
     */
    suspend fun setGoal(goal: ScreenTimeGoal) {
        context.goalsDataStore.edit { prefs ->
            prefs[KEY_GOAL_TYPE] = goal.type.name
            prefs[KEY_DAILY_GOAL_HOURS] = goal.dailyGoalHours
            prefs[KEY_WEEKLY_GOAL_HOURS] = goal.weeklyGoalHours
            prefs[KEY_REDUCTION_PERCENT] = goal.reductionPercent
            prefs[KEY_BASELINE_HOURS] = goal.baselineHours
            prefs[KEY_GOAL_STARTED] = System.currentTimeMillis().toString()
        }
    }
    
    /**
     * Calculate goal from baseline and reduction percent
     */
    fun calculateGoalFromBaseline(baselineHoursDaily: Float, reductionPercent: Int): ScreenTimeGoal {
        val targetDaily = baselineHoursDaily * (1 - reductionPercent / 100f)
        val targetWeekly = targetDaily * 7
        
        return ScreenTimeGoal(
            dailyGoalHours = targetDaily,
            weeklyGoalHours = targetWeekly,
            reductionPercent = reductionPercent,
            baselineHours = baselineHoursDaily
        )
    }
    
    /**
     * Update current week usage
     */
    suspend fun updateWeekUsage(totalHours: Float) {
        context.goalsDataStore.edit { prefs ->
            prefs[KEY_CURRENT_WEEK_USAGE] = totalHours
        }
    }
    
    /**
     * Get progress towards weekly goal
     */
    fun getProgress(goal: ScreenTimeGoal, dayOfWeek: Int): GoalProgress {
        val expectedByNow = goal.dailyGoalHours * dayOfWeek
        val isOnTrack = goal.currentWeekUsage <= expectedByNow * 1.1f // 10% buffer
        
        val projectedTotal = if (dayOfWeek > 0) {
            (goal.currentWeekUsage / dayOfWeek) * 7
        } else {
            goal.weeklyGoalHours
        }
        
        val progressPercent = if (goal.weeklyGoalHours > 0) {
            ((goal.weeklyGoalHours - goal.currentWeekUsage) / goal.weeklyGoalHours * 100).coerceIn(0f, 100f)
        } else 0f
        
        val hoursRemaining = (goal.weeklyGoalHours - goal.currentWeekUsage).coerceAtLeast(0f)
        
        val message = when {
            isOnTrack && progressPercent > 75 -> "🎯 Excellent! You're way ahead of your goal!"
            isOnTrack -> "✅ On track! Keep up the discipline!"
            projectedTotal > goal.weeklyGoalHours * 1.2f -> "⚠️ You might exceed your goal. Consider a focus session."
            else -> "📊 Slightly over pace. You can still make it!"
        }
        
        return GoalProgress(
            progressPercent = progressPercent,
            isOnTrack = isOnTrack,
            hoursRemaining = hoursRemaining,
            daysRemaining = 7 - dayOfWeek,
            projectedWeeklyTotal = projectedTotal,
            message = message
        )
    }
    
    /**
     * Update streak
     */
    suspend fun updateStreak(metGoalToday: Boolean) {
        context.goalsDataStore.edit { prefs ->
            val currentStreak = prefs[KEY_STREAK_DAYS] ?: 0
            prefs[KEY_STREAK_DAYS] = if (metGoalToday) currentStreak + 1 else 0
        }
    }
    
    /**
     * Get suggested reduction based on current usage
     */
    fun getSuggestedReduction(currentDailyHours: Float): List<ReductionOption> {
        return listOf(
            ReductionOption(
                percent = 10,
                targetHours = currentDailyHours * 0.9f,
                difficulty = "Easy",
                description = "Gentle start - cut 10%"
            ),
            ReductionOption(
                percent = 25,
                targetHours = currentDailyHours * 0.75f,
                difficulty = "Moderate",
                description = "Recommended - noticeable change"
            ),
            ReductionOption(
                percent = 40,
                targetHours = currentDailyHours * 0.6f,
                difficulty = "Challenging",
                description = "Ambitious - significant reduction"
            ),
            ReductionOption(
                percent = 50,
                targetHours = currentDailyHours * 0.5f,
                difficulty = "Hardcore",
                description = "Cut screen time in half"
            )
        )
    }
    
    data class ReductionOption(
        val percent: Int,
        val targetHours: Float,
        val difficulty: String,
        val description: String
    )
}

