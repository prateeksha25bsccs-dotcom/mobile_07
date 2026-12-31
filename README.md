# Strength Spotter

Strength Spotter is a native Android application built with Kotlin, Jetpack Compose, Gradle and Room. It helps users discover VIA character strengths and apply positive psychology to study, work, habits and personal goals.

## Features

- Animated splash and onboarding
- User registration, login, password reset and session handling
- User profile and account management
- All 24 VIA character strengths across six categories
- Interactive strength assessment, scoring, ranking and assessment history
- Individual strength detail screens
- Daily motivation and strength activities
- Study and workplace development modules
- Personal goals and strength-based habit tracking
- Weekly reflection
- Weekly and monthly progress reports with text export
- Local notifications and reminder preferences
- Favorites, search, category filters and sorting
- Light and dark themes
- Local Room database foundation and PBKDF2 password hashing

## Requirements

- Android Studio with Android SDK 35
- JDK 17
- Android device or emulator running Android 7.0 (API 24) or newer

## Setup

1. Open the repository in Android Studio.
2. Select JDK 17.
3. Install Android SDK Platform 35.
4. Synchronize Gradle.
5. Run the `app` configuration.

Command-line build:

```powershell
.\gradlew.bat assembleDebug
```

Release build:

```powershell
$env:STRENGTHSPOTTER_KEYSTORE = "C:\path\to\release.jks"
$env:STRENGTHSPOTTER_STORE_PASSWORD = "<store-password>"
$env:STRENGTHSPOTTER_KEY_ALIAS = "<key-alias>"
$env:STRENGTHSPOTTER_KEY_PASSWORD = "<key-password>"
.\gradlew.bat assembleRelease
```

## APK

Build outputs are available in:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`
- Prepared distribution copies: `apk/`

The application ID is `com.strengthspotter.app`.
