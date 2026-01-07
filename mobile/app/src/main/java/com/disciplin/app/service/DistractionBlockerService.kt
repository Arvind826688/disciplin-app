package com.disciplin.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Build
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Accessibility Service for blocking distracting apps
 * 
 * Features:
 * - Detects when blocked apps are opened
 * - Auto-closes distracting apps during focus sessions
 * - Blocks Shorts/Reels in YouTube and Instagram
 * - Works entirely on-device (privacy-first)
 */
class DistractionBlockerService : AccessibilityService() {

    companion object {
        private const val TAG = "DistractionBlocker"
        
        // Singleton instance for external access
        private var instance: DistractionBlockerService? = null
        
        fun getInstance(): DistractionBlockerService? = instance
        
        // Blocking state
        private val _isBlocking = MutableStateFlow(false)
        val isBlocking: StateFlow<Boolean> = _isBlocking.asStateFlow()
        
        private val _blockedApps = MutableStateFlow<Set<String>>(emptySet())
        val blockedApps: StateFlow<Set<String>> = _blockedApps.asStateFlow()
        
        // Shorts/Reels detection patterns
        private val YOUTUBE_SHORTS_PATTERNS = listOf(
            "com.google.android.youtube",
            "shorts"
        )
        
        private val INSTAGRAM_REELS_PATTERNS = listOf(
            "com.instagram.android",
            "reels"
        )
        
        private val TIKTOK_PATTERNS = listOf(
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill"
        )
        
        // Default blocked apps (social media)
        val DEFAULT_BLOCKED_APPS = setOf(
            "com.instagram.android",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.twitter.android",
            "com.snapchat.android",
            "com.zhiliaoapp.musically",
            "com.reddit.frontpage",
            "com.discord",
            "com.pinterest",
            "com.tumblr"
        )
        
        // YouTube is special - only block Shorts
        const val YOUTUBE_PACKAGE = "com.google.android.youtube"
        
        fun setBlocking(enabled: Boolean) {
            _isBlocking.value = enabled
            Log.d(TAG, "Blocking ${if (enabled) "enabled" else "disabled"}")
        }
        
        fun setBlockedApps(apps: Set<String>) {
            _blockedApps.value = apps
        }
        
        fun addBlockedApp(packageName: String) {
            _blockedApps.value = _blockedApps.value + packageName
        }
        
        fun removeBlockedApp(packageName: String) {
            _blockedApps.value = _blockedApps.value - packageName
        }
    }
    
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var lastBlockedPackage: String? = null
    private var lastBlockTime: Long = 0
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        Log.d(TAG, "DistractionBlockerService created")
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                        AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                   AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
        serviceInfo = info
        
        Log.d(TAG, "DistractionBlockerService connected")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!_isBlocking.value) return
        if (event == null) return
        
        val packageName = event.packageName?.toString() ?: return
        
        // Skip our own app
        if (packageName == applicationContext.packageName) return
        
        serviceScope.launch {
            handleEvent(event, packageName)
        }
    }
    
    private fun handleEvent(event: AccessibilityEvent, packageName: String) {
        // Check if this is a blocked app
        if (_blockedApps.value.contains(packageName)) {
            blockApp(packageName, "App is on block list")
            return
        }
        
        // Special handling for YouTube - only block Shorts
        if (packageName == YOUTUBE_PACKAGE && event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (isYouTubeShorts(event)) {
                blockApp(packageName, "YouTube Shorts detected")
                return
            }
        }
        
        // Check for Instagram Reels
        if (packageName == "com.instagram.android" && event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (isInstagramReels(event)) {
                blockApp(packageName, "Instagram Reels detected")
                return
            }
        }
    }
    
    private fun isYouTubeShorts(event: AccessibilityEvent): Boolean {
        try {
            val nodeInfo = event.source ?: return false
            return checkNodeForText(nodeInfo, listOf("shorts", "Shorts"))
        } catch (e: Exception) {
            Log.e(TAG, "Error checking YouTube Shorts: ${e.message}")
            return false
        }
    }
    
    private fun isInstagramReels(event: AccessibilityEvent): Boolean {
        try {
            val nodeInfo = event.source ?: return false
            return checkNodeForText(nodeInfo, listOf("reels", "Reels", "reel_viewer"))
        } catch (e: Exception) {
            Log.e(TAG, "Error checking Instagram Reels: ${e.message}")
            return false
        }
    }
    
    private fun checkNodeForText(node: AccessibilityNodeInfo?, patterns: List<String>): Boolean {
        if (node == null) return false
        
        try {
            // Check current node
            val text = node.text?.toString() ?: ""
            val contentDesc = node.contentDescription?.toString() ?: ""
            val viewId = node.viewIdResourceName ?: ""
            
            for (pattern in patterns) {
                if (text.contains(pattern, ignoreCase = true) ||
                    contentDesc.contains(pattern, ignoreCase = true) ||
                    viewId.contains(pattern, ignoreCase = true)) {
                    return true
                }
            }
            
            // Check children (limited depth to avoid performance issues)
            for (i in 0 until node.childCount.coerceAtMost(10)) {
                val child = node.getChild(i)
                if (child != null) {
                    if (checkNodeForText(child, patterns)) {
                        child.recycle()
                        return true
                    }
                    child.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error traversing node tree: ${e.message}")
        }
        
        return false
    }
    
    private fun blockApp(packageName: String, reason: String) {
        // Prevent rapid-fire blocking
        val now = System.currentTimeMillis()
        if (packageName == lastBlockedPackage && now - lastBlockTime < 2000) {
            return
        }
        
        lastBlockedPackage = packageName
        lastBlockTime = now
        
        Log.d(TAG, "Blocking $packageName: $reason")
        
        // Go back to home screen
        performGlobalAction(GLOBAL_ACTION_HOME)
        
        // Show blocking notification (could also show overlay)
        showBlockedNotification(packageName, reason)
    }
    
    private fun showBlockedNotification(packageName: String, reason: String) {
        // The blocking overlay or notification would be shown here
        // For now, we just log it
        Log.d(TAG, "Blocked: $packageName - $reason")
        
        // Could broadcast an intent for the UI to show a message
        val intent = Intent("com.disciplin.app.ACTION_APP_BLOCKED").apply {
            putExtra("package_name", packageName)
            putExtra("reason", reason)
        }
        sendBroadcast(intent)
    }
    
    override fun onInterrupt() {
        Log.d(TAG, "DistractionBlockerService interrupted")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.d(TAG, "DistractionBlockerService destroyed")
    }
}

