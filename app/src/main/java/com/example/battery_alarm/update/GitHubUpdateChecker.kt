package com.example.battery_alarm.update

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GitHubUpdateChecker(
    private val apiUrl: String = GITHUB_LATEST_RELEASE_URL
) {

    companion object {
        private const val TAG = "GitHubUpdateChecker"

        const val GITHUB_LATEST_RELEASE_URL =
            "https://api.github.com/repos/besdar/BatteryAlarm/releases/latest"

        const val GITHUB_LATEST_RELEASE_PAGE_URL =
            "https://github.com/besdar/BatteryAlarm/releases/latest"

        internal fun normalizeTag(tagName: String): String =
            tagName.removePrefix("v").removePrefix("V")

        private const val CONNECT_TIMEOUT_MS = 10_000  // 10 seconds

        private const val READ_TIMEOUT_MS = 10_000  // 10 seconds
    }

    suspend fun getLatestVersion(): String? = withContext(Dispatchers.IO) {
        try {
            val url = URL(apiUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "BatteryAlarm-Android")
                setRequestProperty("Accept", "application/vnd.github.v3+json")
            }
            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "GitHub API returned HTTP $responseCode")
                connection.disconnect()
                return@withContext null
            }
            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val json = JSONObject(responseBody)
            val tagName = json.optString("tag_name", "")

            if (tagName.isEmpty()) {
                Log.w(TAG, "GitHub API response missing 'tag_name' field")
                return@withContext null
            }
            val version = normalizeTag(tagName)

            Log.d(TAG, "Latest version from GitHub: $version (tag: $tagName)")
            version
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check for updates: ${e.message}", e)
            null
        }
    }
}
