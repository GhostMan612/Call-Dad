# Call-Dad Handbooks

Masterbook PDFs placed under `docs/handbooks/`. Main currently holds **no** handbooks —
every set below lives in an open draft PR; only the first PR in the queue merges cleanly,
the rest need a rebase against the new main plus a cumulative index rebuild.

## Granular Call-Dad sets (this placement run, Dec 2026)

| Set | File | Status |
| --- | --- | --- |
| Call-Dad — Firebase Firestore Rules, Consent & Testing (10-Pack) | `calldad-firebase-firestore-10pack.pdf` | sibling draft PR, Dec 2026 run |
| Call-Dad — Firebase Cloud Functions v2 & B-02 Seam (10-Pack) | `calldad-firebase-cloud-functions-v2-10pack.pdf` | sibling draft PR, Dec 2026 run |
| Call-Dad — Firebase Auth, Pairing Trust Root & Recovery (10-Pack) | `calldad-firebase-auth-pairing-10pack.pdf` | placed in this PR |
| Call-Dad — FCM Push Notifications & B-03 Wakeup Path (10-Pack) | `calldad-fcm-push-wakeup-10pack.pdf` | sibling draft PR, Dec 2026 run |
| Call-Dad — WebRTC Audio Calling Reference (10-Pack) | `calldad-webrtc-audio-calling-10pack.pdf` | sibling draft PR, Dec 2026 run |
| Call-Dad — Child-Safety Engineering & Kid-Safe UX (10-Pack) | `calldad-child-safety-engineering-kid-ux-10pack.pdf` | sibling draft PR, Dec 2026 run |

## General sets covering the same six areas (coarser grain, open drafts)

- Firebase Backend — Firestore Rules, Cloud Functions v2 & Auth Pairing (PR #24)
- Android Realtime Calling — Dedicated WebRTC & FCM Push (PR #25)
- Child-Safety Engineering, Parental Controls & Kid-Safe UX (PR #26)

Granular vs general: the six granular books split each area into its own 10-pack with
Call-Dad file-level mapping (B-01/B-02/B-03, ADR-017, Q8K API 30); the three general
books cover the same six areas at coarser grain. At merge time Glenn chooses which
shape to keep — do NOT close #24–#26 from a granular PR.

## Other general sets (open draft PRs #1–#16)

Kotlin & Android (#1), Jetpack Compose (#2), Android Gradle KTS/NDK/16 KB (#3),
Android Background Work/FGS (#4), Android Security Hardening (#5), Testing & QA v1.2 (#6),
Google Play Billing (#7), SQL & SQLite (#8), TypeScript & Node.js (#9), Git & CI-CD (#10),
Android Audio/Oboe/Whisper (#11), Multimedia Tagging/MediaStore/FFmpeg/Whisper (#12),
Offline Backup/Restore (#13), Expressive Neural TTS (#14), Performance Profiling (#15),
OSS Licensing/SBOM (#16).

## Notes

- No CI exists in this repo, so nothing merges until a workflow exists (browser/laptop step).
- Residual gap (no Drive set, not invented): ML Kit barcode scanning (QR pairing).
- Ingest notes: `~/workspace/research_notes/call-dad-ingest-0*-2026-12-08.md`.
