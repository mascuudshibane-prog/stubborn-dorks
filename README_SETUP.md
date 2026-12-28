# ZAFARI TV — Setup, Architecture & Deployment Guide

## Overview
ZAFARI TV is a native Android football streaming application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Media3 ExoPlayer (HLS `.m3u8` & MP4)**, **Firebase Authentication (Google Sign-In via Jetpack Credential Manager)**, and **Cloud Firestore**.

## Firestore Collections
- `users/{userId}` — User profile, notification preferences, favorite IDs, account status (`ACTIVE`/`SUSPENDED`). Never stores passwords or tokens.
- `admins/{adminUid}` — Trusted server-side RBAC lookup collection.
- `teams/{teamId}` — Football clubs & national teams (colors, city, stadium, logo HTTPS URL).
- `competitions/{competitionId}` — Somali football competition categories.
- `matches/{matchId}` — Scheduled, live, finished, and postponed fixtures with live score & timer metadata.
- `streams/{matchId}` — Authorized HTTPS HLS/MP4 streaming URLs linked 1:1 with match documents.
- `notifications/{notificationId}` — In-app broadcasts and match alerts.
- `favorites/{favoriteId}` — User-scoped bookmarked teams, competitions, and matches.
- `admin_settings/{settingId}` — Non-secret external API endpoint placeholders (keys stay in server secrets).
- `audit_logs/{logId}` — Append-only administrator action trail.

## Authentication & Admin Access
- Users authenticate securely via **Google Sign-In** (Jetpack Credential Manager).
- The platform's provisioned backend configures Google Sign-In and Cloud Firestore Enterprise Edition.
- Admin access is enforced server-side in `firestore.rules` (checking verified bootstrap admin email with `email_verified == true` or an entry in `/admins/{uid}`), never via hardcoded passwords in app source code.
- Open **Profile → Admin Studio** to verify your role and manage competitions, teams, matches, live scores, stream URLs, notifications, user statuses, and API settings.

## First-Time Content Setup
1. Sign in as an administrator and open **Admin Studio**.
2. Tap **Initialize 9 Somali Competitions** to populate:
   - Somali Premier League
   - Mogadishu District Football
   - Mogadishu Regional Competitions
   - Somali National League
   - Somali Cup
   - Regional Football Competitions
   - National Team Matches
   - Friendly Matches
   - Other Somali Football Competitions
3. Add clubs under **Leagues & Teams**, then schedule fixtures under **Matches & Live**.
4. Tap **Set Stream URL** on any match to attach an authorized `https://` HLS (`.m3u8`) or MP4 stream.

## Optional Firebase Console Extensions
The following services can be enabled manually in the Firebase Console if needed later:
- **Email/Password Authentication** (for standalone password accounts alongside Google Sign-In)
- **Firebase Storage** (for direct binary uploads of team logos, banners, and user avatars)
- **Firebase Cloud Messaging (FCM)** (for remote push notifications)

## Security Rules Testing
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

## Build Verification
```bash
./gradlew :app:compileDebugKotlin
```


## Automated Android Build
GitHub Actions runs the Android debug build on pushes to `main`, pull requests, and manual dispatches. Download `ZAFARI-TV-debug-apk` from the successful workflow run's Artifacts section.

The project uses Google Sign-In. The administrator must sign in with the verified Google account `zafaritvadmin@gmail.com`. No password is stored in the repository or APK. The account must be enabled for Google Sign-In in the linked Firebase Authentication project.

## Firebase project configuration
`app/google-services.json` contains the Android Firebase client configuration. Its Android package must match `applicationId` in `app/build.gradle.kts`. The checked-in configuration includes a client for the current application ID.
