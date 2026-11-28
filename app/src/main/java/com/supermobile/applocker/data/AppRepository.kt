package com.supermobile.applocker.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val dao: LockedAppDao) {
    fun getLockedApps(): Flow<List<LockedApp>> = dao.getLockedApps()
    fun getAllApps(): Flow<List<LockedApp>> = dao.getAllApps()

    suspend fun isAppLocked(packageName: String): Boolean =
        dao.isAppLocked(packageName) ?: false

    suspend fun setLocked(app: LockedApp, locked: Boolean) {
        dao.insertApp(app.copy(isLocked = locked))
    }
}
