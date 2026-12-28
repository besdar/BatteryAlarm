package com.example.battery_alarm.receiver

import android.content.Context
import com.example.battery_alarm.data.SettingsRepository
import com.example.battery_alarm.data.SharedPreferencesStorage
import com.example.battery_alarm.service.BatteryMonitorService

class AndroidServiceRestarter(private val context: Context) : ServiceRestarter {

    private val repository = SettingsRepository(SharedPreferencesStorage(context))

    override fun isServiceEnabled(): Boolean = repository.isServiceEnabled

    override fun restartService() {
        BatteryMonitorService.start(context)
    }
}
