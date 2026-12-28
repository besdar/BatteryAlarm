package com.example.battery_alarm.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.battery_alarm.BuildConfig
import com.example.battery_alarm.R
import java.util.concurrent.TimeUnit

class UpdateCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "UpdateCheckWorker"

        const val WORK_NAME = "update_check_work"

        const val CHANNEL_ID_UPDATES = "update_check_channel"

        private const val NOTIFICATION_ID_UPDATE = 100

        private const val CHECK_INTERVAL_DAYS = 30L

        fun schedule(context: Context) {
            val workRequest = createPeriodicWorkRequest()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )

            Log.d(TAG, "Scheduled periodic update check (every $CHECK_INTERVAL_DAYS days)")
        }

        internal fun createPeriodicWorkRequest(): PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<UpdateCheckWorker>(
                CHECK_INTERVAL_DAYS,
                TimeUnit.DAYS
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            ).build()
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting update check...")
        val updateChecker = GitHubUpdateChecker()
        val latestVersion = updateChecker.getLatestVersion()

        if (latestVersion == null) {
            Log.w(TAG, "Failed to fetch latest version, will try again next cycle")
            return Result.success()
        }
        val currentVersion = BuildConfig.VERSION_NAME
        Log.d(TAG, "Current version: $currentVersion, Latest version: $latestVersion")
        if (VersionComparator.isNewerVersion(currentVersion, latestVersion)) {
            Log.d(TAG, "Update available! Showing notification.")
            showUpdateNotification(latestVersion)
        } else {
            Log.d(TAG, "App is up to date (or newer than latest release).")
        }

        return Result.success()
    }

    private fun showUpdateNotification(latestVersion: String) {
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            Log.d(TAG, "Update available, but app notifications are disabled")
            return
        }

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID_UPDATES,
            applicationContext.getString(R.string.notification_channel_updates_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description =
                applicationContext.getString(R.string.notification_channel_updates_description)
        }
        notificationManager.createNotificationChannel(channel)
        val browserIntent = Intent(
            Intent.ACTION_VIEW,
            GitHubUpdateChecker.GITHUB_LATEST_RELEASE_PAGE_URL.toUri()
        )
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            browserIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID_UPDATES)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(applicationContext.getString(R.string.notification_update_title))
            .setContentText(
                applicationContext.getString(R.string.notification_update_content, latestVersion)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)  // Dismiss when tapped
            .build()

        notificationManager.notify(NOTIFICATION_ID_UPDATE, notification)
        Log.d(TAG, "Update notification shown for version $latestVersion")
    }
}
