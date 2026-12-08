<!-- Genesis: new file, 8 Dec 2026 — Call-Dad repo-root cognitive file, 4-file protocol (Vision-Engine PR #47 pilot pattern). -->
# memory.md — Call-Dad

**What this file is.** Call-Dad's repo-root cognitive file under the
4-file Cognitive Root Protocol. A compact snapshot of verified state:
main SHA, test counts, open audit items, device state, post-mortems.
Updated post-merge or on a milestone — not on every PR. Distinct from
the Codex Brain skill and from the Drive "coding cheat sheets"
folder. It POINTS at live state (`docs/REPO_STATE.md`, open PRs, the
audit) rather than duplicating it — changing state lives there, not
here. This file carries only the slow-moving facts.

**Snapshot date:** 8 Dec 2026. Main verified live ~02:45 CST.

**For changing state, read `docs/REPO_STATE.md`** (PR #17 — draft,
not on main yet). Open-PR states, CI results, and the decision list
go stale within hours; they live there, not here.

## Verified main

- Main: `c9fa31d` — "Deploy the backend, and correct the claim that
  the lane could not" (2026-10-04T20:54:09Z, +63/−30, 7 files).
- **99 commits** (2026-09-19 → 2026-10-04). **0 PRs merged ever,
  0 closed unmerged.** Repo age ~80 days; idle ~64 days at this
  date — idle for ~81% of its life.
- Default branch `main`, **unprotected** (`protected: false`). All 99
  commits landed by direct push; nothing enforces any gate
  mechanically.
- Branches: `main` + `main-npzo0d` (`5bef86b`, 2026-09-25,
  "Contract 9 real walkie-talkie (ADR-016)") — 0 ahead / 28 behind
  `main`, pure ancestor snapshot, **safe to delete** (operator write;
  not done in any PR) — + the 27 open PR branches.
- Tree: **249 files**; `app/src/main` 58 `.kt` files; `app/src/test`
  28 `.kt` test files; `functions/` 5 `.js` files.
- No licence, 0 forks / 0 watchers, 0 issues ever, 0 tags / 0
  releases. (The repo's `open_issues_count` reads 27 — GitHub
  counting the 27 open PRs, not issues.)

## Test counts (verified from tree; pass status UNTESTED)

No tests or builds were run for the state file (no Android SDK, no
CI). Counts VERIFIED from the tree; pass claims UNTESTED.

- Unit **580 (290/flavor)** — strict `^\s*@Test` count; naive grep
  gives 292 (the extra 2 are literal `@Test` strings inside
  `DocTruthRegressionTest.kt:341,344` itself).
- Functions **13/13** — `ring.test.js` 6 + `clip.test.js` 7.
- Rules **49/49** (emulator) — `tools/rules-test/rules.test.js`.
  Note drift: `SPEC_SHEET.json` gates said 44/44 — fixed to 49/49
  in PR #17; `CURRENT_STATE.md:140,298` still say 44/44 (specced).
- Assemble **77/77 tasks, 0 from cache — STALE at head** (vc11,
  2026-10-02, `e0cb047`). No vc12/vc13 assemble evidence exists
  (B-06). Lint 0 errors / verify PASS / 0 Kotlin warnings: claim
  only, unverifiable here.
- CI is **none** (`.github` → 404, 0 workflows, 0 runs). The only
  gates are human/lane-run host scripts (`tools/verify_project.py`,
  Gradle unit/lint tasks, `node --test`, rules emulator). Nothing
  runs on push/PR. History includes `8f47512` (2026-10-02), a
  non-compiling tree pushed to `main` with a green gate.

## Open audit items (7 Dec 2026 program; all verdicts NOT RECONCILED)

- **89 findings: 6 BLOCKER / 30 MAJOR / 53 MINOR.** Detail in
  `docs/audits/call-dad-adversarial-audit-2026-12-07.md` (PR #17).
  Fix specs in `docs/reconciliation/specs/` (PR #17).
- Sharpest open items: B-01 cross-grant inversion (ADR-017 trust
  root owed); B-02 zero server-side consent; B-03 FGS
  promote-failure ungated notification; B-04 serial in history;
  B-05 deployed == tree UNKNOWN; B-06 no CI + no build evidence.
- Artifact-chain verdict: **DIRTY** — 35 findings F1–F35 (6
  collisions, 7 orphans, 18 stale claims, 4 false harness
  assumptions). The load-bearing counts check out; the harness
  contradicts itself on deploy authority, the fleet it describes no
  longer exists in that form, and ~35 stale claims sit in files the
  chain calls current.
- **Explicitly UNWITNESSED** (carried forward, not reset away): kill
  switch on any build; every `SPEC_SHEET` §2 feature on any build
  after vc7 (only proven E2E call is vc7, 2026-09-30); K12 screen-off
  PTT; K21 keyguard; K17 fresh pairing; K11 remainder; ICE restart
  recovery; a real photo; chat surviving restart.
- Sound areas — do not re-litigate without new evidence: the
  load-bearing counts (290/580 unit, 13/13 functions, 49/49 rules,
  10 dirs + 102 files, versionCode 13); ADR-001–ADR-018 all present
  and resolving; BP-01–BP-05 all present; all 11 referenced short
  SHAs resolve; no INT/EVD/WO/VER scheme exists here (do not invent
  one).

## Device state (CLAIM, per repo docs; no device access from this VM)

- **Moto G 2025 — Parent — vc13 / 0.3.3-parent** (installed
  2026-10-04 15:01:20). Peer store still holds the retired BLU View
  5's UID.
- **Q8K tablet (MASTERTECH / Unisoc sp7731e, model `Q8K` (`77-EV`),
  SDK 30 / Android 11** — `ro.build.version.release` falsely claims
  12; gate on `SDK_INT` only) **— Child — vc12 / 0.3.2-child**
  (installed 2026-10-03 16:38:44). Fresh install, unpaired, no
  anonymous Firebase account, no consent grant.
- **BLU View 5 — retired** (vc11 / 0.3.1, 2026-10-02). Out of the
  pair; left untouched, do not install to it.
- **NOT PAIRED.** Operator must re-scan the QR parent→child. A
  stale BLU room will simply never connect.
- **Q8K loan status UNKNOWN since 2026-10-10** — ~8 weeks past at
  this date; no tree update records its return. The daughter's real
  tablet at home was never the Q8K.
- vc13 child APK: CLAIMED built, fingerprinted and waiting; the
  install never ran because the Q8K dropped off the USB bus. No
  checkpoint row records a vc13 assemble (B-06).
- **This VM has no Java/Android SDK and no device.** Gradle/device
  gates cannot run here. The laptop is the acceptance authority.

## Open PRs (27 drafts, verified live 8 Dec 2026 ~02:45 CST)

- **#1–#16 — handbooks** (16 × 10-pack PDFs, each SHA-256-verified
  against Drive): Kotlin & Android; Jetpack Compose; Android Gradle
  KTS / NDK / 16 KB; Android Background Work / FGS / Sensors /
  Thermal v1.1; Android Security Hardening; Testing & QA v1.2;
  Google Play Billing; SQL & SQLite; TypeScript & Node.js; Git &
  GitHub Actions CI-CD; Android Audio / Oboe / Whisper ASR;
  Multimedia / MediaStore / FFmpeg / Whisper; Offline Backup /
  Restore / Encrypted Portability; Expressive Neural TTS / Realtime
  Voice / Barge-In (+ standalone WebRTC Pack 4); Performance
  Profiling; OSS Licensing / SBOM v1.2.
- **#17 — REPO_STATE + audit placement + chain reset** (2026-12-07):
  `docs/REPO_STATE.md`, the 912-line audit (SHA-256-verified exact
  copy), the reconciliation spec. Head `98090144`. Mergeable.
- **#18–#23 — REA pass-2 clean-room specs** (`docs/rea/specs/`):
  B-02 server-side consent callable seam (#18); B-03 FGS state
  machine + failure-return (#19); B-01 grantor-identity fix (#20);
  QR pairing ceremony (#21); parent visibility metadata-only feed
  (#22); live PTT leg (#23). Specs only — no code, no decompiled
  output in the repo.
- **#24–#26 — gap-closing handbooks** (the six genuine Drive gaps
  from §11 of REPO_STATE, three of them): Firebase Backend 10-Pack
  (#24), Android Realtime Calling 10-Pack (#25), Child-Safety
  Engineering 10-Pack (#26). The other three gaps (Firebase Auth,
  FCM/push, dedicated WebRTC calling handbook) are covered by the
  six granular Drive sets below, not yet placed.
- **#27 — splash** (Layers 1–2: launch theme + SplashScreen API,
  `docs/splash-screen-spec.md`). Changes the "no splash" deliberate
  choice — still a draft, not on main.
- **This PR — 4-file foundation** (soul / intent / memory / brain
  at the repo root). Draft only; no CI exists, nothing merges.

## Post-mortems (durable lessons, earned the hard way)

1. **Never chain a branch delete after a merge.** 4 Dec 2026: a
   failed draft-PR merge was followed by the chained delete, which
   removed the PR's head branch and auto-closed the PR. Prune only
   after confirming the merge succeeded, as a separate step.
2. **Never merge on a fabricated padded SHA.** Merges were attempted
   with invented `--match-head-commit` SHAs; GitHub rejected both.
   Copy SHAs verbatim from tool output only.
3. **A handbook merge silently dropped the index** (Vision-Engine
   PR #25). Sequential handbook PRs collide on
   `docs/handbooks/README.md`: only the first merges cleanly; the
   rest need rebase + cumulative README handling. That is the known
   pattern, not a new problem — it applies to Call-Dad's #1–#16 +
   #24–#26 the same way.
4. **Draft PRs cannot merge via the API.** Mark ready first
   (`gh pr ready N`), then squash-merge. In this repo that step is
   forbidden until CI exists (B-06).
5. **The VM coordinator route is stopped.** A reconciliation
   coordinator's answer was removed by safety classifiers (6 Dec
   2026). Do not recover it, re-create it, or continue that
   delegation from the VM.
6. **Doc drift is the repo's chronic failure mode.** PR #17's chain
   reset retired stale claims by honest append/annotation — dated
   original kept, correction added next to it. Renumbered nothing.
   Deleted nothing silently. No history rewritten. That is the
   pattern for every doc-truth fix after it.

## Decisions still Glenn's (do not settle in a PR body)

- **Licence** (none on file — all rights reserved). **ADR-017**
  trust root. **Parent visibility** (PR #22). **Live PTT leg**
  (PR #23). **History rewrite** (B-04). **Q8K** (back /
  replacement / real tablet). **Deploy authority**
  (`opencode.json:38`). **G-AUDIT numbers** (44 vs 49). **D6–D9.**
  **Orphaned Firestore data.** **Standing-merge-rule question.**
- Full list with options + recommendations: `docs/REPO_STATE.md`
  §10 (PR #17, draft).

## Standing rules (pointers, not copies)

- Merge rule: green CI on the head + MERGEABLE/CLEAN, drafts ready
  first, squash-merge, prune after confirming, red stays open —
  currently unsatisfiable here (B-06: no CI).
- QA D15: one JSON file per QA run at
  `docs/qa/runs/<date>_<sha>.json`; status `pass | fail | flaky |
  quarantined`.
- No GGUF surface in this repo. No workflow-file edits from this VM.
  No decompiled/proprietary code in the repo, ever.
