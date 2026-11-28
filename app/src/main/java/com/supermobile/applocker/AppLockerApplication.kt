package com.supermobile.applocker

import android.app.Application
import com.supermobile.applocker.data.AppDatabase

class AppLockerApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
