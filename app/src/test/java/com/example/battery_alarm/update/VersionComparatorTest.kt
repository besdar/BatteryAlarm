package com.example.battery_alarm.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun `GitHub tag with lowercase v is normalized`() {
        assertEquals("1.2.3", GitHubUpdateChecker.normalizeTag("v1.2.3"))
    }

    @Test
    fun `GitHub tag with uppercase V is normalized`() {
        assertEquals("1.2.3", GitHubUpdateChecker.normalizeTag("V1.2.3"))
    }

    @Test
    fun `GitHub tag without a prefix is preserved`() {
        assertEquals("1.2.3", GitHubUpdateChecker.normalizeTag("1.2.3"))
    }

    @Test
    fun `GitHub endpoints target the BatteryAlarm repository`() {
        assertEquals(
            "https://api.github.com/repos/besdar/BatteryAlarm/releases/latest",
            GitHubUpdateChecker.GITHUB_LATEST_RELEASE_URL
        )
        assertEquals(
            "https://github.com/besdar/BatteryAlarm/releases/latest",
            GitHubUpdateChecker.GITHUB_LATEST_RELEASE_PAGE_URL
        )
    }

    @Test
    fun `newer minor version returns true`() {
        assertTrue(VersionComparator.isNewerVersion("1.0", "1.1"))
    }

    @Test
    fun `newer major version returns true`() {
        assertTrue(VersionComparator.isNewerVersion("1.0", "2.0"))
    }

    @Test
    fun `same version returns false`() {
        assertFalse(VersionComparator.isNewerVersion("1.0", "1.0"))
    }

    @Test
    fun `older latest version returns false`() {
        assertFalse(VersionComparator.isNewerVersion("2.0", "1.9"))
    }

    @Test
    fun `patch version newer than no-patch version returns true`() {
        assertTrue(VersionComparator.isNewerVersion("1.0", "1.0.1"))
    }

    @Test
    fun `version with trailing zero equals shorter version`() {
        assertFalse(VersionComparator.isNewerVersion("1.0", "1.0.0"))
    }

    @Test
    fun `longer current version with zero patch equals shorter latest`() {
        assertFalse(VersionComparator.isNewerVersion("1.0.0", "1.0"))
    }

    @Test
    fun `newer patch version returns true`() {
        assertTrue(VersionComparator.isNewerVersion("1.2.3", "1.2.4"))
    }

    @Test
    fun `higher major beats higher minor and patch`() {
        assertFalse(VersionComparator.isNewerVersion("2.0.0", "1.9.9"))
    }

    @Test
    fun `single segment newer returns true`() {
        assertTrue(VersionComparator.isNewerVersion("1", "2"))
    }

    @Test
    fun `single segment same returns false`() {
        assertFalse(VersionComparator.isNewerVersion("1", "1"))
    }

    @Test
    fun `non-numeric segment is rejected`() {
        assertFalse(VersionComparator.isNewerVersion("1.beta", "1.1"))
    }

    @Test
    fun `both non-numeric segments returns false`() {
        assertFalse(VersionComparator.isNewerVersion("alpha", "beta"))
    }

    @Test
    fun `large version numbers compare correctly`() {
        assertTrue(VersionComparator.isNewerVersion("1.0.999", "1.1.0"))
    }

    @Test
    fun `empty strings returns false`() {
        assertFalse(VersionComparator.isNewerVersion("", ""))
    }

    @Test
    fun `empty current vs valid latest returns false`() {
        assertFalse(VersionComparator.isNewerVersion("", "1.0"))
    }
    @Test
    fun `invalid segments anywhere reject update`() {
        listOf("2.beta", "2.", ".2", "2.-1", "2.2147483648").forEach {
            assertFalse(VersionComparator.isNewerVersion("1.0", it))
            assertFalse(VersionComparator.isNewerVersion(it, "3.0"))
        }
    }
}
