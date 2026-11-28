package com.supermobile.applocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.supermobile.applocker.service.AppLockService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, AppLockService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
