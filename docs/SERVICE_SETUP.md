# Firebase service setup

The Android package is `com.aditya.secretduo`; minimum Android version is Android 10 (API 29).

## Create and configure Firebase

1. Create a dedicated Firebase project and register the Android app with the exact package above.
2. Download `google-services.json` and place it at `app/google-services.json`. It is ignored by Git.
3. Enable Email/Password in Firebase Authentication.
4. Create Cloud Firestore and Cloud Storage in the same nearby region. The backend currently uses `asia-south1` (Mumbai); choose the Firestore location carefully because it cannot be changed after creation.
5. Install Firebase CLI and run `firebase login`, then `firebase use --add` to select the project.
6. From the repository root, run `cd functions && npm install && npm run build`, then return to root and run `firebase deploy --only functions,firestore:rules,storage`.
7. Create your owner account once in the app. In Firebase Console → Authentication, copy that account's UID.
8. Download a service-account key only to a protected local machine. Set `GOOGLE_APPLICATION_CREDENTIALS` to its path and run from `functions`: `npm run bootstrap:owner -- YOUR_AUTH_UID`. This sets the owner claim and first membership record. Never upload the key.
9. Sign out and sign in again on the owner phone. The owner can now create a single-use invite. The partner creates an account and redeems that code.

## What is implemented in this phase

- Firebase Email/Password account creation and sign-in.
- Owner-only, high-entropy, one-use invite codes (24-hour expiry); only a SHA-256 hash is stored.
- Server-side transactional membership cap of two accounts.
- Firestore-backed live text messages and rules that restrict access to the two members.
- Storage rules for future member-only image/video/audio uploads.

## Required Firebase settings

- Authentication → Email/Password: enabled.
- Firestore and Storage: deployed rules from this repository; do not use test mode.
- Functions: deploy to `asia-south1`.
- For a first development test, use Firebase Emulator Suite before production deployment.

## Security and privacy

This version uses standard Firebase transport/storage security and access rules; it is **not end-to-end encrypted**. Firebase project operators with privileged administrative access can access server-side data. Do not describe it as E2EE. The invite token is shown once to the owner and stored only as a hash. Never share Firebase Admin service-account keys, TURN secrets, or release signing credentials in chat or Git.

## Still to be integrated

Media upload UI, profile editing, camera/gallery picker, voice-note recording/playback, FCM notification service, Reel preview metadata, WebRTC audio calls and TURN credential issuance are later implementation phases. Their rules and service planning are in place, but they are not yet working features.
