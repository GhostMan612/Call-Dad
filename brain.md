<!-- Genesis: new file, 8 Dec 2026 — Call-Dad repo-root cognitive file, 4-file protocol (Vision-Engine PR #47 pilot pattern). -->
# brain.md — Call-Dad

**What this file is.** Call-Dad's repo-root cognitive file under the
4-file Cognitive Root Protocol. A map, not an encyclopedia: directory
/ module topology, entry points, commands, and typed links to external
knowledge. Pointers only — never inline full docs. Every path in the
on-main sections below was verified against main's tree
(`c9fa31d`, 8 Dec 2026). Paths in open PRs are marked as such and are
NOT on main yet. Distinct from the Codex Brain skill and from the
Drive "coding cheat sheets" folder.

## Read order

`soul.md` → `intent.md` → `memory.md` → `brain.md`, before touching
code.

## Honest note (built into the design)

These four files make the repo self-aware; the loop comes from
running, not from the files. A foundation that duplicates live state
goes stale the moment the state moves — and this repo's chronic
failure mode is stale docs (see `memory.md` § Post-mortems, item 6).
So these files POINT at the real state rather than duplicating it.
If a fact lives in `docs/REPO_STATE.md` or a PR, reference it; do not
copy its contents. When the state moves, `docs/REPO_STATE.md` moves
first and these four files follow only where the slow-moving truth
changed.

## Topology (on main)

```
.                               # repo root
├── soul.md / intent.md / memory.md / brain.md
│                               # this protocol — added by this PR (draft, not on main yet)
├── README.md                   # Status section is a 2026-10-02 snapshot, stale at head
│                               # (dated note added in PR #17); truth is vc13 parent /
│                               # vc12 child, NOT PAIRED, BLU retired
├── SESSION_HANDOFF.md          # live state (chain-reset annotations, PR #17)
├── SPEC_SHEET.md / SPEC_SHEET.json
│                               # product spec; JSON devices/deployed/gates corrected in PR #17
├── AGENTS.md / RULES.md / LESSONS_LEARNED.md
│                               # AGENTS.md: how to work here; RULES.md: canonical law
│                               # (wins every conflict); LESSONS_LEARNED.md: earned lessons
├── app/                        # Kotlin Android — parent + child flavors
│                               # com.calldad.parent / com.calldad.child, vc13 / 0.3.3
├── functions/                  # Cloud Functions v2 (5 .js files) — onCallRoomWritten,
│                               # onPttClipWritten; nodejs22 pinned
├── firestore.rules             # 400 lines, 10 match blocks, 34 allow statements
├── firebase.json / .firebaserc # project calldad-508d7
├── blueprints/                 # MASTER_BLUEPRINT, ROADMAP, CURRENT_STATE, CHECKLIST,
│                               # CHECKPOINTS, ARCHITECTURE, decisions/ADR-001..018,
│                               # BP-01..05, standalone slices
├── docs/                       # device-profiles.md, firebase-firestore-plan.md,
│                               # kid-safe-ux.md, q8k-tablet-reference.md,
│                               # release-signing.md, setup-android-studio.md,
│                               # sovereign-comms-reuse-map.md
├── tools/                      # verify_project.py (host gate), rules-test/ (49 cases),
│                               # validate_opencode_config.py + check_control_bytes.py
│                               # (both UNWIRED — M-17, M-21: no gate runs them)
├── .opencode/                  # agents/ + commands/ (flash.md, smoke.md);
│                               # opencode.json:38 narrow deploy allow — Glenn's call
└── gradle/libs.versions.toml   # version catalog (touched by PR #27 splash)
```

## Modules

- `app/` — the Android app. Parent + child flavors; 58 `.kt` files
  in `app/src/main`, 28 test files in `app/src/test`. Entry:
  `app/src/main/java/com/calldad/MainActivity.kt` (touched by PR
  #27 splash). Calling: 1:1 calls + PTT walkie-talkie clips
  (stream-webrtc-android 1.3.10). Pairing: QR (ML Kit barcode
  18.3.1 / ZXing 3.5.3). Media: CameraX 1.4.2, photo picker only —
  no gallery access. Storage: DataStore 1.1.1 (no Room, no SQLCipher
  — ADR-004/018). Helper: offline keyword bot (`KeywordBot.kt`) +
  on-device speech recognition (API 31+; withheld on the Q8K).
- `functions/` — Cloud Functions v2. Entry: `functions/index.js` —
  `onCallRoomWritten = onDocumentWritten("calls/{callId}", …)` and
  `onPttClipWritten = onDocumentWritten("calls/{callId}/ptt/{clipId}",
  …)`. Data-only push to `users/{uid}.fcmToken`, no broadcast topic.
  Region / memory NOT in code (no `.region()`, no `setGlobalOptions`
  — `us-central1` / 256 MB are ASSUMED defaults, not verified).
- `firestore.rules` — pair-scoped rooms `calls/{uidA_uidB}`; consent
  certs and append-only revocation docs under the room;
  `users/{uid}.fcmToken` owner-only; `pairings` get-by-id only, no
  list.
- `tools/` — host gates. `tools/verify_project.py` is the gate tool
  (has a known blind spot: bans only ≥14 consecutive digits — B-04
  serial slipped through). `tools/rules-test/rules.test.js` is the
  49-case rules emulator suite.

## Entry points

- `app/src/main/java/com/calldad/MainActivity.kt` — app entry.
- `functions/index.js` — backend entry (both v2 triggers).
- `firestore.rules` — the rules surface (the consent/kill-switch
  enforcement that B-02 says must move server-side lives here).
- `tools/verify_project.py` — host gate entry.
- `tools/rules-test/rules.test.js` — rules emulator entry (49 cases).

## Commands (exact; laptop is the acceptance authority)

- Host gate (runs on this VM): `python tools/verify_project.py`
  — verify-only; it does not prove device behavior.
- Functions tests: `node --test` in `functions/` — 13 tests
  (6 ring + 7 clip). Rules emulator: `tools/rules-test/` — 49 cases.
- Gradle gate (laptop, from repo root): unit tests + lint +
  `assembleDebug` per flavor. **No vc12/vc13 assemble evidence
  exists (B-06)** — the gate has never been run on head.
- Device: Moto G 2025 (parent, vc13) + Q8K tablet (child, vc12) —
  NOT PAIRED; re-pair is QR parent→child, operator step.
- Firebase live check (laptop/operator, B-05): `firebase
  functions:list` + deployed-rules read — proves deployed == tree
  or it does not. Never claim it from the tree.
- This VM has no Java/Android SDK and no device. Gradle/device
  gates cannot run here.

## Knowledge links (typed)

- **Live state** (`docs/REPO_STATE.md`, PR #17 — draft, not on main
  yet): the single complete state file. Main SHA, branches, CI
  (none), Firebase backend, devices, test counts, GGUF absence,
  audit verdict, artifact-chain verdict, handbook inventory,
  VM-vs-laptop work split, Glenn-decision items §10. Read this
  before citing any changing fact.
- **Audit** (`docs/audits/call-dad-adversarial-audit-2026-12-07.md`,
  PR #17): 89 findings — 6 BLOCKER / 30 MAJOR / 53 MINOR, all NOT
  RECONCILED. Byte-identical exact copy, SHA-256-verified.
- **Reconciliation spec**
  (`docs/reconciliation/specs/call-dad-reconciliation-spec-2026-12-07.md`,
  PR #17): B-01–B-06 fix specs with acceptance criteria +
  verification steps, CI workflow spec (§2), device legs, the 6
  Glenn-decision items. Spec only, no code.
- **REA pass-2 clean-room specs** (`docs/rea/specs/`, PRs #18–#23):
  B-02 callable consent seam (#18); B-03 FGS state machine +
  failure-return (#19); B-01 grantor-identity fix (#20); QR pairing
  ceremony (#21); parent visibility metadata-only feed (#22); live
  PTT leg (#23). Behavioral specs only — no decompiled code crosses
  into the repo.
- **Handbooks on main: none.** `docs/handbooks/` does not exist on
  main. 19 books in open draft PRs #1–#16 + #24–#26 (see
  `memory.md`); each PDF SHA-256-verified against the Drive
  download. Cumulative `docs/handbooks/README.md` lives in those
  PRs — only the first merges cleanly, the rest need rebase.
- **Drive — "coding cheat sheets" folder** (Google Drive, link only
  — do not move; the Codex Brain skill inventories it by path, 64
  sets live 8 Dec). The six genuine gaps closed by PRs #24–#26
  (Firebase Backend, Android Realtime Calling, Child-Safety
  Engineering) plus six granular Drive sets not yet placed:
  Call-Dad — Firebase Firestore Rules, Consent & Testing;
  Call-Dad — Firebase Cloud Functions v2 & B-02 Seam; Call-Dad —
  Firebase Auth, Pairing Trust Root & Recovery; Call-Dad — FCM Push
  Notifications & B-03 Wakeup Path; Call-Dad — WebRTC Audio Calling
  Reference; Call-Dad — Child-Safety Engineering & Kid-Safe UX.
  PDFs are human reading; the canonical agent memory is Markdown.
- **Blueprints** (`blueprints/`): `MASTER_BLUEPRINT.md`,
  `ROADMAP.md`, `CURRENT_STATE.md` (K1–K21 registry),
  `CHECKLIST.md`, `CHECKPOINTS.md`, `ARCHITECTURE.md`,
  `decisions/ADR-001..018` (locked decisions).
- **Device docs** (`docs/`): `device-profiles.md` (stale — still
  says "Both are now on vc12", title still names the BLU;
  contradiction recorded in REPO_STATE §6, deletion specced),
  `q8k-tablet-reference.md` (serial redacted in PR #17, line 26),
  `kid-safe-ux.md`, `firebase-firestore-plan.md`,
  `sovereign-comms-reuse-map.md`, `setup-android-studio.md`,
  `release-signing.md`.

## Pending — in open PRs, NOT on main (do not cite as on-main paths)

- `docs/REPO_STATE.md` + audit + reconciliation spec — PR #17
  (draft, MERGEABLE, no CI to be green on).
- `docs/rea/specs/` — PRs #18–#23 (drafts).
- `docs/handbooks/` (19 books + cumulative README) — PRs #1–#16 +
  #24–#26 (drafts).
- Splash Layers 1–2 + `docs/splash-screen-spec.md` — PR #27 (draft).
- These four files (`soul.md`, `intent.md`, `memory.md`,
  `brain.md`) — this PR (draft).
