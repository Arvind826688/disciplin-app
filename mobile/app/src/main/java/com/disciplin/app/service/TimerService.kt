package com.disciplin.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.disciplin.app.MainActivity
import com.disciplin.app.R
import com.disciplin.timer.PomodoroConfig
import com.disciplin.timer.PomodoroSessionType
import com.disciplin.timer.PomodoroTimerCallback
import com.disciplin.timer.PomodoroTimerEngine
import com.disciplin.timer.PomodoroTimerState
import com.disciplin.timer.TimerState
import kotlinx.coroutines.flow.StateFlow

/**
 * Foreground service for running timer in background
 */
class TimerService : Service(), PomodoroTimerCallback {

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "discipline_timer_channel"
        const val NOTIFICATION_ID = 1001
        
        const val ACTION_START_WORK = "com.disciplin.app.action.START_WORK"
        const val ACTION_START_SHORT_BREAK = "com.disciplin.app.action.START_SHORT_BREAK"
        const val ACTION_START_LONG_BREAK = "com.disciplin.app.action.START_LONG_BREAK"
        const val ACTION_PAUSE = "com.disciplin.app.action.PAUSE"
        const val ACTION_RESUME = "com.disciplin.app.action.RESUME"
        const val ACTION_STOP = "com.disciplin.app.action.STOP"
        
        const val EXTRA_DURATION_MINUTES = "duration_minutes"
        const val EXTRA_STRICT_MODE = "strict_mode"
        
        fun startWorkSession(context: Context, durationMinutes: Int, strictMode: Boolean) {
            val intent = Intent(context, TimerService::class.java).apply {
                action = ACTION_START_WORK
                putExtra(EXTRA_DURATION_MINUTES, durationMinutes)
                putExtra(EXTRA_STRICT_MODE, strictMode)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun pauseTimer(context: Context) {
            context.startService(Intent(context, TimerService::class.java).apply {
                action = ACTION_PAUSE
            })
        }
        
        fun resumeTimer(context: Context) {
            context.startService(Intent(context, TimerService::class.java).apply {
                action = ACTION_RESUME
            })
        }
        
        fun stopTimer(context: Context) {
            context.startService(Intent(context, TimerService::class.java).apply {
                action = ACTION_STOP
            })
        }
    }

    private val binder = TimerBinder()
    private lateinit var timerEngine: PomodoroTimerEngine
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var notificationManager: NotificationManager
    
    inner class TimerBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }
    
    val timerState: StateFlow<PomodoroTimerState>
        get() = timerEngine.state
    
    override fun onCreate() {
        super.onCreate()
        timerEngine = PomodoroTimerEngine(callback = this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_WORK -> {
                val duration = intent.getIntExtra(EXTRA_DURATION_MINUTES, 25)
                val strictMode = intent.getBooleanExtra(EXTRA_STRICT_MODE, false)
                startWorkSession(duration, strictMode)
            }
            ACTION_START_SHORT_BREAK -> {
                timerEngine.startShortBreak()
                updateNotification()
            }
            ACTION_START_LONG_BREAK -> {
                timerEngine.startLongBreak()
                updateNotification()
            }
            ACTION_PAUSE -> {
                timerEngine.pause()
                updateNotification()
            }
            ACTION_RESUME -> {
                timerEngine.resume()
                updateNotification()
            }
            ACTION_STOP -> {
                timerEngine.stop()
                releaseWakeLock()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }
    
    private fun startWorkSession(durationMinutes: Int, strictMode: Boolean) {
        // Acquire wake lock for strict mode
        if (strictMode) {
            acquireWakeLock()
        }
        
        timerEngine.updateConfig(
            PomodoroConfig(workDurationMinutes = durationMinutes)
        )
        timerEngine.startWork(strictMode = strictMode)
        
        startForeground(NOTIFICATION_ID, createNotification())
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Focus Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows timer status while focusing"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val state = timerEngine.state.value
        
        // Main content intent - open app
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Action intents
        val pauseResumeIntent = if (state.timerState == TimerState.RUNNING) {
            PendingIntent.getService(
                this, 1,
                Intent(this, TimerService::class.java).apply { action = ACTION_PAUSE },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                this, 1,
                Intent(this, TimerService::class.java).apply { action = ACTION_RESUME },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, TimerService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val sessionTitle = when (state.sessionType) {
            PomodoroSessionType.WORK -> "Focusing"
            PomodoroSessionType.SHORT_BREAK -> "Short Break"
            PomodoroSessionType.LONG_BREAK -> "Long Break"
        }
        
        val statusText = when (state.timerState) {
            TimerState.RUNNING -> state.remainingFormatted
            TimerState.PAUSED -> "Paused - ${state.remainingFormatted}"
            TimerState.COMPLETE -> "Complete!"
            else -> "Ready"
        }
        
        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(sessionTitle)
            .setContentText(statusText)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)
            .setProgress(state.totalSeconds, state.totalSeconds - state.remainingSeconds, false)
        
        // Add pause/resume action only if not in strict mode
        if (!state.isStrictMode && state.timerState != TimerState.COMPLETE) {
            builder.addAction(
                if (state.timerState == TimerState.RUNNING) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (state.timerState == TimerState.RUNNING) "Pause" else "Resume",
                pauseResumeIntent
            )
        }
        
        // Add stop action (unless strict mode and running)
        if (!state.isStrictMode || state.timerState != TimerState.RUNNING) {
            builder.addAction(
                android.R.drawable.ic_delete,
                "Stop",
                stopIntent
            )
        }
        
        return builder.build()
    }
    
    private fun updateNotification() {
        val notification = createNotification()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    private fun acquireWakeLock() {
        if (wakeLock == null) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "Discipline::TimerWakeLock"
            ).apply {
                acquire(3 * 60 * 60 * 1000L) // Max 3 hours
            }
        }
    }
    
    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        wakeLock = null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        timerEngine.destroy()
        releaseWakeLock()
    }
    
    // Timer Callbacks
    override fun onSessionComplete(sessionType: PomodoroSessionType, elapsedSeconds: Int) {
        updateNotification()
    }
    
    override fun onSessionAbandoned(sessionType: PomodoroSessionType, elapsedSeconds: Int) {
        // Service will be stopped via ACTION_STOP
    }
    
    override fun onTick(remainingSeconds: Int) {
        updateNotification()
    }
    
    override fun onStateChange(state: PomodoroTimerState) {
        updateNotification()
    }
    
    // Public methods for bound service
    fun updateConfig(config: PomodoroConfig) {
        timerEngine.updateConfig(config)
    }
    
    fun addTime(minutes: Int) {
        timerEngine.addTime(minutes)
    }
    
    fun skipToNext() {
        timerEngine.skipToNext()
    }
}

