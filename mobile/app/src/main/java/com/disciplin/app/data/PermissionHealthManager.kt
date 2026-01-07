package com.disciplin.app.data

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.permissionHealthDataStore by preferencesDataStore(name = "permission_health")

/**
 * Permission Health Monitor
 * - Periodic checks for revoked permissions
 * - Alerts when protection is compromised
 * - Guides to restore permissions
 */
class PermissionHealthManager(private val context: Context) {
    
    companion object {
        private val KEY_LAST_CHECK = longPreferencesKey("last_permission_check")
        private val KEY_USAGE_ACCESS_GRANTED = booleanPreferencesKey("usage_access_granted")
        private val KEY_ACCESSIBILITY_GRANTED = booleanPreferencesKey("accessibility_granted")
        private val KEY_OVERLAY_GRANTED = booleanPreferencesKey("overlay_granted")
        private val KEY_BATTERY_EXEMPT = booleanPreferencesKey("battery_exempt")
        private val KEY_NOTIFICATION_ACCESS = booleanPreferencesKey("notification_access")
        private val KEY_SHOW_ALERTS = booleanPreferencesKey("show_permission_alerts")
    }
    
    enum class PermissionStatus {
        GRANTED,
        DENIED,
        UNKNOWN
    }
    
    data class PermissionState(
        val type: PermissionType,
        val status: PermissionStatus,
        val isRequired: Boolean,
        val affectedFeatures: List<String>
    )
    
    enum class PermissionType(
        val displayName: String,
        val description: String,
        val isRequired: Boolean
    ) {
        USAGE_ACCESS(
            "Usage Access",
            "Needed to track app usage and enforce limits",
            true
        ),
        // Alias for USAGE_ACCESS
        USAGE_STATS(
            "Usage Access",
            "Needed to track app usage and enforce limits",
            true
        ),
        ACCESSIBILITY(
            "Accessibility Service",
            "Required for in-app blocking (Shorts, Reels)",
            false
        ),
        OVERLAY(
            "Display Over Apps",
            "Shows blocking screens over apps",
            true
        ),
        BATTERY_OPTIMIZATION(
            "Battery Optimization Exempt",
            "Keeps blocking active in background",
            true
        ),
        NOTIFICATION_ACCESS(
            "Notification Access",
            "Manages notifications during focus",
            false
        ),
        // Alias for NOTIFICATION_ACCESS
        NOTIFICATION_LISTENER(
            "Notification Access",
            "Manages notifications during focus",
            false
        )
    }
    
    data class HealthReport(
        val allCriticalGranted: Boolean,
        val permissions: List<PermissionState>,
        val protectionLevel: ProtectionLevel,
        val recommendations: List<String>
    )
    
    enum class ProtectionLevel(val displayName: String, val emoji: String) {
        FULL("Full Protection", "🛡️"),
        PARTIAL("Partial Protection", "⚠️"),
        MINIMAL("Minimal Protection", "❌"),
        NONE("No Protection", "🚫")
    }
    
    /**
     * Check all permissions and return health report
     */
    fun checkAllPermissions(): HealthReport {
        val permissions = listOf(
            checkUsageAccess(),
            checkAccessibility(),
            checkOverlay(),
            checkBatteryOptimization(),
            checkNotificationAccess()
        )
        
        val criticalGranted = permissions
            .filter { it.isRequired }
            .all { it.status == PermissionStatus.GRANTED }
        
        val grantedCount = permissions.count { it.status == PermissionStatus.GRANTED }
        
        val protectionLevel = when {
            grantedCount == permissions.size -> ProtectionLevel.FULL
            criticalGranted && grantedCount >= 3 -> ProtectionLevel.PARTIAL
            grantedCount >= 1 -> ProtectionLevel.MINIMAL
            else -> ProtectionLevel.NONE
        }
        
        val recommendations = mutableListOf<String>()
        permissions.filter { it.status != PermissionStatus.GRANTED && it.isRequired }.forEach {
            recommendations.add("Grant ${it.type.displayName} for ${it.affectedFeatures.joinToString(", ")}")
        }
        
        return HealthReport(
            allCriticalGranted = criticalGranted,
            permissions = permissions,
            protectionLevel = protectionLevel,
            recommendations = recommendations
        )
    }
    
    /**
     * Alias for checkAllPermissions (for ViewModel compatibility)
     */
    fun getHealthReport(): HealthReport = checkAllPermissions()
    
