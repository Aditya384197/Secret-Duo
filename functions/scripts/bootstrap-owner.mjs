import { applicationDefault, initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { FieldValue, getFirestore } from "firebase-admin/firestore";

const uid = process.argv[2];
if (!uid) {
  console.error("Usage: GOOGLE_APPLICATION_CREDENTIALS=/secure/service-account.json npm run bootstrap:owner -- FIREBASE_AUTH_UID");
  process.exit(1);
}

initializeApp({ credential: applicationDefault() });
const auth = getAuth();
const db = getFirestore();

const user = await auth.getUser(uid);
await auth.setCustomUserClaims(uid, { ...(user.customClaims ?? {}), duoOwner: true });
await db.collection("duos").doc("duo").set({
  ownerUid: uid,
  createdAt: FieldValue.serverTimestamp(),
  maxMembers: 2
}, { merge: true });
await db.collection("duos").doc("duo").collection("members").doc(uid).set({
  uid,
  role: "owner",
  joinedAt: FieldValue.serverTimestamp()
}, { merge: true });

console.log(`Secret Duo owner provisioned for UID ${uid}. Sign out and sign in again to refresh custom claims.`);
