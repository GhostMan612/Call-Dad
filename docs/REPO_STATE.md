# Call-Dad — REPO_STATE (single complete state file)

- **Date:** 2026-12-07
- **Head:** main `c9fa31d` = `c9fa31de16ec44f471dbe9a25bf670d2a0869777`
  (2026-10-04T20:54:09Z, "Deploy the backend, and correct the claim that the
  lane could not"; +63/−30, 7 files)
- **Commits:** 99 total (2026-09-19 → 2026-10-04; verified via paginated list)
- **Idle:** last push 2026-10-04T20:54:15Z → **64 days idle** at this date.
  Repo age 78 days; idle for ~81% of its life.
- **Previous state file:** none existed. This file is new in PR
  `docs/repo-state-2026-12-07` ("docs: REPO_STATE + audit placement + chain
  reset (2026-12-07)"); the PR number is assigned on creation — 16 open
  handbook PRs (#1–#16) precede it, so it is the 17th PR the repo has ever had.

## 1. Identity

- Repo: `GhostMan612/Call-Dad` — public, Kotlin, no license, 0 forks /
  0 watchers / 0 subscribers. Description: "a simple private app for
  interaction between a child and their parents."
- Default branch `main`, **unprotected** (`protected: false`). All 99 commits
  landed by direct push; nothing enforces any gate mechanically.
- Source at head: **vc13 / 0.3.3** (`app/build.gradle.kts:113-114`);
  `compileSdk`/`targetSdk` 35, `minSdk` 26; flavors `parent`
  (`com.calldad.parent`, "Call of Daddy (Parent)") and `child`
  (`com.calldad.child`, "Call of Daddy").
- Toolchain: AGP 8.7.2, Kotlin 2.0.21, Gradle 8.13, Compose BOM 2024.10.01,
  Firebase BOM 34.19.0, stream-webrtc-android 1.3.10, CameraX 1.4.2,
  ML Kit barcode 18.3.1, ZXing 3.5.3, DataStore 1.1.1. No Hilt/Room/
  SQLCipher/OkHttp/Concentus (deliberate, ADR-004/018).
- Tree: **249 files**; `app/src/main` 58 `.kt` files; `app/src/test` 28 `.kt`
  test files; `functions/` 5 `.js` files.

## 2. Branches

| Branch | Head | State |
|---|---|---|
| `main` | `c9fa31d` | Current |
| `main-npzo0d` | `5bef86b` (2026-09-25, "Contract 9 real walkie-talkie (ADR-016)") | 0 ahead / 28 behind `main` — pure ancestor snapshot, **safe to delete** (operator write; not done in this PR) |
| `docs/handbooks/*` (16 branches) | see §3 | Handbook placement PRs #1–#16 |
| `docs/repo-state-2026-12-07` | this PR (see §3) | DRAFT, never to merge until CI exists and is green (B-06) |

## 3. Pull requests (0 merged ever)

- **Merged:** 0. **Closed unmerged:** 0. The repo has never merged a PR.
- **Open:** 16 handbook drafts (#1–#16, all DRAFT, all mergeable at placement
  time) + this PR (DRAFT). Full list, titles and head SHAs verified via API
  2026-12-07:

| PR | Title | Branch | Head SHA |
|---|---|---|---|
| #1 | docs(handbooks): place Kotlin & Android Complete 10-Pack Masterbook masterbook | docs/handbooks/kotlin-android-10pack | `66bac32e3ad745f424369e515da752e7b8d5ada0` |
| #2 | docs(handbooks): place Jetpack Compose Complete 10-Pack Masterbook masterbook | docs/handbooks/jetpack-compose-10pack | `e4214b90b43496460749414096e6cd3d56fe253a` |
| #3 | docs(handbooks): place Android Gradle KTS, NDK & 16 KB Compliance Complete 10-Pack Masterbook masterbook | docs/handbooks/android-gradle-kts-ndk-16kb-10pack | `7b731b2734f7f64d90c8a055f6e829cd8a3643ee` |
| #4 | docs(handbooks): place Android Background Work, Foreground Services, Sensors & Thermal Complete 10-Pack Masterbook v1.1 masterbook | docs/handbooks/android-background-work-10pack | `bdfeb6ab54150d9b0f66b616d132bb377cb4f708` |
| #5 | docs(handbooks): place Android Security Hardening Complete 10-Pack Masterbook masterbook | docs/handbooks/android-security-hardening-10pack | `dc77dbb281df018694ea220097b9718400f19f4a` |
| #6 | docs(handbooks): place Testing & QA Master Complete 10-Pack Masterbook v1.2 masterbook | docs/handbooks/testing-qa-10pack | `7739def1bedb50d4a5b067bbd25a4f5f916ebcad` |
| #7 | docs(handbooks): place Google Play Billing & Store Release Engineering Complete 10-Pack Masterbook masterbook | docs/handbooks/google-play-billing-10pack | `008644b9f9666e02f4f5cc489a9765dd4bbc4930` |
| #8 | docs(handbooks): place SQL & SQLite Complete 10-Pack Masterbook masterbook | docs/handbooks/sql-sqlite-10pack | `fd87826ad523df66a63e5d63de5b63dfd4fc6313` |
| #9 | docs(handbooks): place TypeScript 5.x & Node.js 22-24 Complete 10-Pack Masterbook masterbook | docs/handbooks/typescript-node-10pack | `ad1853aa1168d2245261187e06719b930d45a3d1` |
| #10 | docs(handbooks): place Git & GitHub Actions CI-CD Complete 10-Pack Masterbook masterbook | docs/handbooks/git-github-actions-10pack | `b291482bd6c0a53638ae3a906bae13690d4d6821` |
| #11 | docs(handbooks): place Android Audio, Oboe & Whisper ASR Complete 10-Pack Masterbook masterbook | docs/handbooks/android-audio-oboe-whisper-10pack | `b65910b291089c964ce96e2796bdd2626e1880a2` |
| #12 | docs(handbooks): place Multimedia Tagging, Android MediaStore, FFmpeg & Whisper Complete 10-Pack Masterbook masterbook | docs/handbooks/multimedia-mediastore-ffmpeg-whisper-10pack | `58f356d0c57ce4afb86e4aa8235ca1754b0051eb` |
| #13 | docs(handbooks): place Offline Backup, Restore, Encrypted Portability & Schema Migration Complete 10-Pack Masterbook masterbook | docs/handbooks/offline-backup-restore-10pack | `6279638506b731a1d08d19971c2d35bd9f282c3a` |
| #14 | docs(handbooks): place Expressive Neural TTS, Realtime Voice & Barge-In Complete 10-Pack Masterbook masterbook | docs/handbooks/expressive-neural-tts-realtime-voice-10pack | `23b114b277df62127a10cf06059a3bdd540500bb` |
| #15 | docs(handbooks): place Performance Profiling Complete 10-Pack Masterbook masterbook | docs/handbooks/performance-profiling-10pack | `7b1d8fe0baa7f8a9cbf504997231d5da55ce3a24` |
| #16 | docs(handbooks): place Open-Source Licensing, Commercial Compliance & SBOM Governance Complete 10-Pack Masterbook v1.2 masterbook | docs/handbooks/oss-licensing-sbom-10pack | `7d086aa4892f7cc36811d9513b30ef440b26ca51` |
| this PR | docs: REPO_STATE + audit placement + chain reset (2026-12-07) | docs/repo-state-2026-12-07 | (assigned on creation; see `~/workspace/call-dad/repo-state/repo-state-log.md`) |

- **Issues:** 0 open, 0 closed, 0 ever. (The repo's `open_issues_count`
  reads 16 — that is GitHub counting the 16 open PRs, not issues.)
- **Tags / releases:** 0 / 0.

## 4. CI — none

- `.github` → 404. No `.github/workflows`. `actions/workflows`
  `total_count: 0`; `actions/runs` `total_count: 0`. **There is no CI.**
- The only gates are human/lane-run host scripts (`tools/verify_project.py`,
  Gradle unit/lint tasks, `node --test`, rules emulator). Nothing runs on
  push/PR; nothing leaves a record in the repo.
- History includes `8f47512` (2026-10-02), a non-compiling tree pushed to
  `main` with a green gate.
- **Consequence (B-06):** under the standing merge rule (merge ONLY after CI
  is verified green on the PR head AND the PR is MERGEABLE/CLEAN), **no PR
  can satisfy the rule as written** — there is no CI to be green. This PR is
  therefore DRAFT, never to be marked ready, never to merge, until a workflow
  exists (laptop/browser-only — the token cannot touch
  `.github/workflows/*`) and CI is green on its head. The workflow spec is
  `docs/reconciliation/specs/call-dad-reconciliation-spec-2026-12-07.md` §2.
  Whether the rule is suspended for this repo or no merge may happen needs an
  explicit call from Glenn — do not leave it implicit.

## 5. Firebase backend (project `calldad-508d7`)

- `.firebaserc`: default project **`calldad-508d7`** (VERIFIED in code).
  `firebase.json`: firestore rules `firestore.rules`, functions source
  `functions/`.
- `functions/index.js` (VERIFIED in code): exports both triggers as v2
  Firestore triggers — `onCallRoomWritten =
  onDocumentWritten("calls/{callId}", …)` and `onPttClipWritten =
  onDocumentWritten("calls/{callId}/ptt/{clipId}", …)`. Data-only push to
  `users/{uid}.fcmToken`, no broadcast topic. Ring: high priority, TTL 1 h,
  `collapseKey = callId`. Clip: normal priority, TTL 30 s, no audio/content
  in payload. Stale token deleted on the two permanent error codes;
  transient failures re-thrown for retry.
- `firestore.rules`: 400 lines, **10 `match` blocks**, **34 `allow`
  statements** (VERIFIED by count). Pair-scoped rooms `calls/{uidA_uidB}`;
  consent certs and append-only revocation docs under the room;
  `users/{uid}.fcmToken` owner-only; `pairings` get-by-id only, no list.
- **Region / memory: NOT in code** — no `.region()`, no `setGlobalOptions`,
  no memory setting anywhere in `functions/`. The "v2 / us-central1 / 256MB /
  nodejs22" claim rests on the head commit message and prose only.
  `us-central1` is the Firebase v2 default if unset (ASSUMED); 256 MB is the
  Firebase default (ASSUMED). `nodejs22` IS pinned
  (`functions/package.json` engines).
- **Deployed == tree: UNKNOWN (B-05).** The head commit's proof is
  self-contradictory ("released" AND "no changes detected" of the same
  deploy), and `functions/index.js` / `firestore.rules` both changed at
  `79434a7` (2026-10-03) after the last recorded pre-head deploy
  (2026-09-30). The tree is VERIFIED to *contain* all six 2026-10-04 fixes
  (consent read, chunk ceiling, `negotiationRound` reset, ring TTL, retry,
  `collapse_key`); containment ≠ deployment. Needs a live check
  (`firebase functions:list` + deployed-rules read) from the laptop/operator.
- **Orphaned Firestore data (m-36, Glenn §4(6)):** old `ring/dad` doc +
  per-call rooms, recorded 2026-09-20, never resolved. Operator console
  delete; record it in the checklist when done.

## 6. Devices + pairing state (CLAIM, per repo docs; no device access from this VM)

| Device | Role | Build | Installed | State |
|---|---|---|---|---|
| Moto G 2025 | Parent | vc13 / 0.3.3-parent | 2026-10-04 15:01:20 | Installed; peer store still holds the retired BLU View 5's UID |
| Q8K tablet (MASTERTECH / Unisoc sp7731e, model `Q8K` (`77-EV`), SDK 30 / Android 11 — `ro.build.version.release` falsely claims 12; gate on `SDK_INT` only) | Child | vc12 / 0.3.2-child | 2026-10-03 16:38:44 | Fresh install, unpaired, no anonymous Firebase account, no consent grant |
| BLU View 5 | — (retired) | vc11 / 0.3.1 | 2026-10-02 | Out of the pair; left untouched, do not install to it |

- **NOT PAIRED.** The Q8K is a fresh install; the Moto holds the retired
  BLU UID. Operator must re-scan the QR parent→child. Until then nothing
  pairs; a stale BLU room will simply never connect.
- **Q8K loan status UNKNOWN since 2026-10-10.** The tablet was on loan,
  "gone after 2026-10-10" — ~8 weeks past at this date; no tree update since
  2026-10-04 records its return or continued availability. The daughter's
  real device (a tablet at home) was never the Q8K. **Glenn's call** (§10,
  item 2): confirm the tablet is back / a replacement exists, or move the
  witness matrix to the real tablet at home (BLOCKED), or replace the
  SDK-30-class device.
- **vc13 child APK:** CLAIMED built, fingerprinted and waiting; the install
  never ran because the Q8K dropped off the USB bus. No checkpoint row
  records a vc13 assemble (B-06) — the fingerprint is unrecorded.
- **SDK 30 costs (VERIFIED in docs/code):** the Ask Helper tile is WITHHELD
  on the Q8K (on-device speech recognition is API 31+; the Helper is
  on-device-only by design, never the network recognizer).
- **Doc drift carried (not fixed in this PR):** `docs/device-profiles.md`
  still says "Both are now on vc12" and its title still names the BLU; its
  line 13 ("No re-pair needed — and do not re-pair") contradicts its own
  pairing paragraph (line 10, "Pairing must be redone and has not been
  done"). The deletion the chain track prescribes was NOT applied here
  (deletion of evidence — specced in §9 instead).

## 7. Test counts — reconciled (counts VERIFIED from tree; pass status UNTESTED)

No tests or builds were run for this state file (no Android SDK, no CI).

| Claim at head | Tree check | Verdict |
|---|---|---|
| Unit **580 (290/flavor), 0 failures** | 28 test files; strict `^\s*@Test` = **290/flavor = 580**. Naive grep gives 292 — the extra 2 are the literal `@Test` strings inside `DocTruthRegressionTest.kt:341,344` itself | Count VERIFIED (580, not the health-check's naive 584); pass claim UNTESTED |
| Functions **13/13** | `ring.test.js` 6 `test(` + `clip.test.js` 7 `test(` = **13** | Count VERIFIED; pass UNTESTED |
| Rules **49/49** (emulator) | `tools/rules-test/rules.test.js`: **49** `it(`/`test(` | Count VERIFIED; pass UNTESTED. Note drift: `SPEC_SHEET.json` gates said 44/44 — fixed to 49/49 in this PR; `CURRENT_STATE.md:140,298` still say 44/44 (specced §9) |
| Assemble **77/77 tasks, 0 from cache** | Not derivable from the tree | **STALE at head (vc11, 2026-10-02, `e0cb047`).** No vc12/vc13 assemble evidence exists (B-06) |
| Lint 0 errors, verify PASS, 0 Kotlin warnings | Not derivable from the tree | UNTESTED / unverifiable here. Claim only |

## 8. GGUF / LLM — VERIFIED ABSENT (do not assume a path exists)

- Repo-scoped code search: `gguf` → **0**, `ollama` → **0**, `llama` → **0**.
- `llm` → 27 hits, **all substring false positives**: `fillMaxSize` /
  `fillMaxWidth` (Compose layout modifiers) and `CallMessagingService`.
- No model files, no model-loading code, no Ollama/GGUF/LLM references
  anywhere in the tree. `SPEC_SHEET.md` §3 lists "AI features" as a non-goal
  for v0.1. The only "helper" is the offline keyword bot (`KeywordBot.kt`)
  + on-device speech recognition.
- **Consequence:** the On-Device AI & Local LLMs handbook set is
  not-applicable to this repo (see §11). There is no GGUF store, no shared
  `.Sovereign_GGUFs` path, nothing to reconcile.

## 9. Audit verdict — NOT RECONCILED (6 BLOCKER / 30 MAJOR / 53 MINOR = 89)

Full report (exact copy, byte-identical — SHA-256 verified on placement):
`docs/audits/call-dad-adversarial-audit-2026-12-07.md`.
Fix specs (spec only, no code): `docs/reconciliation/specs/call-dad-reconciliation-spec-2026-12-07.md`.

### BLOCKERs (all six — titles + one line each)

- **B-01 — Cross-grant inversion.** A child can grant the parent, become
  "grantor", hold ALL scopes; the kill switch stops being consulted
  (in-app; the FGS wakeup path does not take the `isGrantor` branch, so the
  ring gate would still deny). Needs a pairing-time trust root (ADR-017).
- **B-02 — Zero server-side consent enforcement.** Every gate is the child's
  own device policing itself; a non-stock client can call/clip/chat/photo
  after revocation and the parent's phone will ring/play/show them.
- **B-03 — FGS promote-failure posts an UNGATED high-importance "Incoming
  call" notification.** The consent gate never runs on that branch; the
  KDoc claiming otherwise is wrong. Most likely trigger UNTESTED (API 34
  `phoneCall` FGS type on the SDK 30 Q8K).
- **B-04 — Real device serial in a tracked file at HEAD.**
  `docs/q8k-tablet-reference.md:26` printed `Q8KQ1219PC002109`; the gate
  (`tools/verify_project.py:126-131`) bans only ≥14 consecutive digits and
  is blind to this alphanumeric shape. **Redacted in this PR (line 26
  only); history rewrite needs Glenn's decision.**
- **B-05 — "Deployed code now equals the tree" is self-contradictory;
  deployed backend state is UNKNOWN.** See §5.
- **B-06 — No CI + no build evidence for head.** No workflows, no runs, no
  vc12/vc13 assemble evidence. No PR can satisfy the standing merge rule as
  written. See §4.

### MAJOR / MINOR (counted, not re-listed)

30 MAJOR (M-01–M-30) and 53 MINOR (m-01–m-53) — see the audit report for
full evidence and the reconciliation spec for fix directions. Counts
reconciled across tracks: unit 580 vs naive 584 resolved in favour of 580
(§7); G-AUDIT numbers are disputed between the tracks and unsettled — Glenn
decision §10 item 4.

### Explicitly UNWITNESSED (carried forward, not reset away)

Kill switch on any build; every `SPEC_SHEET` §2 feature on any build after
vc7 (only proven E2E call is vc7, 2026-09-30); K12 screen-off PTT; K21
keyguard; K17 fresh pairing; K11 remainder; ICE restart recovery; a real
photo; chat surviving restart. A reset must not launder these into "done" —
they are the work.

## 10. Artifact-chain verdict — DIRTY

Full track: `~/workspace/call-dad/audit/track-artifact-chain.md` (35 findings
F1–F35: 6 collisions, 7 orphans, 18 stale claims, 4 false harness
assumptions). Note the track's F-numbering has gaps (F4, F18, F34 absent;
F11 referenced but never defined) — all 30 defined findings are accounted
for in the canonical audit.

The chain is not broken in the sense of a missing file or a failed gate pin
— the load-bearing counts (290/580 unit, 13/13 functions, 49/49 rules, 10
dirs + 102 files, versionCode 13) all check out against the tree. It is
dirty in the sense the harness contradicts itself on deploy authority, the
device fleet it describes no longer exists in that form, and ~35 stale
claims sit in files the chain itself calls current.

**ID baseline at head (VERIFIED):** no INT/EVD/WO/VER scheme exists here.
K-issues K1–K21 (K21 registered in this PR — see §11); ADR-001–ADR-018 (all
present, all references resolve); BP-01–BP-05 (all present); gates G0–G5,
G-BUILD (vc11 — vc13 assemble unrecorded, B-06), G-ALL, G-AUDIT (numbers
disputed, M-25), G-NAMES, G-C8, G-C10–G-C14 (G-C9 never assigned; G-C11
three rows, m-34); D1–D9 (D6–D9 orphaned, m-33); vc1–vc13 (source vc13 /
0.3.3); Contracts 7–11 (no Contract 12 exists). All 11 referenced short
SHAs resolve. No `REPO_STATE.md` existed on main before this PR.

**Harness-state assumptions now false:** (1) the fleet the harness
describes does not exist anymore (M-23); (2) the Q8K is gone — loan ended
2026-10-10, no return recorded, witness matrix blocked pending Glenn's call;
(3) deploy authority unresolved — the lane both permits and forbids the same
command (M-16); (4) "permission sets are read at session start" is dead but
was still taught in two places — retracted in this PR (M-22); (5) the gate
tool's blind spots are fixed in code but the *pins* are narrower than the
claims (M-16, m-49); (6) two gates exist that no gate runs —
`validate_opencode_config.py` and `check_control_bytes.py` (M-17, M-21);
(7) "No build for this pass" vs a vc13 build that happened but has no
checkpoint row (B-06).

### Glenn-decision items (artifact §(f) — options + recommendation; NOT applied)

1. **Q8K serial history (F10/B-04):** (a) redact in place (done in this
   PR for line 26) — **recommended**; (b) redact + rewrite history
   (force-push, violates RULES §1.4, needs explicit operator order);
   (c) leave it, record an accepted exception. The history half is still
   Glenn's call.
2. **Q8K gone (F11):** (a) tablet back / replacement exists — unblocks the
   witness matrix; (b) witness matrix waits for the daughter's real tablet
   at home — Q8K rows move to BLOCKED with the real device named; (c)
   buy/borrow a replacement SDK-30-class tablet. **Recommendation: (a) or
   (b) — Glenn's call.**
3. **Deploy authority (F1/F17/M-16):** (a) remove the allow (restores RULES
   §1.5a) — **recommended**; (b) keep a standing narrow `ask` allow and amend
   RULES §1.5a + AGENTS.md; (c) keep it temporarily to a named next deploy
   with an expiry date. Not applied here — the allow is still present.
4. **G-AUDIT numbers (F5/M-25):** (a) CHECKPOINTS arithmetic (269 → 283 →
   290; G-AUDIT = 566 total, 49/49) — **recommended**; (b) CHECKLIST
   (556/278, nine regressions, 44/44). Emulator count at G-AUDIT (44 vs 49)
   cannot be settled from the tree — confirm from the 2026-10-02 session
   record before correcting.
5. **D6–D9 (F21/m-33):** close D7/D8 as decided (RULES §1.7a); move D6 and
   D9 into the live Open decisions. **Recommended as stated.** Not applied —
   the only record is still below the `## ARCHIVE` banner.
6. **Orphaned Firestore data (F29/m-36):** (a) operator deletes `ring/dad`
   + per-call rooms from the console — **recommended**; (b) leave them.

## 11. Handbook inventory (16 placed as drafts + 6 genuine gaps)

`docs/handbooks/` does not exist on main. All 16 placeable masterbooks were
placed as DRAFT PRs #1–#16 (§3), each PDF SHA-256-verified against the Drive
download. Full sweep:
`~/workspace/call-dad/cheatsheets/cheatsheets-sweep.md` (52 Drive sets
inventoried).

**Placed (16):** Kotlin & Android · Jetpack Compose · Android Gradle KTS /
NDK / 16 KB · Android Background Work / FGS / Sensors / Thermal · Android
Security Hardening · Testing & QA · Google Play Billing · SQL & SQLite ·
TypeScript & Node.js · Git & GitHub Actions CI-CD · Android Audio / Oboe /
Whisper ASR · Multimedia / MediaStore / FFmpeg / Whisper · Offline Backup /
Restore / Encrypted Portability · Expressive Neural TTS / Realtime Voice /
Barge-In (+ the standalone WebRTC Pack 4 as `webrtc-realtime-voice-pack4.pdf`
in #14) · Performance Profiling · OSS Licensing / SBOM.

**Genuine gaps — no Drive set exists (6):** Firebase Firestore handbook;
Firebase Functions (Cloud Functions) handbook; Firebase Auth handbook
(incl. phone auth / custom tokens for kid-safe accounts); FCM / push
notifications handbook (only generic notifications inside the Kotlin set);
dedicated WebRTC calling handbook (only a 1-page WebSocket-vs-WebRTC pack
and a drone-video WebRTC pack); child-safety / kid-UX handbook (repo's own
`docs/kid-safe-ux.md` is the only coverage).

**Not applicable:** On-Device AI & Local LLMs (GGUF) — no GGUF path in this
repo (§8); Dart/Flutter sets — Call-Dad is Kotlin; Godot / C++ / JUCE /
ZDoom / Tracktion / Federal Trust / OSINT / Transit / Geospatial / Ebook /
Generative Asset Forge — unrelated domains.

## 12. Workflow status — what is VM-doable vs what is not

**VM-doable (code/doc fixes; need a merge vehicle — see B-06):** the B-01 /
B-02 / B-03 / B-04-gate / M-01–M-15 / m-01–m-31 code fixes in the
reconciliation spec §5; the doc-truth pass (M-22–M-30 / m-38–m-53 remainder);
the gate-hardening batch (M-15–M-21, m-24–m-26, m-35). All need laptop CI
green on the PR head + device legs to count as verified — writing the code
on the VM is not verification.

**Laptop / browser (Glenn's step):** CI workflow (`.github/workflows/*` —
token cannot touch these; spec in the reconciliation spec §2); branch
protection for `main` once CI exists; vc12/vc13 assemble evidence (B-06);
deployed-backend live check (B-05); `main-npzo0d` branch deletion.

**Device / operator:** the §3 witness matrix (re-pair, vc13 child install,
kill switch E2E, every §2 feature after vc7, K12/K21/K17/K11, ICE restart,
real photo, chat restart); orphaned Firestore data console delete (§10
item 6).

**Glenn's decision:** §10 items 1–6; the standing-merge-rule question (§4);
the private TURN relay re-confirmation (M-04 / K8); the trust root (B-01 /
ADR-017).

## 13. What this PR changed (chain reset — file:line)

Retirements are honest appends/annotations: the dated original is kept, the
correction is added next to it. **Renumbered nothing. Deleted nothing
silently. No history rewritten.**

### New files (3)

- `docs/audits/call-dad-adversarial-audit-2026-12-07.md` — exact copy of
  `~/workspace/your_files/call-dad-adversarial-audit-2026-12-07.md`
  (912 lines; SHA-256 `11e8c0e9c4e411550aad1ad582afd7b2749e17ff72e4b13d1a84aabd8c072e7b`
  on both copies, verified after placement).
- `docs/reconciliation/specs/call-dad-reconciliation-spec-2026-12-07.md` —
  NEW: B-01–B-06 fix specs with acceptance criteria + verification steps,
  CI workflow spec, device legs, the 6 Glenn-decision items.
- `docs/REPO_STATE.md` — NEW: this file.

### Serial redaction (1 file, 1 line — B-04, task-specified)

- `docs/q8k-tablet-reference.md:26` — literal serial `Q8KQ1219PC002109`
  replaced with `[REDACTED 2026-12-07 — see audit B-04; git history still
  contains it, history rewrite needs Glenn's decision]`. Only line 26 was
  edited in this file for the redaction. Line 27 ("It is 16 digits…") now
  refers to the redacted value and was left untouched per the redaction
  instruction; the gate hole it describes is specced (reconciliation spec
  B-04). **Caveat: git history still contains the serial** — this redaction
  stops future exposure; it does not un-publish it.

### Safe chain retirements applied (artifact §(f) safe list — doc-only)

- `docs/q8k-tablet-reference.md:187` — names fix "vc12" → "vc13" (M-30).
- `SESSION_HANDOFF.md:25` — section header date 2026-10-01 → 2026-10-04
  (m-53).
- `SESSION_HANDOFF.md:122` — count pointer: "538 / 269-per-flavor row at the
  top of this file" → "580 / 290-per-flavor row at the top of this file
  (the 538 / 269 row lives in `blueprints/CHECKPOINTS.md:30`)" (M-29).
- `SESSION_HANDOFF.md:242-243` — CORRECTION appended: the "permission set
  is read at session start" claim is FALSE, falsified 2026-10-04 (M-22).
- `blueprints/CHECKLIST.md:166` — "(now vc11)" → "(now vc13)" (M-23).
- `blueprints/CHECKLIST.md:229` — "(14 tests)" → "(14 tests at the time;
  27 at head — corrected 2026-12-07)" (m-38).
- `blueprints/CHECKLIST.md:232` — "it is vc12" → "it is vc13" (M-23).
- `blueprints/CHECKLIST.md:238` — "moved to vc12" → "moved to vc13" (M-23).
- `blueprints/CHECKLIST.md:239` — CORRECTION appended: the session-start
  clause is FALSE and the narrow allow was re-added 2026-10-03 and is still
  present (M-22). The row's `[x]` tick is untouched — the row records a
  completed deploy, not the allow's current state.
- `blueprints/CHECKPOINTS.md:30` — "(9 tests…)" → "(9 tests when added;
  11 at head — corrected 2026-12-07…)" (m-48).
- `blueprints/CHECKPOINTS.md:36` — `gate.ts` "binary is loaded at session
  start" reworded to UNVERIFIED ("believed loaded at session start — never
  tested; do not treat as law", M-22).
- `blueprints/CHECKPOINTS.md:63` — "(14 tests)" → "(14 tests at the time;
  27 at head — corrected 2026-12-07)" (m-38).
- `blueprints/CURRENT_STATE.md` registry — **K21 row added** after the K20
  row (m-32): keyguard takeover, OPEN, never verified, since vc9, fixed in
  vc10, NEVER VERIFIED on device. Renumbered nothing — it is K21, not a new
  number. K1–K20 rows untouched.
- `blueprints/CURRENT_STATE.md` "Last gates" section — CORRECTION note
  appended: the 580/290 + 44/44 combination never occurred in one run
  (580 came with 49/49; 44/44 came with 538); canonical rows live in
  CHECKPOINTS (M-29).
- `blueprints/CURRENT_STATE.md:8,147,196,264,275,286,293,301` (line numbers at this PR head) — snapshot
  notes appended to the stale fleet/deployed/count claims ("2026-10-02
  snapshot — stale at head 2026-12-07; see `docs/REPO_STATE.md`"). The
  original wording is kept in every case (M-23/M-24/M-29).
- `SPEC_SHEET.json` — devices: BLU View 5 → Q8K tablet (child); `deployed`:
  vc10 2026-10-01 → vc13-era 2026-10-04 release with the deployed == tree
  UNVERIFIED caveat (B-05); gates: rules 44/44 → 49/49; `stack.wakeup`
  citation ADR-016 → ADR-007/ADR-013/ADR-015 (m-47); `voice_call` note:
  "vc11 now installed on both phones" → "vc13 parent / vc12 child split
  (NOT PAIRED)" (M-23). JSON validity re-checked after editing.
- `SPEC_SHEET.md` §7 — inline negation appended: LAN / rendezvous
  acceptance is superseded by ADR-015/ADR-005 (m-51).
- `README.md` Status section — dated note added under the heading: the
  section is a 2026-10-02 snapshot, stale at head; truth is vc13 parent /
  vc12 child, NOT PAIRED, BLU retired (M-23).
- `.opencode/commands/flash.md:21` — example version `12 / 0.3.2` →
  `13 / 0.3.3` (flavor ids likewise). Note: the audit cited this example at
  lines 12–13; in the fetched file the example text is at lines 20–21.
- `.opencode/commands/flash.md:48` — CHILD = BLU View 5 → Q8K tablet.
- `.opencode/commands/smoke.md:1` — "LAN/hotspot/remote" → "hotspot/remote"
  (dropped LAN from step 1); `:25` — "Only flash `vc11 / 0.3.1`…
  vc11 is what both phones are running" → vc13 parent / vc12 child, NOT
  PAIRED, re-pair before running the matrix.
- `.opencode/agents/firestore-rules-auditor.md:21` — "21 of the 44 emulator
  cases" → "21 of the 49 emulator cases" (m-49; only the total changed — the
  21 was not re-verified).
- `blueprints/ROADMAP.md:25` — Phase 7 block annotated as a 2026-10-02
  snapshot (fleet is vc13 parent / vc12 child, NOT PAIRED).

### Specced in this PR, NOT applied (with reason)

- `opencode.json:38` narrow deploy allow — **not removed**. It is Glenn
  decision §10 item 3; removing it would pre-empt that decision. The
  DocTruth pin widening (ban any non-`"deny"` deploy rule) and the
  `LESSONS_LEARNED.md` pin-description fix ride with Glenn's pick. The
  `CHECKLIST.md:196` item stays unchecked.
- `gate.ts` verify branch (`r.out || r.err` → concatenation, m-35) — code
  change; rides with the gate-hardening batch (reconciliation spec M-19/m-35).
- `tools/validate_opencode_config.py` wiring or deletion (M-17) — code
  change or deletion; specced (wire `--self-test` into the gate, or delete
  and record why). An unloadable `opencode.json` still passes all five
  suites silently.
- `tools/check_control_bytes.py` dedupe or deletion (M-21) — code change or
  deletion; specced (make `verify_project.py` import it, or delete it and
  correct its docstring claim). Its docstring claim ("Used by
  `tools/verify_project.py`") is false.
- G-AUDIT numbers (M-25) — Glenn decision §10 item 4. Both rows left
  exactly as they are.
- G-C11 canonicalisation + G-C9 note (m-34) — touches gate-evidence rows;
  specced (needs the G-AUDIT decision first).
- D6–D9 (m-33) — Glenn decision §10 item 5.
- Orphaned Firestore data (m-36) — Glenn decision §10 item 6; operator
  console delete.
- `docs/device-profiles.md` "No re-pair needed" bullet (M-27) — the chain
  track prescribes deleting it, but deletion of evidence was out of scope
  for this PR; the file's contradiction is recorded here (§6) and the
  deletion is specced for the follow-up doc-truth pass.
- Remaining doc-truth cluster — M-24 (settled only by the B-05 live check),
  M-26 ("no §2 on hardware" rewording, 4 files), M-28 (privacy-claim
  negations, 3 files), m-39 (firebase-firestore-plan), m-40 (ARCHITECTURE
  pointer), m-41 (proguard "74 keep rules"), m-42 (setup-android-studio),
  m-43 (kid-safe-ux), m-44 (MASTER Opus), m-45 (FCM_WAKEUP §5B), m-46
  ("no suite compiles" rewording), m-49 `:41` heartbeat line + DocTruth
  banned-list addition, m-50 (ROADMAP Phase 5), m-52 (LESSONS Doze
  threshold), CURRENT_STATE `:140` — all specced in the reconciliation spec
  §5, not applied here, to keep this PR to edits verified line-by-line
  against the fetched head.
- `flash.md:66,86` deploy-authority lines — Glenn decision §10 item 3.
- No code fix for any B-01/B-02/B-03 finding is in this PR (spec only).
