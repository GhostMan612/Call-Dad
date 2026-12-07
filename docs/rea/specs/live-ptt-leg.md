# Live PTT leg (clean-room spec)

**Status:** DRAFT spec — REA pass 2, 2026-12-07. No code in this PR, spec only.
**Repo:** GhostMan612/Call-Dad, base `main` `c9fa31d`.
**Surface:** PTT — live half-duplex leg alongside the existing recorded clips.
**Ordering:** GUI/UI/UX, third of the pass-2 copy set (differentiators precede it).
**Building from this spec is gated on Glenn's go.** Nothing here merges until Glenn
decides; Call-Dad has no CI, so this PR stays a draft.

## Problem (verified, pass 1 + pass 2)

- Call-Dad has the recorded half of PTT (hold-to-record → release-to-send,
  Firestore `Blob` clips). It has no live half-duplex leg.
- The surveyed products agree on the product shape: live + recorded in one
  flow (Voxer, pass 1 ideas-only; Zello, verified in the binary this pass).
  WhatsApp confirms the recorded half and adds no live precedent.
- The only permissive code reference for a live leg is the WebRTC samples
  (BSD-3-Clause, web only — no Android code exists in that repo).

## Spec — the live leg

### 1. Product shape: live + recorded in one flow (Zello behavior)

Live half-duplex voice over a persistent connection, plus voice history
(SQLite index on-device with replay + download) in the same flow. The user
does not choose between "live mode" and "recorded mode" — a live transmission
lands in the same history as a recorded clip, replayable afterwards.

### 2. PTT and VOX as two modes of one button (Zello behavior)

Hold-to-talk is the default. Voice-activity (VOX) is a per-button option
with sensitivity and activation / deactivation timers. One button, two modes,
configured per button — not two different buttons.

### 3. Input-layer mechanics (Mumble behavior)

- Hold-to-talk with a toggle-park option.
- 250 ms VAD hangover (voice-activity detection holds the channel briefly
  after speech stops, so clipped word endings do not cut the transmission).
- Sample-rate probing at input setup.

### 4. Codec: Opus for the live leg (Zello + WebRTC-samples behavior)

Opus is the confirmed live-leg codec choice (Zello uses Opus + AMR; the
WebRTC samples use Opus with DTX/FEC and codec pinning). The recorded-clip
path keeps its existing MPEG-4/AAC — this spec does not change it. A live leg
uses Opus; DTX/FEC and codec pinning follow the WebRTC-samples shape.

### 5. Transport: the existing WebRTC stack

The live leg rides `webrtc/WebRTCClient.kt` + `data/signaling/SignalingClient.kt`
(audio-only peer connection, one audio stream, no video). Talk indication comes
from an audio-level source and bitrate telemetry from connection stats (the
WebRTC-samples behavior, translated to Android — the Android-side audio-level
equivalent is assumed, not verified, and must be pinned during implementation).

### 6. Consent gate applies to the live leg too

A live transmission is subject to the same server-side consent check as a
ring or a clip (see `b02-callable-consent-seam.md` and
`b01-grantor-identity.md`). There is no live path that bypasses the callable.
The kill switch blocks live talk as well as recorded clips.

### 7. Hardware PTT button contract — future extension, not this spec

Zello's hardware-button contract (exported receiver, priority claim, public
broadcast actions for talk-down / talk-up / toggle, broadcasts queued if the
engine is not up, ignored when locked out) is a complete spec for a hardware
button — but it is a **follow-on**, not part of this spec. If it is ever
adopted, it needs the same lockedOut-style gate: the kill switch must block
hardware-initiated talk, not just UI talk. Recorded here so the live-leg
implementation does not design the button surface in a way that blocks it.

## What this spec does NOT do

- Does not change the recorded-clip path (codecs, storage, send flow).
- Does not add the hardware PTT contract (follow-on, §7).
- Does not add a server of its own — the live leg uses the existing
  Firebase / WebRTC stack.
- Does not weaken any existing gate, test, or consent check. In particular,
  the live leg never bypasses consent.

## Acceptance criteria

- Half-duplex holds: only one side transmits at a time; no double-talk path.
- VOX sensitivity and activation / deactivation timers are configurable and
  honored.
- A live transmission appears in voice history and is replayable.
- VAD hangover holds the channel for the specified interval after speech ends.
- Live leg uses Opus; recorded clips stay AAC.
- A live transmission with no valid grant / kill-switch active is refused
  (consent gate, §6).
- Audio-level talk indication and bitrate telemetry are present.

## Verification

- Device leg (Moto G parent / Q8K child): live talk both directions,
  VOX mode, history replay, kill-switch block of a live transmission.
  No CI exists — results are recorded in the PR.
- The Android audio-level equivalent (§5) is pinned with a named API during
  implementation; if none exists, that is reported as a gap, not assumed.

## Touch points

`ptt/PttEngine.kt`, `ptt/VoiceClipPttEngine.kt`, `ptt/PttAudioManager.kt`,
`webrtc/WebRTCClient.kt`, `data/signaling/SignalingClient.kt`,
`ui/screens/PttScreen.kt`, `ptt/PttViewModel.kt`.

## Provenance / licence

- **WebRTC samples** (`webrtc/samples`), BSD-3-Clause, HEAD `6bd11693`
  (4 Nov 2026): audio-only peer connection, Opus DTX/FEC + codec pinning,
  audio-level talk indication, bitrate telemetry, record-a-stream shape.
  **No source pasted — literal copy is BLOCKED** (see below).
- **Zello** 7.22.4 (proprietary, decompiled into a clean room under Glenn's
  Decision B): live half-duplex + voice history, PTT + VOX modes, Opus +
  AMR codecs, hardware-button contract. **Behavioral spec only — no
  decompiled source pasted, anywhere.**
- **Mumble** (`mumble-voip/mumble`), BSD-3-Clause, HEAD `8a8c095a`
  (7 Dec 2026) + **Mumla** (GitLab, GPL-3.0-or-later per headers): input-layer
  PTT mechanics (toggle-park, 250 ms VAD hangover, sample-rate probing).
  **No source pasted — literal copy of the BSD-3-Clause server/client code
  is BLOCKED** (see below); Mumla is ideas-only in any case.
- **Voxer** (pass 1, proprietary, ideas-only; decomp blocked this pass on
  APK acquisition): live + recorded in one flow, hands-free receive, offline
  record. Untested this pass; cited as product-shape confirmation only.
- **Why spec-only:** a literal copy of the permissive (BSD-3-Clause) WebRTC
  / Mumble code is **BLOCKED** — Call-Dad has no licence at all (verified
  live 2026-12-07: GitHub licence endpoint 404, no `LICENSE` file), and the
  program rule (scope §8, TCS precedent) gates even MIT/BSD copies until
  Glenn names a repo licence. Copyleft and proprietary sources are spec-only
  by their own rules in any case. This clean-room spec is the allowed form.
