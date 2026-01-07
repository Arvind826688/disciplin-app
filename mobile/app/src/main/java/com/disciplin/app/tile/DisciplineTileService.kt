package com.disciplin.app.tile

import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi

/**
 * Quick Settings Tile for Discipline App
 * One-tap to start/stop focus session from notification shade
 */
@RequiresApi(Build.VERSION_CODES.N)
class DisciplineTileService : TileService() {
    
    companion object {
        var isSessionActive = false
        var currentSessionMinutes = 0
    }
    
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }
    
    override fun onClick() {
        super.onClick()
        
        if (isSessionActive) {
            // Stop session
            stopFocusSession()
        } else {
            // Start quick focus session (25 min default)
            startQuickFocusSession()
        }
        
        updateTile()
    }
    
    private fun startQuickFocusSession() {
        isSessionActive = true
        currentSessionMinutes = 25
        
        // Send broadcast to app to start session
        val intent = Intent("com.disciplin.app.START_QUICK_FOCUS")
        intent.setPackage(packageName)
        intent.putExtra("duration_minutes", 25)
        sendBroadcast(intent)
        
        // Launch app in background
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        launchIntent?.putExtra("action", "start_focus")
        launchIntent?.putExtra("duration", 25)
        launchIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launchIntent)
        
        // Collapse notification shade
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // On Android 12+, we need to use different approach
            try {
                startActivity(Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
    
    private fun stopFocusSession() {
        isSessionActive = false
        currentSessionMinutes = 0
        
        // Send broadcast to stop session
        val intent = Intent("com.disciplin.app.STOP_FOCUS")
        intent.setPackage(packageName)
        sendBroadcast(intent)
    }
    
    private fun updateTile() {
        qsTile?.let { tile ->
            if (isSessionActive) {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Focus: ${currentSessionMinutes}m"
                tile.subtitle = "Tap to stop"
                // tile.icon = Icon.createWithResource(this, R.drawable.ic_focus_active)
            } else {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Start Focus"
                tile.subtitle = "25 min session"
                // tile.icon = Icon.createWithResource(this, R.drawable.ic_focus_inactive)
            }
            tile.updateTile()
        }
    }
    
    override fun onTileAdded() {
        super.onTileAdded()
        updateTile()
    }
    
    override fun onTileRemoved() {
        super.onTileRemoved()
    }
}

/**
 * Quick Block Tile - Toggle blocking on/off
 */
@RequiresApi(Build.VERSION_CODES.N)
class QuickBlockTileService : TileService() {
    
    companion object {
        var isBlocking = false
    }
    
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }
    
    override fun onClick() {
        super.onClick()
        
        isBlocking = !isBlocking
        
        // Send broadcast to toggle blocking
        val intent = Intent("com.disciplin.app.TOGGLE_BLOCKING")
        intent.setPackage(packageName)
        intent.putExtra("enabled", isBlocking)
        sendBroadcast(intent)
        
        updateTile()
    }
    
    private fun updateTile() {
        qsTile?.let { tile ->
            if (isBlocking) {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Blocking ON"
                tile.subtitle = "Apps blocked"
            } else {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Quick Block"
                tile.subtitle = "Tap to enable"
            }
            tile.updateTile()
        }
    }
}

