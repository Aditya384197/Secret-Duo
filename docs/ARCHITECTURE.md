# Secret Duo — Architecture and delivery plan

## Product constraints

- Android 10+ (minSdk 29); compile and target API 36 for current Android behavior and distribution requirements.
- One-to-one conversation only; no groups, public discovery or user directory.
- Membership cap: two Firebase Authentication UIDs, enforced by trusted backend code and database/storage rules—not by a client-side constant.
- Owner creates a short-lived, single-use invite for the second member.
- Messages remain until a participant deletes a message.
- Midnight Luxury visual system; the logo is an abstract paired-orbit mark, not a speech bubble.

## Proposed application layers

1. Presentation: Jetpack Compose screens, design tokens, UI state and navigation.
2. Domain: message, profile, invite and call models; use cases and validation.
3. Data: repository interfaces with Firebase-backed implementations; local cache where appropriate.
4. Platform: Android photo picker/camera, microphone, audio focus, notifications and lifecycle integration.
5. Backend: Firebase Authentication, Cloud Firestore, Cloud Storage, FCM and callable Cloud Functions.
6. Calling: WebRTC peer connection, authenticated signaling, STUN/TURN relay. TURN credentials are short-lived and issued by a trusted backend.

The current commit establishes the presentation foundation and build pipeline. Firebase SDKs are intentionally not wired until a Firebase project and package registration are ready, so the app can build without private project configuration.

## Planned phases and exit checks

### Phase 1 — Project foundation
- Native Android project, theme, launcher identity and CI.
- Minimum API / target API compatibility.
- Unit tests, lint and debug APK artifact.
- Exit: CI green; APK installs and launches on Android 10 and a newer Android device.

### Phase 2 — Identity and two-member pairing
- Firebase Auth sign-in.
- Owner bootstrap and one-time invite code.
- Callable Cloud Functions enforce maximum two UIDs.
- Database and Storage rules deny all non-members.
- Exit: owner and invited account work; a third account is denied in emulator/security tests.

### Phase 3 — Messaging and media
- Realtime text messages, delivery/read state, replies, reactions and deletion.
- Photo/video uploads with progress, retry and thumbnail generation.
- Voice-note recording/playback with lifecycle-safe audio handling.
- Instagram Reel URL recognition and safe link metadata preview; no private-content scraping or unauthorized downloading.
- Exit: offline/reconnect, duplicate-send, upload interruption, permission denial and multi-device tests pass.

### Phase 4 — Notifications and calling
- FCM notifications with privacy-safe message previews.
- WebRTC audio call flow and Firestore signaling.
- STUN plus TURN service; issue expiring TURN credentials from backend.
- Incoming-call notifications, audio focus, mute, speaker, reconnect and missed-call history.
- Exit: call tests across Wi-Fi/mobile data and restrictive NAT networks pass.

### Phase 5 — Security, resilience and release
- Firestore and Storage rules emulator tests.
- App Check / abuse controls compatible with the chosen distribution method.
- Crash diagnostics with privacy-conscious settings.
- Network loss, process death, permission denial, low-storage, rotation and Android-version regression tests.
- Release signing through protected secrets; verify APK signature and install/upgrade path.

## Quality gates

No feature is complete merely because its screen compiles. Each feature needs success, error, loading and empty states; permission-denied and offline behavior; unit or emulator tests where practical; a successful CI build; and a manual device-test checklist.

## Known external test requirement

CI can compile, run unit tests and lint. It cannot prove real microphone/camera behavior, real Firebase rules, push delivery, device-to-device latency, or WebRTC traversal through actual carrier NAT. Those require configured services and two physical devices.
