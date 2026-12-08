/**
 * Server-side consent evaluation (B-02). The Cloud Functions used to push on
 * any well-formed room/clip write with no consent read at all: the rules
 * enforce consent only at authorship, never on the call itself. This module
 * is the consent check the push path was missing.
 *
 * Two halves, deliberately separated:
 *
 *  - `consentDecision` is PURE (no Firebase imports) and mirrors
 *    `ConsentGate.forAction` (consent/ConsentCert.kt) step for step, plus the
 *    grantor branch (`ConsentStore.isGrantor`: a device that authored a grant
 *    naming the peer holds every scope). It runs in functions/consent.test.js
 *    with plain node. Evaluation order and denial reasons match the gate
 *    exactly: NO_CERT, EXPIRY_BEFORE_GRANT, WRONG_PARTY / REVOKED,
 *    NOT_YET_GRANTED / REVOKED, REVOKED, EXPIRED, SCOPE_NOT_GRANTED.
 *
 *  - `evaluateConsent` is the thin Admin-SDK reader: it fetches the room's
 *    consent docs (at most two — one per grantee) and the revocations naming
 *    the actor, maps them to the plain shape `consentDecision` takes, and
 *    FAILS CLOSED on any read error (a denied push is a missed ring; an
 *    allowed push on a failed read is a kill switch that does not work).
 *
 * LIMITS, stated rather than hidden:
 *
 *  - This mirrors the gate WITHOUT the expected-grantor check (B-01): the
 *    server has no parent-identity signal, so a grant from the paired peer is
 *    enough here, exactly as in `firestore.rules`. A cross-grant authored by
 *    the child still passes this check — the same trust-root gap the rules
 *    have (ADR-017, Glenn's decision). The client flavor gate is the only
 *    layer that distinguishes them.
 *  - The grantor branch mirrors the client including its leniency: ANY
 *    authored grant naming the peer confers it, regardless of expiry. The
 *    two gates agree with each other, which is what matters — a push the
 *    client would allow must not be withheld here, or the other way round.
 *
 * Cert shape (plain objects, Firestore Timestamps converted by the reader):
 *   { grantorUid, granteeUid, scopes[], grantedAtMs, expiresAtMs,
 *     grantSeq, revokesGrantSeq|null }.
 * A revocation is a cert with `revokesGrantSeq` non-null; it grants nothing.
 */

/** Below any real seq, so an absent revocation cancels nothing. */
const NOTHING_CANCELLED = Number.MIN_SAFE_INTEGER;

/**
 * Pure consent decision. `certs` are the room's consent + revocation docs
 * for this pair (grants naming the actor, grants authored by the actor, and
 * revocations naming the actor — the reader fetches exactly those).
 *
 * Returns `{ allowed: boolean, reason: string|null }`.
 */
