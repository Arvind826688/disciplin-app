package com.disciplin.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

/**
 * Receives broadcasts when a blocked app is detected
 */
class BlockedAppReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BlockedAppReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.disciplin.app.ACTION_APP_BLOCKED") {
            val packageName = intent.getStringExtra("package_name") ?: "Unknown"
            val reason = intent.getStringExtra("reason") ?: "Blocked"
            
            Log.d(TAG, "App blocked: $packageName - $reason")
            
            // Show a brief toast message
            val appName = try {
                val pm = context.packageManager
                val appInfo = pm.getApplicationInfo(packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                packageName
            }
            
            Toast.makeText(
                context,
                "🔒 $appName is blocked during focus",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

