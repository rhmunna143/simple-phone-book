# Simple Phone Book Android

This is an Android version of the phone book app.

## Stack

- Kotlin
- Jetpack Compose UI
- Room (SQLite local database)

## Features

- Login screen (root / root)
- Contact list
- Add contact
- Update selected contact
- Delete selected contact
- Search by first name, last name, location, or phone

## Open in Android Studio

1. Open Android Studio.
2. Choose Open.
3. Select this folder:

   android-app

4. Let Gradle sync finish.

## Run on Emulator or Device

1. Start an Android emulator (API 24+) or connect a physical device.
2. In Android Studio, select app configuration.
3. Click Run.

## Build From Terminal (Optional)

If you have Gradle available, from android-app folder run:

- gradle assembleDebug

APK output path:

- app/build/outputs/apk/debug/app-debug.apk

## Notes

- This Android app uses local Room database (offline-first).
- It does not connect directly to MySQL.
- If you want cloud sync with MySQL, create a backend API and connect Android app to that API.
