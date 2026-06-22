# Project Description

## Project name

**Strength Machines Dashboard**

## Goal

The goal of the project is to provide a simple, visual workout program that can be used on a phone, tablet, desktop browser, and Android device. The app helps the user follow a structured strength and mobility plan with exercise images, timers, set tracking, and progress saving.

## Target user

The app is useful for a person who wants a practical training plan that combines:

- machine-based gym exercises;
- outdoor gym equipment exercises;
- home exercises without machines;
- back and posture strengthening;
- legs and core stability;
- recovery and mobility work.

## Core idea

The project started as a strength-machine workout plan and grew into a complete training dashboard. Each exercise card shows:

- exercise image;
- exercise name;
- sets and repetitions or timed duration;
- rest time;
- target muscles;
- short technique note;
- step-by-step **How to do it** instructions;
- progress controls.

## Technical overview

### React version

- Framework: React
- Build tool: Vite
- State: React state hooks
- Persistence: browser `localStorage`
- Images: local assets in `public/workouts/`
- Production output: `dist/`

### Android version

- Language: Kotlin
- UI: Jetpack Compose
- Persistence: SharedPreferences
- Images: local drawable resources
- Build output: APK through Gradle / Android SDK

## Main functionality

1. Select workout A–J.
2. Start warm-up timer.
3. Open exercise cards.
4. Follow exercise image and instructions.
5. Complete sets manually or with timers.
6. Track completed sets and workout progress.
7. Save progress locally.
8. Reset one workout or all progress.

## Design direction

The visual style is based on clean exercise cards, dark dashboard UI, green progress accents, and consistent instructional exercise images. Later stages focused on correcting exercise-specific images so that the picture matches the actual movement.


Additional update: Workout I adds balance, feet, and joint-control exercises. Workout J adds low-impact cardio and conditioning exercises.
