# Android SDK availability audit (2026-12-25)

Upstream FlorisBoard `upstream/main` and JODO both configure min/target/compile SDK 26/37/37, Android Gradle Plugin 9.2.1, Gradle 9.7.1, and build-tools 36.0.0. No SDK values have been changed in JODO.

[Official Android 17 setup documentation](https://developer.android.com/about/versions/17/setup-sdk) describes `compileSdk = 37`, `targetSdk = 37`, and calls the currently listed SDK package **Android SDK Platform Cinnamon Bun** under **Android Cinnamon Bun Preview**. It also describes Build-Tools 37.x.x. On GitHub runner, `sdkmanager` reports `Failed to find package 'platforms;android-37'` on both stable and preview channels ([CI run](https://github.com/crossberry-in/Jodo/actions/runs/51812418764)). This does **not** prove API 37 is unavailable: the official guide uses a preview package label, and `sdkmanager` may publish it under a codename rather than the numeric ID.

Do not downgrade min/target/compile SDK blindly: Compose dependencies and upstream may require API 37. The next CI diagnostic lists matching available package identifiers, bounded to 12 lines. If `platforms;android-CinnamonBun` is offered, install it, then check whether AGP 9.2.1 accepts the installed preview platform with numeric `compileSdk = 37`. If not, coordinate a documented preview SDK configuration rather than silently changing target behavior. A successful Gradle build and installable APK remain unverified.

## Resolution attempt

The runner's `sdkmanager --list --channel=3` output in [run 51812727580](https://github.com/crossberry-in/Jodo/actions/runs/51812727580) lists `platforms;android-37.0` (revision 2) alongside 37.1 and 37.2. We now install the explicit 37.0 package, and select its minor API level 0 using AGP's `compileSdk { version = release(37) { minorApiLevel = 0 } }` DSL in every included Android module. Target SDK stays 37, min SDK stays 26, and AGP/Gradle versions stay unchanged. [AGP 9.2 release notes](https://developer.android.com/build/releases/agp-9-2-0-release-notes) specify max supported API 37.0, JDK 17 and minimum Gradle 9.4.1; upstream's AGP 9.2.1 and Gradle 9.7.1 satisfy those constraints. Validation is pending CI.
