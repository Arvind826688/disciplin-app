package com.disciplin.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.AccountManager
import com.disciplin.app.data.PermissionHealthManager
import com.disciplin.app.data.OemCompatibilityManager
import com.disciplin.app.data.StrictModeManager
import com.disciplin.core.preferences.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * SettingsViewModel - Manages settings, account, and permissions
 */
class SettingsViewModel(context: Context) : ViewModel() {
    
    private val accountManager = AccountManager(context)
    private val permissionManager = PermissionHealthManager(context)
    private val oemManager = OemCompatibilityManager(context)
    private val strictModeManager = StrictModeManager(context)
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    // Preferences state for timer settings
    private val _preferences = MutableStateFlow(AppPreferences())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()
    
    init {
        loadSettings()
    }
    
    fun loadSettings() {
        viewModelScope.launch {
            val account = accountManager.getAccountInfo()
            val strictLevel = strictModeManager.getCurrentLevel()
            
            _uiState.value = SettingsUiState(
                isSignedIn = account.isSignedIn,
                email = account.email.takeIf { it.isNotEmpty() },
                displayName = account.displayName.takeIf { it.isNotEmpty() },
                avatarUrl = null,
                cloudSyncEnabled = account.cloudSync,
                lastBackupTime = account.lastBackup.takeIf { it > 0 },
                permissionHealth = PermissionHealthReport(),
                oemManufacturer = android.os.Build.MANUFACTURER,
                oemModel = android.os.Build.MODEL,
                hasOemGuide = false,
                strictModeLevel = strictLevel,
                notificationsEnabled = true,
                soundEnabled = true,
                vibrationEnabled = true,
                darkModeEnabled = true
            )
        }
    }
    
    // Timer settings update methods
    fun updateWorkDuration(minutes: Int) {
        _preferences.value = _preferences.value.copy(workDurationMinutes = minutes)
    }
    
    fun updateShortBreakDuration(minutes: Int) {
        _preferences.value = _preferences.value.copy(shortBreakMinutes = minutes)
    }
    
    fun updateLongBreakDuration(minutes: Int) {
        _preferences.value = _preferences.value.copy(longBreakMinutes = minutes)
    }
    
    fun updateLongBreakInterval(sessions: Int) {
        _preferences.value = _preferences.value.copy(longBreakInterval = sessions)
    }
    
    // Behavior settings
    fun updateAutoStartBreak(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(autoStartBreak = enabled)
    }
    
    fun updateAutoStartWork(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(autoStartWork = enabled)
    }
    
    fun updateStrictMode(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(strictModeEnabled = enabled)
    }
    
    fun updateKeepScreenOn(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(keepScreenOn = enabled)
    }
    
    // Goals
    fun updateDailyGoal(minutes: Int) {
        _preferences.value = _preferences.value.copy(dailyGoalMinutes = minutes)
    }
    
    // Notifications
    fun updateSound(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(enableSound = enabled)
    }
    
    fun updateVibration(enabled: Boolean) {
        _preferences.value = _preferences.value.copy(enableVibration = enabled)
    }
    
    // Theme
    fun updateThemeMode(mode: ThemeMode) {
        _preferences.value = _preferences.value.copy(themeMode = mode)
    }
    
    // Account
    fun signIn() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                accountManager.signIn("user@example.com", "User")
                loadSettings()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            accountManager.signOut()
            loadSettings()
        }
    }
    
    fun backupData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                accountManager.createBackup(AccountManager.BackupData())
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    lastBackupTime = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
    
    fun restoreData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            accountManager.restoreBackup()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
    
    fun toggleCloudSync(enabled: Boolean) {
        viewModelScope.launch {
            accountManager.setCloudSync(enabled)
            _uiState.value = _uiState.value.copy(cloudSyncEnabled = enabled)
        }
    }
    
    // Permissions
    fun refreshPermissions() {
        viewModelScope.launch {
            val managerHealth = permissionManager.getHealthReport()
            val health = PermissionHealthReport(
                usageStatsGranted = managerHealth.permissions.any { 
                    it.type.name.contains("USAGE") && it.status == PermissionHealthManager.PermissionStatus.GRANTED 
                },
                accessibilityGranted = managerHealth.permissions.any { 
                    it.type.name.contains("ACCESSIBILITY") && it.status == PermissionHealthManager.PermissionStatus.GRANTED 
                },
                overlayGranted = managerHealth.permissions.any { 
                    it.type.name.contains("OVERLAY") && it.status == PermissionHealthManager.PermissionStatus.GRANTED 
                },
                notificationGranted = managerHealth.permissions.any { 
                    it.type.name.contains("NOTIFICATION") && it.status == PermissionHealthManager.PermissionStatus.GRANTED 
                },
                batteryOptimizationExempt = managerHealth.permissions.any { 
                    it.type.name.contains("BATTERY") && it.status == PermissionHealthManager.PermissionStatus.GRANTED 
                },
                overallHealthScore = when (managerHealth.protectionLevel) {
                    PermissionHealthManager.ProtectionLevel.FULL -> 100
                    PermissionHealthManager.ProtectionLevel.PARTIAL -> 60
                    PermissionHealthManager.ProtectionLevel.MINIMAL -> 20
                    PermissionHealthManager.ProtectionLevel.NONE -> 0
                }
            )
            _uiState.value = _uiState.value.copy(permissionHealth = health)
        }
    }
    
    fun getPermissionIntent(permissionType: String): android.content.Intent? {
        return permissionManager.getSettingsIntent(permissionType)
    }
    
    // Settings toggles
    fun setNotifications(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
    }
    
    fun setSound(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(soundEnabled = enabled)
    }
    
    fun setVibration(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(vibrationEnabled = enabled)
    }
    
    fun setDarkMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(darkModeEnabled = enabled)
    }
    
    fun setStrictMode(level: Int) {
        strictModeManager.setLevel(level)
        _uiState.value = _uiState.value.copy(strictModeLevel = level)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * App preferences data class for timer and behavior settings
 */
data class AppPreferences(
    // Timer settings
    val workDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val longBreakInterval: Int = 4,
    
    // Behavior
    val autoStartBreak: Boolean = true,
    val autoStartWork: Boolean = false,
    val strictModeEnabled: Boolean = false,
    val keepScreenOn: Boolean = true,
    
    // Goals
    val dailyGoalMinutes: Int = 120,
    
    // Notifications
    val enableSound: Boolean = true,
    val enableVibration: Boolean = true,
    
    // Theme
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

data class SettingsUiState(
    val isSignedIn: Boolean = false,
    val email: String? = null,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val cloudSyncEnabled: Boolean = false,
    val lastBackupTime: Long? = null,
    val permissionHealth: PermissionHealthReport = PermissionHealthReport(),
    val oemManufacturer: String = "",
    val oemModel: String = "",
    val hasOemGuide: Boolean = false,
    val strictModeLevel: Int = 1,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class PermissionHealthReport(
    val usageStatsGranted: Boolean = false,
    val accessibilityGranted: Boolean = false,
    val overlayGranted: Boolean = false,
    val notificationGranted: Boolean = false,
    val batteryOptimizationExempt: Boolean = false,
    val overallHealthScore: Int = 0
) {
    val allGranted: Boolean
        get() = usageStatsGranted && accessibilityGranted && overlayGranted && 
                notificationGranted && batteryOptimizationExempt
    
    val criticalMissing: List<String>
        get() = buildList {
            if (!usageStatsGranted) add("Usage Stats")
            if (!accessibilityGranted) add("Accessibility")
            if (!overlayGranted) add("Overlay")
        }
}
