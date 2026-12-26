# JODO Keyboard

JODO Keyboard by [Crossberry](https://crossberry.vercel.app) is an independent Android keyboard application built upon the [FlorisBoard](https://github.com/florisboard/florisboard) open-source foundation. It retains the upstream InputMethodService, Compose settings, extension and theme architecture. Licensed under Apache License 2.0; see [LICENSE](LICENSE), [attribution](ATTRIBUTION.md) and upstream copyright headers.

**Status:** early fork, not a production release. The installed application ID is `com.crossberry.jodo`. The source namespace remains `dev.patrickgold.florisboard` for compatibility. Launcher name, initial icon/splash artwork, English onboarding/notifications and repository links have been adapted. A debug APK was built and verified in [GitHub Actions run 51820933406](https://github.com/crossberry-in/Jodo/actions/runs/51820933406); device installation and release signing remain unverified. Existing features should not be confused with newly implemented or tested JODO features.

See [experimental browser limitations](BROWSER.md), [brand assets](BRANDING.md), [architecture](ARCHITECTURE.md), [build instructions](BUILDING.md), [privacy](PRIVACY.md), [roadmap](ROADMAP-JODO.md) and [changelog](CHANGELOG.md) and [CI/release instructions](RELEASE.md). Upstream's documentation is available at https://github.com/florisboard/florisboard.

## Install (after a successful local build)

Build with `./gradlew :app:assembleDebug`, then install `app/build/outputs/apk/debug/app-debug.apk` via `adb install -r`. Open JODO Keyboard, follow onboarding to enable the input method in Android settings and select it as the current keyboard. The debug APK is available as an Actions artifact, not committed to this repository. Because the application ID differs from upstream, it installs alongside FlorisBoard; an upstream installation's data is not automatically imported.
