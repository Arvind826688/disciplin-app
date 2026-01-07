package com.disciplin.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.disciplin.app.R

/**
 * Home Screen Widget for Discipline App
 * Shows: Discipline Score, Quick Start Focus, Today's Stats
 */
class DisciplineWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        when (intent.action) {
            ACTION_START_FOCUS -> {
                // Launch app and start focus session
                val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                launchIntent?.putExtra("action", "start_focus")
                launchIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            }
            ACTION_QUICK_BLOCK -> {
                // Launch app and open blocking
                val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                launchIntent?.putExtra("action", "quick_block")
                launchIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            }
        }
    }
    
    companion object {
        const val ACTION_START_FOCUS = "com.disciplin.app.START_FOCUS"
        const val ACTION_QUICK_BLOCK = "com.disciplin.app.QUICK_BLOCK"
        
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            // Create RemoteViews - XML layout needed
            // For now, using simple text-based layout
            
            /*
            val views = RemoteViews(context.packageName, R.layout.widget_discipline)
            
            // Update discipline score
            views.setTextViewText(R.id.widget_score, "85")
            views.setTextViewText(R.id.widget_focus_time, "2h 30m")
            views.setTextViewText(R.id.widget_blocked, "47 blocked")
            
            // Set click intents
            val startFocusIntent = Intent(context, DisciplineWidgetProvider::class.java).apply {
                action = ACTION_START_FOCUS
            }
            val startFocusPending = PendingIntent.getBroadcast(
                context, 0, startFocusIntent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_start_button, startFocusPending)
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
            */
        }
    }
}

/**
 * Widget data holder
 */
data class WidgetData(
    val disciplineScore: Int = 0,
    val todayFocusMinutes: Int = 0,
    val todayBlockedCount: Int = 0,
    val activeSession: Boolean = false,
    val sessionRemainingMinutes: Int = 0
)

/**
 * Widget update helper
 */
object WidgetUpdateHelper {
    
    fun updateAllWidgets(context: Context, data: WidgetData) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetIds = appWidgetManager.getAppWidgetIds(
            android.content.ComponentName(context, DisciplineWidgetProvider::class.java)
        )
        
        for (widgetId in widgetIds) {
            DisciplineWidgetProvider.updateWidget(context, appWidgetManager, widgetId)
        }
    }
    
    fun formatFocusTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }
}

