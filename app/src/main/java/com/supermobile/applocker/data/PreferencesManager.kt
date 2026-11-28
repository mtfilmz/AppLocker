package com.supermobile.applocker.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("applocker_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_LOCK_TYPE = "lock_type"
        const val KEY_PIN = "pin_hash"
        const val KEY_PATTERN = "pattern_hash"
        const val KEY_IS_SETUP_DONE = "is_setup_done"
        const val KEY_SERVICE_ENABLED = "service_enabled"

        const val LOCK_TYPE_PIN = "pin"
        const val LOCK_TYPE_PATTERN = "pattern"
    }

    var lockType: String
        get() = prefs.getString(KEY_LOCK_TYPE, LOCK_TYPE_PIN) ?: LOCK_TYPE_PIN
        set(value) = prefs.edit().putString(KEY_LOCK_TYPE, value).apply()

    var pinHash: String
        get() = prefs.getString(KEY_PIN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PIN, value).apply()

    var patternHash: String
        get() = prefs.getString(KEY_PATTERN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PATTERN, value).apply()

    var isSetupDone: Boolean
        get() = prefs.getBoolean(KEY_IS_SETUP_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_SETUP_DONE, value).apply()

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SERVICE_ENABLED, value).apply()

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
