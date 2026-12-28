package com.example.battery_alarm.update

object VersionComparator {
    fun isNewerVersion(currentVersion: String, latestVersion: String): Boolean {
        fun parse(version: String): List<Int>? {
            val parts = version.split(".")
            if (parts.any { it.isEmpty() || it.any { char -> char !in '0'..'9' } }) return null
            return parts.map { it.toIntOrNull() ?: return null }
        }

        val current = parse(currentVersion) ?: return false
        val latest = parse(latestVersion) ?: return false
        for (i in 0 until maxOf(current.size, latest.size)) {
            val comparison = (latest.getOrNull(i) ?: 0).compareTo(current.getOrNull(i) ?: 0)
            if (comparison != 0) return comparison > 0
        }
        return false
    }
}