    /**
     * Get settings intent by permission type string (for ViewModel compatibility)
     */
    fun getSettingsIntent(permissionType: String): Intent {
        val type = when (permissionType.lowercase()) {
            "usage", "usage_access", "usage_stats" -> PermissionType.USAGE_ACCESS
            "accessibility" -> PermissionType.ACCESSIBILITY
            "overlay" -> PermissionType.OVERLAY
            "battery", "battery_optimization" -> PermissionType.BATTERY_OPTIMIZATION
            "notification", "notification_access" -> PermissionType.NOTIFICATION_ACCESS
            else -> PermissionType.USAGE_ACCESS
        }
        return getSettingsIntent(type)
    }
    
    /**
     * Check Usage Stats permission
     */
    fun checkUsageAccess(): PermissionState {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        
        val status = if (mode == AppOpsManager.MODE_ALLOWED) 
            PermissionStatus.GRANTED else PermissionStatus.DENIED
        
        return PermissionState(
            type = PermissionType.USAGE_ACCESS,
            status = status,
            isRequired = true,
            affectedFeatures = listOf("App limits", "Screen time tracking", "Usage analytics")
        )
    }
    
    /**
     * Check Accessibility Service
     */
    fun checkAccessibility(): PermissionState {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        
        val isEnabled = enabledServices.any { 
            it.resolveInfo.serviceInfo.packageName == context.packageName 
        }
        
        return PermissionState(
            type = PermissionType.ACCESSIBILITY,
            status = if (isEnabled) PermissionStatus.GRANTED else PermissionStatus.DENIED,
            isRequired = false,
            affectedFeatures = listOf("Block Shorts/Reels", "In-app content blocking", "Study YouTube mode")
        )
    }
    
    /**
     * Check Overlay permission
     */
    fun checkOverlay(): PermissionState {
        val canDraw = Settings.canDrawOverlays(context)
        
        return PermissionState(
            type = PermissionType.OVERLAY,
            status = if (canDraw) PermissionStatus.GRANTED else PermissionStatus.DENIED,
            isRequired = true,
            affectedFeatures = listOf("Blocking overlay", "Focus session display")
        )
    }
    
    /**
     * Check Battery Optimization exemption
     */
    fun checkBatteryOptimization(): PermissionState {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val isIgnoring = pm.isIgnoringBatteryOptimizations(context.packageName)
        
        return PermissionState(
            type = PermissionType.BATTERY_OPTIMIZATION,
            status = if (isIgnoring) PermissionStatus.GRANTED else PermissionStatus.DENIED,
            isRequired = true,
            affectedFeatures = listOf("Background blocking", "Scheduled focus", "Reliable enforcement")
        )
    }
    
    /**
     * Check Notification Access
     */
    fun checkNotificationAccess(): PermissionState {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: ""
        
        val isEnabled = enabledListeners.contains(context.packageName)
        
        return PermissionState(
            type = PermissionType.NOTIFICATION_ACCESS,
            status = if (isEnabled) PermissionStatus.GRANTED else PermissionStatus.DENIED,
            isRequired = false,
            affectedFeatures = listOf("Notification filtering", "Focus mode DND")
        )
    }
    
    /**
     * Get intent to open settings for specific permission
     */
    fun getSettingsIntent(permissionType: PermissionType): Intent {
        return when (permissionType) {
            PermissionType.USAGE_ACCESS, 
            PermissionType.USAGE_STATS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            PermissionType.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            PermissionType.OVERLAY -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:${context.packageName}")
            )
            PermissionType.BATTERY_OPTIMIZATION -> Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                android.net.Uri.parse("package:${context.packageName}")
            )
            PermissionType.NOTIFICATION_ACCESS,
            PermissionType.NOTIFICATION_LISTENER -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        }
    }
    
    /**
     * Record last check time
     */
    suspend fun recordCheck() {
        context.permissionHealthDataStore.edit { prefs ->
            prefs[KEY_LAST_CHECK] = System.currentTimeMillis()
        }
    }
    
    val showAlerts: Flow<Boolean> = context.permissionHealthDataStore.data.map { prefs ->
        prefs[KEY_SHOW_ALERTS] ?: true
    }
    
    suspend fun setShowAlerts(show: Boolean) {
        context.permissionHealthDataStore.edit { prefs ->
            prefs[KEY_SHOW_ALERTS] = show
        }
    }
}

