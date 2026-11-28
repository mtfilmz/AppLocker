package com.supermobile.applocker.service

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.supermobile.applocker.AppLockerApplication
import com.supermobile.applocker.R
import com.supermobile.applocker.data.AppRepository
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.ui.lock.LockActivity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class AppLockService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var repository: AppRepository
    private lateinit var prefsManager: PreferencesManager
    private val handler = Handler(Looper.getMainLooper())
    private var lastForegroundApp = ""
    private val CHECK_INTERVAL = 500L

    private val checkRunnable = object : Runnable {
        override fun run() {
            checkForegroundApp()
            handler.postDelayed(this, CHECK_INTERVAL)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val db = (application as AppLockerApplication).database
        repository = AppRepository(db.lockedAppDao())
        prefsManager = PreferencesManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        handler.post(checkRunnable)
    }

    private fun checkForegroundApp() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, time - 5000, time
        )
        val foreground = stats?.maxByOrNull { it.lastTimeUsed }?.packageName ?: return
        if (foreground == lastForegroundApp || foreground == packageName) return
        lastForegroundApp = foreground
        serviceScope.launch {
            if (prefsManager.isConfigured()) {
                val isLocked = repository.isAppLocked(foreground)
                if (isLocked) {
                    val intent = Intent(this@AppLockService, LockActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        putExtra(LockActivity.EXTRA_PACKAGE, foreground)
                    }
                    startActivity(intent)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "AppLocker Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AppLocker activo")
            .setContentText("Protegiendo tus aplicaciones")
            .setSmallIcon(R.drawable.ic_lock)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(checkRunnable)
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "applocker_channel"
        const val NOTIFICATION_ID = 1
    }
}
