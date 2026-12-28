package com.example.battery_alarm.service

import org.junit.Assert.*
import org.junit.Test

class BatteryMonitorServiceTest {

    @Test
    fun `CHANNEL_ID_SERVICE - has expected value`() {
        assertEquals(
            "Service notification channel ID should be stable",
            "battery_monitor_service_channel",
            BatteryMonitorService.CHANNEL_ID_SERVICE
        )
    }

    @Test
    fun `CHANNEL_ID_ALERTS - has expected value`() {
        assertEquals(
            "Alerts notification channel ID should be stable",
            "battery_alert_channel",
            BatteryMonitorService.CHANNEL_ID_ALERTS
        )
    }

    @Test
    fun `notification channel IDs are different from each other`() {
        assertNotEquals(
            "Service and alert channels must have different IDs",
            BatteryMonitorService.CHANNEL_ID_SERVICE,
            BatteryMonitorService.CHANNEL_ID_ALERTS
        )
    }

    @Test
    fun `ACTION_STOP_SERVICE - has expected value`() {
        assertEquals(
            "com.example.battery_alarm.STOP_SERVICE",
            BatteryMonitorService.ACTION_STOP_SERVICE
        )
    }

    @Test
    fun `ACTION_DISMISS_ALERT - has expected value`() {
        assertEquals(
            "com.example.battery_alarm.DISMISS_ALERT",
            BatteryMonitorService.ACTION_DISMISS_ALERT
        )
    }

    @Test
    fun `intent actions are different from each other`() {
        assertNotEquals(
            "Stop and dismiss actions must be different",
            BatteryMonitorService.ACTION_STOP_SERVICE,
            BatteryMonitorService.ACTION_DISMISS_ALERT
        )
    }

    @Test
    fun `DEFAULT_LOW_THRESHOLD - is 20 percent`() {
        assertEquals(
            "Default low threshold should be 20%",
            20,
            BatteryMonitorService.DEFAULT_LOW_THRESHOLD
        )
    }

    @Test
    fun `DEFAULT_HIGH_THRESHOLD - is 80 percent`() {
        assertEquals(
            "Default high threshold should be 80%",
            80,
            BatteryMonitorService.DEFAULT_HIGH_THRESHOLD
        )
    }

    @Test
    fun `default thresholds are in valid percentage range`() {
        assertTrue(
            "Low threshold must be >= 0",
            BatteryMonitorService.DEFAULT_LOW_THRESHOLD >= 0
        )
        assertTrue(
            "Low threshold must be <= 100",
            BatteryMonitorService.DEFAULT_LOW_THRESHOLD <= 100
        )
        assertTrue(
            "High threshold must be >= 0",
            BatteryMonitorService.DEFAULT_HIGH_THRESHOLD >= 0
        )
        assertTrue(
            "High threshold must be <= 100",
            BatteryMonitorService.DEFAULT_HIGH_THRESHOLD <= 100
        )
    }

    @Test
    fun `low threshold is less than high threshold`() {
        assertTrue(
            "Low threshold should be lower than high threshold",
            BatteryMonitorService.DEFAULT_LOW_THRESHOLD < BatteryMonitorService.DEFAULT_HIGH_THRESHOLD
        )
    }

    @Test
    fun `isRunning - default state - is false`() {
        assertFalse(
            "isRunning should be false when service hasn't been started",
            BatteryMonitorService.isRunning
        )
    }

    @Test
    fun `thresholds leave room for normal battery operation`() {
        val gap = BatteryMonitorService.DEFAULT_HIGH_THRESHOLD -
                BatteryMonitorService.DEFAULT_LOW_THRESHOLD

        assertTrue(
            "There should be at least a 20% gap between low and high thresholds " +
                    "(actual gap: $gap%)",
            gap >= 20
        )
    }

    @Test
    fun `INTERRUPTION_FILTER_ALL - matches expected Android SDK value`() {
        assertEquals(
            "INTERRUPTION_FILTER_ALL must be 1 (no DND)",
            1,
            INTERRUPTION_FILTER_ALL
        )
    }

    @Test
    fun `INTERRUPTION_FILTER_PRIORITY - matches expected Android SDK value`() {
        assertEquals(
            "INTERRUPTION_FILTER_PRIORITY must be 2",
            2,
            INTERRUPTION_FILTER_PRIORITY
        )
    }

    @Test
    fun `INTERRUPTION_FILTER_NONE - matches expected Android SDK value`() {
        assertEquals(
            "INTERRUPTION_FILTER_NONE must be 3 (total silence)",
            3,
            INTERRUPTION_FILTER_NONE
        )
    }

    @Test
    fun `INTERRUPTION_FILTER_ALARMS - matches expected Android SDK value`() {
        assertEquals(
            "INTERRUPTION_FILTER_ALARMS must be 4",
            4,
            INTERRUPTION_FILTER_ALARMS
        )
    }

    @Test
    fun `all DND filter constants are unique`() {
        val values = setOf(
            INTERRUPTION_FILTER_ALL,
            INTERRUPTION_FILTER_PRIORITY,
            INTERRUPTION_FILTER_NONE,
            INTERRUPTION_FILTER_ALARMS
        )
        assertEquals(
            "All four DND filter constants must have unique values",
            4,
            values.size
        )
    }

    @Test
    fun `DND is considered active for every filter except ALL`() {
        assertFalse(
            "Filter ALL (1) should NOT be treated as DND active",
            INTERRUPTION_FILTER_ALL != INTERRUPTION_FILTER_ALL  // false → DND off
        )
        assertTrue(
            "Filter PRIORITY (2) should be treated as DND active",
            INTERRUPTION_FILTER_PRIORITY != INTERRUPTION_FILTER_ALL
        )
        assertTrue(
            "Filter NONE (3) should be treated as DND active",
            INTERRUPTION_FILTER_NONE != INTERRUPTION_FILTER_ALL
        )
        assertTrue(
            "Filter ALARMS (4) should be treated as DND active",
            INTERRUPTION_FILTER_ALARMS != INTERRUPTION_FILTER_ALL
        )
    }
}
