# Building JODO

Follow upstream Gradle project requirements: JDK 17+ compatible with AGP 9.2.1, Android SDK platforms/build tools for compile SDK 37, Rust/native build prerequisites and network access to Gradle/Maven dependency repositories. Do not change minSdk 26 or targetSdk 37 to work around a local tooling failure.

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

The debug APK is expected under `app/build/outputs/apk/debug/`. Release artifacts require proper signing for distribution; do not publish an unsigned build as a verified release. Test IME enable/selection, normal and sensitive fields, locale switching, theme changes, clipboard permissions/history and app upgrade on an Android device or emulator before shipping.

This workspace has no `java` executable or Android SDK, so these commands have **not** completed here. No APK/AAB or Android installation test is available yet.

Automated CI and signed releases: [RELEASE.md](RELEASE.md).
