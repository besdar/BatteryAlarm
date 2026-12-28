package com.example.battery_alarm.receiver

class FakeServiceRestarter(
    private val serviceEnabled: Boolean = false
) : ServiceRestarter {

    var restartServiceCalled: Boolean = false
        private set

    override fun isServiceEnabled(): Boolean = serviceEnabled

    override fun restartService() {
        restartServiceCalled = true
    }
}
