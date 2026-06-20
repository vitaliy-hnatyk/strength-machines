# Strength Machines Android Dashboard

Native Android version of the Strength Machines program built with Kotlin and Jetpack Compose.

## What is included

- Workout A / Workout B switcher
- Dashboard-style responsive layout
- Sidebar on wide screens / compact header on phones
- Exercise cards with local workout images
- Warm-up timer
- Rest timers and plank timer
- Automatic set updates and exercise completion
- Manual complete / clear controls
- Saved progress with SharedPreferences

## Build without Android Studio

Install JDK 17+, Android SDK command line tools, and Gradle. Then from this folder run:

```bash
gradle :app:assembleDebug
```

The debug APK will be created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Notes

This project uses Jetpack Compose. The dashboard look from the web app is possible on Android with Compose cards, lazy grids, local drawable images, timers, and adaptive layouts.


Update: Workout C was added with outdoor-machine exercises based on uploaded gym equipment photos.
