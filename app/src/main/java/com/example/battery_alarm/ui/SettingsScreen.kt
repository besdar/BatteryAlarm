package com.example.battery_alarm.ui

import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.battery_alarm.R
import com.example.battery_alarm.data.SettingsRepository
import com.example.battery_alarm.data.SharedPreferencesStorage
import com.example.battery_alarm.service.BatteryMonitorService
import com.example.battery_alarm.ui.theme.BatteryAlarmTheme
import kotlin.math.roundToInt

private const val THRESHOLD_STEP = 5

private const val INTERVAL_STEP_MINUTES = 5

private const val DURATION_STEP_SECONDS = 5

private fun snapToStep(value: Float, step: Int): Float {
    return (Math.round(value / step) * step).toFloat()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(SharedPreferencesStorage(context)) }
    val reloadMonitoringSettings = { BatteryMonitorService.reload(context) }
    var lowThreshold by remember { mutableFloatStateOf(repository.lowThreshold.toFloat()) }
    var highThreshold by remember { mutableFloatStateOf(repository.highThreshold.toFloat()) }
    var alertIntervalMinutes by remember {
        mutableFloatStateOf(repository.alertIntervalMinutes.toFloat())
    }
    var fullChargeIntervalMinutes by remember {
        mutableFloatStateOf(repository.fullChargeAlertIntervalMinutes.toFloat())
    }
    var alertDurationSeconds by remember {
        mutableFloatStateOf(repository.alertDurationSeconds.toFloat())
    }
    var isSoundEnabled by remember { mutableStateOf(repository.isSoundEnabled) }
    var isVibrationEnabled by remember { mutableStateOf(repository.isVibrationEnabled) }
    var alarmSoundUri by remember { mutableStateOf(repository.alarmSoundUri) }
    val defaultAlarmSoundName = stringResource(R.string.settings_alarm_sound_default)
    val alarmSoundPickerTitle = stringResource(R.string.settings_alarm_sound_title)
    val alarmSoundName = remember(alarmSoundUri, defaultAlarmSoundName) {
        val selectedAlarmSoundUri = alarmSoundUri
        if (selectedAlarmSoundUri != null) {
            try {
                val ringtone = RingtoneManager.getRingtone(context, selectedAlarmSoundUri.toUri())
                ringtone?.getTitle(context) ?: defaultAlarmSoundName
            } catch (e: Exception) {
                defaultAlarmSoundName
            }
        } else {
            defaultAlarmSoundName
        }
    }
    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result.data?.getParcelableExtra(
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                Uri::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        val uriString = uri?.toString()
        alarmSoundUri = uriString
        repository.alarmSoundUri = uriString
        reloadMonitoringSettings()
    }
    var showResetDialog by remember { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.settings_title))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            SectionHeader(text = stringResource(R.string.settings_section_thresholds))
            SettingsSliderItem(
                title = stringResource(R.string.settings_low_threshold_title),
                summary = stringResource(R.string.settings_low_threshold_summary, lowThreshold.roundToInt()),
                value = lowThreshold,
                valueRange = SettingsRepository.MIN_THRESHOLD.toFloat()..SettingsRepository.MAX_THRESHOLD.toFloat(),
                steps = (SettingsRepository.MAX_THRESHOLD - SettingsRepository.MIN_THRESHOLD) / THRESHOLD_STEP - 1,
                valueLabel = stringResource(R.string.unit_percent, lowThreshold.roundToInt()),
                contentDescription = stringResource(R.string.cd_low_threshold_slider),
                onValueChange = { newValue ->
                    val snapped = snapToStep(newValue, THRESHOLD_STEP)
                    lowThreshold = snapped
                    repository.lowThreshold = snapped.roundToInt()
                    reloadMonitoringSettings()
                }
            )
            SettingsSliderItem(
                title = stringResource(R.string.settings_high_threshold_title),
                summary = stringResource(R.string.settings_high_threshold_summary, highThreshold.roundToInt()),
                value = highThreshold,
                valueRange = SettingsRepository.MIN_THRESHOLD.toFloat()..SettingsRepository.MAX_THRESHOLD.toFloat(),
                steps = (SettingsRepository.MAX_THRESHOLD - SettingsRepository.MIN_THRESHOLD) / THRESHOLD_STEP - 1,
                valueLabel = stringResource(R.string.unit_percent, highThreshold.roundToInt()),
                contentDescription = stringResource(R.string.cd_high_threshold_slider),
                onValueChange = { newValue ->
                    val snapped = snapToStep(newValue, THRESHOLD_STEP)
                    highThreshold = snapped
                    repository.highThreshold = snapped.roundToInt()
                    reloadMonitoringSettings()
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SectionHeader(text = stringResource(R.string.settings_section_timing))
            SettingsSliderItem(
                title = stringResource(R.string.settings_alert_interval_title),
                summary = stringResource(
                    R.string.settings_alert_interval_summary,
                    alertIntervalMinutes.roundToInt()
                ),
                value = alertIntervalMinutes,
                valueRange = SettingsRepository.MIN_ALERT_INTERVAL_MINUTES.toFloat()..SettingsRepository.MAX_ALERT_INTERVAL_MINUTES.toFloat(),
                steps = (SettingsRepository.MAX_ALERT_INTERVAL_MINUTES - SettingsRepository.MIN_ALERT_INTERVAL_MINUTES) / INTERVAL_STEP_MINUTES - 1,
                valueLabel = stringResource(R.string.unit_minutes, alertIntervalMinutes.roundToInt()),
                contentDescription = stringResource(R.string.cd_alert_interval_slider),
                onValueChange = { newValue ->
                    val snapped = snapToStep(newValue, INTERVAL_STEP_MINUTES)
                    alertIntervalMinutes = snapped
                    repository.alertIntervalMinutes = snapped.roundToInt()
                    reloadMonitoringSettings()
                }
            )
            SettingsSliderItem(
                title = stringResource(R.string.settings_full_charge_interval_title),
                summary = stringResource(
                    R.string.settings_full_charge_interval_summary,
                    fullChargeIntervalMinutes.roundToInt()
                ),
                value = fullChargeIntervalMinutes,
                valueRange = SettingsRepository.MIN_FULL_CHARGE_INTERVAL_MINUTES.toFloat()..SettingsRepository.MAX_FULL_CHARGE_INTERVAL_MINUTES.toFloat(),
                steps = (SettingsRepository.MAX_FULL_CHARGE_INTERVAL_MINUTES - SettingsRepository.MIN_FULL_CHARGE_INTERVAL_MINUTES) / INTERVAL_STEP_MINUTES - 1,
                valueLabel = stringResource(R.string.unit_minutes, fullChargeIntervalMinutes.roundToInt()),
                contentDescription = stringResource(R.string.cd_full_charge_interval_slider),
                onValueChange = { newValue ->
                    val snapped = snapToStep(newValue, INTERVAL_STEP_MINUTES)
                    fullChargeIntervalMinutes = snapped
                    repository.fullChargeAlertIntervalMinutes = snapped.roundToInt()
                    reloadMonitoringSettings()
                }
            )
            SettingsSliderItem(
                title = stringResource(R.string.settings_alert_duration_title),
                summary = pluralStringResource(
                    R.plurals.settings_alert_duration_summary,
                    alertDurationSeconds.roundToInt(),
                    alertDurationSeconds.roundToInt()
                ),
                value = alertDurationSeconds,
                valueRange = SettingsRepository.MIN_ALERT_DURATION_SECONDS.toFloat()..SettingsRepository.MAX_ALERT_DURATION_SECONDS.toFloat(),
                steps = (SettingsRepository.MAX_ALERT_DURATION_SECONDS - SettingsRepository.MIN_ALERT_DURATION_SECONDS) / DURATION_STEP_SECONDS - 1,
                valueLabel = pluralStringResource(
                    R.plurals.unit_seconds,
                    alertDurationSeconds.roundToInt(),
                    alertDurationSeconds.roundToInt()
                ),
                contentDescription = stringResource(R.string.cd_alert_duration_slider),
                onValueChange = { newValue ->
                    val snapped = snapToStep(newValue, DURATION_STEP_SECONDS)
                    alertDurationSeconds = snapped
                    repository.alertDurationSeconds = snapped.roundToInt()
                    reloadMonitoringSettings()
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SectionHeader(text = stringResource(R.string.settings_section_alerts))
            SettingsToggleItem(
                title = stringResource(R.string.settings_sound_title),
                summary = if (isSoundEnabled) {
                    stringResource(R.string.settings_sound_summary_on)
                } else {
                    stringResource(R.string.settings_sound_summary_off)
                },
                checked = isSoundEnabled,
                onCheckedChange = { newValue ->
                    isSoundEnabled = newValue
                    repository.isSoundEnabled = newValue
                    reloadMonitoringSettings()
                }
            )
            SettingsClickableItem(
                title = alarmSoundPickerTitle,
                summary = stringResource(R.string.settings_alarm_sound_summary, alarmSoundName),
                onClick = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                        putExtra(
                            RingtoneManager.EXTRA_RINGTONE_TITLE,
                            alarmSoundPickerTitle
                        )
                        putExtra(
                            RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                            alarmSoundUri?.toUri()
                        )
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(
                            RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
                            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        )
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                    }
                    ringtonePickerLauncher.launch(intent)
                }
            )
            SettingsToggleItem(
                title = stringResource(R.string.settings_vibration_title),
                summary = if (isVibrationEnabled) {
                    stringResource(R.string.settings_vibration_summary_on)
                } else {
                    stringResource(R.string.settings_vibration_summary_off)
                },
                checked = isVibrationEnabled,
                onCheckedChange = { newValue ->
                    isVibrationEnabled = newValue
                    repository.isVibrationEnabled = newValue
                    reloadMonitoringSettings()
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.settings_reset_defaults))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            title = {
                Text(text = stringResource(R.string.settings_reset_defaults))
            },
            text = {
                Text(text = stringResource(R.string.settings_reset_confirmation))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.resetToDefaults()
                        reloadMonitoringSettings()
                        lowThreshold = SettingsRepository.DEFAULT_LOW_THRESHOLD.toFloat()
                        highThreshold = SettingsRepository.DEFAULT_HIGH_THRESHOLD.toFloat()
                        alertIntervalMinutes =
                            SettingsRepository.DEFAULT_ALERT_INTERVAL_MINUTES.toFloat()
                        fullChargeIntervalMinutes =
                            SettingsRepository.DEFAULT_FULL_CHARGE_INTERVAL_MINUTES.toFloat()
                        alertDurationSeconds =
                            SettingsRepository.DEFAULT_ALERT_DURATION_SECONDS.toFloat()
                        isSoundEnabled = SettingsRepository.DEFAULT_SOUND_ENABLED
                        isVibrationEnabled = SettingsRepository.DEFAULT_VIBRATION_ENABLED
                        alarmSoundUri = SettingsRepository.DEFAULT_ALARM_SOUND_URI
                        showResetDialog = false
                    }
                ) {
                    Text(text = stringResource(R.string.settings_reset_confirm_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = stringResource(R.string.settings_reset_cancel_button))
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsSliderItem(
    title: String,
    summary: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueLabel: String,
    contentDescription: String,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { this.contentDescription = contentDescription }
        )
    }
}

@Composable
private fun SettingsClickableItem(
    title: String,
    summary: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    BatteryAlarmTheme {
        SettingsScreen(onNavigateBack = {})
    }
}
