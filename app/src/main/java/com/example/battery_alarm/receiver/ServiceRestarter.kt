package com.example.battery_alarm.receiver

interface ServiceRestarter {

    fun isServiceEnabled(): Boolean

    fun restartService()
}
