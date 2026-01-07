package com.disciplin.app.ui.blocking

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disciplin.app.data.AppLimitsManager
import com.disciplin.app.data.InstalledAppsManager
import com.disciplin.app.data.ScheduleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * BlockingViewModel - Manages app blocking, limits, and scheduled blocks
 */
class BlockingViewModel(context: Context) : ViewModel() {
    
    private val installedAppsManager = InstalledAppsManager(context)
    private val appLimitsManager = AppLimitsManager(context)
    private val scheduleManager = ScheduleManager(context)
    
    private val _uiState = MutableStateFlow(BlockingUiState())
    val uiState: StateFlow<BlockingUiState> = _uiState.asStateFlow()
    
    init {
        loadApps()
        loadScheduledBlocks()
    }
    
    private fun loadApps() {
        viewModelScope.launch {
            val apps = installedAppsManager.getInstalledApps()
            val limits = appLimitsManager.getAllLimits()
            val blocked = installedAppsManager.getBlockedApps()
            
            _uiState.value = _uiState.value.copy(
                installedApps = apps,
                blockedApps = blocked,
                appLimits = limits,
                categories = listOf("Social", "Entertainment", "Games", "Productivity", "Communication", "Other")
            )
        }
    }
    
    private fun loadScheduledBlocks() {
        viewModelScope.launch {
            val blocks = scheduleManager.getScheduledBlocks()
            _uiState.value = _uiState.value.copy(scheduledBlocks = blocks)
        }
    }
    
    fun selectProfile(profile: String) {
        val appsToBlock = when (profile) {
            "study" -> installedAppsManager.getSocialAndGameApps()
            "work" -> installedAppsManager.getEntertainmentApps()
            "deep" -> installedAppsManager.getAllDistractingApps()
            else -> emptyList()
        }
        
        _uiState.value = _uiState.value.copy(
            selectedProfile = profile,
            selectedApps = appsToBlock.toSet()
        )
    }
    
    fun toggleApp(packageName: String) {
        val current = _uiState.value.selectedApps.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        _uiState.value = _uiState.value.copy(selectedApps = current)
    }
    
    fun toggleBlockShorts(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(blockShorts = enabled)
    }
    
    fun toggleBlockReels(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(blockReels = enabled)
    }
    
    fun setAppLimit(packageName: String, dailyMinutes: Int) {
        appLimitsManager.setLimit(packageName, dailyMinutes)
        loadApps()
    }
    
    fun removeAppLimit(packageName: String) {
        appLimitsManager.removeLimit(packageName)
        loadApps()
    }
    
    fun filterByCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }
    
    fun searchApps(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
    
    fun getFilteredApps(): List<AppInfo> {
        var apps = _uiState.value.installedApps
        
        val query = _uiState.value.searchQuery
        if (query.isNotBlank()) {
            apps = apps.filter { it.name.contains(query, ignoreCase = true) }
        }
        
        val category = _uiState.value.selectedCategory
        if (category != null) {
            apps = apps.filter { it.category == category }
        }
        
        return apps
    }
    
    fun addScheduledBlock(block: ScheduledBlock) {
        scheduleManager.addBlock(block)
        loadScheduledBlocks()
    }
    
    fun updateScheduledBlock(block: ScheduledBlock) {
        scheduleManager.updateBlock(block)
        loadScheduledBlocks()
    }
    
    fun deleteScheduledBlock(blockId: String) {
        scheduleManager.deleteBlock(blockId)
        loadScheduledBlocks()
    }
    
    fun toggleScheduledBlock(blockId: String, enabled: Boolean) {
        scheduleManager.toggleBlock(blockId, enabled)
        loadScheduledBlocks()
    }
    
    fun saveBlockList() {
        installedAppsManager.setBlockedApps(_uiState.value.selectedApps.toList())
        installedAppsManager.setBlockShorts(_uiState.value.blockShorts)
        installedAppsManager.setBlockReels(_uiState.value.blockReels)
    }
}

data class BlockingUiState(
    val installedApps: List<AppInfo> = emptyList(),
    val blockedApps: List<String> = emptyList(),
    val selectedApps: Set<String> = emptySet(),
    val selectedProfile: String? = null,
    val blockShorts: Boolean = true,
    val blockReels: Boolean = true,
    val appLimits: Map<String, AppLimitsManager.AppLimit> = emptyMap(),
    val scheduledBlocks: List<ScheduledBlock> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = ""
)

data class AppInfo(
    val packageName: String,
    val name: String,
    val icon: Any? = null,
    val category: String = "Other",
    val usageMinutesToday: Int = 0
)

data class ScheduledBlock(
    val id: String,
    val name: String,
    val startTime: String,
    val endTime: String,
    val daysOfWeek: List<Int>,
    val profileId: String,
    val isEnabled: Boolean = true,
    val autoStart: Boolean = false
)




