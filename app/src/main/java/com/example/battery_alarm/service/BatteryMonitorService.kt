package com.example.battery_alarm.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.example.battery_alarm.MainActivity
import com.example.battery_alarm.R
import com.example.battery_alarm.data.SettingsRepository
import com.example.battery_alarm.data.SharedPreferencesStorage

const val INTERRUPTION_FILTER_ALL = 1

const val INTERRUPTION_FILTER_PRIORITY = 2

const val INTERRUPTION_FILTER_NONE = 3

const val INTERRUPTION_FILTER_ALARMS = 4

class BatteryMonitorService : Service() {

    companion object {
        private const val TAG = "BatteryMonitorService"
        const val CHANNEL_ID_SERVICE = "battery_monitor_service_channel"
        const val CHANNEL_ID_ALERTS = "battery_alert_channel"
        private const val NOTIFICATION_ID_SERVICE = 1
        private const val NOTIFICATION_ID_ALERT = 2
        const val DEFAULT_LOW_THRESHOLD = 20
        const val DEFAULT_HIGH_THRESHOLD = 80
        private const val MIN_ALERT_INTERVAL_MS = 10 * 60 * 1000L  // 10 minutes
        private const val FULL_CHARGE_ALERT_INTERVAL_MS = 30 * 60 * 1000L  // 30 minutes
        private const val ALERT_DURATION_MS = 15 * 1000L
        const val ACTION_STOP_SERVICE = "com.example.battery_alarm.STOP_SERVICE"
        const val ACTION_DISMISS_ALERT = "com.example.battery_alarm.DISMISS_ALERT"
        const val ACTION_RELOAD_SETTINGS = "com.example.battery_alarm.RELOAD_SETTINGS"

        @Volatile
        var isRunning: Boolean = false
            private set  // Only the service can change this value

        fun start(context: Context) {
            val intent = Intent(context, BatteryMonitorService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, BatteryMonitorService::class.java)
            context.stopService(intent)
        }

        fun reload(context: Context) {
            if (!isRunning) return

            context.startService(
                Intent(context, BatteryMonitorService::class.java).apply {
                    action = ACTION_RELOAD_SETTINGS
                }
            )
        }
    }
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var settingsRepository: SettingsRepository
    private var lowThreshold = DEFAULT_LOW_THRESHOLD
    private var highThreshold = DEFAULT_HIGH_THRESHOLD
    private var minAlertIntervalMs = 10 * 60 * 1000L   // default 10 min
    private var fullChargeAlertIntervalMs = 30 * 60 * 1000L  // default 30 min
    private var alertDurationMs = 15 * 1000L  // default 15 sec
    private var soundEnabled = true
    private var vibrationEnabled = true
    private var alarmSoundUriString: String? = null
    private var lastAlertTimeMs = 0L
    private var lastAlertedLevel = -1
    private var alertedAt100Percent = false
    private var isAlertPlaying = false
    private var isCharging = false
    private var currentBatteryLevel = -1

