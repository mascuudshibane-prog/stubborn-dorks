# ZAFARI TV

ZAFARI TV is a native Android football streaming app built with Kotlin and Jetpack Compose.

## Features

- Google Sign-In
- Cloud Firestore-backed profiles and favorites
- Live matches and competition screens
- HLS and MP4 playback with Media3 ExoPlayer
- Administrator dashboard and audit logs

## Build

Prerequisites:

- Android Studio or Android SDK
- JDK 17
- Gradle 9.3.1

```powershell
gradle --no-daemon :app:assembleDebug
gradle --no-daemon :app:testDebugUnitTest
```

The debug APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds the app automatically on pushes and pull requests to `main`, and uploads the APK as a workflow artifact.

## Firebase setup

The checked-in `app/google-services.json` is an Android Firebase client configuration for application ID `com.aistudio.zafaritv.qzfmwx`. Firebase Authentication and Firestore must be enabled in the linked Firebase project. Google Sign-In must include the Android SHA certificate for this application package.

See [README_SETUP.md](README_SETUP.md) for architecture, content setup, and deployment details.
