import { createHash, randomBytes } from "node:crypto";
import { initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { FieldValue, getFirestore, Timestamp } from "firebase-admin/firestore";
import { HttpsError, onCall } from "firebase-functions/v2/https";
import { setGlobalOptions } from "firebase-functions/v2";

initializeApp();
setGlobalOptions({ region: "asia-south1", maxInstances: 5 });

const db = getFirestore();
const DUO = "duo";
const MAX_MEMBERS = 2;
const INVITE_TTL_MS = 24 * 60 * 60 * 1000;

function requireAuth(request: { auth?: { uid: string; token: Record<string, unknown> } | null }): string {
  if (!request.auth?.uid) throw new HttpsError("unauthenticated", "Sign in first.");
  return request.auth.uid;
}

function requireOwner(request: { auth?: { uid: string; token: Record<string, unknown> } | null }): string {
  const uid = requireAuth(request);
  if (request.auth?.token.duoOwner !== true) {
    throw new HttpsError("permission-denied", "Only the Secret Duo owner can create invites.");
  }
  return uid;
}

function hashCode(code: string): string {
  return createHash("sha256").update(code, "utf8").digest("hex");
}

export const createInvite = onCall(async (request) => {
  const ownerUid = requireOwner(request);
  const code = randomBytes(24).toString("hex");
  const codeHash = hashCode(code);
  const expiresAt = Timestamp.fromMillis(Date.now() + INVITE_TTL_MS);
  const duoRef = db.collection("duos").doc(DUO);
  const ownerRef = duoRef.collection("members").doc(ownerUid);
  const inviteRef = duoRef.collection("invites").doc(codeHash);

  await db.runTransaction(async (tx) => {
    const duoSnap = await tx.get(duoRef);
    const ownerSnap = await tx.get(ownerRef);
    const members = await tx.get(duoRef.collection("members"));
    if (!duoSnap.exists || !ownerSnap.exists || members.size !== 1) {
      throw new HttpsError("failed-precondition", "The owner account is not bootstrapped or the two-person space is already full.");
    }
    tx.create(inviteRef, {
      createdBy: ownerUid,
      createdAt: FieldValue.serverTimestamp(),
      expiresAt,
      used: false
    });
  });

  return { code, expiresAt: expiresAt.toDate().toISOString() };
});

export const redeemInvite = onCall(async (request) => {
  const uid = requireAuth(request);
  const code = typeof request.data?.code === "string" ? request.data.code.trim().toLowerCase() : "";
  if (!/^[a-f0-9]{48}$/.test(code)) {
    throw new HttpsError("invalid-argument", "That invite code is not valid.");
  }

  const duoRef = db.collection("duos").doc(DUO);
  const memberRef = duoRef.collection("members").doc(uid);
  const inviteRef = duoRef.collection("invites").doc(hashCode(code));

  await db.runTransaction(async (tx) => {
    const [inviteSnap, memberSnap, membersSnap] = await Promise.all([
      tx.get(inviteRef),
      tx.get(memberRef),
      tx.get(duoRef.collection("members"))
    ]);
    if (memberSnap.exists) return;
    if (!inviteSnap.exists || inviteSnap.get("used") === true) {
      throw new HttpsError("not-found", "This invite is invalid or has already been used.");
    }
    const expiresAt = inviteSnap.get("expiresAt") as Timestamp | undefined;
    if (!expiresAt || expiresAt.toMillis() <= Date.now()) {
      throw new HttpsError("deadline-exceeded", "This invite has expired.");
    }
    if (membersSnap.size >= MAX_MEMBERS) {
      throw new HttpsError("resource-exhausted", "This private space already has two members.");
    }
    tx.create(memberRef, {
      uid,
      role: "partner",
      joinedAt: FieldValue.serverTimestamp()
    });
    tx.update(inviteRef, {
      used: true,
      usedBy: uid,
      usedAt: FieldValue.serverTimestamp()
    });
  });

  return { joined: true };
});

/**
 * The owner is provisioned out-of-band with scripts/bootstrap-owner.mjs.
 * Never expose an open owner-bootstrap callable to public clients.
 */
export const health = onCall(async () => ({ service: "secret-duo", status: "ok" }));
