package com.supermobile.applocker.service

import android.app.*
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.supermobile.applocker.R
import com.supermobile.applocker.data.AppRepository
import com.supermobile.applocker.ui.lock.LockActivity
import com.supermobile.applocker.ui.home.MainActivity
import kotlinx.coroutines.*

class AppMonitorService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var repository: AppRepository
    private var lastLockedPackage = ""

    companion object {
        const val CHANNEL_ID = "AppLockerChannel"
        const val NOTIFICATION_ID = 1001
        private const val CHECK_INTERVAL = 500L // ms
    }

    override fun onCreate() {
        super.onCreate()
        repository = AppRepository(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        startMonitoring()
    }

    private fun startMonitoring() {
        serviceScope.launch {
            while (isActive) {
                checkForegroundApp()
                delay(CHECK_INTERVAL)
            }
        }
    }

    private suspend fun checkForegroundApp() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            time - 10000,
            time
        )

        if (stats.isNullOrEmpty()) return

        val topApp = stats.maxByOrNull { it.lastTimeUsed } ?: return
        val topPackage = topApp.packageName

        if (topPackage == packageName) return
        if (topPackage == lastLockedPackage) return

        if (repository.isAppLocked(topPackage)) {
            lastLockedPackage = topPackage
            withContext(Dispatchers.Main) {
                launchLockScreen(topPackage)
            }
        } else {
            if (topPackage != lastLockedPackage) {
                lastLockedPackage = ""
            }
        }
    }

    private fun launchLockScreen(packageName: String) {
        val intent = Intent(this, LockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(LockActivity.EXTRA_PACKAGE_NAME, packageName)
        }
        startActivity(intent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AppLocker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitoreando apps bloqueadas"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AppLocker activo")
            .setContentText("Protegiendo tus aplicaciones")
            .setSmallIcon(R.drawable.ic_lock_notification)
            .setContentIntent(pendingIntent)
            .setSilent(true)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
