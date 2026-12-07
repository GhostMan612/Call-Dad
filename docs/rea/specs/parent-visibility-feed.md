# Parent visibility — metadata-only activity feed (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Surface:** parent visibility / kid-safe UX.
**Ordering:** GUI/UI/UX, second of the pass-2 copy set (differentiators precede it).
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- Call-Dad has no defined parent-visibility model. It is undecided whether a
  parent sees clip metadata only or can play clips — and the decision has never
  been recorded anywhere.
- Two surveyed products draw the same line (activity alerts, never content),
  but neither resolves it for a parent/child pair. The line has to be an
  explicit decision, not a default that drifts.

## Spec — the feed

### 1. Activity alerts only, never content (WhatsApp behavior)

The parent receives a feed of **activity alerts**: an action and its object,
never message or clip content. Examples of the alert shape: "your teen became
a channel admin", "your teen was added as an admin of X", "your teen created
channel X", "your teen joined / left / reported X", "your teen added Y as a
contact", "your teen changed their profile picture / name", "your teen joined
group X". Every alert names an action and its object. No alert carries content.

### 2. Parent-configurable (WhatsApp behavior)

The parent manages which teen-activity alerts they receive — the feed is
configurable per parent, per category, not all-or-nothing. A settings screen
explains the controls. The default is the full metadata feed; categories can
be switched off by the parent only.

### 3. Server-recorded, distributed as events (Zello moderation-event shape)

Feed events are recorded by the server and distributed to all entitled
clients as events — the server is the authority that records the decision,
and every client sees the same event. No client invents a feed event locally.
This is the same shape as the B-02 server-authority rule: the server records,
clients render.

### 4. The open decision — recorded here, not settled here (Glenn's call)

**Whether a parent may play a child's voice clips, or sees metadata only,
is Glenn's call and is recorded as an open decision, not settled by this
spec.** The spec's recommendation is metadata-only as the default (the
WhatsApp / Discord precedent), with clip playback requiring an explicit,
parent-authenticated, server-recorded decision in a separate ADR. Until that
ADR exists, there is **no code path from the feed to clip playback**.

## What this spec does NOT do

- Does not grant any parent read access to a child's chat or clip content.
- Does not decide the clip-playback question — it records it as open for
  Glenn.
- Does not weaken any existing gate, test, or consent check.

## Acceptance criteria

- The feed contains zero message or clip content — verified by inspection of
  every alert payload.
- The parent can toggle alert categories; a child cannot toggle them.
- Every feed event has a server-side record; no feed event is client-invented.
- No code path exists from a feed item to clip playback (until the open
  decision in §4 is settled by ADR).
- The open decision is recorded in the repo (new ADR) at the same time as any
  implementation of this spec lands.

## Verification

- Payload inspection: every alert type enumerated, content fields absent.
- Device leg (Moto G parent / Q8K child): feed populates on child activity;
  toggling a category stops those alerts; no playback path reachable from
  the feed. No CI exists — results are recorded in the PR.

## Touch points

`ptt/VoiceClipPttEngine.kt`, `ui/screens/PttScreen.kt`, `firestore.rules`
(feed-event shape), new ADR for the §4 decision (Glenn's call).

## Provenance / licence

- **WhatsApp** 2.26.47.82 (proprietary, decompiled into a clean room under
  Glenn's Decision B): activity-alerts-only parent visibility, parent-managed
  notification settings. **Behavioral spec only — no decompiled source
  pasted, anywhere.**
- **Discord** (pass 1, proprietary, ideas-only): metadata-only feed precedent.
- **Zello** 7.22.4 (proprietary, decompiled into a clean room under Glenn's
  Decision B): server-generated history events as the distribution shape.
  **Behavioral spec only — no decompiled source pasted, anywhere.**
- **Why spec-only:** all sources are proprietary, so the only allowed form is
  a clean-room spec in any case. A literal code copy of any kind is
  additionally **BLOCKED** — Call-Dad has no licence at all (verified live
  2026-12-07: GitHub licence endpoint 404, no `LICENSE` file), and the
  program rule (scope §8, TCS precedent) gates even MIT/BSD copies until
  Glenn names a repo licence.
