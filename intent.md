<!-- Genesis: new file, 8 Dec 2026 — Call-Dad repo-root cognitive file, 4-file protocol (Vision-Engine PR #47 pilot pattern). -->
# intent.md — Call-Dad

**What this file is.** Call-Dad's repo-root cognitive file under the
4-file Cognitive Root Protocol. The north star, the locked decisions,
the active milestone, and the explicit non-goals. Updated per
milestone or ADR lock; finished phases move to history, not to the
bin. Distinct from the Codex Brain skill and from the Drive "coding
cheat sheets" folder. It POINTS at live state
(`docs/REPO_STATE.md`, open PRs, the audit) rather than duplicating
it.

## North star

A parent/child calling app a parent can trust: 1:1 calls and PTT
walkie-talkie clips where a 6-year-old can never relax a parent-set
restriction, where revocation actually stops the call, and where
every claim about safety is backed by a device or emulator check —
not by the child's own device promising to behave. Nothing ships on
a claim the gates did not prove.

## Where the product stands (verified live 8 Dec 2026 ~02:45 CST)

- Main: `c9fa31d` (2026-10-04, "Deploy the backend, and correct the
  claim that the lane could not"), 99 commits, 64+ days idle. The
  repo has never merged a PR. **27 open PRs, all drafts, no CI.**
- Source at head: vc13 / 0.3.3; `compileSdk`/`targetSdk` 35,
  `minSdk` 26. Toolchain: AGP 8.7.2, Kotlin 2.0.21, Gradle 8.13,
  Compose BOM 2024.10.01, Firebase BOM 34.19.0, stream-webrtc
  1.3.10, CameraX 1.4.2.
- **Audit NOT RECONCILED: 6 BLOCKER / 30 MAJOR / 53 MINOR = 89
  findings** (7 Dec 2026). Full report:
  `docs/audits/call-dad-adversarial-audit-2026-12-07.md` (PR #17,
  draft). Fix specs (spec only, no code):
  `docs/reconciliation/specs/call-dad-reconciliation-spec-2026-12-07.md`
  (PR #17, draft).
- **B-01 — Cross-grant inversion.** A child can grant the parent,
  become "grantor", hold ALL scopes; the kill switch stops being
  consulted in-app. Needs a pairing-time trust root (ADR-017).
- **B-02 — Zero server-side consent enforcement.** Every gate is the
  child's own device policing itself.
- **B-03 — FGS promote-failure posts an UNGATED high-importance
  "Incoming call" notification.** The consent gate never runs on
  that branch; the KDoc claiming otherwise is wrong.
- **B-04 — Real device serial in a tracked file at HEAD.**
  Redacted in PR #17 (line only); history rewrite is Glenn's call.
- **B-05 — Deployed backend state UNKNOWN.** Deployed == tree is
  unproven and the head commit's deploy proof is self-contradictory.
- **B-06 — No CI + no build evidence for head.** No workflows, no
  runs, no vc12/vc13 assemble evidence. **Nothing merges until CI
  exists** (laptop/browser-only to place).
- Device state: Moto G 2025 parent vc13, Q8K tablet child vc12,
  **NOT PAIRED** — Moto holds the retired BLU View 5's UID; Q8K is a
  fresh install with no consent grant. Q8K loan status UNKNOWN since
  2026-10-10. The daughter's real tablet at home was never the Q8K.
- Test counts (tree-verified, pass status UNTESTED): 580 unit
  (290/flavor), 13 Functions, 49 rules-emulator. No tests or builds
  were run for the state file — no Android SDK, no CI on this VM.

## Locked decisions

- **QA D15 — one JSON file per QA run** at
  `docs/qa/runs/<date>_<sha>.json`; status `pass | fail | flaky |
  quarantined`. Settled by Glenn, 6 Dec 2026.
- **Standing merge rule (Glenn, 6 Dec 2026, extended 7 Dec):**
  merge ONLY after CI is verified green on the PR head AND the PR is
  MERGEABLE/CLEAN; mark drafts ready first; squash-merge; prune the
  branch only after confirming the merge, as a separate step, never
  chained; red stays open. Applies to handbook and knowledge-base
  draft PRs too. In this repo the rule currently blocks everything
  (B-06) — whether it is suspended here or no merge may happen needs
  Glenn's explicit call; do not leave it implicit.
- **ADR-001–ADR-018** are locked (all present, all references
  resolve). A new ADR is written when a decision locks; a locked ADR
  is not re-argued in a PR body.
- **No Hilt / Room / SQLCipher / OkHttp / Concentus** (ADR-004 /
  ADR-018). **No GGUF / LLM surface** (`SPEC_SHEET.md` §3 lists AI
  features as a non-goal for v0.1).
- **K-issues K1–K21** registered (K21: keyguard takeover, OPEN,
  never verified, since vc9, fixed in vc10, NEVER VERIFIED on
  device). Renumber nothing.

## Active milestone — reconciliation queue

Land the audit queue, in order, with the laptop/device gates
proving each landing. VM-doable work (code/doc fixes) still needs a
merge vehicle — see B-06.

- **B-01 / B-02 / B-03 code fixes** — reconciliation spec §5.
  B-01 needs ADR-017 (Glenn's decision) first.
- **Doc-truth pass** — M-22–M-30 / m-38–m-53 remainder; gate
  hardening M-15–M-21, m-24–m-26, m-35.
- **CI workflow** — spec in the reconciliation spec §2; placement is
  laptop/browser-only (token lacks `workflow` scope). Branch
  protection for `main` once CI exists.
- **Device legs** — re-pair (QR parent→child), vc13 child install,
  kill-switch E2E, every `SPEC_SHEET` §2 feature after vc7 (only
  proven E2E call is vc7, 2026-09-30), K12 screen-off PTT, K21
  keyguard, K17 fresh pairing, ICE restart recovery, a real photo,
  chat surviving restart. All UNWITNESSED at head — a reset must not
  launder these into "done".
- **Open PR queue (27 drafts):** #1–#16 handbooks, #17 REPO_STATE +
  audit + chain reset, #18–#23 REA pass-2 clean-room specs,
  #24–#26 the three gap-closing handbooks, #27 splash, this PR
  (4-file foundation). Only the first handbook PR merges cleanly;
  the rest collide on `docs/handbooks/README.md` and need rebase +
  cumulative index handling.

## Explicit non-goals

- No AI features for v0.1 (`SPEC_SHEET.md` §3). No GGUF store, no
  local LLM, no Ollama, no embeddings. The On-Device AI handbook set
  is not applicable to this repo.
- No LAN / rendezvous acceptance — superseded by ADR-015 / ADR-005.
- No general messenger, no social surface, no billing surface.
- No history rewrite, no branch deletion (`main-npzo0d` is a stale
  ancestor snapshot, safe to delete — operator write, not done in
  any PR), no deploy-authority change — all Glenn's call.
- No re-freeze or re-tag until the audit queue lands; no claiming
  deployed == tree until the B-05 live check runs.

## Decisions still Glenn's (do not settle in a PR body)

- **Licence** — no licence on file (all rights reserved); gates
  every permissive REA copy.
- **ADR-017 — pairing-time trust root** (B-01 fix).
- **Parent visibility** — metadata-only feed, clean-room spec in
  PR #22 (REA pass 2).
- **Live PTT leg** — clean-room spec in PR #23 (REA pass 2).
- **History rewrite** (B-04 serial) — redact-only is done in PR #17.
- **Q8K gone** — tablet back / replacement, witness matrix on the
  daughter's real tablet, or a replacement SDK-30-class device.
- **Deploy authority** — the narrow allow in `opencode.json:38`:
  remove it, keep it standing, or keep it to a named next deploy.
- **G-AUDIT numbers** — CHECKPOINTS arithmetic vs CHECKLIST (44 vs
  49 emulator count unsettled).
- **D6–D9** — close D7/D8 as decided, move D6/D9 into live Open
  decisions.
- **Orphaned Firestore data** — operator console delete of
  `ring/dad` + per-call rooms, or leave them.
- **Standing-merge-rule question for this repo** — suspended, or no
  merge may happen until CI exists.
- Full list with options + recommendations: `docs/REPO_STATE.md`
  §10 (PR #17, draft).
