package com.example.battery_alarm.data

import org.junit.Assert.*
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {

    private lateinit var fakeStorage: FakeSettingsStorage

    private lateinit var repository: SettingsRepository

    @Before
    fun setUp() {
        fakeStorage = FakeSettingsStorage()
        repository = SettingsRepository(fakeStorage)
    }

    @Test
    fun `lowThreshold - default value - returns 20`() {
        val result = repository.lowThreshold
        assertEquals(
            "Default low threshold should be 20%",
            SettingsRepository.DEFAULT_LOW_THRESHOLD,  // expected: 20
            result                                      // actual
        )
    }

    @Test
    fun `highThreshold - default value - returns 80`() {
        val result = repository.highThreshold
        assertEquals(
            "Default high threshold should be 80%",
            SettingsRepository.DEFAULT_HIGH_THRESHOLD,  // expected: 80
            result
        )
    }

    @Test
    fun `alertIntervalMinutes - default value - returns 10`() {
        val result = repository.alertIntervalMinutes
        assertEquals(
            "Default alert interval should be 10 minutes",
            SettingsRepository.DEFAULT_ALERT_INTERVAL_MINUTES,  // expected: 10
            result
        )
    }

    @Test
    fun `fullChargeAlertIntervalMinutes - default value - returns 30`() {
        val result = repository.fullChargeAlertIntervalMinutes
        assertEquals(
            "Default full-charge interval should be 30 minutes",
            SettingsRepository.DEFAULT_FULL_CHARGE_INTERVAL_MINUTES,  // expected: 30
            result
        )
    }

    @Test
    fun `alertDurationSeconds - default value - returns 15`() {
        val result = repository.alertDurationSeconds
        assertEquals(
            "Default alert duration should be 15 seconds",
            SettingsRepository.DEFAULT_ALERT_DURATION_SECONDS,  // expected: 15
            result
        )
    }

    @Test
    fun `isSoundEnabled - default value - returns true`() {
        val result = repository.isSoundEnabled
        assertTrue(
            "Sound should be enabled by default",
            result
        )
    }

    @Test
    fun `isVibrationEnabled - default value - returns true`() {
        val result = repository.isVibrationEnabled
        assertTrue(
            "Vibration should be enabled by default",
            result
        )
    }

    @Test
    fun `isServiceEnabled - default value - returns false`() {
        val result = repository.isServiceEnabled
        assertFalse(
            "Service should be disabled by default",
            result
        )
    }

    @Test
    fun `alarmSoundUri - default value - returns null`() {
        val result = repository.alarmSoundUri
        assertNull(
            "Default alarm sound URI should be null (system default)",
            result
        )
    }

    @Test
    fun `lowThreshold - set valid value - reads back correctly`() {
        repository.lowThreshold = 30
        assertEquals(30, repository.lowThreshold)
    }

    @Test
    fun `highThreshold - set valid value - reads back correctly`() {
        repository.highThreshold = 70
        assertEquals(70, repository.highThreshold)
    }

    @Test
    fun `alertIntervalMinutes - set valid value - reads back correctly`() {
        repository.alertIntervalMinutes = 25
        assertEquals(25, repository.alertIntervalMinutes)
    }

    @Test
    fun `fullChargeAlertIntervalMinutes - set valid value - reads back correctly`() {
        repository.fullChargeAlertIntervalMinutes = 60
        assertEquals(60, repository.fullChargeAlertIntervalMinutes)
    }

    @Test
    fun `alertDurationSeconds - set valid value - reads back correctly`() {
        repository.alertDurationSeconds = 30
        assertEquals(30, repository.alertDurationSeconds)
    }

    @Test
    fun `isSoundEnabled - set to false - reads back false`() {
        repository.isSoundEnabled = false
        assertFalse(repository.isSoundEnabled)
    }

    @Test
    fun `isVibrationEnabled - set to false - reads back false`() {
        repository.isVibrationEnabled = false
        assertFalse(repository.isVibrationEnabled)
    }

    @Test
    fun `isServiceEnabled - set to true - reads back true`() {
        repository.isServiceEnabled = true
        assertTrue(repository.isServiceEnabled)
    }

    @Test
    fun `alarmSoundUri - set valid URI - reads back correctly`() {
        val testUri = "content://media/internal/audio/media/42"
        repository.alarmSoundUri = testUri
        assertEquals(testUri, repository.alarmSoundUri)
    }

    @Test
    fun `alarmSoundUri - set to null - reads back null`() {
        repository.alarmSoundUri = "content://media/internal/audio/media/42"
        repository.alarmSoundUri = null
        assertNull(
            "Setting alarm sound to null should return null (system default)",
            repository.alarmSoundUri
        )
    }

    @Test
    fun `lowThreshold - persists across repository instances`() {
        repository.lowThreshold = 45
        val newRepository = SettingsRepository(fakeStorage)
        assertEquals(
            "Value should persist across repository instances",
            45,
            newRepository.lowThreshold
        )
    }

    @Test
    fun `boolean settings - persist across repository instances`() {
        repository.isSoundEnabled = false
        repository.isVibrationEnabled = false
        repository.isServiceEnabled = true
        val newRepository = SettingsRepository(fakeStorage)
        assertFalse("Sound setting should persist", newRepository.isSoundEnabled)
        assertFalse("Vibration setting should persist", newRepository.isVibrationEnabled)
        assertTrue("Service enabled setting should persist", newRepository.isServiceEnabled)
    }

    @Test
    fun `alarmSoundUri - persists across repository instances`() {
        val testUri = "content://media/internal/audio/media/99"
        repository.alarmSoundUri = testUri
        val newRepository = SettingsRepository(fakeStorage)
        assertEquals(
            "Alarm sound URI should persist across instances",
            testUri,
            newRepository.alarmSoundUri
        )
    }

    @Test
    fun `lowThreshold - value below minimum - clamped to MIN_THRESHOLD`() {
        repository.lowThreshold = 1  // below MIN_THRESHOLD (5)
        assertEquals(
            "Values below minimum should be clamped to MIN_THRESHOLD (5)",
            SettingsRepository.MIN_THRESHOLD,  // expected: 5
            repository.lowThreshold
        )
    }

    @Test
    fun `lowThreshold - value above maximum - clamped to MAX_THRESHOLD`() {
        repository.lowThreshold = 100  // above MAX_THRESHOLD (95)
        assertEquals(
            "Values above maximum should be clamped to MAX_THRESHOLD (95)",
            SettingsRepository.MAX_THRESHOLD,  // expected: 95
            repository.lowThreshold
        )
    }

    @Test
    fun `lowThreshold - negative value - clamped to MIN_THRESHOLD`() {
        repository.lowThreshold = -10

        assertEquals(
            "Negative values should be clamped to MIN_THRESHOLD",
            SettingsRepository.MIN_THRESHOLD,
            repository.lowThreshold
        )
    }

    @Test
    fun `highThreshold - value below minimum - clamped to MIN_THRESHOLD`() {
        repository.highThreshold = 0
        assertEquals(SettingsRepository.MIN_THRESHOLD, repository.highThreshold)
    }

    @Test
    fun `highThreshold - value above maximum - clamped to MAX_THRESHOLD`() {
        repository.highThreshold = 200
        assertEquals(SettingsRepository.MAX_THRESHOLD, repository.highThreshold)
    }

    @Test
    fun `alertIntervalMinutes - value below minimum - clamped to MIN`() {
        repository.alertIntervalMinutes = 1  // below MIN (5)
        assertEquals(
            "Alert interval below minimum should be clamped to 5",
            SettingsRepository.MIN_ALERT_INTERVAL_MINUTES,
            repository.alertIntervalMinutes
        )
    }

    @Test
    fun `alertIntervalMinutes - value above maximum - clamped to MAX`() {
        repository.alertIntervalMinutes = 999  // above MAX (60)
        assertEquals(
            "Alert interval above maximum should be clamped to 60",
            SettingsRepository.MAX_ALERT_INTERVAL_MINUTES,
            repository.alertIntervalMinutes
        )
    }

    @Test
    fun `fullChargeAlertIntervalMinutes - value below minimum - clamped to MIN`() {
        repository.fullChargeAlertIntervalMinutes = 2  // below MIN (5)
        assertEquals(
            SettingsRepository.MIN_FULL_CHARGE_INTERVAL_MINUTES,
            repository.fullChargeAlertIntervalMinutes
        )
    }

    @Test
    fun `fullChargeAlertIntervalMinutes - value above maximum - clamped to MAX`() {
        repository.fullChargeAlertIntervalMinutes = 500  // above MAX (120)
        assertEquals(
            SettingsRepository.MAX_FULL_CHARGE_INTERVAL_MINUTES,
            repository.fullChargeAlertIntervalMinutes
        )
    }

    @Test
    fun `alertDurationSeconds - value below minimum - clamped to MIN`() {
        repository.alertDurationSeconds = 1  // below MIN (5)
        assertEquals(
            SettingsRepository.MIN_ALERT_DURATION_SECONDS,
            repository.alertDurationSeconds
        )
    }

    @Test
    fun `alertDurationSeconds - value above maximum - clamped to MAX`() {
        repository.alertDurationSeconds = 120  // above MAX (60)
        assertEquals(
            SettingsRepository.MAX_ALERT_DURATION_SECONDS,
            repository.alertDurationSeconds
        )
    }

    @Test
    fun `lowThreshold - exact minimum value - accepted without clamping`() {
        repository.lowThreshold = SettingsRepository.MIN_THRESHOLD  // 5
        assertEquals(SettingsRepository.MIN_THRESHOLD, repository.lowThreshold)
    }

    @Test
    fun `lowThreshold - exact maximum value - accepted without clamping`() {
        repository.lowThreshold = SettingsRepository.MAX_THRESHOLD  // 95
        assertEquals(SettingsRepository.MAX_THRESHOLD, repository.lowThreshold)
    }

    @Test
    fun `alertIntervalMinutes - exact minimum value - accepted without clamping`() {
        repository.alertIntervalMinutes = SettingsRepository.MIN_ALERT_INTERVAL_MINUTES  // 5
        assertEquals(SettingsRepository.MIN_ALERT_INTERVAL_MINUTES, repository.alertIntervalMinutes)
    }

    @Test
    fun `alertIntervalMinutes - exact maximum value - accepted without clamping`() {
        repository.alertIntervalMinutes = SettingsRepository.MAX_ALERT_INTERVAL_MINUTES  // 60
        assertEquals(SettingsRepository.MAX_ALERT_INTERVAL_MINUTES, repository.alertIntervalMinutes)
    }

    @Test
    fun `alertIntervalMs - converts minutes to milliseconds correctly`() {
        repository.alertIntervalMinutes = 10
        val result = repository.alertIntervalMs
        assertEquals(
            "10 minutes should equal 600,000 milliseconds",
            600_000L,  // expected
            result     // actual
        )
    }

    @Test
    fun `alertIntervalMs - default value - equals 10 minutes in ms`() {
        assertEquals(
            10 * 60 * 1000L,
            repository.alertIntervalMs
        )
    }

    @Test
    fun `fullChargeAlertIntervalMs - converts minutes to milliseconds correctly`() {
        repository.fullChargeAlertIntervalMinutes = 30
        assertEquals(1_800_000L, repository.fullChargeAlertIntervalMs)
    }

    @Test
    fun `fullChargeAlertIntervalMs - custom value - converts correctly`() {
        repository.fullChargeAlertIntervalMinutes = 120  // maximum: 2 hours
        assertEquals(7_200_000L, repository.fullChargeAlertIntervalMs)
    }

    @Test
    fun `alertDurationMs - converts seconds to milliseconds correctly`() {
        repository.alertDurationSeconds = 15
        assertEquals(15_000L, repository.alertDurationMs)
    }

    @Test
    fun `alertDurationMs - maximum value - converts correctly`() {
        repository.alertDurationSeconds = 60  // maximum
        assertEquals(60_000L, repository.alertDurationMs)
    }

    @Test
    fun `resetToDefaults - all settings return to default values`() {
        repository.lowThreshold = 50
        repository.highThreshold = 60
        repository.alertIntervalMinutes = 30
        repository.fullChargeAlertIntervalMinutes = 90
        repository.alertDurationSeconds = 45
        repository.isSoundEnabled = false
        repository.isVibrationEnabled = false
        repository.alarmSoundUri = "content://media/internal/audio/media/42"
        repository.resetToDefaults()
        assertEquals(
            "Low threshold should reset to default",
            SettingsRepository.DEFAULT_LOW_THRESHOLD,
            repository.lowThreshold
        )
        assertEquals(
            "High threshold should reset to default",
            SettingsRepository.DEFAULT_HIGH_THRESHOLD,
            repository.highThreshold
        )
        assertEquals(
            "Alert interval should reset to default",
            SettingsRepository.DEFAULT_ALERT_INTERVAL_MINUTES,
            repository.alertIntervalMinutes
        )
        assertEquals(
            "Full charge interval should reset to default",
            SettingsRepository.DEFAULT_FULL_CHARGE_INTERVAL_MINUTES,
            repository.fullChargeAlertIntervalMinutes
        )
        assertEquals(
            "Alert duration should reset to default",
            SettingsRepository.DEFAULT_ALERT_DURATION_SECONDS,
            repository.alertDurationSeconds
        )
        assertTrue(
            "Sound should be re-enabled after reset",
            repository.isSoundEnabled
        )
        assertTrue(
            "Vibration should be re-enabled after reset",
            repository.isVibrationEnabled
        )
        assertNull(
            "Alarm sound URI should reset to null (system default)",
            repository.alarmSoundUri
        )
    }

    @Test
    fun `resetToDefaults - does NOT reset service enabled state`() {
        repository.isServiceEnabled = true
        repository.lowThreshold = 50
        repository.resetToDefaults()
        assertTrue(
            "resetToDefaults should NOT change the service_enabled flag",
            repository.isServiceEnabled
        )
    }

    @Test
    fun `resetToDefaults - reset is persisted to storage`() {
        repository.lowThreshold = 50
        repository.resetToDefaults()
        val newRepository = SettingsRepository(fakeStorage)
        assertEquals(
            "Reset values should persist across instances",
            SettingsRepository.DEFAULT_LOW_THRESHOLD,
            newRepository.lowThreshold
        )
    }

    @Test
    fun `threshold range is valid - min is less than max`() {
        assertTrue(
            "MIN_THRESHOLD should be less than MAX_THRESHOLD",
            SettingsRepository.MIN_THRESHOLD < SettingsRepository.MAX_THRESHOLD
        )
    }

    @Test
    fun `alert interval range is valid - min is less than max`() {
        assertTrue(
            "MIN_ALERT_INTERVAL_MINUTES should be less than MAX_ALERT_INTERVAL_MINUTES",
            SettingsRepository.MIN_ALERT_INTERVAL_MINUTES < SettingsRepository.MAX_ALERT_INTERVAL_MINUTES
        )
    }

    @Test
    fun `full charge interval range is valid - min is less than max`() {
        assertTrue(
            SettingsRepository.MIN_FULL_CHARGE_INTERVAL_MINUTES <
                    SettingsRepository.MAX_FULL_CHARGE_INTERVAL_MINUTES
        )
    }

    @Test
    fun `alert duration range is valid - min is less than max`() {
        assertTrue(
            SettingsRepository.MIN_ALERT_DURATION_SECONDS <
                    SettingsRepository.MAX_ALERT_DURATION_SECONDS
        )
    }

    @Test
    fun `default values are within their valid ranges`() {
        assertTrue(
            "Default low threshold should be within range",
            SettingsRepository.DEFAULT_LOW_THRESHOLD in
                    SettingsRepository.MIN_THRESHOLD..SettingsRepository.MAX_THRESHOLD
        )
        assertTrue(
            "Default high threshold should be within range",
            SettingsRepository.DEFAULT_HIGH_THRESHOLD in
                    SettingsRepository.MIN_THRESHOLD..SettingsRepository.MAX_THRESHOLD
        )
        assertTrue(
            "Default alert interval should be within range",
            SettingsRepository.DEFAULT_ALERT_INTERVAL_MINUTES in
                    SettingsRepository.MIN_ALERT_INTERVAL_MINUTES..SettingsRepository.MAX_ALERT_INTERVAL_MINUTES
        )
        assertTrue(
            "Default full-charge interval should be within range",
            SettingsRepository.DEFAULT_FULL_CHARGE_INTERVAL_MINUTES in
                    SettingsRepository.MIN_FULL_CHARGE_INTERVAL_MINUTES..SettingsRepository.MAX_FULL_CHARGE_INTERVAL_MINUTES
        )
        assertTrue(
            "Default alert duration should be within range",
            SettingsRepository.DEFAULT_ALERT_DURATION_SECONDS in
                    SettingsRepository.MIN_ALERT_DURATION_SECONDS..SettingsRepository.MAX_ALERT_DURATION_SECONDS
        )
    }

    @Test
    fun `lowThreshold - overwriting value - new value replaces old`() {
        repository.lowThreshold = 30
        assertEquals(30, repository.lowThreshold)
        repository.lowThreshold = 50
        assertEquals(
            "New value should replace the old value",
            50,
            repository.lowThreshold
        )
    }

    @Test
    fun `boolean toggle - toggling back and forth - final value sticks`() {
        repository.isSoundEnabled = true
        assertTrue(repository.isSoundEnabled)

        repository.isSoundEnabled = false
        assertFalse(repository.isSoundEnabled)

        repository.isSoundEnabled = true
        assertTrue(repository.isSoundEnabled)

        repository.isSoundEnabled = false
        assertFalse("Final toggle state should be false", repository.isSoundEnabled)
    }
}
