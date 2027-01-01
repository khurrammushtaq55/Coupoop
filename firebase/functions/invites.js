const { HttpsError } = require('firebase-functions/v2/https');
const { Timestamp, FieldValue } = require('firebase-admin/firestore');
const { randomInt } = require('crypto');

const MAX_MEMBERS = 2;
const TTL_MS = 7 * 24 * 60 * 60 * 1000;
const CHARS = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';
const newCode = () => Array.from({ length: 6 }, () => CHARS[randomInt(CHARS.length)]).join('');

function requireUid(req) {
  if (!req.auth) throw new HttpsError('unauthenticated', 'Sign in first.');
  return req.auth.uid;
}

const pairingsOf = (db, uid) => db.collection('pairings').where('memberIds', 'array-contains', uid);

// Returns the caller's pending invite, creating the pairing and/or code if needed.
async function createInvite(db, req) {
  const uid = requireUid(req);
  return db.runTransaction(async (tx) => {
    const mine = await tx.get(pairingsOf(db, uid));
    if (mine.docs.some((d) => d.data().memberIds.length >= MAX_MEMBERS)) {
      throw new HttpsError('failed-precondition', 'You are already paired.');
    }
    const existing = mine.docs[0];
    const invite = existing?.data().invite;
    if (invite && invite.expiresAt.toMillis() > Date.now()) {
      return { code: invite.code, pairingId: existing.id };
    }
    const ref = existing ? existing.ref : db.collection('pairings').doc();
    const code = newCode();
    const expiresAt = Timestamp.fromMillis(Date.now() + TTL_MS);
    // create() fails on the (very unlikely) chance the code is taken.
    tx.create(db.collection('invites').doc(code), { pairingId: ref.id, expiresAt });
    if (existing) tx.update(ref, { invite: { code, expiresAt } });
    else tx.set(ref, { memberIds: [uid], createdAt: Timestamp.now(), invite: { code, expiresAt } });
    return { code, pairingId: ref.id };
  });
}

async function joinPairing(db, req) {
  const uid = requireUid(req);
  const code = String(req.data?.code || '').trim().toUpperCase();
  if (!/^[A-Z0-9]{6}$/.test(code)) throw new HttpsError('invalid-argument', 'Enter the 6-character code.');

  return db.runTransaction(async (tx) => {
    const inviteRef = db.collection('invites').doc(code);
    const invite = await tx.get(inviteRef);
    if (!invite.exists || invite.data().expiresAt.toMillis() <= Date.now()) {
      throw new HttpsError('not-found', 'Code not found or expired.');
    }
    const ref = db.collection('pairings').doc(invite.data().pairingId);
    const pairing = await tx.get(ref);
    const members = pairing.data()?.memberIds || [];
    if (!pairing.exists || members.length === 0) throw new HttpsError('not-found', 'That invite is no longer active.');
    if (members.includes(uid)) throw new HttpsError('failed-precondition', 'This is your own code.');
    if (members.length >= MAX_MEMBERS) throw new HttpsError('failed-precondition', 'That pairing is full.');

    const mine = await tx.get(pairingsOf(db, uid));
    if (mine.docs.some((d) => d.data().memberIds.length >= MAX_MEMBERS)) {
      throw new HttpsError('failed-precondition', 'Leave your current pairing first.');
    }
    // Step out of the joiner's own solo pairing (its data is kept).
    mine.docs.forEach((d) => tx.update(d.ref, { memberIds: FieldValue.arrayRemove(uid) }));
    tx.update(ref, { memberIds: FieldValue.arrayUnion(uid), invite: FieldValue.delete() });
    tx.delete(inviteRef);
    return { pairingId: ref.id };
  });
}

module.exports = { createInvite, joinPairing };
