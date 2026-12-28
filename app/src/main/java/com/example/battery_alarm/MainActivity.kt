package com.example.battery_alarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.battery_alarm.ui.MainScreen
import com.example.battery_alarm.ui.SettingsScreen
import com.example.battery_alarm.ui.theme.BatteryAlarmTheme
import com.example.battery_alarm.update.UpdateCheckWorker

class MainActivity : ComponentActivity() {

    private val hasNotificationPermission = mutableStateOf(false)
    private val notificationPermissionWasDenied = mutableStateOf(false)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasNotificationPermission.value = isGranted
        notificationPermissionWasDenied.value = !isGranted
        if (isGranted) {
            android.util.Log.d("MainActivity", "Notification permission GRANTED")
        } else {
            android.util.Log.d("MainActivity", "Notification permission DENIED")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        refreshNotificationPermissionState()
        UpdateCheckWorker.schedule(applicationContext)
        
        setContent {
            BatteryAlarmTheme {
                var showSettings by rememberSaveable { mutableStateOf(false) }
                if (showSettings) {
                    BackHandler { showSettings = false }
                    SettingsScreen(
                        onNavigateBack = {
                            showSettings = false
                        }
                    )
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        MainScreen(
                            modifier = Modifier.padding(innerPadding),
                            hasNotificationPermission = hasNotificationPermission.value,
                            showNotificationPermissionRetry = notificationPermissionWasDenied.value,
                            onRequestNotificationPermission = {
                                requestNotificationPermission()
                            },
                            onNavigateToSettings = {
                                showSettings = true
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshNotificationPermissionState()
    }

    private fun refreshNotificationPermissionState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionStatus = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            
            hasNotificationPermission.value =
                permissionStatus == PackageManager.PERMISSION_GRANTED
            if (hasNotificationPermission.value) {
                notificationPermissionWasDenied.value = false
            }
        } else {
            hasNotificationPermission.value = true
            notificationPermissionWasDenied.value = false
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
