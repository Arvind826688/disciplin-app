package com.disciplin.app.data

import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.oemDataStore by preferencesDataStore(name = "oem_compatibility")

/**
 * OEM Compatibility Handler
 * Handles manufacturer-specific quirks:
 * - MIUI (Xiaomi): Aggressive background killing
 * - OneUI (Samsung): Battery optimization
 * - ColorOS (Oppo/Realme): App killing
 * - OxygenOS (OnePlus): Background restrictions
 * - EMUI (Huawei): Power management
 */
class OemCompatibilityManager(private val context: Context) {
    
    companion object {
        private val KEY_OEM_DETECTED = stringPreferencesKey("oem_detected")
        private val KEY_SETUP_COMPLETED = booleanPreferencesKey("oem_setup_completed")
        private val KEY_AUTOSTART_ENABLED = booleanPreferencesKey("autostart_enabled")
        private val KEY_BATTERY_FIXED = booleanPreferencesKey("battery_optimization_fixed")
        
        // OEM-specific package names for settings
        val OEM_AUTOSTART_INTENTS = mapOf(
            "xiaomi" to listOf(
                "com.miui.securitycenter/com.miui.permcenter.autostart.AutoStartManagementActivity",
                "com.miui.securitycenter/.autostart.AutoStartManagementActivity"
            ),
            "oppo" to listOf(
                "com.coloros.safecenter/com.coloros.safecenter.permission.startup.StartupAppListActivity",
                "com.oppo.safe/com.oppo.safe.permission.startup.StartupAppListActivity"
            ),
            "vivo" to listOf(
                "com.vivo.permissionmanager/com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
                "com.iqoo.secure/com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"
            ),
            "huawei" to listOf(
                "com.huawei.systemmanager/com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
                "com.huawei.systemmanager/.optimize.process.ProtectActivity"
            ),
            "samsung" to listOf(
                "com.samsung.android.lool/com.samsung.android.sm.battery.ui.BatteryActivity"
            ),
            "oneplus" to listOf(
                "com.oneplus.security/com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"
            ),
            "asus" to listOf(
                "com.asus.mobilemanager/com.asus.mobilemanager.autostart.AutoStartActivity"
            ),
            "letv" to listOf(
                "com.letv.android.letvsafe/com.letv.android.letvsafe.AutobootManageActivity"
            )
        )
    }
    
    enum class OemType(
        val displayName: String,
        val brandNames: List<String>,
        val hasAggressiveKilling: Boolean,
        val requiresAutostart: Boolean,
        val hasBatteryOptimization: Boolean
    ) {
        XIAOMI(
            "Xiaomi/MIUI",
            listOf("xiaomi", "redmi", "poco"),
            true, true, true
        ),
        SAMSUNG(
            "Samsung/OneUI",
            listOf("samsung"),
            true, false, true
        ),
        OPPO(
            "Oppo/ColorOS",
            listOf("oppo", "realme"),
            true, true, true
        ),
        VIVO(
            "Vivo/FuntouchOS",
            listOf("vivo"),
            true, true, true
        ),
        HUAWEI(
            "Huawei/EMUI",
            listOf("huawei", "honor"),
            true, true, true
        ),
        ONEPLUS(
            "OnePlus/OxygenOS",
            listOf("oneplus"),
            true, true, true
        ),
        ASUS(
            "Asus/ZenUI",
            listOf("asus"),
            true, true, false
        ),
        GOOGLE(
            "Google/Pixel",
            listOf("google"),
            false, false, true
        ),
        // Alias for OPPO since Realme uses ColorOS
        REALME(
            "Realme/ColorOS",
            listOf("realme"),
            true, true, true
        ),
        // Alias for OTHER
        STOCK(
            "Stock Android",
            emptyList(),
            false, false, true
        ),
        OTHER(
            "Stock Android",
            emptyList(),
            false, false, true
        )
    }
    
    data class OemSetupStep(
        val id: String,
        val title: String,
        val description: String,
        val intentAction: String?,
        val isCompleted: Boolean = false
    )
    
