package com.example.battery_alarm.receiver

import android.content.Context
import android.content.Intent
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BootCompletedReceiverTest {

    private lateinit var receiver: BootCompletedReceiver

    private lateinit var context: Context

    @Before
    fun setUp() {
        receiver = BootCompletedReceiver()
        receiver.serviceRestarter = null
        context = RuntimeEnvironment.getApplication()
    }

    @After
    fun tearDown() {
        receiver.serviceRestarter = null
    }

    @Test
    fun `onReceive - null context - does not crash`() {
        val intent = Intent(Intent.ACTION_BOOT_COMPLETED)
        receiver.onReceive(null, intent)
    }

    @Test
    fun `onReceive - null intent - does not crash`() {
        receiver.onReceive(context, null)
    }

    @Test
    fun `onReceive - both null - does not crash`() {
        receiver.onReceive(null, null)
    }

    @Test
    fun `onReceive - wrong action - does not restart service`() {
        val fakeRestarter = FakeServiceRestarter(serviceEnabled = true)
        receiver.serviceRestarter = fakeRestarter
        val wrongIntent = Intent("com.example.WRONG_ACTION")
        receiver.onReceive(context, wrongIntent)
        assertFalse(
            "Service should not be restarted for wrong action",
            fakeRestarter.restartServiceCalled
        )
    }

    @Test
    fun `onReceive - service was enabled - restarts service`() {
        val fakeRestarter = FakeServiceRestarter(serviceEnabled = true)
        receiver.serviceRestarter = fakeRestarter
        val bootIntent = Intent(Intent.ACTION_BOOT_COMPLETED)
        receiver.onReceive(context, bootIntent)
        assertTrue(
            "Service should be restarted after boot when it was enabled",
            fakeRestarter.restartServiceCalled
        )
    }

    @Test
    fun `onReceive - service was not enabled - does not restart service`() {
        val fakeRestarter = FakeServiceRestarter(serviceEnabled = false)
        receiver.serviceRestarter = fakeRestarter
        val bootIntent = Intent(Intent.ACTION_BOOT_COMPLETED)
        receiver.onReceive(context, bootIntent)
        assertFalse(
            "Service should not be restarted when it was not enabled before reboot",
            fakeRestarter.restartServiceCalled
        )
    }

    @Test
    fun `onReceive - service explicitly disabled - does not restart service`() {
        val fakeRestarter = FakeServiceRestarter(serviceEnabled = false)
        receiver.serviceRestarter = fakeRestarter
        val bootIntent = Intent(Intent.ACTION_BOOT_COMPLETED)
        receiver.onReceive(context, bootIntent)
        assertFalse(
            "Service should not be restarted when explicitly disabled",
            fakeRestarter.restartServiceCalled
        )
    }
}
