# Development, build and release

## Toolchain

The repository is a native Android Gradle project.

- Android Gradle Plugin: 8.9.2
- Kotlin: 2.2.0
- KSP: 2.2.0-2.0.2
- Compile SDK: 36
- Minimum SDK: 23
- Target SDK: 35
- Java: 17
- CI Gradle: 8.11.1

## Build

From the repository root, with Android SDK 36 installed:

~~~bash
gradle --no-daemon :app:assembleDebug
~~~

Output:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

Debug APKs are for local testing. GitHub Releases contain an APK signed with the repository's production key.

## GitHub Actions

### Android APK release

Workflow: [android-release.yml](../.github/workflows/android-release.yml)

- Runs on pushes to main and manual dispatch.
- Uses JDK 17 and Gradle 8.11.1.
- Builds a minified release APK, verifies its signature, and publishes it as a GitHub Release. Unit and emulator tests are not release gates.
- Run tests manually with `gradle :app:testDebugUnitTest`, `gradle :app:lintRelease`, or `gradle :app:connectedDebugAndroidTest` with a connected Android device or emulator. Instrumentation tests check Android Auto's media service declaration and exercise Media3 browsing.
- Uses GitHub Actions secrets `WORLD_RADIO_KEYSTORE_BASE64`, `WORLD_RADIO_KEYSTORE_PASSWORD`, `WORLD_RADIO_KEY_ALIAS`, and `WORLD_RADIO_KEY_PASSWORD`. Keep an offline backup of the keystore and password; a new key cannot update an existing installation.

The release APK uses a different signing key from old debug APKs. Uninstall an old debug APK before installing the signed release; Android will reject an update across signing identities.

## Verification expectations

Country geometry is generated from [Natural Earth 50m Admin 0 countries](https://github.com/nvkelso/natural-earth-vector/blob/master/geojson/ne_50m_admin_0_countries.geojson), a public-domain dataset. To regenerate the compact offline asset, download that GeoJSON and run `node scripts/build-world-boundaries.cjs input.geojson app/src/main/assets/world_countries.json`.

A successful Gradle build verifies compilation and packaging only. It does not verify live station availability, device audio routing, FM tuner support, OnlineRadioFM page playback or lock-screen behavior on physical hardware.

For physical-device checks, verify:
1. App cold start and navigation.
2. Native stream playback, background playback, notification controls and reconnect.
3. OnlineRadioFM station opens inside the app and its own player can be operated.
4. Stop action stops the relevant player path.
5. FM capability status is consistent with the actual handset and firmware.

## Repository documentation

- [Architecture](ARCHITECTURE.md)
- [Known limitations and roadmap](KNOWN_LIMITATIONS.md)
