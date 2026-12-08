# CHECKPOINTS.md — Call-Dad gates

> No checklist tick without its gate passing. Evidence before status.
>
> **"Device-proven" in this file means proven under the build named in the same
> row** — in practice vc5, vc6 or vc7, all superseded. No `SPEC_SHEET` §2 feature
> has been exercised on any build after vc7 — the only proven E2E call is from
> vc7 — and nothing has been witnessed on the vc11 that was installed on both
> phones 2026-10-02 (since superseded: parent vc13, child vc12, NOT PAIRED).
> A GREEN with no build named is a claim about a build nobody can identify, which
> is how a four-builds-stale proof survives three audit passes.
>
> **Every gate below is either PASSING today, PARTIAL with the remainder named, or
> explicitly VOID with a named supersession.** That property did not hold before
> 2026-10-01: G2 demanded a
> cipher round-trip and an Opus smoke test for code that was never in the build
> (no `AudioFrameCipher`, no Concentus — `AGENTS.md` "Not in the build"), and G3
> demanded a rendezvous-relay proof for a relay ADR-015 deleted. A gate nobody can
> pass is worse than no gate, because it trains a reader to ignore the ones that
> matter. Those are now marked VOID with the decision that replaced them.

## Standing gate (this lane may run it)

- **G-BUILD compile (the only check that has ever caught a non-compiling tree):** `clean assembleParentDebug assembleChildDebug`.
  - STATUS: **GREEN 2026-10-02, under an explicit operator override of RULES §1.5.** `BUILD SUCCESSFUL`, **77 actionable tasks, 77 executed, 0 from cache** (run with `--no-build-cache`). `output-metadata.json` confirms `com.calldad.parent` versionCode 11 / `0.3.1-parent` and `com.calldad.child` versionCode 11 / `0.3.1-child`. **This row is the vc11 build; the tree has since moved to vc12 and this evidence does NOT cover it.**
  - **Run it with `--no-build-cache` or do not believe it.** The first attempt the same day reported **34 tasks `FROM-CACHE`, including `compileParentDebugKotlin`** — a cache hit means Gradle restored a previous successful output, so the compiler never ran and the run proves nothing about the current tree. That result was discarded and re-run. This is the same class as every other finding in this file: the check ran, and the check was not looking at what I thought.
  - **Then:** install each flavor to its own device with `adb install -r` (never a crossed install; verify the *other* flavor reports NOT INSTALLED before and after). `-r` preserves the anonymous Firebase account, the paired peer UID and the child's consent grant — re-pairing is not needed and re-pairing would destroy the thing under test.
  - **What it proves:** the tree compiles, packages, and installs with data intact. **What it does not prove:** any behaviour whatsoever. An install is not a witness.

- **G-ALL host:** `tools/verify_project.py` + `:app:testParentDebugUnitTest :app:testChildDebugUnitTest` + `:app:lintParentDebug :app:lintChildDebug` + `node --test functions/*.test.js` + the Firestore rules emulator, via the **`gate` tool**.
  - STATUS: **GREEN 2026-10-01, re-run with `--rerun-tasks`** — verify PASS (10 dirs + 102 files, including the control-byte ban); unit **538 tests across both flavors (269 per flavor) / 0 failures**; lint **0 errors** both flavors; functions **13/13**; **rules emulator 44/44**. First recorded against `4a5c555` (the brace fix), re-run at `87ab914`, and re-run at `313e566` — which is where `DocTruthRegressionTest` (9 tests, added for the doc-truth defects) took the suite from 520 to 538. Re-run it after any source change rather than inheriting this row.

- **G-AUDIT (2026-10-02):** the six-auditor sweep on `c440ad4`. verify PASS (10 dirs + 102 files); unit **580 across both flavors (290 per flavor) / 0 failures**; lint **0 errors** both flavors; functions **13/13**; rules emulator **49/49** (was 44 — five new tests, three of which were seen failing against the rules as they stood before the fix). 283 is 269 plus fourteen consent/kid-safety regressions added for the wakeup-path kill switch, the PTT scope mixup, the back-button escape, the ungated Helper microphone and the network-recognizer fallback. **The suite grew because the tree was wrong, not because the gate needed padding.**
  - **These host gates do not compile the app** — that is what G-BUILD is for, and it did not exist as a row until 2026-10-02. Three commits (`8f47512`, `4a5c555`, `313e566`) carried a full-green G-ALL row and none of them had been through a compiler. `e0cb047` has. Supersedes the G-C11 row in `CHECKLIST.md`, which was recorded against `8f47512` — a tree that did not compile.
  - **What this row does NOT prove: that the app builds.** No suite in this repo compiles the app. `8f47512` was pushed to `origin/main` with a duplicated brace and this gate printed GREEN on it. `assembleParentDebug` is the only thing that has ever caught that class, and `tools/prove_gates_bite.py` now asserts the gate goes red on one via the Kotlin compiler.
  - The `gate` tool is the sanctioned entry point (RULES §1.4a). It names a SKIPPED suite in the verdict rather than folding it into a green, and it runs the rules emulator with the Studio JBR on PATH so a security gate cannot vanish. Evidence: the verdict line plus the per-gate blocks.
  - **The tool runs both function files (13 tests), not just `ring.test.js`.** Until `313e566` it ran 6 of 13 and printed PASS — the exact thing RULES.md warns against in bold. **Caveat when you fix the tool itself: its binary is loaded at session start, so a fix to `gate.ts` is not live in the session that made it.** After editing it, run the raw command to confirm the count, and do not read a 6-test functions line as a regression.

