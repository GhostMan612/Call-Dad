# B-02 — Server-side consent callable seam (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Blocker addressed:** B-02 — zero server-side consent enforcement in Cloud Functions.
**Ordering:** differentiator, first of the pass-2 copy set.
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- `functions/index.js` is consent-blind: `ringTarget()` / `clipTarget()` run without
  checking any consent state. Firestore rules enforce consent at the document layer,
  but the room write itself is not consent-gated, so a caller who can write a room
  document can trigger a ring / clip without any grant.
- `signedBy` is always null; ADR-017's signature is deferred. This spec does not
  change that — the signature stays deferred per ADR-017.
- Client-side `ConsentGate.forAction()` exists (`consent/ConsentCert.kt`) but a
  client-side gate cannot be the enforcement point: a compromised or modified
  client can skip it.

## Spec — a consent-gating callable

Add one new `onCall` callable in `functions/index.js` (name it `gateAction`, or
one callable per action — `ringWithConsent` / `clipWithConsent` — implementer's
choice; the behavior below is the contract either way):

1. **Reject unauthenticated callers.** No `context.auth` → reject. The check is
   per-function, not automatic — the callable must do it explicitly.
2. **Read consent state via the Admin SDK** (bypasses rules, so the read itself
   cannot be faked by the caller): `calls/{roomId}/consents/{granteeUid}` plus
   `calls/{roomId}/revocations/{revocationId}`, where `roomId` is the sorted
   UIDs joined with `_` (existing convention).
3. **Re-evaluate with `ConsentGate.forAction()` semantics, server-side.** The
   server re-implements the same decision the client gate makes (action × grant
   × expiry × revocation × kill-switch), against the Admin-SDK-read state.
4. **Deny with a typed `permission-denied` error.** No silent success, no
   degraded send. The caller receives a typed denial it can surface; the ring /
   clip never fires.
5. **Only on allow does the callable do what `ringTarget()` / `clipTarget()` do
   today.** `ring.js` and `clip.js` stay pure (no consent logic added to them);
   the callable is the only entry point that performs the send.

## The re-check-at-use-time rule (Mumble server ACL behavior)

Consent is evaluated **at the moment of the ring / clip, never cached** at
connect time or pairing time. The client's view of its own permissions is stale
by design — the server re-checks on every invocation. Concretely:

- No in-memory or Firestore-cached "allowed" flag may short-circuit the
  callable's check.
- Any consent-state change (grant, revocation, expiry, kill-switch flip) takes
  effect on the very next invocation, with no cache to clear and no propagation
  delay to reason about.

## What this spec does NOT do

- Does not change `firestore.rules` enforcement (document-layer rules stay as
  they are; the callable is an additional seam, not a replacement).
- Does not implement ADR-017 signatures (`signedBy` stays deferred).
- Does not weaken any existing gate, test, or consent check to make the seam fit.
- Does not touch the client `ConsentGate` — the client gate stays as a UX
  pre-check; the server is the enforcement point.

## Acceptance criteria

- Unauthenticated caller → rejected, no ring / clip sent.
- Revoked grant → typed `permission-denied`, no ring / clip sent.
- Expired grant → typed `permission-denied`, no ring / clip sent.
- Grant for a different action than the one invoked → denied.
- Kill-switch active → denied.
- Valid grant, correct action, kill-switch off → ring / clip sent exactly as
  today (same payload, same target resolution).
- A grant revoked between two invocations is denied on the second invocation
  (re-check rule, no stale cache).

## Verification

- Functions emulator + Firestore emulator suite covering every acceptance case
  above (allow + each deny path). No CI exists for this repo — the suite runs
  locally / on the laptop and its results are recorded in the PR.
- Device leg (Moto G parent vc13 / Q8K child vc12, re-paired): end-to-end ring
  and clip with a live grant, then with the grant revoked mid-session.
- The emulator suite must run green before Glenn is asked to merge; a red
  suite stays open.

## Touch points

`functions/index.js` (new callable), `functions/ring.js`, `functions/clip.js`
(unchanged, called by the callable), `firestore.rules` (doc shape only),
`consent/ConsentStore.kt`, `consent/ConsentCert.kt` (server mirrors these
semantics), `data/signaling/SignalingClient.kt` (new call site).

## Provenance / licence

- **Firebase Android samples** (`firebase/quickstart-android`), Apache-2.0,
  HEAD `1876477b` (30 Nov 2026): the callable pattern — `onCall` +
  `context.auth` check + typed `HttpsError` — is the shape this spec follows.
  **No source code is pasted in this spec or PR.**
- **Mumble server** (`mumble-voip/mumble`), BSD-3-Clause, HEAD `8a8c095a`
  (7 Dec 2026): the re-check-at-use-time rule — server ACLs are evaluated
  fresh on channel entry and per voice packet, with the client's view stale
  by design. **No source code is pasted.**
- **Why spec-only:** a literal copy of the permissive (Apache-2.0 / BSD-3-Clause)
  code is **BLOCKED** — Call-Dad has no licence at all (verified live
  2026-12-07: the GitHub licence endpoint returns 404, no `LICENSE` file in
  the repo), and the program rule (scope §8, TCS precedent) gates even MIT/BSD
  copies until Glenn names a repo licence. This clean-room spec is the allowed
  form; the code copy stays blocked until Glenn sets a Call-Dad licence.
