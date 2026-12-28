# Battery Alarm

Battery Alarm monitors battery levels and alerts you when your device reaches configurable low or high thresholds. Monitoring runs as a foreground service and resumes after a reboot when enabled. Android 13 and later require notification permission to enable monitoring.

## Build and test

Install JDK 17 and Android SDK platform 37.2, then use the Gradle wrapper:

```sh
./gradlew testDebugUnitTest lint assembleDebug assembleRelease
./gradlew connectedDebugAndroidTest # requires a connected device or emulator
```

The release build is minified and unsigned by default. Configure a signing key securely outside the repository before distribution. Keep the existing application ID and signing key for upgrades to an existing installation. Update `versionCode` and `versionName` for each release. The app checks GitHub Releases for newer dotted-numeric version tags.

## License

[GPL-3.0](LICENSE)

## Release automation

CI runs unit tests, lint, debug and release builds, and emulator tests. To prepare a draft GitHub release, set repository secrets `ANDROID_KEYSTORE_BASE64` (the base64-encoded keystore), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`. Set `versionCode` and `versionName`, create a matching tag such as `v1.0`, and run the **Draft Android release** workflow on that tag. It verifies the build and signatures, then creates a draft with the signed APK, app bundle, and SHA-256 checksums. Review and publish the draft on GitHub.
