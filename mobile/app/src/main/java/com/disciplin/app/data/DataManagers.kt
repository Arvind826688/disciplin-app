package com.disciplin.app.data

import android.content.Context
import com.disciplin.app.ui.blocking.AppInfo
import com.disciplin.app.ui.blocking.ScheduledBlock
import com.disciplin.app.ui.insights.AppDetailStats
import com.disciplin.app.ui.insights.AppUsageInfo
import com.disciplin.app.ui.multiplayer.FocusRoom
import com.disciplin.app.ui.multiplayer.Participant

/**
 * InstalledAppsManager - Manages installed apps and blocking lists
 */
class InstalledAppsManager(private val context: Context) {
    
    private val prefs = context.getSharedPreferences("installed_apps", Context.MODE_PRIVATE)
    
    fun getInstalledApps(): List<AppInfo> {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { appInfo ->
                AppInfo(
                    packageName = appInfo.packageName,
                    name = pm.getApplicationLabel(appInfo).toString(),
                    icon = appInfo.loadIcon(pm),
                    category = categorizeApp(appInfo.packageName)
                )
            }
            .sortedBy { it.name }
        return apps
    }
    
    private fun categorizeApp(packageName: String): String {
        return when {
            packageName.contains("social") || packageName.contains("instagram") || 
            packageName.contains("facebook") || packageName.contains("twitter") || 
            packageName.contains("tiktok") || packageName.contains("snapchat") -> "Social"
            
            packageName.contains("youtube") || packageName.contains("netflix") || 
            packageName.contains("spotify") || packageName.contains("video") -> "Entertainment"
            
            packageName.contains("game") || packageName.contains("play") -> "Games"
            
            packageName.contains("whatsapp") || packageName.contains("telegram") || 
            packageName.contains("messenger") || packageName.contains("sms") -> "Communication"
            
            packageName.contains("docs") || packageName.contains("sheets") || 
            packageName.contains("office") || packageName.contains("note") -> "Productivity"
            
            else -> "Other"
        }
    }
    
    fun getBlockedApps(): List<String> {
        val blocked = prefs.getStringSet("blocked_apps", emptySet()) ?: emptySet()
        return blocked.toList()
    }
    
    fun setBlockedApps(apps: List<String>) {
        prefs.edit().putStringSet("blocked_apps", apps.toSet()).apply()
    }
    
    fun getSocialAndGameApps(): List<String> {
        return getInstalledApps()
            .filter { it.category == "Social" || it.category == "Games" }
            .map { it.packageName }
    }
    
    fun getEntertainmentApps(): List<String> {
        return getInstalledApps()
            .filter { it.category == "Entertainment" }
            .map { it.packageName }
    }
    
    fun getAllDistractingApps(): List<String> {
        return getInstalledApps()
            .filter { it.category in listOf("Social", "Games", "Entertainment") }
            .map { it.packageName }
    }
    
    fun setBlockShorts(enabled: Boolean) {
        prefs.edit().putBoolean("block_shorts", enabled).apply()
    }
    
    fun setBlockReels(enabled: Boolean) {
        prefs.edit().putBoolean("block_reels", enabled).apply()
    }
    
    fun isBlockingShortsEnabled(): Boolean = prefs.getBoolean("block_shorts", true)
    fun isBlockingReelsEnabled(): Boolean = prefs.getBoolean("block_reels", true)
}

/**
 * ScheduleManager - Manages scheduled focus blocks
 */
class ScheduleManager(private val context: Context) {
    
    private val prefs = context.getSharedPreferences("schedules", Context.MODE_PRIVATE)
    private val blocks = mutableListOf<ScheduledBlock>()
    
    init {
        loadBlocks()
    }
    
    private fun loadBlocks() {
        // Load from SharedPreferences - simplified for now
        // In production, use Room database
    }
    
    fun getScheduledBlocks(): List<ScheduledBlock> = blocks.toList()
    
    fun getUpcomingBlocks(limit: Int): List<ScheduledBlock> {
        return blocks.filter { it.isEnabled }.take(limit)
    }
    
    fun addBlock(block: ScheduledBlock) {
        blocks.add(block)
        saveBlocks()
    }
    
    fun updateBlock(block: ScheduledBlock) {
        val index = blocks.indexOfFirst { it.id == block.id }
        if (index >= 0) {
            blocks[index] = block
            saveBlocks()
        }
    }
    
    fun deleteBlock(blockId: String) {
        blocks.removeAll { it.id == blockId }
        saveBlocks()
    }
    
    fun toggleBlock(blockId: String, enabled: Boolean) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index >= 0) {
            blocks[index] = blocks[index].copy(isEnabled = enabled)
            saveBlocks()
        }
    }
    
    private fun saveBlocks() {
        // Save to SharedPreferences
    }
}

/**
 * ScreenTimeManager - Tracks screen time and usage statistics
 */
class ScreenTimeManager(private val context: Context) {
    
    private val prefs = context.getSharedPreferences("screen_time", Context.MODE_PRIVATE)
    
    fun getTodayUsage(): Int {
        // In production, use UsageStatsManager API
        return prefs.getInt("today_usage_minutes", 0)
    }
    
    fun getWeeklyUsage(): Int {
        return prefs.getInt("weekly_usage_minutes", 0)
    }
    
    fun getFocusMinutesToday(): Int {
        return prefs.getInt("focus_minutes_today", 0)
    }
    
    fun getBlockedAttemptsToday(): Int {
        return prefs.getInt("blocked_attempts_today", 0)
    }
    
    fun getTopApps(limit: Int): List<AppUsageInfo> {
        // Simplified - return mock data
        return listOf(
            AppUsageInfo("com.instagram.android", "Instagram", 45, 5),
            AppUsageInfo("com.google.android.youtube", "YouTube", 30, 3),
            AppUsageInfo("com.twitter.android", "Twitter", 20, 2)
        ).take(limit)
    }
    
    fun getAppStats(packageName: String): AppDetailStats {
        return AppDetailStats(
            packageName = packageName,
            name = packageName.substringAfterLast("."),
            todayMinutes = 45,
            weekMinutes = 280,
            monthMinutes = 1200,
            blockedAttempts = 15,
            hourlyUsage = List(24) { (0..10).random() },
            dailyLimit = 60
        )
    }
    
    fun addFocusMinutes(minutes: Int) {
        val current = getFocusMinutesToday()
        prefs.edit().putInt("focus_minutes_today", current + minutes).apply()
    }
    
    fun incrementBlockedAttempts() {
        val current = getBlockedAttemptsToday()
        prefs.edit().putInt("blocked_attempts_today", current + 1).apply()
    }
}

// LiveRoomManager is defined in LiveRoomManager.kt
