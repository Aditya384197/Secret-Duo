# Secret Duo

A private communication space designed for exactly two people.

Secret Duo is an Android-first project built with Kotlin and Jetpack Compose. Its visual direction is Midnight Luxury: deep midnight surfaces, restrained lavender and soft-pink accents, and a distinctive paired-orbit mark rather than a conventional chat-bubble logo.

## Product decisions

- Android 10 (API 29) and newer.
- Exactly two approved member accounts.
- Owner-controlled, one-time invite flow.
- Messages remain until a participant deletes them.
- Private one-to-one messaging, photo/video sharing, voice notes, Instagram Reel link previews, and audio calling.
- Firebase-backed services; WebRTC for audio calling.
- No secrets, API keys, service-account files, signing keys, or TURN credentials committed to this repository.

## Current status

Foundation scaffold only — this is not yet a finished messaging app.

The repository currently contains the Android project structure, Midnight Luxury visual foundation, app policy constants, unit tests, service-planning notes, and GitHub Actions CI. Authentication, real-time chat, media transfer, push notifications, and calls are planned phases and are not yet connected.

## Build

GitHub Actions uses JDK 17 and Gradle 8.14.8. It runs unit tests, Android lint and the debug APK build. A successful workflow uploads an artifact named Secret-Duo-debug containing the installable debug APK. The APK is a development build, not a signed production release.

## Required services

See docs/SERVICE_SETUP.md and docs/ARCHITECTURE.md. Firebase configuration belongs in the ignored local file app/google-services.json. Production credentials must be stored in protected secret stores, never in source code.