function consentDecision(certs, actorUid, peerUid, scope, nowMs) {
  // 1. No cert names the actor as grantee at all.
  const held = certs.filter((c) => c.granteeUid === actorUid);
  if (held.length === 0) {
    // The grantor branch is checked first on the client (ConsentStore
    // short-circuits on isGrantor before consulting the gate), so it is
    // checked first here too: a device that authored a grant naming the
    // peer holds every scope, even though no cert names it as grantee.
    if (authoredGrantForPeer(certs, actorUid, peerUid)) {
      return { allowed: true, reason: null };
    }
    return { allowed: false, reason: "NO_CERT" };
  }

  // Grantor branch: the actor authored a grant naming the peer.
  if (authoredGrantForPeer(certs, actorUid, peerUid)) {
    return { allowed: true, reason: null };
  }

  const grants = held.filter((c) => c.revokesGrantSeq == null);

  // 2. A malformed expiry on a grant is a bug in the writer, not an expiry.
  if (grants.some((g) => g.expiresAtMs <= g.grantedAtMs)) {
    return { allowed: false, reason: "EXPIRY_BEFORE_GRANT" };
  }

  // The highest cancelled seq from ANY revocation naming this actor. A
  // revocation is a RANGE, so this is a max, not a membership test.
  const cancelledThrough = held
    .filter((c) => c.revokesGrantSeq != null)
    .reduce((max, c) => Math.max(max, c.revokesGrantSeq), NOTHING_CANCELLED);

  // 3. Nothing issued by the paired peer.
  const valid = grants.filter((g) => g.grantorUid === peerUid);
  if (valid.length === 0) {
    return {
      allowed: false,
      reason: cancelledThrough !== NOTHING_CANCELLED ? "REVOKED" : "WRONG_PARTY",
    };
  }

  // 4. Prospective: among the certs that have already started, pick the one
  // that lasts longest rather than the first one found, so a renewal is
  // honoured the moment it starts.
  const started = valid.filter((g) => g.grantedAtMs <= nowMs);
  if (started.length === 0) {
    return {
      allowed: false,
      reason: cancelledThrough !== NOTHING_CANCELLED ? "REVOKED" : "NOT_YET_GRANTED",
    };
  }

  // Survives only a revocation whose range covers its seq. A strictly higher
  // seq is the parent's deliberate re-authorisation.
  const live = started
    .filter((g) => g.grantSeq > cancelledThrough)
    .reduce((best, g) => (best === null || g.expiresAtMs > best.expiresAtMs ? g : best), null);
  if (live === null) {
    return { allowed: false, reason: "REVOKED" };
  }

  // 5. Expiry, then scope.
  if (live.expiresAtMs <= nowMs) {
    return { allowed: false, reason: "EXPIRED" };
  }
  if (!live.scopes.includes(scope)) {
    return { allowed: false, reason: "SCOPE_NOT_GRANTED" };
  }

  return { allowed: true, reason: null };
}

function authoredGrantForPeer(certs, actorUid, peerUid) {
  return certs.some(
    (c) =>
      c.revokesGrantSeq == null &&
      c.grantorUid === actorUid &&
      c.granteeUid === peerUid,
  );
}

/** A Firestore Timestamp (or a plain number) to epoch milliseconds. */
function toMs(value) {
  if (value == null) return 0;
  if (typeof value.toMillis === "function") return value.toMillis();
  if (typeof value === "number") return value;
  return 0;
}

function docToCert(doc) {
  const data = doc.data() || {};
  return {
    grantorUid: typeof data.grantorUid === "string" ? data.grantorUid : "",
    granteeUid: typeof data.granteeUid === "string" ? data.granteeUid : "",
    scopes: Array.isArray(data.scopes) ? data.scopes.filter((s) => typeof s === "string") : [],
    grantedAtMs: toMs(data.grantedAt),
    expiresAtMs: toMs(data.expiresAt),
    grantSeq: typeof data.grantSeq === "number" ? data.grantSeq : 0,
    revokesGrantSeq:
      typeof data.revokesGrantSeq === "number" ? data.revokesGrantSeq : null,
  };
}

/**
 * Admin-SDK reader. `db` is a Firestore instance (firebase-admin). Reads the
 * room's consent docs and the revocations naming the actor, then decides.
 * FAILS CLOSED: any read error denies (reason "ERROR") rather than allowing
 * a push the gate never saw.
 */
async function evaluateConsent(db, roomId, actorUid, peerUid, scope) {
  try {
    const room = db.collection("calls").doc(roomId);
    const [consentSnap, revokeSnap] = await Promise.all([
      // At most two docs ever exist here (one per granteeUid), so a full
      // collection read is also the grantor-branch read: it returns the
      // grants the actor authored, which the grantee-filtered query would
      // not.
      room.collection("consents").get(),
      room.collection("revocations").where("granteeUid", "==", actorUid).get(),
    ]);
    const certs = [
      ...consentSnap.docs.map(docToCert),
      ...revokeSnap.docs.map(docToCert),
    ];
    return consentDecision(certs, actorUid, peerUid, scope, Date.now());
  } catch (err) {
    // Fail closed, loudly: a consent read that fails is a consent failure,
    // and a swallowed error here is a ring the kill switch should have
    // stopped.
    console.error("Consent evaluation failed; denying", err && err.code ? err.code : err);
    return { allowed: false, reason: "ERROR" };
  }
}

module.exports = { consentDecision, evaluateConsent };
