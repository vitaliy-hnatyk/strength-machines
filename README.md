# Strength Machines Android Dashboard

Native Android version of the **Strength Machines Dashboard** built with **Kotlin** and **Jetpack Compose**.

The app mirrors the React version and includes workouts A–H, exercise cards, local images, timers, automatic progress updates, and saved progress with SharedPreferences.

## Main features

- Native Android dashboard UI.
- Workout switcher for **A–H**.
- Local drawable exercise images.
- Warm-up timer.
- Rest timers.
- Timed exercise support for holds and stretches.
- Automatic set progress after timer completion.
- Manual complete / clear controls.
- Saved progress with SharedPreferences.
- Adaptive layout for phones and wider screens.

## Workout structure

| Workout | Focus |
|---|---|
| A | Gym strength |
| B | Gym strength |
| C | Outdoor machines |
| D | Home full body without machines |
| E | Back strength |
| F | Mobility & posture |
| G | Legs & core stability |
| H | Mobility & recovery |

## Project structure

```text
StrengthMachines/
├── app/
│   └── src/main/
│       ├── java/com/vitaliy/strengthmachines/MainActivity.kt
│       └── res/drawable-nodpi/        # Exercise images
├── docs/                              # Project documentation
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Build without Android Studio

### Requirements

- JDK 17 or newer
- Android SDK command line tools
- Gradle or Gradle wrapper

### Build debug APK

From this folder run:

```bash
gradle :app:assembleDebug
```

The debug APK will be created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

If the project has a Gradle wrapper, use:

```bash
./gradlew :app:assembleDebug
```

On Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Images

Android exercise images are stored in:

```text
app/src/main/res/drawable-nodpi/
```

Image filenames use Android resource naming rules:

```text
lowercase_letters_and_underscores.png
```

Example:

```text
e_prone_y_raise.png
g_side_lying_leg_raise.png
h_childs_pose.png
```

## Documentation

More documentation is available in:

```text
docs/PROJECT_DESCRIPTION.md
docs/DEVELOPMENT_STAGES.md
docs/BUILD_AND_RUN.md
docs/EXERCISE_PROGRAM.md
docs/SAFETY_NOTES.md
```
