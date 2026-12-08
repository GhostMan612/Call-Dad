// Host test for the server-side consent decision. Run: node --test functions/consent.test.js
const test = require("node:test");
const assert = require("node:assert");

const { consentDecision } = require("./consent");

const DAD = "dad-uid";
const KID = "kid-uid";
const EVE = "eve-uid";
const NOW = 1_000_000;

const grant = (grantorUid, granteeUid, extra = {}) => ({
  grantorUid,
  granteeUid,
  scopes: ["CALL", "TEXT", "PHOTO", "PTT"],
  grantedAtMs: 0,
  expiresAtMs: 2_000_000,
  grantSeq: 1,
  revokesGrantSeq: null,
  ...extra,
});
const revoke = (grantorUid, granteeUid, through = 1) => ({
  grantorUid,
  granteeUid,
  scopes: [],
  grantedAtMs: 0,
  expiresAtMs: 2_000_000,
  grantSeq: 0,
  revokesGrantSeq: through,
});

test("no cert names the actor: NO_CERT", () => {
  assert.deepStrictEqual(
    consentDecision([], KID, DAD, "CALL", NOW),
    { allowed: false, reason: "NO_CERT" },
  );
  // A cert naming someone else is not a cert naming the actor.
  assert.deepStrictEqual(
    consentDecision([grant(DAD, EVE)], KID, DAD, "CALL", NOW),
    { allowed: false, reason: "NO_CERT" },
  );
});

test("a live grant from the peer allows", () => {
  assert.deepStrictEqual(
    consentDecision([grant(DAD, KID)], KID, DAD, "CALL", NOW),
    { allowed: true, reason: null },
  );
  assert.deepStrictEqual(
    consentDecision([grant(DAD, KID)], KID, DAD, "PTT", NOW),
    { allowed: true, reason: null },
  );
});

test("a revoked grant denies as REVOKED", () => {
  assert.deepStrictEqual(
    consentDecision([grant(DAD, KID), revoke(DAD, KID, 1)], KID, DAD, "CALL", NOW),
    { allowed: false, reason: "REVOKED" },
  );
});

test("a re-grant above the revocation allows again", () => {
  // The kill switch is a range, not a permanent ban: a strictly higher seq
  // is the grown-up deliberately re-authorising.
  assert.deepStrictEqual(
    consentDecision(
      [grant(DAD, KID, { grantSeq: 1 }), revoke(DAD, KID, 1), grant(DAD, KID, { grantSeq: 2 })],
      KID, DAD, "CALL", NOW,
    ),
    { allowed: true, reason: null },
  );
});

test("an expired grant denies as EXPIRED", () => {
  assert.deepStrictEqual(
    consentDecision(
      [grant(DAD, KID, { expiresAtMs: 500_000 })],
      KID, DAD, "CALL", NOW,
    ),
    { allowed: false, reason: "EXPIRED" },
  );
});

test("a grant without the requested scope denies as SCOPE_NOT_GRANTED", () => {
  assert.deepStrictEqual(
    consentDecision(
      [grant(DAD, KID, { scopes: ["CALL"] })],
      KID, DAD, "PTT", NOW,
    ),
    { allowed: false, reason: "SCOPE_NOT_GRANTED" },
  );
});

test("a grant from a non-peer denies as WRONG_PARTY", () => {
  assert.deepStrictEqual(
    consentDecision([grant(EVE, KID)], KID, DAD, "CALL", NOW),
    { allowed: false, reason: "WRONG_PARTY" },
  );
});

test("the grantor branch allows: the actor authored a grant naming the peer", () => {
  // The grown-up holds every scope without holding a grant naming them —
  // the client ConsentStore.isGrantor branch, mirrored server-side.
  assert.deepStrictEqual(
    consentDecision([grant(DAD, KID)], DAD, KID, "CALL", NOW),
    { allowed: true, reason: null },
  );
  assert.deepStrictEqual(
    consentDecision([grant(DAD, KID)], DAD, KID, "PTT", NOW),
    { allowed: true, reason: null },
  );
});

test("a grant that has not started yet denies as NOT_YET_GRANTED", () => {
  assert.deepStrictEqual(
    consentDecision(
      [grant(DAD, KID, { grantedAtMs: 2_000_000, expiresAtMs: 3_000_000 })],
      KID, DAD, "CALL", NOW,
    ),
    { allowed: false, reason: "NOT_YET_GRANTED" },
  );
});
