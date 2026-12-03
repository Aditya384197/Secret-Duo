# Secret Duo

A private Android communication app designed for exactly two invited people.

## Product decisions

- Android 10+ (API 29+) using Kotlin and Jetpack Compose.
- Exactly two approved member accounts.
- Owner-controlled, one-time invite flow.
- Messages never expire automatically.
- Firebase Authentication, Cloud Firestore, Cloud Storage, Cloud Functions and Firebase Messaging.
- WebRTC audio calls are planned for a later phase.
- Midnight Luxury visual identity; abstract paired-orbit mark, not a chat-bubble logo.

## Current working scope

The app is a native Android application, not a WebView or HTML wrapper. When a Firebase project is configured, this phase supports email/password account creation and sign-in, owner invite creation, partner invite redemption, and live text messaging. Without `app/google-services.json`, it shows a clear backend setup screen rather than pretending the service is connected.

## Build

GitHub Actions uses JDK 17 and Gradle 8.14.8. It runs unit tests, Android lint and the debug APK build. A successful workflow uploads a development APK artifact named `Secret-Duo-debug`. It is not a signed production release.

## Backend setup

Follow [docs/SERVICE_SETUP.md](docs/SERVICE_SETUP.md). Firebase configuration and service-account credentials must never be committed.
