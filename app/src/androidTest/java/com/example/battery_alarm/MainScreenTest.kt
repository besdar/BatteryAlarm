package com.example.battery_alarm

import android.content.Context
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.battery_alarm.data.SettingsRepository
import com.example.battery_alarm.data.SharedPreferencesStorage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun settingsCanBeClosedWithSystemBack() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Battery Thresholds").assertIsDisplayed()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun monitoringStatusReflectsChangesFromService() {
        val prefs = compose.activity.getSharedPreferences(SharedPreferencesStorage.PREFS_NAME, Context.MODE_PRIVATE)
        try {
            compose.runOnIdle { prefs.edit().putBoolean(SettingsRepository.KEY_SERVICE_ENABLED, true).commit() }
            compose.onNodeWithText("Battery monitoring is ON").assertIsDisplayed()
            compose.runOnIdle { prefs.edit().putBoolean(SettingsRepository.KEY_SERVICE_ENABLED, false).commit() }
            compose.onNodeWithText("Battery monitoring is OFF").assertIsDisplayed()
        } finally {
            prefs.edit().putBoolean(SettingsRepository.KEY_SERVICE_ENABLED, false).commit()
        }
    }
    @Test
    fun monitoringCanBeEnabledAndDisabled() {
        if (Build.VERSION.SDK_INT >= 33) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
                "pm grant ${compose.activity.packageName} android.permission.POST_NOTIFICATIONS"
            ).close()
            compose.runOnIdle { compose.activity.recreate() }
        }
        compose.onNodeWithContentDescription("Enable battery monitoring").performClick()
        compose.onNodeWithText("Battery monitoring is ON").assertIsDisplayed()
        compose.onNodeWithContentDescription("Disable battery monitoring").performClick()
        compose.onNodeWithText("Battery monitoring is OFF").assertIsDisplayed()
    }
}
