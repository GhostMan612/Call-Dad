# QR pairing ceremony (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Surface:** pairing / onboarding UX.
**Ordering:** GUI/UI/UX, first of the pass-2 copy set (differentiators precede it).
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- Call-Dad pairing is mutual-scan + matching session nonce. There is no
  stepped ceremony, no check-code compare, no parent-initiated confirmation
  step, and no specified behavior for a pairing abandoned mid-flow — a
  half-paired device can strand.
- Pass 1 found the pairing flow "sound but unproven on real hardware" and the
  QR code "single use, manual, no revocation." Pass 2 found three independent
  ceremonies that all add the same missing pieces.

## Spec — the ceremony

### 1. Stepped onboarding (WhatsApp managed-account onboarding behavior)

Pairing is a stepped flow with an explicit order: education → QR code → PIN
verification → controls review → privacy-settings review → setup complete.
Each step is a named screen; the user cannot reach the controls review without
passing the PIN verification step. The flow is not scan-and-done.

### 2. Directed ceremony — one direction per flow (WhatsApp behavior)

WhatsApp uses two directions, one per flow, and this spec adopts the same
split for Call-Dad:

- **Parental pairing: the child shows, the parent scans.** The child's device
  displays a code carrying server-issued linking material; the parent scans it.
- **Companion / linked-device pairing (if ever added): the existing device
  scans the new device.** The direction differs per flow — do not unify them
  into one direction.

### 3. Check-code compare (Element X QR-login behavior)

After the scan, both devices show a short check code and the user confirms
they match before any token is exchanged. Scan → check-code compare → token.
A mismatch aborts the pairing; there is no path that issues a token on a
mismatched code.

### 4. Challenge / response after the scan (WhatsApp behavior)

The scan triggers a challenge flow. While a challenge is in progress, further
scans are ignored (scan guard). The confirmation side validates the companion
against an allowlist before the pairing completes. An enter-code fallback
exists for when the camera path is unavailable.

### 5. Cancel handled in every state (Element X SAS-verification behavior)

Every state of the ceremony handles cancellation. A pairing abandoned
mid-flow leaves no half-paired device, no dangling session, and no grant.
The ceremony never strands a half-verified device.

### 6. Expiry — the existing bound stands

Call-Dad's `pairings/{uid}.expiresAt ≤ 25 min` bound is the governing one.
WhatsApp's QR TTL is untested and Jami's bound is a 20-minute export-key
rotation plus a 5-minute operation timeout — neither replaces Call-Dad's
25-minute bound. An expired code is rejected; a code is single-use.

### 7. Parent-initiated confirmation

The parent initiates (or explicitly confirms) the pairing from their own
device. A child cannot complete a pairing unilaterally. This is the pairing
half of the B-01 grantor-identity rule (see `b01-grantor-identity.md`).

## What this spec does NOT do

- Does not change the existing mutual-scan + nonce transport — it specifies
  the ceremony around it.
- Does not add a companion-device flow (that is a future feature; the
  direction rule in §2 is stated now so the future flow does not collide
  with the parental one).
- Does not weaken any existing gate, test, or consent check.

## Acceptance criteria

- Every step of §1 is reachable in order and cancellable; cancelling at any
  step leaves no half-paired state.
- Check-code mismatch aborts with no token issued.
- A scan arriving while a challenge is in progress is ignored.
- Expired or already-used codes are rejected.
- The parent must initiate or explicitly confirm; a child-only completion is
  impossible.
- Enter-code fallback completes the same ceremony.

## Verification

- Device leg (Moto G parent / Q8K child, re-paired): full ceremony, cancel
  at each step, expired-code rejection, mismatch abort, enter-code fallback.
  No CI exists — results are recorded in the PR.
- The pairing state machine (if one is introduced to implement this) has a
  test per state × cancel; red stays open.

## Touch points

`pairing/PairingPayload.kt`, `pairing/QrGenerator.kt`,
`ui/screens/PairingViewModel.kt`, `firestore.rules` (`/pairings/{uid}`),
`pairing/SecurePeerStore.kt`.

## Provenance / licence

- **Element X** (`element-hq/element-x-android`), AGPL-3.0-only, HEAD
  `ca953c4d` (7 Dec 2026): QR login ceremony (scan → check-code compare →
  token), SAS emoji verification with cancel handled in every state.
  **Ideas-only — no source pasted.**
- **Jami** (`savoirfairelinux/jami-client-android`), GPL-3.0-or-later, HEAD
  `ba43c96e` (3 Dec 2026): serverless device link (`jami-auth://` URI + peer
  confirmation + strict state machines), QR share/scan one sheet.
  **Ideas-only — no source pasted.**
- **WhatsApp** 2.26.47.82 (proprietary, decompiled into a clean room under
  Glenn's Decision B): stepped managed-account onboarding, two-direction QR
  ceremony, challenge/response with scan guard, enter-code fallback.
  **Behavioral spec only — no decompiled source pasted, anywhere.**
- **Why spec-only:** all three sources are copyleft or proprietary, so the
  only allowed form is a clean-room spec in any case. A literal code copy of
  any kind is additionally **BLOCKED** — Call-Dad has no licence at all
  (verified live 2026-12-07: GitHub licence endpoint 404, no `LICENSE`
  file), and the program rule (scope §8, TCS precedent) gates even MIT/BSD
  copies until Glenn names a repo licence.
