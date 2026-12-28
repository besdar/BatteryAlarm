package com.example.battery_alarm.data

class FakeSettingsStorage : SettingsStorage {

    private val data = mutableMapOf<String, Any>()

    override fun getInt(key: String, default: Int): Int =
        data[key] as? Int ?: default

    override fun putInt(key: String, value: Int) {
        data[key] = value
    }

    override fun getBoolean(key: String, default: Boolean): Boolean =
        data[key] as? Boolean ?: default

    override fun putBoolean(key: String, value: Boolean) {
        data[key] = value
    }

    override fun getString(key: String, default: String?): String? =
        if (data.containsKey(key)) data[key] as? String else default

    override fun putString(key: String, value: String?) {
        if (value != null) {
            data[key] = value
        } else {
            data.remove(key)
        }
    }
}