    private var batteryReceiverRegistered = false
    private val stopAlertRunnable = Runnable {
        stopAlert()
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val batteryPct = if (scale > 0) (level * 100) / scale else level
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val wasCharging = isCharging
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            Log.d(TAG, "Battery update: level=$batteryPct%, charging=$isCharging")
            if (isCharging != wasCharging && isAlertPlaying) {
                Log.d(TAG, "Charging state changed while alert playing — stopping alert")
                stopAlert()
            }
            currentBatteryLevel = batteryPct
            updateServiceNotification()
            checkAndAlert(batteryPct, wasCharging)
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")
        isRunning = true
        settingsRepository = SettingsRepository(SharedPreferencesStorage(this))
        loadSettingsFromRepository()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand, action=${intent?.action}")
        when (intent?.action) {
            ACTION_STOP_SERVICE -> {
                settingsRepository.isServiceEnabled = false
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_DISMISS_ALERT -> {
                stopAlert()
                return START_STICKY
            }
            ACTION_RELOAD_SETTINGS -> {
                loadSettingsFromRepository()
                updateServiceNotification()
                return START_STICKY
            }
        }
        startForeground(NOTIFICATION_ID_SERVICE, createServiceNotification())

        if (!batteryReceiverRegistered) {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(batteryReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(batteryReceiver, filter)
            }
            batteryReceiverRegistered = true
        }
        return START_STICKY
    }

    override fun onDestroy() {
        Log.d(TAG, "Service onDestroy")
        isRunning = false
        stopAlert()
        if (batteryReceiverRegistered) {
            try {
                unregisterReceiver(batteryReceiver)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "Receiver not registered: ${e.message}")
            } finally {
                batteryReceiverRegistered = false
            }
        }
        handler.removeCallbacksAndMessages(null)

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun loadSettingsFromRepository() {
        lowThreshold = settingsRepository.lowThreshold
        highThreshold = settingsRepository.highThreshold
        minAlertIntervalMs = settingsRepository.alertIntervalMs
        fullChargeAlertIntervalMs = settingsRepository.fullChargeAlertIntervalMs
        alertDurationMs = settingsRepository.alertDurationMs
        soundEnabled = settingsRepository.isSoundEnabled
        vibrationEnabled = settingsRepository.isVibrationEnabled
        alarmSoundUriString = settingsRepository.alarmSoundUri

        Log.d(TAG, "Settings loaded: low=$lowThreshold%, high=$highThreshold%, " +
                "alertInterval=${minAlertIntervalMs/1000}s, " +
                "fullChargeInterval=${fullChargeAlertIntervalMs/1000}s, " +
                "alertDuration=${alertDurationMs/1000}s, " +
                "sound=$soundEnabled, vibration=$vibrationEnabled, " +
                "alarmSound=${alarmSoundUriString ?: "system default"}")
    }

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        val serviceChannel = NotificationChannel(
            CHANNEL_ID_SERVICE,
            getString(R.string.notification_channel_service_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_service_description)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val alertsChannel = NotificationChannel(
            CHANNEL_ID_ALERTS,
            getString(R.string.notification_channel_alerts_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.notification_channel_alerts_description)
            enableLights(true)
            enableVibration(true)
            setShowBadge(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        notificationManager.createNotificationChannel(serviceChannel)
        notificationManager.createNotificationChannel(alertsChannel)
    }

    private fun createServiceNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, BatteryMonitorService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val contentText = if (currentBatteryLevel >= 0) {
            getString(R.string.notification_service_content_with_level, currentBatteryLevel)
        } else {
            getString(R.string.notification_service_content)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID_SERVICE)
            .setContentTitle(getString(R.string.notification_service_title))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)  // Can't be swiped away
            .setContentIntent(openAppPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.notification_action_stop),
                stopPendingIntent
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun updateServiceNotification() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID_SERVICE, createServiceNotification())
    }

    private fun checkAndAlert(batteryLevel: Int, wasCharging: Boolean) {
        val currentTime = System.currentTimeMillis()
        if (isCharging != wasCharging) {
            Log.d(TAG, "Charging state changed, resetting alert tracking")
            lastAlertedLevel = -1
            alertedAt100Percent = false
        }
        val shouldAlert = when {
            isCharging -> {
                when {
                    batteryLevel >= 100 -> {
                        if (!alertedAt100Percent ||
                            (currentTime - lastAlertTimeMs >= fullChargeAlertIntervalMs)) {
                            Log.d(TAG, "Battery at 100%, should alert")
                            true
                        } else {
                            false
                        }
                    }
                    batteryLevel >= highThreshold && lastAlertedLevel < highThreshold -> {
                        Log.d(TAG, "Battery crossed high threshold ($highThreshold%), should alert")
                        true
                    }
                    batteryLevel >= highThreshold && lastAlertedLevel >= highThreshold -> {
                        shouldAlertBasedOnProgression(batteryLevel, increasing = true)
                    }
                    else -> false
                }
            }
            else -> {
                when {
                    batteryLevel <= lowThreshold && lastAlertedLevel > lowThreshold -> {
                        Log.d(TAG, "Battery crossed low threshold ($lowThreshold%), should alert")
                        true
                    }
                    batteryLevel <= lowThreshold && lastAlertedLevel == -1 -> {
                        Log.d(TAG, "Battery below low threshold, first alert")
                        true
                    }
                    batteryLevel <= lowThreshold && lastAlertedLevel <= lowThreshold -> {
                        shouldAlertBasedOnProgression(batteryLevel, increasing = false)
                    }
                    else -> false
                }
            }
        }
        if (shouldAlert) {
            val timeSinceLastAlert = currentTime - lastAlertTimeMs

            if (lastAlertTimeMs > 0 && timeSinceLastAlert < minAlertIntervalMs) {
                Log.d(TAG, "Rate limiting: only ${timeSinceLastAlert/1000}s since last alert, " +
                        "need ${minAlertIntervalMs/1000}s")
                return
            }
            triggerAlert(batteryLevel)
            lastAlertTimeMs = currentTime
            lastAlertedLevel = batteryLevel
            if (batteryLevel >= 100) {
                alertedAt100Percent = true
            }
        }
    }

