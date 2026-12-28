package com.example.battery_alarm.data

interface SettingsStorage {

    fun getInt(key: String, default: Int): Int

    fun putInt(key: String, value: Int)

    fun getBoolean(key: String, default: Boolean): Boolean

    fun putBoolean(key: String, value: Boolean)

    fun getString(key: String, default: String?): String?

    fun putString(key: String, value: String?)
}
