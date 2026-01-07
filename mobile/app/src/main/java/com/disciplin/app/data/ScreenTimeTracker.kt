package com.disciplin.app.data

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Tracks app usage statistics using UsageStatsManager
 */
class ScreenTimeTracker(private val context: Context) {

    private val usageStatsManager: UsageStatsManager by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }
    
    private val packageManager: PackageManager by lazy {
        context.packageManager
    }

    /**
     * Data class for app usage info
     */
    data class AppUsageInfo(
        val packageName: String,
        val appName: String,
        val usageTimeMs: Long,
        val lastTimeUsed: Long,
        val launchCount: Int = 0
    ) {
        val usageTimeMinutes: Int
            get() = (usageTimeMs / 60000).toInt()
        
        val usageTimeFormatted: String
            get() {
                val hours = usageTimeMs / 3600000
                val minutes = (usageTimeMs % 3600000) / 60000
                return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
            }
    }

    /**
     * Get usage stats for today
     */
    suspend fun getTodayUsage(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        
        getUsageStats(startTime, endTime)
    }

    /**
     * Get usage stats for the past week
     */
    suspend fun getWeeklyUsage(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        
        getUsageStats(startTime, endTime)
    }

    /**
     * Get usage stats for a specific time range
     */
    private fun getUsageStats(startTime: Long, endTime: Long): List<AppUsageInfo> {
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )
        
        if (usageStats.isNullOrEmpty()) {
            return emptyList()
        }
        
        // Group by package and sum usage times
        val usageMap = mutableMapOf<String, Long>()
        val lastUsedMap = mutableMapOf<String, Long>()
        
        for (stat in usageStats) {
            if (stat.totalTimeInForeground > 0) {
                val current = usageMap[stat.packageName] ?: 0L
                usageMap[stat.packageName] = current + stat.totalTimeInForeground
                
                val lastUsed = lastUsedMap[stat.packageName] ?: 0L
                lastUsedMap[stat.packageName] = maxOf(lastUsed, stat.lastTimeUsed)
            }
        }
        
        // Convert to AppUsageInfo list
        return usageMap.mapNotNull { (packageName, usageTime) ->
            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val appName = packageManager.getApplicationLabel(appInfo).toString()
                
                // Skip system apps and our own app
                if (isSystemApp(packageName) || packageName == context.packageName) {
                    return@mapNotNull null
                }
                
                AppUsageInfo(
                    packageName = packageName,
                    appName = appName,
                    usageTimeMs = usageTime,
                    lastTimeUsed = lastUsedMap[packageName] ?: 0L
                )
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }.sortedByDescending { it.usageTimeMs }
    }

    /**
     * Get total screen time for today
     */
    suspend fun getTotalScreenTimeToday(): Long = withContext(Dispatchers.IO) {
        getTodayUsage().sumOf { it.usageTimeMs }
    }

    /**
     * Get usage for specific apps
     */
    suspend fun getUsageForApps(packageNames: List<String>): Map<String, AppUsageInfo> = withContext(Dispatchers.IO) {
        getTodayUsage()
            .filter { it.packageName in packageNames }
            .associateBy { it.packageName }
    }

    /**
     * Get most used apps
     */
    suspend fun getMostUsedApps(limit: Int = 10): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        getTodayUsage().take(limit)
    }

    /**
     * Get social media usage
     */
    suspend fun getSocialMediaUsage(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val socialMediaPackages = setOf(
            "com.instagram.android",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.twitter.android",
            "com.snapchat.android",
            "com.zhiliaoapp.musically",
            "com.reddit.frontpage",
            "com.discord",
            "com.pinterest",
            "com.tumblr",
            "com.linkedin.android",
            "com.whatsapp"
        )
        
        getTodayUsage().filter { it.packageName in socialMediaPackages }
    }

    /**
     * Check if an app is a system app
     */
    private fun isSystemApp(packageName: String): Boolean {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            true
        }
    }

    /**
     * Get daily usage breakdown (last 7 days)
     */
    suspend fun getDailyBreakdown(): List<DailyUsage> = withContext(Dispatchers.IO) {
        val result = mutableListOf<DailyUsage>()
        val calendar = Calendar.getInstance()
        
        repeat(7) { dayOffset ->
            calendar.timeInMillis = System.currentTimeMillis()
            calendar.add(Calendar.DAY_OF_YEAR, -dayOffset)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            
            val startTime = calendar.timeInMillis
            val endTime = startTime + 24 * 60 * 60 * 1000
            
            val usage = getUsageStats(startTime, endTime)
            val totalMs = usage.sumOf { it.usageTimeMs }
            
            result.add(
                DailyUsage(
                    date = startTime,
                    totalScreenTimeMs = totalMs,
                    appCount = usage.size
                )
            )
        }
        
        result.reversed()
    }

    data class DailyUsage(
        val date: Long,
        val totalScreenTimeMs: Long,
        val appCount: Int
    ) {
        val totalScreenTimeMinutes: Int
            get() = (totalScreenTimeMs / 60000).toInt()
        
        val totalScreenTimeFormatted: String
            get() {
                val hours = totalScreenTimeMs / 3600000
                val minutes = (totalScreenTimeMs % 3600000) / 60000
                return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
            }
    }
}

