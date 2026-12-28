package com.example.battery_alarm.data

import com.example.battery_alarm.service.BatteryMonitorService

class SettingsRepository(private val storage: SettingsStorage) {

    var lowThreshold: Int
        get() = storage.getInt(KEY_LOW_THRESHOLD, DEFAULT_LOW_THRESHOLD)
        set(value) {
            val clamped = value.coerceIn(MIN_THRESHOLD, MAX_THRESHOLD)
            storage.putInt(KEY_LOW_THRESHOLD, clamped)
        }

    var highThreshold: Int
        get() = storage.getInt(KEY_HIGH_THRESHOLD, DEFAULT_HIGH_THRESHOLD)
        set(value) {
            val clamped = value.coerceIn(MIN_THRESHOLD, MAX_THRESHOLD)
            storage.putInt(KEY_HIGH_THRESHOLD, clamped)
        }

    var alertIntervalMinutes: Int
        get() = storage.getInt(KEY_ALERT_INTERVAL_MINUTES, DEFAULT_ALERT_INTERVAL_MINUTES)
        set(value) {
            val clamped = value.coerceIn(MIN_ALERT_INTERVAL_MINUTES, MAX_ALERT_INTERVAL_MINUTES)
            storage.putInt(KEY_ALERT_INTERVAL_MINUTES, clamped)
        }

    val alertIntervalMs: Long
        get() = alertIntervalMinutes * 60 * 1000L

    var fullChargeAlertIntervalMinutes: Int
        get() = storage.getInt(KEY_FULL_CHARGE_INTERVAL_MINUTES, DEFAULT_FULL_CHARGE_INTERVAL_MINUTES)
        set(value) {
            val clamped = value.coerceIn(
                MIN_FULL_CHARGE_INTERVAL_MINUTES,
                MAX_FULL_CHARGE_INTERVAL_MINUTES
            )
            storage.putInt(KEY_FULL_CHARGE_INTERVAL_MINUTES, clamped)
        }

    val fullChargeAlertIntervalMs: Long
        get() = fullChargeAlertIntervalMinutes * 60 * 1000L

    var alertDurationSeconds: Int
        get() = storage.getInt(KEY_ALERT_DURATION_SECONDS, DEFAULT_ALERT_DURATION_SECONDS)
        set(value) {
            val clamped = value.coerceIn(MIN_ALERT_DURATION_SECONDS, MAX_ALERT_DURATION_SECONDS)
            storage.putInt(KEY_ALERT_DURATION_SECONDS, clamped)
        }

    val alertDurationMs: Long
        get() = alertDurationSeconds * 1000L

    var isSoundEnabled: Boolean
        get() = storage.getBoolean(KEY_SOUND_ENABLED, DEFAULT_SOUND_ENABLED)
        set(value) {
            storage.putBoolean(KEY_SOUND_ENABLED, value)
        }

    var isVibrationEnabled: Boolean
        get() = storage.getBoolean(KEY_VIBRATION_ENABLED, DEFAULT_VIBRATION_ENABLED)
        set(value) {
            storage.putBoolean(KEY_VIBRATION_ENABLED, value)
        }

    var alarmSoundUri: String?
        get() = storage.getString(KEY_ALARM_SOUND_URI, DEFAULT_ALARM_SOUND_URI)
        set(value) {
            storage.putString(KEY_ALARM_SOUND_URI, value)
        }

    var isServiceEnabled: Boolean
        get() = storage.getBoolean(KEY_SERVICE_ENABLED, false)
        set(value) {
            storage.putBoolean(KEY_SERVICE_ENABLED, value)
        }

    fun resetToDefaults() {
        storage.putInt(KEY_LOW_THRESHOLD, DEFAULT_LOW_THRESHOLD)
        storage.putInt(KEY_HIGH_THRESHOLD, DEFAULT_HIGH_THRESHOLD)
        storage.putInt(KEY_ALERT_INTERVAL_MINUTES, DEFAULT_ALERT_INTERVAL_MINUTES)
        storage.putInt(KEY_FULL_CHARGE_INTERVAL_MINUTES, DEFAULT_FULL_CHARGE_INTERVAL_MINUTES)
        storage.putInt(KEY_ALERT_DURATION_SECONDS, DEFAULT_ALERT_DURATION_SECONDS)
        storage.putBoolean(KEY_SOUND_ENABLED, DEFAULT_SOUND_ENABLED)
        storage.putBoolean(KEY_VIBRATION_ENABLED, DEFAULT_VIBRATION_ENABLED)
        storage.putString(KEY_ALARM_SOUND_URI, DEFAULT_ALARM_SOUND_URI)
    }

    companion object {
        private const val KEY_LOW_THRESHOLD = "low_threshold"
        private const val KEY_HIGH_THRESHOLD = "high_threshold"
        private const val KEY_ALERT_INTERVAL_MINUTES = "alert_interval_minutes"
        private const val KEY_FULL_CHARGE_INTERVAL_MINUTES = "full_charge_alert_interval_minutes"
        private const val KEY_ALERT_DURATION_SECONDS = "alert_duration_seconds"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_ALARM_SOUND_URI = "alarm_sound_uri"
        const val KEY_SERVICE_ENABLED = "service_enabled"

        const val DEFAULT_LOW_THRESHOLD = BatteryMonitorService.DEFAULT_LOW_THRESHOLD   // 20

        const val DEFAULT_HIGH_THRESHOLD = BatteryMonitorService.DEFAULT_HIGH_THRESHOLD  // 80

        const val DEFAULT_ALERT_INTERVAL_MINUTES = 10

        const val DEFAULT_FULL_CHARGE_INTERVAL_MINUTES = 30

        const val DEFAULT_ALERT_DURATION_SECONDS = 15

        const val DEFAULT_SOUND_ENABLED = true

        const val DEFAULT_VIBRATION_ENABLED = true

        val DEFAULT_ALARM_SOUND_URI: String? = null

        const val MIN_THRESHOLD = 5

        const val MAX_THRESHOLD = 95

        const val MIN_ALERT_INTERVAL_MINUTES = 5

        const val MAX_ALERT_INTERVAL_MINUTES = 60

        const val MIN_FULL_CHARGE_INTERVAL_MINUTES = 5

        const val MAX_FULL_CHARGE_INTERVAL_MINUTES = 120

        const val MIN_ALERT_DURATION_SECONDS = 5

        const val MAX_ALERT_DURATION_SECONDS = 60
    }
}
