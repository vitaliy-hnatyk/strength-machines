# Build and Run Guide

## React web app

### Requirements

- Node.js 18 or newer
- npm

### Install dependencies

```bash
npm install
```

### Run development server

```bash
npm run dev
```

Open the local URL shown in the terminal.

### Build production version

```bash
npm run build
```

Production files are generated in:

```text
dist/
```

### Preview production build

```bash
npm run preview
```

## Deploy options

The React version is a static web app after build. The `dist/` folder can be hosted on:

- GitHub Pages;
- Netlify;
- Vercel;
- Firebase Hosting;
- any static web server;
- local Nginx / Apache server.

## Android APK without Android Studio

Use the Android project folder, not the React folder.

### Requirements

- JDK 17 or newer
- Android SDK command line tools
- Gradle or Gradle wrapper

### Build debug APK

From the Android project root:

```bash
gradle :app:assembleDebug
```

The APK will be created in:

```text
app/build/outputs/apk/debug/app-debug.apk
```

If the project includes a Gradle wrapper, use:

```bash
./gradlew :app:assembleDebug
```

On Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```
