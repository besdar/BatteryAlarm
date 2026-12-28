<div align="center">

# Battery Alarm

**Know when it's time to charge—or unplug.**

Battery Alarm is an Android app that monitors your battery and alerts you at the levels you choose.

[Download](https://github.com/besdar/BatteryAlarm/releases) · [Report an issue](https://github.com/besdar/BatteryAlarm/issues) · [Build from source](#build-from-source)

<br>

<img src="docs/screenshots/main.png" alt="Battery Alarm main screen with monitoring enabled" width="245"> &nbsp;&nbsp; <img src="docs/screenshots/settings.png" alt="Settings for battery thresholds and alert timing" width="245">

<sub>Monitoring and settings screens, shown on Android 17.</sub>

</div>

## Features

- **Low and high battery alerts** — choose when to be notified while discharging or charging.
- **Alerts that fit your routine** — set the minimum interval, full-charge reminder interval, and alert duration.
- **Sound and vibration** — turn each on or off and choose an alarm sound.
- **Background monitoring** — keep monitoring with a foreground service and its persistent notification. Stop it from the app or notification.
- **Reboot recovery** — monitoring is restarted after reboot when it was enabled.
- **Update checks** — the app periodically checks GitHub Releases for a newer version.

## Get started

Battery Alarm requires **Android 9 or later**.

1. Download an APK from [Releases](https://github.com/besdar/BatteryAlarm/releases), or [build one yourself](#build-from-source), and install it on your device.
2. Open the app and tap the power button to start monitoring. On Android 13 and later, allow notifications when prompted, then tap the button again.
3. Open **Settings** to adjust your thresholds and alerts. The notification remains visible while monitoring is active.

The default low and high thresholds are **20%** and **80%**. Alerts last **15 seconds**, with a **10-minute** minimum interval and a **30-minute** full-charge reminder. You can change these values in Settings.

## Permissions and network access

Battery Alarm uses notifications to show monitoring status and battery alerts, vibration for optional alerts, and the boot-completed event to resume monitoring. Notification permission is required to enable monitoring on Android 13 and later. Settings are stored on the device; internet access is used to check GitHub for app updates.

## Build from source

You'll need JDK 17 and Android SDK platform **37.2** with build tools **36.0.0**. Open the project in Android Studio or use the Gradle wrapper:

```sh
git clone https://github.com/besdar/BatteryAlarm.git
cd BatteryAlarm
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. Connect a device or start an emulator and run `./gradlew installDebug` to install it.

### Tests and checks

```sh
./gradlew testDebugUnitTest lint assembleRelease bundleRelease
./gradlew connectedDebugAndroidTest  # Requires a connected device or emulator
```

CI runs these checks and device tests on pull requests and pushes to `main`. Release builds are unsigned unless signing is configured.

### Preparing a release

Set `versionCode` and `versionName` in `app/build.gradle.kts` and create a matching tag, such as `v1.0`. Add these GitHub repository secrets:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded release keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Signing key alias |
| `ANDROID_KEY_PASSWORD` | Signing key password |

Run the **Draft Android release** workflow on the tag. It builds and verifies the signed APK and app bundle, then creates a draft GitHub release with SHA-256 checksums. Review and publish the draft when ready. Use the same application ID and signing key for updates to an existing installation.

## Contributing

Bug reports and pull requests are welcome. Please include steps to reproduce an issue, or describe the change and the checks you ran in a pull request.

## License

Battery Alarm is licensed under the [GNU General Public License v3.0](LICENSE).
