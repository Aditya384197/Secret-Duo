# External services and credentials plan

The Android app and backend can be prepared before private keys are supplied. Do not paste production credentials into chat or commit them to Git.

## Firebase project

Create one Firebase project dedicated to Secret Duo. The Android application ID is:

    com.aditya.secretduo

Register this exact package in Firebase when ready, then download the Android configuration file to:

    app/google-services.json

That file is ignored by Git. Do not remove it from .gitignore.

Planned Firebase products:

| Service | Purpose |
| --- | --- |
| Authentication | Sign-in identity for the two approved people |
| Cloud Firestore | Conversation, profiles, invite state and call signaling |
| Cloud Storage | Profile images, photos, videos and voice notes |
| Cloud Messaging | Incoming message and call notifications |
| Cloud Functions (2nd gen) | Owner-only invite creation, invite redemption, member cap and TURN credential issuance |
| App Check | Additional abuse resistance after the distribution method is selected |

Choose an India region close to both users for Firestore and Functions (for example, Mumbai / asia-south1, subject to current product availability and data-residency needs). Firestore location is difficult to change later, so confirm it before creating the database.

## Two-person account protection

Do not rely on hiding a sign-up button or storing a list of two UIDs only in Android code. The trusted backend must:
1. bootstrap one owner UID;
2. allow only that owner to create a high-entropy, expiring, one-use invite;
3. store only a hash of the invite token;
4. redeem it transactionally for exactly one second UID;
5. refuse any attempt to add a third UID;
6. expose membership data as read-only to clients;
7. enforce membership in Firestore and Storage security rules.

The first owner bootstrap needs a deliberate one-time setup step. It must not be an open public endpoint.

## Calling infrastructure

WebRTC normally needs ICE server configuration. STUN assists direct connection discovery; TURN relays audio when a direct path is blocked by carrier NAT or restrictive networks. A TURN service (such as a separately managed coturn server or a suitable managed provider) may therefore be required.

- Do not place long-lived TURN username/password credentials in the APK.
- Store provider secrets in the backend secret manager.
- Issue short-lived TURN credentials from a trusted callable function.
- Test Wi-Fi-to-mobile, mobile-to-mobile and restrictive NAT paths.
- Decide hosting/provider and cost limits before provisioning.

## CI and release secrets

The initial debug workflow does not need secrets. Later, use GitHub Actions encrypted secrets or environment-scoped secrets for signing and deployment. Use Firebase service-account credentials only in a backend deployment workflow, with minimum required roles.

Never commit:
- google-services.json
- service-account JSON/private keys
- Firebase Admin credentials
- TURN shared secrets or generated credentials
- release keystores and passwords
- production .env files

## Cost and operational notes

Firebase quotas, billing requirements, regional availability, Storage pricing, Cloud Functions invocation and TURN bandwidth can change. Review current pricing and budgets before enabling production services. Configure budget alerts and restrict public access before sharing the APK.
