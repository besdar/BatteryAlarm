package com.example.battery_alarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootCompletedReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootCompletedReceiver"
    }

    var serviceRestarter: ServiceRestarter? = null

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) {
            Log.e(TAG, "Received broadcast with null context - cannot proceed")
            return
        }
        
        if (intent == null) {
            Log.e(TAG, "Received broadcast with null intent - cannot proceed")
            return
        }
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            Log.w(TAG, "Received unexpected action: ${intent.action}")
            return
        }

        Log.d(TAG, "Device boot completed - checking if battery service should restart")
        val restarter = serviceRestarter ?: AndroidServiceRestarter(context)

        if (restarter.isServiceEnabled()) {
            Log.i(TAG, "Service was enabled before reboot - restarting BatteryMonitorService")
            
            try {
                restarter.restartService()
                Log.i(TAG, "BatteryMonitorService restart initiated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to restart BatteryMonitorService: ${e.message}", e)
            }
        } else {
            Log.d(TAG, "Service was not enabled before reboot - no action needed")
        }
    }
}