    private fun shouldAlertBasedOnProgression(currentLevel: Int, increasing: Boolean): Boolean {
        if (lastAlertedLevel == -1) return false
        val threshold = if (increasing) highThreshold else lowThreshold
        val lastDistance = kotlin.math.abs(lastAlertedLevel - threshold)
        val currentDistance = kotlin.math.abs(currentLevel - threshold)
        val interval = when {
            lastDistance < 5 -> 5   // First interval: 5%
            lastDistance < 10 -> 5  // Second interval: 5%
            else -> 3               // Subsequent intervals: 3%
        }
        val levelChange = kotlin.math.abs(currentLevel - lastAlertedLevel)
        val movedInAlertDirection = if (increasing) {
            currentLevel > lastAlertedLevel
        } else {
            currentLevel < lastAlertedLevel
        }

        val shouldAlert = movedInAlertDirection && levelChange >= interval

        if (shouldAlert) {
            Log.d(TAG, "Progressive alert: moved $levelChange% (interval=$interval%), " +
                    "lastAlerted=$lastAlertedLevel, current=$currentLevel")
        }

        return shouldAlert
    }

    private fun triggerAlert(batteryLevel: Int) {
        Log.d(TAG, "Triggering alert for battery level: $batteryLevel%")
        if (isAlertPlaying) {
            Log.d(TAG, "Alert already playing, skipping")
            return
        }

        isAlertPlaying = true
        showAlertNotification(batteryLevel)
        val isDndActive = isDndModeActive()

        if (isDndActive) {
            Log.d(TAG, "Do Not Disturb is active — skipping sound and vibration")
        }
        if (soundEnabled && !isDndActive) {
            playAlertSound()
        } else if (!soundEnabled) {
            Log.d(TAG, "Sound is disabled in settings, skipping")
        }

        if (vibrationEnabled && !isDndActive) {
            startVibration()
        } else if (!vibrationEnabled) {
            Log.d(TAG, "Vibration is disabled in settings, skipping")
        }
        handler.postDelayed(stopAlertRunnable, alertDurationMs)
    }

    private fun showAlertNotification(batteryLevel: Int) {
        val dismissIntent = Intent(this, BatteryMonitorService::class.java).apply {
            action = ACTION_DISMISS_ALERT
        }
        val dismissPendingIntent = PendingIntent.getService(
            this, 1, dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this, 2, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val (title, message) = if (isCharging) {
            if (batteryLevel >= 100) {
                Pair(
                    getString(R.string.alert_title_fully_charged),
                    getString(R.string.alert_message_fully_charged)
                )
            } else {
                Pair(
                    getString(R.string.alert_title_high_battery),
                    getString(R.string.alert_message_high_battery, batteryLevel)
                )
            }
        } else {
            Pair(
                getString(R.string.alert_title_low_battery),
                getString(R.string.alert_message_low_battery, batteryLevel)
            )
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_ALERTS)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openAppPendingIntent)
            .setAutoCancel(true)  // Dismiss when tapped
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.notification_action_dismiss),
                dismissPendingIntent
            )
            .setSound(null)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID_ALERT, notification)
    }

    fun isDndModeActive(): Boolean {
        val notificationManager = getSystemService(NotificationManager::class.java)
        val filter = notificationManager.currentInterruptionFilter
        val dndActive = filter != NotificationManager.INTERRUPTION_FILTER_ALL
        Log.d(TAG, "DND check: filter=$filter, dndActive=$dndActive")
        return dndActive
    }

    private fun playAlertSound() {
        try {
            val selectedAlarmSoundUri = alarmSoundUriString
            val alarmUri = if (selectedAlarmSoundUri != null) {
                selectedAlarmSoundUri.toUri()
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }
            val ringtone = RingtoneManager.getRingtone(this, alarmUri)
            ringtone?.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            ringtone?.play()
            currentRingtone = ringtone

            Log.d(TAG, "Started playing alert sound")
        } catch (e: Exception) {
            Log.e(TAG, "Error playing alert sound: ${e.message}")
        }
    }
    private var currentRingtone: android.media.Ringtone? = null

    private fun startVibration() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(VibratorManager::class.java)
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() != true) {
                Log.d(TAG, "Device doesn't have a vibrator")
                return
            }
            val pattern = longArrayOf(0, 500, 200, 500, 200, 500, 200)
            val effect = VibrationEffect.createWaveform(pattern, 1)

            vibrator.vibrate(effect)

            currentVibrator = vibrator
            Log.d(TAG, "Started vibration")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting vibration: ${e.message}")
        }
    }
    private var currentVibrator: Vibrator? = null

    private fun stopAlert() {
        Log.d(TAG, "Stopping alert")
        try {
            currentRingtone?.stop()
            currentRingtone = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping ringtone: ${e.message}")
        }
        try {
            currentVibrator?.cancel()
            currentVibrator = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping vibration: ${e.message}")
        }
        handler.removeCallbacks(stopAlertRunnable)

        isAlertPlaying = false
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.cancel(NOTIFICATION_ID_ALERT)
    }
}
