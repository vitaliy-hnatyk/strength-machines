# Strength Machines — Android app

A simple native Android app built with Kotlin and Jetpack Compose.

## What's included

- English UI.
- Workout A and Workout B tabs.
- A beginner machine-based strength plan for 3 days per week.
- A hero workout illustration on the main screen.
- Exercise cards with target sets, reps, set progress, and completion status.
- Countdown timers:
  - 7-minute warm-up timer.
  - Rest timers for machine exercises.
  - Exercise timer for the plank.
- Automatic completion:
  - For regular exercises, tap **Finish set + start rest timer** after each set. When the final rest timer finishes, the exercise is marked complete automatically.
  - For plank, start the exercise timer for each set. When the final plank timer finishes, the exercise is marked complete automatically.
- Manual checkbox completion is still available.
- Progress is saved with SharedPreferences.
- Reset button for the current workout.

## How to run

1. Unzip the project.
2. Open the `StrengthMachines` folder in Android Studio.
3. Let Android Studio run Gradle Sync.
4. Press Run ▶ and launch it on an Android phone or emulator.

## Versions

- Kotlin: 2.3.21
- Android Gradle Plugin: 9.2.1
- Compose BOM: 2026.05.00
- compileSdk / targetSdk: 36
- minSdk: 23

If Android Studio asks to install Android SDK Platform 36 or Gradle, accept the installation.

## Safety note

This is a beginner training tracker, not medical advice. Use comfortable weights, keep good form, and stop if you feel sharp pain. If you have injuries or medical restrictions, ask a qualified professional before training hard.
