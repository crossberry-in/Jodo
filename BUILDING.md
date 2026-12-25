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

## Audit status (2026-12-25)

Attempted `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --stacktrace` in this workspace; Gradle stopped immediately with `JAVA_HOME is not set and no 'java' command could be found in your PATH`. No compilation, tests, lint, package verification or device tests ran. The CI run [51811828011](https://github.com/crossberry-in/Jodo/actions/runs/51811828011) fails during Android SDK setup, before Gradle. Full runner logs cannot be retrieved from this sandbox (GitHub Actions log download redirects to a blocked external host); this prevents a root-cause fix of that failure without the log text. Do not interpret workflow static validation as build success.

CI diagnostics narrowed the blocking SDK failure: `sdkmanager` reports **Failed to find package 'platforms;android-37'** on both stable and preview channels ([run 51812418764](https://github.com/crossberry-in/Jodo/actions/runs/51812418764)). `sdkmanager --list --channel=3` on [run 51812727580](https://github.com/crossberry-in/Jodo/actions/runs/51812727580) identified the published package as `platforms;android-37.0`, not `platforms;android-37`. The build now explicitly requests 37.0 without changing min/target/compile API levels. New CI results are required before considering this fixed; no Gradle tests or lint had run before this adjustment.

## CI validation (2026-12-25)

[Push run 51819889964](https://github.com/crossberry-in/Jodo/actions/runs/51819889964) passed Android SDK setup, Rust setup, `:lib:kotlin:test`, `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:lintDebug`; it uploaded the `jodo-debug-51819889964` Actions artifact. Earlier lint failures (literal percentage strings, custom `{v}` plurals, Compose flow operator and intentional restricted EmojiCompat API) were corrected without removing tests. The follow-up workflow verifies the debug APK package/signature and generates a SHA-256 checksum; those additional checks must pass on a new run before claiming package verification. Device installation and IME behavior have not been tested.

[Push run 51820933406](https://github.com/crossberry-in/Jodo/actions/runs/51820933406) **passed** `:lib:kotlin:test`, `:app:testDebugUnitTest`, debug compilation, `:app:lintDebug`, APK signature verification, APK package identity check (`com.crossberry.jodo.debug`), and `sha256sum -c`. Download the `jodo-debug-51820933406` artifact from that Actions run (GitHub sign-in may be required); it contains `app-debug.apk` and `SHA256SUMS.txt`. This debug APK is installable for testing, not a signed production release. Device installation and real keyboard interaction remain untested.
