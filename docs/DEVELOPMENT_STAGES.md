# Development Stages

## Stage 1 — Training plan definition

The first step was to define a practical strength program based on common gym machines. The initial structure used two main workout days:

- Workout A
- Workout B

Each workout included exercises, sets, reps, rest time, and target muscles.

## Stage 2 — Dashboard UI concept

A dashboard layout was created with:

- workout tabs;
- exercise cards;
- progress ring;
- warm-up block;
- timer section;
- complete / clear controls;
- responsive layout.

The goal was to make the app comfortable on both mobile and desktop screens.

## Stage 3 — React web version

The React version was created using Vite. The first implementation included:

- workout data inside `src/App.jsx`;
- local exercise images;
- timers;
- progress saving with `localStorage`;
- responsive CSS.

## Stage 4 — Android version

A native Android version was created with Kotlin and Jetpack Compose. The Android version mirrors the React app logic:

- same workout structure;
- local drawable images;
- timers;
- saved progress with SharedPreferences;
- adaptive layout for phones and larger screens.

## Stage 5 — Outdoor gym equipment support

Workout C was added based on uploaded outdoor machine photos. This stage added exercises for outdoor equipment such as:

- chest press;
- chest fly / rear delt;
- shoulder press;
- low row;
- leg extension;
- preacher curl;
- dip station;
- abdominal bench.

## Stage 6 — Home workout without machines

Workout D was added for home training without machines. It included bodyweight exercises for keeping all major muscles active:

- squats;
- push-ups;
- glute bridge;
- lunges;
- calf raises;
- core exercises;
- basic back stability.

## Stage 7 — Instructional exercise images

Exercise images were improved to show how movements are performed. The target style became:

- clean indoor fitness background;
- two positions: **Start** and **Finish**;
- consistent athlete style;
- no app UI inside images;
- image matching the actual exercise.

## Stage 8 — Back and posture block

Workout E was added for back strength. Workout F was added for posture and mobility. Several images were corrected after review:

- Prone Cobra Hold;
- Reverse Snow Angels;
- Superman Pull;
- Prone Y Raise;
- Prone T Raise;
- Prone W Raise.

## Stage 9 — Legs, core, and recovery expansion

Workout G and Workout H were added to make the program more complete.

Workout G focuses on legs and core stability:

- Side-Lying Leg Raise;
- Clamshell;
- Single-Leg Glute Bridge;
- Wall Sit;
- Tibialis Raise;
- Hollow Body Hold;
- Heel Taps.

Workout H focuses on mobility and recovery:

- Child’s Pose;
- Thread the Needle;
- Hip Flexor Stretch;
- Hamstring Stretch;
- Chest Doorway Stretch;
- Shoulder CARs;
- Neck Side Stretch.

## Stage 10 — Documentation and packaging

Documentation was added to explain:

- project purpose;
- workout structure;
- development process;
- build instructions;
- image replacement rules;
- safety notes;
- future improvement ideas.

Final packages were prepared for:

- React web app;
- Android app;
- combined React + Android archive.

## Future development ideas

Possible next stages:

1. Add language switcher: English / Ukrainian.
2. Add workout calendar.
3. Add weekly schedule presets.
4. Add export/import progress JSON.
5. Add exercise search.
6. Add difficulty levels.
7. Add animated exercise previews.
8. Add sound or vibration timer alerts on Android.
9. Add custom exercise editor.
10. Add PWA support for installing the React version on Android home screen.
