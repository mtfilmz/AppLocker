package com.supermobile.applocker.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.flow.Flow

data class AppInfo(
    val packageName: String,
    val appName: String,
    val isLocked: Boolean = false
)

class AppRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.lockedAppDao()
    private val pm: PackageManager = context.packageManager

    fun getAllLockedApps(): Flow<List<LockedApp>> = dao.getAllLockedApps()

    suspend fun getInstalledApps(): List<AppInfo> {
        val lockedPackages = dao.getLockedApps().map { it.packageName }.toSet()

        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
        intent.addCategory(android.content.Intent.CATEGORY_LAUNCHER)

        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val ourPackage = context.packageName

        return resolveInfos
            .filter { it.activityInfo.packageName != ourPackage }
            .map { info ->
                AppInfo(
                    packageName = info.activityInfo.packageName,
                    appName = info.loadLabel(pm).toString(),
                    isLocked = info.activityInfo.packageName in lockedPackages
                )
            }
            .sortedBy { it.appName }
    }

    suspend fun toggleLock(appInfo: AppInfo) {
        if (appInfo.isLocked) {
            dao.deleteByPackageName(appInfo.packageName)
        } else {
            dao.insertLockedApp(
                LockedApp(
                    packageName = appInfo.packageName,
                    appName = appInfo.appName,
                    isLocked = true
                )
            )
        }
    }

    suspend fun isAppLocked(packageName: String): Boolean {
        return dao.isAppLocked(packageName)
    }
}
