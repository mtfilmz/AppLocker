package com.supermobile.applocker.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("applocker_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_LOCK_TYPE = "lock_type"
        const val KEY_PIN = "pin"
        const val KEY_PATTERN = "pattern"
        const val LOCK_TYPE_PIN = "pin"
        const val LOCK_TYPE_PATTERN = "pattern"
        const val LOCK_TYPE_NONE = "none"
    }

    var lockType: String
        get() = prefs.getString(KEY_LOCK_TYPE, LOCK_TYPE_NONE) ?: LOCK_TYPE_NONE
        set(value) = prefs.edit().putString(KEY_LOCK_TYPE, value).apply()

    var pin: String
        get() = prefs.getString(KEY_PIN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PIN, value).apply()

    var pattern: String
        get() = prefs.getString(KEY_PATTERN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PATTERN, value).apply()

    fun isConfigured(): Boolean = lockType != LOCK_TYPE_NONE && (pin.isNotEmpty() || pattern.isNotEmpty())

    fun verify(input: String): Boolean {
        return when (lockType) {
            LOCK_TYPE_PIN -> input == pin
            LOCK_TYPE_PATTERN -> input == pattern
            else -> false
        }
    }
}
