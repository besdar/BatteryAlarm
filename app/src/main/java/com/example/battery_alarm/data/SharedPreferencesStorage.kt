package com.example.battery_alarm.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SharedPreferencesStorage(context: Context) : SettingsStorage {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getInt(key: String, default: Int): Int =
        prefs.getInt(key, default)

    override fun putInt(key: String, value: Int) {
        prefs.edit { putInt(key, value) }
    }

    override fun getBoolean(key: String, default: Boolean): Boolean =
        prefs.getBoolean(key, default)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit { putBoolean(key, value) }
    }

    override fun getString(key: String, default: String?): String? =
        prefs.getString(key, default)

    override fun putString(key: String, value: String?) {
        prefs.edit { putString(key, value) }
    }

    companion object {

        const val PREFS_NAME = "battery_alarm_prefs"
    }
}
