# B-03 — Foreground-service state machine + failure-return (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Blocker addressed:** B-03 — FGS promote-failure posts an ungated high-importance
notification.
**Ordering:** differentiator, second of the pass-2 copy set.
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- When `startForeground` fails, Call-Dad posts a loud fallback notification with
  no gate. The vc12 fix present in code at head — silent `IMPORTANCE_MIN`
  promotion first, `decisionNow(CALL)` fail-closed, server-confirmed live room
  before sound — is **untested on a device**. The shape is right; the failure
  handling around it is not specified.
- Pass 2 found the same problem solved the same way in six independent apps
  (Signal, Jitsi, Linphone, WhatsApp, Zello, Nextcloud Talk). They converge on
  one shape — this spec writes that shape down for Call-Dad.

## Spec — the convergent shape

### 1. A service state machine, not a boolean

The call foreground service owns an explicit state: `STOPPED / STARTED /
STOPPING / RESTARTING` (Signal behavior). Transitions are the only way the
service starts, stops, or restarts; there is no path that posts a notification
without going through the machine. Promotion is attempted in `onStartCommand`,
inside try/catch — never in `onCreate` (Signal's 2023 `onCreate()` promotion
experiment, commit 29796f5, was reverted and is not HEAD behavior; do not
re-introduce it).

### 2. Failure-returning start

Starting the foreground service returns success/failure instead of throwing
(Jitsi behavior). Every failure path below is a return value the caller
handles — a promote failure must never crash the service and never escape as
an uncaught exception.

### 3. Typed fallback ladder

Promotion degrades in typed steps (Jitsi + Zello + WhatsApp behavior):

1. Try the requested foreground-service type.
2. On `SecurityException` (permission not granted for that type), fall back to
   the `mediaPlayback` type — promote with what you are allowed, do not give up
   and do not get loud.
3. On `ForegroundServiceStartNotAllowedException`, launch a transparent overlay
   activity to regain foreground privilege (Zello behavior) — an automatic
   repair path, not a user-tapped notice. Only if the overlay repair also
   fails may a fallback notification be posted, and it must be quiet.
4. The call service's claim ladder is FULL mask → PARTIAL mask → `mediaPlayback`
   (Zello behavior). Each step is logged; the final degraded state is visible
   in logs, not silent.

Call-Dad's `phoneCall` type has its own Android-14 rules — do not copy any
other app's type mask blindly. The ladder is the shape; the type set is
Call-Dad's own.

### 4. Placeholder-first promotion

Start the service with a placeholder (silent) notification, then replace it
once promotion succeeds (WhatsApp behavior) — the same silent-first shape as
Call-Dad's existing MIN → HIGH two-step. The placeholder is never loud.

### 5. Permission pre-checks before posting the ring

Before posting an incoming-call notification, check `POST_NOTIFICATIONS` is
granted and, on API 34+, whether `USE_FULL_SCREEN_INTENT` is granted; if the
full-screen intent permission is missing, the system demotes to heads-up — the
code must expect that, not assume full-screen (Zello behavior).

### 6. Quiet ongoing channel

The ongoing-call channel is `IMPORTANCE_DEFAULT`, no sound, no vibration, no
badge — quiet by construction (Jitsi + Zello behavior). Loud is reserved for
the ring itself, and only after the server confirms a live room
(`decisionNow(CALL)` fail-closed, existing vc12 behavior — unchanged).

### 7. One philosophy per path — decide explicitly

Signal's promote-earlier and Linphone's repair-notification ("your correspondent
does not hear you — tap to fix") are two philosophies for the same failure.
Pick **one** for the child call path and **one** for a parent-side failure
notice. Do not implement both for the same path. Recommendation: promote-earlier
for the child device (no tap needed), repair-notification for the parent side.

### 8. Telecom split is a redesign, not a patch

Jitsi, Zello, Nextcloud Talk, and WhatsApp all route incoming calls through
Telecom and keep the FGS for the ongoing call. If Call-Dad ever moves its
incoming path onto Telecom, the gate moves into the `ConnectionService` path.
That move is **out of scope for this spec** — this spec fixes the FGS path as
it stands.

## What this spec does NOT do

- Does not change the vc12 MIN-first / fail-closed / server-confirmed-live-room
  behavior — it specifies the failure handling around it.
- Does not move incoming calls onto Telecom.
- Does not weaken any existing gate, test, or consent check.
- Does not copy any other app's type mask.

## Acceptance criteria

- Every promote-failure path returns instead of crashing (no uncaught
  `SecurityException`, no uncaught `ForegroundServiceStartNotAllowedException`).
- No loud notification is posted on any failure path; the only loud surface is
  a server-confirmed live incoming ring.
- `ForegroundServiceStartNotAllowedException` triggers the overlay-activity
  repair before any fallback notification.
- The service state machine has no transition that posts a notification
  outside the machine.
- The ongoing-call channel stays quiet (default importance, no sound /
  vibration / badge).
- The Q8K child (API 30) leg is verified separately — it cannot rely on
  API-31+ behavior.

## Verification

- Device leg (Moto G parent vc13 / Q8K child vc12): force each failure
  (revoke the relevant permission, background-start the service) and record
  the observed path against §3's ladder. No CI exists — results are recorded
  in the PR.
- The emulator / unit suite for the state machine runs green before Glenn is
  asked to merge; red stays open.

## Touch points

`fcm/CallForegroundService.kt`, `fcm/CallMessagingService.kt`,
`AndroidManifest.xml` (overlay activity, per-type `FOREGROUND_SERVICE_*`
permissions), `CallDadApplication.kt` (channels), `ui/screens/CallScreen.kt`
(if the Telecom redesign is ever adopted — not this spec).

## Provenance / licence

- **Signal** (`signalapp/Signal-Android`), AGPL-3.0-only, HEAD `a9e65a59`
  (3 Dec 2026): state machine, failure-return, bounded wait, timeout stop.
  **Ideas-only — no source pasted.**
- **Jitsi Meet** (`jitsi/jitsi-meet`), Apache-2.0, HEAD `dfcc4e59` (7 Dec 2026):
  typed fallback ladder, failure-returning start, permission pre-check, quiet
  ongoing notification. **No source pasted — literal copy is BLOCKED** (see below).
- **Linphone** (`BelledonneCommunications/linphone-android`), GPL-3.0-or-later,
  HEAD `951e2c1c` (7 Dec 2026): repair-notification philosophy, type mask
  follows grants. **Ideas-only — no source pasted.**
- **Zello** 7.22.4 (proprietary, decompiled into a clean room under Glenn's
  Decision B) and **WhatsApp** 2.26.47.82 (proprietary, same): claim ladder,
  overlay-activity repair, placeholder-first promotion, permission pre-checks.
  **Behavioral spec only — no decompiled source pasted, anywhere.**
- **Nextcloud Talk** (`nextcloud/talk-android`), GPL-3.0-or-later, HEAD
  `b1d3a66e` (7 Dec 2026): Telecom split confirmation. **Ideas-only.**
- **Why spec-only:** a literal copy of the permissive (Apache-2.0) Jitsi code
  is **BLOCKED** — Call-Dad has no licence at all (verified live 2026-12-07:
  GitHub licence endpoint 404, no `LICENSE` file), and the program rule
  (scope §8, TCS precedent) gates even MIT/BSD copies until Glenn names a
  repo licence. Copyleft and proprietary sources are spec-only by their own
  rules in any case. This clean-room spec is the allowed form.
