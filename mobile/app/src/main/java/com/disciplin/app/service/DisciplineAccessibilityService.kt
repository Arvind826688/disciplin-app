package com.disciplin.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Discipline Accessibility Service
 * Detects and blocks in-app distracting content (Shorts, Reels)
 * Play Store compliant: local-only, no data export
 */
class DisciplineAccessibilityService : AccessibilityService() {
    
    companion object {
        var isServiceRunning = false
        var isBlockingEnabled = false
        var blockShorts = true
        var blockReels = true
        var blockRecommendations = false
        
        // Package names to monitor
        val MONITORED_PACKAGES = listOf(
            "com.google.android.youtube",
            "com.instagram.android",
            "com.zhiliaoapp.musically", // TikTok
            "com.snapchat.android",
            "com.facebook.katana"
        )
        
        // UI element identifiers for Shorts/Reels
        val SHORTS_IDENTIFIERS = listOf(
            "shorts_video", "reel_viewer", "shorts_container",
            "shorts_player", "reel_player", "shorts_pivot_button"
        )
        
        val BLOCKED_CONTENT_DESCRIPTIONS = listOf(
            "Shorts", "Reels", "Short video", "Watch Shorts",
            "Create Short", "Open Shorts"
        )
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceRunning = true
        
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                         AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                         AccessibilityEvent.TYPE_VIEW_CLICKED
            
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            
            notificationTimeout = 100
            
            // Only monitor specific packages
            packageNames = MONITORED_PACKAGES.toTypedArray()
        }
        
        serviceInfo = info
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isBlockingEnabled) return
        event ?: return
        
        val packageName = event.packageName?.toString() ?: return
        
        // Only process monitored packages
        if (!MONITORED_PACKAGES.contains(packageName)) return
        
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                checkForDistractingContent(event)
            }
        }
    }
    
    private fun checkForDistractingContent(event: AccessibilityEvent) {
        val source = event.source ?: return
        
        try {
            // Check for Shorts/Reels identifiers
            if (containsDistractingContent(source)) {
                triggerBlock()
            }
        } finally {
            source.recycle()
        }
    }
    
    private fun containsDistractingContent(node: AccessibilityNodeInfo): Boolean {
        // Check view ID
        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        if (SHORTS_IDENTIFIERS.any { viewId.contains(it) }) {
            return true
        }
        
        // Check content description
        val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""
        if (BLOCKED_CONTENT_DESCRIPTIONS.any { contentDesc.contains(it.lowercase()) }) {
            return true
        }
        
        // Check text content
        val text = node.text?.toString()?.lowercase() ?: ""
        if (blockShorts && text.contains("shorts")) {
            return true
        }
        if (blockReels && text.contains("reels")) {
            return true
        }
        
        // Recursively check children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try {
                if (containsDistractingContent(child)) {
                    return true
                }
            } finally {
                child.recycle()
            }
        }
        
        return false
    }
    
    private fun triggerBlock() {
        // Navigate back to interrupt viewing
        performGlobalAction(GLOBAL_ACTION_BACK)
        
        // Optionally show overlay (requires overlay permission)
        sendBlockBroadcast()
    }
    
    private fun sendBlockBroadcast() {
        val intent = Intent("com.disciplin.app.CONTENT_BLOCKED")
        intent.setPackage(packageName)
        intent.putExtra("type", "shorts_reels")
        intent.putExtra("timestamp", System.currentTimeMillis())
        sendBroadcast(intent)
    }
    
    override fun onInterrupt() {
        isServiceRunning = false
    }
    
    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
    }
    
    /**
     * Enable/disable blocking
     */
    fun setBlockingEnabled(enabled: Boolean) {
        isBlockingEnabled = enabled
    }
    
    /**
     * Configure what to block
     */
    fun configureBlocking(shorts: Boolean, reels: Boolean, recommendations: Boolean) {
        blockShorts = shorts
        blockReels = reels
        blockRecommendations = recommendations
    }
}