    data class OemInfo(
        val type: OemType,
        val manufacturer: String,
        val model: String,
        val androidVersion: Int,
        val setupSteps: List<OemSetupStep>
    )
    
    /**
     * Detect current OEM
     */
    fun detectOem(): OemType {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        
        return OemType.entries.find { oem ->
            oem.brandNames.any { 
                manufacturer.contains(it) || brand.contains(it) 
            }
        } ?: OemType.OTHER
    }
    
    /**
     * Get OEM-specific info and setup steps
     */
    fun getOemInfo(): OemInfo {
        val oemType = detectOem()
        val steps = getSetupSteps(oemType)
        
        return OemInfo(
            type = oemType,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidVersion = Build.VERSION.SDK_INT,
            setupSteps = steps
        )
    }
    
    /**
     * Get setup steps for specific OEM
     */
    private fun getSetupSteps(oemType: OemType): List<OemSetupStep> {
        val steps = mutableListOf<OemSetupStep>()
        
        // Battery optimization (all OEMs)
        if (oemType.hasBatteryOptimization) {
            steps.add(OemSetupStep(
                id = "battery",
                title = "Disable Battery Optimization",
                description = "Allow Discipline to run in background without being killed",
                intentAction = "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"
            ))
        }
        
        // Autostart (specific OEMs)
        if (oemType.requiresAutostart) {
            steps.add(OemSetupStep(
                id = "autostart",
                title = "Enable Autostart",
                description = "Allow Discipline to start automatically and maintain protection",
                intentAction = OEM_AUTOSTART_INTENTS[oemType.brandNames.firstOrNull()]?.firstOrNull()
            ))
        }
        
        // OEM-specific additional steps
        when (oemType) {
            OemType.XIAOMI -> {
                steps.add(OemSetupStep(
                    id = "miui_battery",
                    title = "MIUI Battery Saver",
                    description = "Set to 'No restrictions' in MIUI Battery settings",
                    intentAction = null
                ))
                steps.add(OemSetupStep(
                    id = "miui_lock",
                    title = "Lock App in Recents",
                    description = "Long-press Discipline in recent apps and tap the lock icon",
                    intentAction = null
                ))
            }
            OemType.SAMSUNG -> {
                steps.add(OemSetupStep(
                    id = "samsung_sleeping",
                    title = "Remove from Sleeping Apps",
                    description = "Settings → Battery → Background usage limits → Never sleeping apps",
                    intentAction = null
                ))
            }
            OemType.HUAWEI -> {
                steps.add(OemSetupStep(
                    id = "huawei_protected",
                    title = "Add to Protected Apps",
                    description = "Settings → Battery → App launch → Manual for Discipline",
                    intentAction = null
                ))
            }
            OemType.OPPO, OemType.VIVO -> {
                steps.add(OemSetupStep(
                    id = "oppo_startup",
                    title = "Allow Background Startup",
                    description = "Settings → Battery → Background startup management",
                    intentAction = null
                ))
            }
            else -> {}
        }
        
        return steps
    }
    
    val setupCompleted: Flow<Boolean> = context.oemDataStore.data.map { prefs ->
        prefs[KEY_SETUP_COMPLETED] ?: false
    }
    
    suspend fun markSetupCompleted() {
        context.oemDataStore.edit { prefs ->
            prefs[KEY_SETUP_COMPLETED] = true
            prefs[KEY_OEM_DETECTED] = detectOem().name
        }
    }
    
    suspend fun markStepCompleted(stepId: String) {
        context.oemDataStore.edit { prefs ->
            prefs[booleanPreferencesKey("step_$stepId")] = true
        }
    }
    
    /**
     * Check if OEM is known for aggressive killing
     */
    fun hasAggressiveBackgroundKilling(): Boolean {
        return detectOem().hasAggressiveKilling
    }
    
    /**
     * Get warning message for OEM issues
     */
    fun getOemWarning(): String? {
        val oem = detectOem()
        return when {
            oem.hasAggressiveKilling -> 
                "⚠️ ${oem.displayName} devices may kill background apps. Complete setup for reliable blocking."
            else -> null
        }
    }
}

