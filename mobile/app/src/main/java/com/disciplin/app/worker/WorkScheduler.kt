package com.disciplin.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.disciplin.app.data.AppLimitsManager
import com.disciplin.app.notification.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Worker for scheduled focus reminders
 */
class ScheduledFocusWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val scheduleName = inputData.getString("schedule_name") ?: "Focus Time"
        
        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.showScheduledFocusReminder(scheduleName)
        
        return Result.success()
    }
}

/**
 * Worker for daily streak warning
 */
class StreakWarningWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Check if user has focused today
        // If not, show streak warning notification
        val currentStreak = inputData.getInt("current_streak", 0)
        
        if (currentStreak > 0) {
            val notificationHelper = NotificationHelper(applicationContext)
            notificationHelper.showStreakWarning(currentStreak)
        }
        
        return Result.success()
    }
}

/**
 * Worker for resetting daily app usage counters
 */
class DailyResetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val appLimitsManager = AppLimitsManager(applicationContext)
        appLimitsManager.resetDailyUsage()
        
        return Result.success()
    }
}

/**
 * Worker for checking app limits periodically
 */
class AppLimitCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val appLimitsManager = AppLimitsManager(applicationContext)
        val notificationHelper = NotificationHelper(applicationContext)
        
        // Check all app limits
        val limits = appLimitsManager.appLimits.first()
        
        for ((_, limit) in limits) {
            if (limit.shouldWarn && limit.isEnabled) {
                notificationHelper.showAppLimitWarning(limit.appName, limit.remainingMinutes)
            }
        }
        
        return Result.success()
    }
}

/**
 * Utility class for scheduling work
 */
object WorkScheduler {
    
    const val WORK_DAILY_RESET = "daily_reset_work"
    const val WORK_STREAK_WARNING = "streak_warning_work"
    const val WORK_APP_LIMIT_CHECK = "app_limit_check_work"

    /**
     * Schedule daily reset worker (midnight)
     */
    fun scheduleDailyReset(context: Context) {
        val calendar = Calendar.getInstance().apply {
            if (get(Calendar.HOUR_OF_DAY) >= 0) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
        }
        
        val delay = calendar.timeInMillis - System.currentTimeMillis()
        
        val request = PeriodicWorkRequestBuilder<DailyResetWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_DAILY_RESET,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /**
     * Schedule evening streak warning (8 PM)
     */
    fun scheduleStreakWarning(context: Context, currentStreak: Int) {
        val calendar = Calendar.getInstance().apply {
            if (get(Calendar.HOUR_OF_DAY) >= 20) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        
        val delay = calendar.timeInMillis - System.currentTimeMillis()
        
        val inputData = androidx.work.Data.Builder()
            .putInt("current_streak", currentStreak)
            .build()
        
        val request = PeriodicWorkRequestBuilder<StreakWarningWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_STREAK_WARNING,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    /**
     * Schedule periodic app limit checks (every 15 minutes)
     */
    fun scheduleAppLimitChecks(context: Context) {
        val request = PeriodicWorkRequestBuilder<AppLimitCheckWorker>(15, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_APP_LIMIT_CHECK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /**
     * Schedule a one-time focus reminder
     */
    fun scheduleOneTimeFocusReminder(context: Context, scheduleName: String, delayMs: Long) {
        val inputData = androidx.work.Data.Builder()
            .putString("schedule_name", scheduleName)
            .build()
        
        val request = OneTimeWorkRequestBuilder<ScheduledFocusWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()
        
        WorkManager.getInstance(context).enqueueUniqueWork(
            "focus_reminder_${System.currentTimeMillis()}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Cancel all scheduled work
     */
    fun cancelAllWork(context: Context) {
        WorkManager.getInstance(context).cancelAllWork()
    }
}

