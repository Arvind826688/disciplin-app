package com.disciplin.wear

/**
 * WearOS Companion Module - Discipline Watch App
 * 
 * This is a placeholder structure for the WearOS companion app.
 * Build as a separate module: mobile/wear
 * 
 * Features:
 * - Timer display on watch
 * - Quick start focus session
 * - Sync with phone app
 * - Haptic feedback for session events
 */

// ==================== WEAR MODULE STRUCTURE ====================
// 
// wear/
// ├── build.gradle.kts
// ├── src/main/
// │   ├── AndroidManifest.xml
// │   ├── java/com/disciplin/wear/
// │   │   ├── WearMainActivity.kt
// │   │   ├── WearTimerService.kt
// │   │   ├── presentation/
// │   │   │   ├── WearTheme.kt
// │   │   │   ├── WearTimerScreen.kt
// │   │   │   ├── WearQuickStartScreen.kt
// │   │   │   └── WearSessionCompleteScreen.kt
// │   │   └── sync/
// │   │       ├── DataLayerListenerService.kt
// │   │       └── WearSyncManager.kt
// │   └── res/
// │       ├── values/strings.xml
// │       └── drawable/ic_launcher.xml
// 
// ==================== KEY COMPONENTS ====================

/**
 * Wear Timer Display Data
 */
data class WearTimerState(
    val isActive: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val profileName: String = "",
    val blockedCount: Int = 0
)

/**
 * Wear Quick Actions
 */
enum class WearQuickAction {
    START_25_MIN,
    START_45_MIN,
    START_POMODORO,
    STOP_SESSION,
    EXTEND_5_MIN
}

/**
 * Wear to Phone Message Types
 */
object WearMessagePaths {
    const val START_SESSION = "/session/start"
    const val STOP_SESSION = "/session/stop"
    const val EXTEND_SESSION = "/session/extend"
    const val SYNC_STATE = "/session/sync"
    const val SESSION_UPDATE = "/session/update"
}

/**
 * Sample DataLayer Message Payload
 */
data class SessionSyncPayload(
    val action: String,
    val durationMinutes: Int = 0,
    val profileId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

// ==================== IMPLEMENTATION NOTES ====================
//
// 1. Add wear module to settings.gradle.kts:
//    include(":wear")
//
// 2. Wear build.gradle.kts should include:
//    - com.google.android.gms:play-services-wearable
//    - androidx.wear.compose:compose-material
//    - androidx.wear.compose:compose-foundation
//
// 3. Manifest should declare:
//    - <uses-feature android:name="android.hardware.type.watch" />
//    - WearableListenerService for data sync
//
// 4. Phone module needs:
//    - DataClient for sending sync data
//    - MessageClient for sending commands
//
// ================================================================