## Historical phases

- **G0 scaffold:** verify_project.py exits 0 (tree + required docs + no secrets + no real-child-data strings). Evidence: pasted tail. **GREEN.**
- **G1 skeleton:** flavored unit tests PASS + flavored lint 0 errors. Evidence: the gate's own summary block. **GREEN** (superseded in practice by G-ALL).
- **G2 voice (host):** signaling state-machine tests + replay/echo guards. **GREEN as narrowed.**
  - **VOID (2026-10-01):** the cipher round-trip and Opus encode/decode clauses. There is no `AudioFrameCipher` in the build and no Concentus; WebRTC supplies DTLS-SRTP and Opus internally (ADR-005). Nothing to test, and a gate that names absent code sends a reader looking for it.
- **G2-device (human):** ring, intelligible voice ≥30s, hangup + redial on Moto G. **GREEN — device-proven under vc7, 2026-09-30. NOT re-proven on vc10 or vc11**, and this file's "device-proven" always means "under the build named in the row" (`CURRENT_STATE.md` §5).
- **G3 chat + remote:** receipt transitions proven, duplicate ingest → single row, remote reachability. **GREEN on the host half.**
  - Receipt transitions and duplicate-ingest single-row: `ChatThreadTest`.
  - **VOID:** "remote signaling via relay". The rendezvous relay is superseded by pair-scoped Firestore rooms (ADR-015) plus an ICE relay for media (K8, device-proven). The SPEC_SHEET §2.3 "remote works via rendezvous" is met by a different mechanism; the clause is retired rather than left satisfiable only by resurrecting a retired design.
  - REMAINING (human): a message survives an app restart on both phones.
- **G4 photo + video:** photo chunk→reassemble byte-identical on a host fixture + device E2E; video decision ADR. **Host half GREEN.**
  - Byte-proof: `PhotoTransferTest`, synthetic fixtures only. Verdict: a flipped byte, a missing chunk, and reordered chunks are each caught.
  - Device E2E: **REMAINING (human)** — no real photo has ever been sent.
  - Video: ADR-005 DECIDED WebRTC; both-way video device-proven **under vc7**, 2026-09-30. **GREEN for vc7 only — not re-proven on vc10 or vc11.**
  - **The donor `SovereignImageEngine` port is NOT required** — the encode/chunk/verify/assemble chain in `PhotoTransfer` + `PhotoClient` is a fresh implementation that meets the same contract, and the byte-proof is the evidence.
- **G5 hardening:** parent gate, consent enforcement, kid-UX sheet, no-escape audit. **Host half GREEN; device half is the last open v0.1 item.**
  - Parent gate: `ParentGate` + `ConsentScreenSafetyTest` (parent-only AND findable).
  - Consent: `ConsentGateTest` (expiry, revocation, scope, party, prospectivity) + `firestore.rules` consents/revocations stanzas.
  - **VOID (conditional clause):** "SQLCipher open/close (if ADR-003 yes)". ADR-003 is a deferral-with-justification and ADR-018 sharpens when it re-opens (the first LOCAL message/photo store). A conditional gate on a deferred decision is a gate that can never close; it is now a named re-open condition instead.
  - Kid-UX: `docs/kid-safe-ux.md` 12 criteria with a machine/HUMAN split; `KidUxAuditTest` + `ChatKidSafetyTest` + `PhotoSafetyTest`.
  - No-escape: no `ACTION_VIEW`/`BROWSABLE`/`SEND`/`WEB_SEARCH`/`market://` in `ui/`; system back pops to Home; the only `startActivity` is internal.
  - REMAINING (human): the whole v0.1 walkthrough on both phones.
