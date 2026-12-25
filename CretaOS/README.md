# CRETA OS
Android head unit launcher for the Hyundai Creta (2015-2020). Not affiliated with Hyundai or Mahindra.

## Status
Core features plus song details, status line, weather and location (Open-Meteo, non-commercial free tier), day mode and display options. Not yet compiled or device tested. No OBD-II or CAN data yet. App drawer with icons, search, favourites, hide, app info and uninstall.

## Screenshots
None yet.

## Features
- See Status. Settings are saved with SharedPreferences
- `Reading` type that marks vehicle values as live, simulated or unavailable

## Technology
Kotlin 2.5.0, Jetpack Compose (BOM 2026.11.01), AGP 9.5.3, Gradle 9.6.0.
MVVM, Flow and DataStore arrive with the features that need them.

## Modules
- `app`: entry point
- `ui`: `theme/`, `components/`, `screens/`
- `domain`: plain Kotlin business rules and tests
- `data`, `core`: storage and shared code
- `vehicle`, `media`, `navigation`, `settings`: feature modules (empty for now)

## Setup and build
Install the latest stable Android Studio, open this folder, let Gradle sync.
Debug APK: `./gradlew :app:assembleDebug` (Windows: `gradlew.bat`).
Output: `app/build/outputs/apk/debug/`.
Release APK: Android Studio > Build > Generate Signed App Bundle or APK. Never commit the keystore.

## Install
Copy the APK to a USB drive, open it on the head unit and allow installation from that source.

## Known limitations
minSdk 23 is provisional. No vehicle data. Units older than Android 6 cannot install it.

## Roadmap
Design system, dashboard, cockpit, media and navigation, settings, themes, launcher, compatibility, release.
