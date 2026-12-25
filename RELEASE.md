# JODO CI and signed release procedure

The included `:app` is the Android application module (`settings.gradle.kts`). The Android CI workflow builds `:app:assembleDebug` after `:app:testDebugUnitTest` on pushes to branches, PRs targeting main and manual dispatch. It uploads the APK and test results as a 14-day Actions artifact. The release workflow runs `:app:testReleaseUnitTest`, `:app:assembleRelease`, and `:app:bundleRelease`, verifies APK/AAB signatures, uploads diagnostics as a 30-day artifact, then creates a new GitHub Release containing the signed APK/AAB and SHA256SUMS.txt. It cannot publish if prior steps fail and refuses to overwrite a release with the same tag. Actions have read-only defaults; only the release job requests `contents: write`.

## Repository secrets

Set these in **Settings → Secrets and variables → Actions** on `crossberry-in/Jodo`:

- `JODO_KEYSTORE_BASE64`: base64 of the **existing permanent** JODO release keystore file, encoded as one line (for example `base64 -w0 release.jks`).
- `JODO_KEYSTORE_PASSWORD`: keystore password.
- `JODO_KEY_ALIAS`: signing key alias.
- `JODO_KEY_PASSWORD`: key password.

Generate and back up the initial keystore offline in a secure location; never commit it or place it in workflow variables/artifacts. Losing or replacing the signing identity prevents normal updates to installations signed by the old key. Prefer restricting secrets to a protected release environment and trusted maintainers; protect tags matching `v*` and require reviews on main. Be aware that a malicious workflow change on a release tag could access these secrets; review and protect workflows/tags. The workflow decodes the keystore into runner temporary storage and removes it after use. Never put credentials in PR logs or release notes.

## Release steps

1. Merge a tested change to main; increment `projectVersionCode` and set `projectVersionName` in `gradle.properties` to the intended numeric version (for example `1.0.0`). Do not reuse a version code already shipped.
2. Ensure the local build and device tests pass; inspect the changes to `.github/workflows` before tagging.
3. Tag the tested main commit: `git tag -a v1.0.0 -m 'JODO 1.0.0'` then `git push origin v1.0.0`. Alternatively use workflow dispatch with an **existing** `vX.Y.Z` tag; it checks out that tag and checks the project version.
4. Check Actions → JODO signed release. Only after GitHub confirms creation should the release be announced. Release notes include the commit and version code; SHA-256 hashes are provided with the binaries. Release artifact signing can be checked with `apksigner verify --print-certs jodo-v1.0.0.apk` and compared to the retained certificate fingerprint.

Expected Gradle outputs: `app/build/outputs/apk/debug/app-debug.apk`, `app/build/outputs/apk/release/app-release.apk`, `app/build/outputs/bundle/release/app-release.aab`. The release copies these to `jodo-vX.Y.Z.apk` and `jodo-vX.Y.Z.aab`. Gradle outputs are not stored in Git. Release builds without the four signing environment variables are not signed for distribution. The workflows do not perform device/instrumentation tests; these must be run separately before publication.

**Current verification:** local JDK/Android SDK are unavailable; no build, test, signing, or publishing success has been verified here.

## Current release audit (2026-12-25)

The release workflow has not been run: `projectVersionName=0.6.0-alpha02` does not match a numeric `vX.Y.Z` release tag. Signing variables are used only in the release Gradle configuration and the workflow checks for their presence before building. Whether GitHub Actions secrets are configured cannot be verified with the current GitHub integration (repository secret listing returns HTTP 403). There is no confirmed production signing fingerprint; this must be compared to the existing key before the first release. No signed APK, AAB, SHA-256 artifact, installation test or GitHub Release exists. CI failure diagnostics now report tool availability and annotate SDK/Rust setup failures; review full Actions logs for the underlying error, then retry (at most five focused repairs per failure cycle).

SDK package resolution is under validation: [CI run 51812727580](https://github.com/crossberry-in/Jodo/actions/runs/51812727580) identified `platforms;android-37.0` as the official published package ID. No release tag was pushed.

[Debug CI run 51819889964](https://github.com/crossberry-in/Jodo/actions/runs/51819889964) passed build, unit-test tasks and lint; this is **not** a signed release. The APK is an Actions artifact on that run, not a GitHub Release asset. Signing identity and release APK/AAB checks remain unverified until approved signing secrets and a matching tested version tag are available.

[Push run 51820933406](https://github.com/crossberry-in/Jodo/actions/runs/51820933406) confirms debug APK, tests, lint, package identity, APK signature verification and SHA-256 verification passed. The [PR #3](https://github.com/crossberry-in/Jodo/pull/3) debug check also passed. **No release workflow has run**; do not promote the debug APK to a production release. A tested numeric version tag, existing signing keystore/secrets, release unit tests/lint, and device testing are still required. No GitHub Release has been published.
