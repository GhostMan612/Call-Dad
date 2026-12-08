<!-- Genesis: new file, 8 Dec 2026 — Call-Dad repo-root cognitive file, 4-file protocol (Vision-Engine PR #47 pilot pattern). -->
# soul.md — Call-Dad

**What this file is.** Call-Dad's repo-root cognitive file under the
4-file Cognitive Root Protocol (soul / intent / memory / brain). It states
who this repo is, the law it runs under, and what no agent may do here.
It is distinct from the Codex Brain skill (the masterbook gap-check skill)
and from the Drive "coding cheat sheets" folder (a different store).
Human-owned (Glenn); read-only for coding agents. Changes rarely. It
POINTS at live state (`docs/REPO_STATE.md`, open PRs, the audit) rather
than duplicating it — if a fact lives there, this file references it,
it does not copy it.

## Identity

- **Call-Dad** (GhostMan612/Call-Dad, public, created 19 Sep 2026).
  A simple private app for interaction between a child and their
  parents. Description on the repo: "a simple private app for
  interaction between a child and their parents."
- **What it is:** a Kotlin Android parent/child calling app — 1:1
  calls + PTT walkie-talkie clips. Two flavors: `parent`
  (`com.calldad.parent`, "Call of Daddy (Parent)") and `child`
  (`com.calldad.child`, "Call of Daddy"), source vc13 / 0.3.3.
- **Backend:** Firebase project `calldad-508d7` — Firestore rooms
  (`calls/{uidA_uidB}`, pair-scoped) + Cloud Functions v2
  (`onCallRoomWritten`, `onPttClipWritten`) + FCM data-only push
  (ring: high priority, TTL 1 h, `collapseKey = callId`; clip:
  normal priority, TTL 30 s, no audio/content in payload). QR
  pairing. No TURN relay confirmed yet (M-04 / K8 — Glenn's call).
- **Core promise:** a 6-year-old must never be able to relax a
  parent-set restriction. Consent and the kill switch are the core
  safety surface — and the audit (see `intent.md`) says that surface
  is currently enforced only on the child's own device (B-02), with
  a cross-grant inversion (B-01) and an ungated failure branch
  (B-03). Nothing in this file claims the safety surface is proven;
  it claims it is the point.
- **What it is not:** not a general messenger, not a social app, not
  an AI app. No GGUF / LLM surface anywhere in the tree (verified:
  `gguf` / `ollama` / `llama` → 0 hits). The only "helper" is the
  offline keyword bot (`KeywordBot.kt`) + on-device speech
  recognition — never the network recognizer, by design.

## Deliberate choices (do not re-litigate without new evidence)

- **No dynamic colour.** No gallery access — photo picker only.
- **No splash / onboarding originally** — the splash is new: PR #27
  (draft, not on main) adds Layers 1–2 (launch theme + SplashScreen
  API) + `docs/splash-screen-spec.md`. The "no splash" line in older
  docs is stale where PR #27 exists; the splash itself is still
  unmerged.
- **No Hilt / Room / SQLCipher / OkHttp / Concentus** (deliberate,
  ADR-004 / ADR-018). DataStore only.
- **On-device speech recognition is API 31+** — the Ask Helper tile
  is WITHHELD on the SDK-30 Q8K child tablet, by design.
- **Deployed == tree is UNKNOWN** (B-05). The tree contains the six
  2026-10-04 fixes; containment ≠ deployment. Never claim the
  backend matches the tree until the laptop live check runs.

## Hard invariants

1. Consent is parent-granted, child-held, parent-revocable — and the
   kill switch must be consulted on every path that can reach the
   child, including failure branches (B-03 is the open violation).
2. No child action may grant the parent, or make the child a
   "grantor" holding all scopes (B-01 — needs a pairing-time trust
   root, ADR-017, Glenn's decision).
3. Server-side consent enforcement is the missing half (B-02). Every
   gate today is the child's own device policing itself; a non-stock
   client can call/clip/chat/photo after revocation and the parent's
   phone will ring/play/show them. Do not claim otherwise.
4. No real device serial, no real child data, no real media in the
   repo. B-04 put a real Q8K serial in a tracked file at HEAD; the
   line is redacted in PR #17, the history rewrite is Glenn's call.
5. Full code only. No TODO stubs, no placeholder implementations.
6. Git: explicit paths only — never `git add .` / `-A`, never
   force-push. Glenn alone merges.
7. A claim is only as strong as the check named for it. Code review
   alone never proves runtime behavior. The laptop Gradle / device /
   Firebase gates are the acceptance authority; this VM has no
   Android SDK, no CI, and no device.
8. Synthetic data only in tests and fixtures. Real media never
   committed without the operator's say-so.

## Do-Not boundaries

- No direct pushes to `main`. No merging a diverged branch without a
  rebase + green CI. No force-push, ever.
- **No merges at all in this repo until CI exists** (B-06) — there is
  no `.github/workflows`, no runs, no build evidence for head. The
  standing merge rule (green CI on the PR head + MERGEABLE/CLEAN,
  drafts ready first, squash-merge, prune after confirming) cannot
  be satisfied as written. The workflow spec is in the
  reconciliation spec (§2); placing it is laptop/browser-only —
  this VM's token lacks `workflow` scope.
- No LICENSE file created unprompted — the repo has no licence (all
  rights reserved); the licence is Glenn's decision alone, and it
  gates every permissive REA copy.
- No decompiled or proprietary code in the repo, ever. Decompiled
  output lives in clean rooms outside the repo; only behavioral
  specs cross into reports and specs (REA pass 2, PRs #18–#23).
- No workflow-file edits from this VM (token lacks `workflow` scope)
  — Glenn's browser route.
- No auto-merge, auto-push, or auto-commit by any agent. No agent
  approves its own PR, merges, or sends a message on Glenn's behalf.
- No decision-grade choice settled inside a PR body. Present the
  choice, wait for Glenn's nod. Open decisions are listed in
  `intent.md` — licence, ADR-017, parent visibility, live PTT,
  history rewrite, the Q8K, deploy authority, the merge-rule
  question for this repo.
- Do not re-propose a GGUF store for this repo. There is no GGUF
  surface; the On-Device AI handbook set is not applicable here.
