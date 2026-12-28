package com.example.battery_alarm.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.battery_alarm.R
import com.example.battery_alarm.data.SettingsRepository
import com.example.battery_alarm.data.SharedPreferencesStorage
import com.example.battery_alarm.service.BatteryMonitorService
import com.example.battery_alarm.ui.theme.BatteryAlarmTheme

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    hasNotificationPermission: Boolean = true,
    showNotificationPermissionRetry: Boolean = false,
    onRequestNotificationPermission: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(SharedPreferencesStorage(context)) }

    var isServiceEnabled by rememberSaveable {
        mutableStateOf(repository.isServiceEnabled)
    }
    DisposableEffect(context, repository) {
        val preferences = context.getSharedPreferences(SharedPreferencesStorage.PREFS_NAME, Context.MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == SettingsRepository.KEY_SERVICE_ENABLED) {
                isServiceEnabled = repository.isServiceEnabled
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        isServiceEnabled = repository.isServiceEnabled
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val targetContainerColor = if (isServiceEnabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val targetContentColor = if (isServiceEnabled) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val containerColor by animateColorAsState(targetValue = targetContainerColor, label = "fabContainerColor")
    val contentColor by animateColorAsState(targetValue = targetContentColor, label = "fabContentColor")
    val scale by animateFloatAsState(targetValue = if (isServiceEnabled) 1.05f else 1f, label = "fabScale")

    Box(modifier = modifier.fillMaxSize()) {
        IconButton(
            onClick = onNavigateToSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        FloatingActionButton(
            onClick = {
                val newState = !isServiceEnabled
                if (newState && !hasNotificationPermission) {
                    onRequestNotificationPermission()
                    return@FloatingActionButton
                }
                
                isServiceEnabled = newState
                repository.isServiceEnabled = newState
                if (newState) {
                    BatteryMonitorService.start(context)
                } else {
                    BatteryMonitorService.stop(context)
                }
            },
            modifier = Modifier
                .align(Alignment.Center)
                .size(120.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale),
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = if (isServiceEnabled) 8.dp else 6.dp,
                pressedElevation = 12.dp
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = if (isServiceEnabled) {
                    stringResource(R.string.cd_disable_monitoring)
                } else {
                    stringResource(R.string.cd_enable_monitoring)
                },
                modifier = Modifier.size(48.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.battery_monitoring_status,
                    stringResource(if (isServiceEnabled) R.string.on_label else R.string.off_label)
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (showNotificationPermissionRetry && !hasNotificationPermission) {
                Text(
                    text = stringResource(R.string.notification_permission_required),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = onRequestNotificationPermission) {
                    Text(stringResource(R.string.notification_permission_retry))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    BatteryAlarmTheme {
        Scaffold { inner ->
            MainScreen(Modifier.padding(inner))
        }
    }
}
