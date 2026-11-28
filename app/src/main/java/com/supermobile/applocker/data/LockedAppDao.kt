package com.supermobile.applocker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedAppDao {
    @Query("SELECT * FROM locked_apps WHERE isLocked = 1")
    fun getLockedApps(): Flow<List<LockedApp>>

    @Query("SELECT * FROM locked_apps")
    fun getAllApps(): Flow<List<LockedApp>>

    @Query("SELECT isLocked FROM locked_apps WHERE packageName = :packageName LIMIT 1")
    suspend fun isAppLocked(packageName: String): Boolean?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: LockedApp)

    @Update
    suspend fun updateApp(app: LockedApp)

    @Delete
    suspend fun deleteApp(app: LockedApp)
}
