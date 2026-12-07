# B-01 — Grantor-identity fix (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Blocker addressed:** B-01 — cross-grant kill-switch inversion (a child can
become grantor).
**Ordering:** differentiator, third of the pass-2 copy set.
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- `ParentGate` in `ui/screens/ConsentScreen.kt` is the only thing keeping a
  child off `grant()`. A client-side gate is not an enforcement point.
- The kill-switch / consent-controls screen does not demand fresh authentication
  — once the app is open, the controls are open.
- There is no server-side notion of *who the parent is* for a given room, so
  nothing on the server can tell a legitimate parent grant from a child
  self-grant.
- No candidate app has a parent/child consent model. This spec is a
  composition of product precedents (WhatsApp managed accounts), a
  verification ceremony (Element X), and a negative test case (Jami) — not a
  lift from any single app.

## Spec

### 1. Auth-gate the controls screen itself (WhatsApp sponsor-controls behavior)

The consent / kill-switch controls screen demands fresh authentication
(PIN / biometric) **on entry and on resume** — not just on the mutation.
A parent who leaves the screen open and returns to it re-authenticates.
The gate is on the screen, not on the button.

### 2. Grantor identity is resolved server-side

The server-side consent callable (see the B-02 spec, `b02-callable-consent-seam.md`)
verifies that the caller is the registered parent for that room — resolved
from the pairing record (`pairings/{uid}` — who-is-the-parent, cf. the Firebase
Backend masterbook Pack 5, "cryptographic pairing identity & who is the
parent") — not merely "an authenticated user". A grant attempt from any other
identity is denied with a typed `permission-denied`, even if the client-side
`ParentGate` was bypassed. This is the server-side twin of the client gate;
either half alone is insufficient.

### 3. Defer-and-abandon approval gate (WhatsApp teen-control-gate behavior)

An action that needs a grant must fail closed when no grantor screen is live,
and a late approval must never be applied to a dead flow:

- No grantor screen live → log only, action not performed. No queue, no
  retry, no "approve later" that executes without a live flow.
- The grantor flow is abandoned if the launching screen finishes or
  reconfigures before approval returns — the approval result is never applied
  to a dead screen.
- A grant issued after the requesting flow died is dropped, not applied.

### 4. Tightening / loosening asymmetry

Tightening a restriction never needs a PIN. Loosening one always does. There
is no path — UI, callable, or rules change — by which a child device relaxes
a parent-set restriction from the child device itself. This asymmetry is a
design rule, stated here so a future implementer cannot "simplify" it away.

### 5. Negative test — no auto-answer-like default (Jami anti-pattern)

Jami's `autoAnswer` defaults to **true** and its daemon answers incoming
calls with no caller or consent check when on. That is exactly the failure
B-01 exists to prevent. The kill-switch test suite must include a negative
case proving that no default-allow path exists: a fresh install, a reset
consent store, and a re-pair must all start in deny, and no configuration
value can silently flip the default to allow. If a future setting can enable
auto-answer-like behavior, it must be parent-authenticated, server-recorded,
and off by default.

## What this spec does NOT do

- Does not implement ADR-017 signatures (`signedBy` stays deferred).
- Does not change the client `ConsentGate` semantics — it adds the server-side
  twin and the screen-level auth gate.
- Does not weaken any existing gate, test, or consent check.
- Does not decide whether parents can play clips (see the parent-visibility
  spec — Glenn's call, separate ADR).

## Acceptance criteria

- A grant attempt from a child identity is denied server-side even with the
  client `ParentGate` bypassed.
- The kill-switch screen demands fresh auth on entry and on resume.
- An action needing a grant, with no live grantor screen, fails closed
  (nothing performed, denial logged).
- A late approval arriving after its flow died is dropped, not applied.
- Tightening works without a PIN; loosening without a parent PIN is impossible
  from the child device.
- Fresh install / reset store / re-pair all start in deny; no setting can
  silently enable a default-allow path.

## Verification

- Emulator suite: grantor-identity matrix (parent / child / stranger /
  unauthenticated × grant / revoke / ring / clip). No CI exists — results are
  recorded in the PR.
- Device leg (Moto G parent / Q8K child, re-paired): child device attempts a
  self-grant; parent screen resume re-auth; late-approval drop.
- Suite green before Glenn is asked to merge; red stays open.

## Touch points

`consent/ConsentStore.kt`, `consent/ConsentCert.kt` (`ConsentGate`),
`ui/screens/ConsentScreen.kt` (`ParentGate`), `firestore.rules`,
`functions/index.js` (grantor-identity check inside the B-02 callable),
`pairing/PairingPayload.kt` (who-is-the-parent record).

## Provenance / licence

- **WhatsApp** 2.26.47.82 (proprietary, decompiled into a clean room under
  Glenn's Decision B): managed accounts, Requests-folder quarantine, parent
  PIN, sponsor-controls activity re-authenticating on entry/resume,
  defer-and-abandon approval gate. **Behavioral spec only — no decompiled
  source pasted, anywhere.**
- **Element X** (`element-hq/element-x-android`), AGPL-3.0-only, HEAD
  `ca953c4d` (7 Dec 2026): verification ceremonies with cancel handled in
  every state. **Ideas-only — no source pasted.**
- **Jami** (`savoirfairelinux/jami-client-android`), GPL-3.0-or-later, HEAD
  `ba43c96e` (3 Dec 2026): `autoAnswer` defaults-true as the negative test
  case. **Ideas-only — no source pasted.**
- **Why spec-only:** no candidate has a parent/child consent model to copy,
  and the permissive sources in the pass are not the source of this spec in
  any case. A literal code copy of any kind is additionally **BLOCKED** —
  Call-Dad has no licence at all (verified live 2026-12-07: GitHub licence
  endpoint 404, no `LICENSE` file), and the program rule (scope §8, TCS
  precedent) gates even MIT/BSD copies until Glenn names a repo licence.
  This clean-room spec is the allowed form.
