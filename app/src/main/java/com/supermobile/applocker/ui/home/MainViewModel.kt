package com.supermobile.applocker.ui.home

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.supermobile.applocker.data.AppInfo
import com.supermobile.applocker.data.AppRepository
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _installedApps = MutableLiveData<List<AppInfo>>()
    val installedApps: LiveData<List<AppInfo>> = _installedApps

    private lateinit var repository: AppRepository

    fun loadInstalledApps(context: Context) {
        if (!::repository.isInitialized) {
            repository = AppRepository(context)
        }
        viewModelScope.launch {
            val apps = repository.getInstalledApps()
            _installedApps.postValue(apps)
        }
    }

    fun toggleAppLock(appInfo: AppInfo) {
        viewModelScope.launch {
            repository.toggleLock(appInfo)
            val updated = repository.getInstalledApps()
            _installedApps.postValue(updated)
        }
    }
}