- **G-C8 device (human, ADR-015):** ring from every screen, answer, hangup each side, no-answer, glare, mid-call kill, game sync, pairing gate. **PARTIAL** — items 1–4 and the mobile-data call are PROVEN **under vc7 only**; killed-app ring, force-stop, doze, no-answer timeout, lost-peer end and game sync mid-call remain unwitnessed **on any build**. This is CURRENT_STATE K11.
- **G-C11 host (2026-10-01):** the reconnect fix. `IceRestartTest` now pins the CALLER side explicitly — the half that shipped missing — plus the round monotonicity in `firestore.rules` (4 emulator cases). **GREEN**, and the reason is written up in ADR-010 (7).
- **G-C12 host (2026-10-01):** the CONSENT ENFORCEMENT pass. `ConsentEnforcementRegressionTest` (14 tests) pins: calling gated in both directions; an incoming ring refused *before* the phone rings, with ENDED published so the caller's phone stops too; an unknown decision denied rather than permitted; revocation ending an in-progress call; the walkie talkie gated both ways including the engine's own send path; the parent's sequence read from the grants it AUTHORED, refreshed on a cert tick rather than a scope change; and **every feature's Firestore listener gated, not just its screen**. **GREEN.**
- **G-C13 gate integrity (2026-10-01):** the gates are now *proven* able to fail. `tools/prove_gates_bite.py` injects a **duplicated brace** into a `.kt` file — the exact shape of the `8f47512` bug — and asserts the gate goes red **via the Kotlin compiler**, then that the tree is restored byte-for-byte and green again. Verified: baseline PASS → `compileParentDebugKotlin FAILED` → restored PASS. (Its earlier version injected a literal control byte, which proved only that `verify_project.py` reads bytes and never exercised the compiler.) That earlier version found a real `0x1F` in a comment in `CallLogStore.kt` and a `0x00` + `0x1F` in `ChatText.kt`, invisible to grep, diff and review because git treats a file with a control byte as binary. **This gate exists because the `gate` tool once printed GREEN from a failing compile, and then did so again on a pushed commit.**
- **G-C14 (2026-10-01, post-`4a5c555`):** re-ran all five suites with `--rerun-tasks` against the fixed tree. verify PASS (10 dirs + 102 files); unit **520 tests across both flavors (260 per flavor) / 0 failures**; lint **0 errors** both flavors; functions **13/13**; rules emulator **44/44**. **GREEN** — and note what it certifies: the host gates, not a build. (Superseded as a current-state row by G-ALL at `313e566`: 538 tests, after `DocTruthRegressionTest` landed.)
- **R2-M-22–M-30 (2026-12-08):** doc-drift leftovers (audit M-23/M-26/M-27/M-28/M-29/M-30 — M-22, M-24 and M-25 were already covered by open draft PRs #17 and #39, and are NOT re-done here). Fleet staleness rewritten to truth at head (source vc13/0.3.3; parent Moto G 2025 on vc13; child Q8K tablet on vc12, fresh install, NOT PAIRED; BLU View 5 retired on vc11) in README:11, AGENTS:99, RULES:122/126, CHECKLIST:100, SPEC_SHEET.json:39, kid-safe-ux, device-profiles:8; historical install claims annotated stale (AGENTS:127, RULES:155, SESSION_HANDOFF:106, GEMINI_HANDOFF:11) in #17's style. The 'No §2 feature on hardware' absolute qualified to 'on any build after vc7' (README:57, SESSION_HANDOFF:95, CHECKPOINTS:7, device-profiles:16). device-profiles pairing contradiction resolved: the `-r` 'no re-pair needed' bullet was the retired BLU's install, and pairing MUST be redone for the Q8K. Privacy lines negated inline (MASTER_BLUEPRINT:42, reuse-map:30, firebase-firestore-plan:14): chat/photos/PTT live in the pair's Firestore room with no parent opt-in (RULES §1.7a). Last-gates Frankenstein row restored to its dated run (538/269 + 44/44 at `313e566`, 2026-10-01); CURRENT_STATE:140 and firebase-firestore-plan 44→49. q8k parent install line updated to vc13. No count changes — docs only.

## Rules that gate the rules

The emulator suite is a **security** gate, and a security gate that skips must never read as green. Two clauses in `firestore.rules` were nearly unmeetable and cost real debugging time; both are recorded where they now live so they are not rediscovered:

1. A nested `match` block cannot reliably resolve a wildcard bound in an **ancestor** match block — it throws an *evaluation error* instead of denying, and an evaluation error is indistinguishable from a permission problem in a log line. Everything is one level below the room.
2. A Firestore path must have an **odd** number of segments to be a collection. A two-segment-below-room collection reference is a document, and the client SDK rejects the call outright.

Run the suite with the JVM on PATH, or it exits non-zero and looks like a pass-by-skip:
`cd tools\rules-test; $env:JAVA_HOME="C:\android\Android Studio\jbr"; $env:Path="$env:JAVA_HOME\bin;$env:Path"; npx firebase emulators:exec --only firestore --project demo-calldad "node --test"`
