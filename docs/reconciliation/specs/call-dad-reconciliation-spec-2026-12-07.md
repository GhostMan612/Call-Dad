# Call-Dad — Reconciliation Spec (2026-12-07)

- **Repo:** GhostMan612/Call-Dad, public, Kotlin
- **Base:** main `c9fa31d` = `c9fa31de16ec44f471dbe9a25bf670d2a0869777` (2026-10-04)
- **Audit:** `docs/audits/call-dad-adversarial-audit-2026-12-07.md` (this PR) — verdict
  **NOT RECONCILED**, 6 BLOCKER / 30 MAJOR / 53 MINOR = 89 findings
- **Status of this spec:** SPEC ONLY. No code in this PR fixes any finding below
  (the only code-adjacent change in this PR is the B-04 serial redaction in
  `docs/q8k-tablet-reference.md:26`, which is a doc edit, not a code fix).
- **Verification rule, per finding:** the code fixes below are VM-writable
  (Kotlin / rules / functions / host Python), but **none of them is verified
  until laptop CI exists and is green on the fix's PR head AND the device leg
  listed for that fix has been witnessed**. There is no CI in this repo
  (B-06), no Android SDK on this VM, and no device access from this VM.
  A fix merged without those two legs repeats the `8f47512` failure mode
  (non-compiling tree pushed with a green gate).

Labels: VERIFIED = read in the tree at `c9fa31d`. UNTESTED = needs a run/device.

---

## 1. BLOCKER fix specs (B-01 – B-06)

### B-01 — Cross-grant: a child can grant the parent, become "grantor", hold ALL scopes

- **Files:** `app/src/main/java/com/calldad/consent/ConsentStore.kt:168-186, 245, 421-430`;
  `app/src/main/java/com/calldad/ui/screens/ConsentScreen.kt:107-122, 232, 258-264`;
  `firestore.rules:248-320` (esp. `:305-313`); `tools/rules-test/rules.test.js:506-561`
- **Root cause (VERIFIED):** `isGrantor` = "have I ever authored a cert here"
  (`ConsentStore.kt:245`); `grantorIsThePeer` in the rules only requires
  grantor ≠ grantee. Nothing in Firestore says which UID is the grown-up.
  `ConsentScreen` is gated only by `ParentGate` — no check that this device
  is the parent, the parent flavor, or an existing grantor.
- **Fix (VM-writable):**
  1. Establish a pairing-time trust root (Glenn's decision — see §4 item 3
     and §5): the parent role is decided at pairing (role in the QR payload,
     or a signed credential) and recorded where the child cannot write it.
  2. `ConsentStore.isGrantor` must derive from that pairing-time role, never
     from "authored a cert". `recompute` must never grant all scopes on
     authorship alone.
  3. Rules: `grantorIsThePeer` must additionally require the grantor UID to
     be the pairing-recorded parent UID.
  4. `ConsentScreen` must check parent flavor / pairing role before showing
     grant controls, in addition to `ParentGate`.
  5. **Do NOT "fix" this by adding a role field that any member can also
     write** (the rules test itself says this — `rules.test.js:536-554`).
     A writable role field is the same bug wearing a hat.
- **Acceptance criteria:**
  - A1. A child-authored grant naming the parent as grantee is denied by the
    rules AND confers no scopes on the child's device.
  - A2. A later parental revocation naming the child as grantee revokes the
    child's scopes (the current inversion — parent becomes the gated
    grantee — is gone).
  - A3. The rules test that today *asserts* a cross-grant succeeds
    (`rules.test.js:536-540`, "KNOWN GAP") is flipped to assert denial, and
    the suite still passes 49/49 + new cases.
  - A4. `ConsentScreen` grant controls are unreachable on the child flavor
    without the pairing-recorded parent role.
- **Verification steps:**
  - V1. Host: `:app:testParentDebugUnitTest :app:testChildDebugUnitTest`
    green, rules emulator green with the new denial cases (laptop CI — no CI
    exists yet, see §2).
  - V2. Device leg (operator + both devices, after re-pair — see §3):
    on the child's phone, pass `ParentGate`, open Consent, attempt "Allow
    everything" → denied, no scopes change; on the parent phone, revoke →
    child's scopes drop within one Firestore round-trip.
  - V3. Negative control: a modified client writing a cross-grant directly
    to Firestore gets a rules denial (emulator + live console check).
- **What this PR does:** nothing to the code — spec only. The trust-root
  choice itself is Glenn's call (§4).

### B-02 — Zero server-side consent enforcement: every gate is the child's own device policing itself

- **Files:** `firestore.rules:62-101, 106-118, 130-164, 177-232, 248-360`;
  `functions/index.js:69-102`; `functions/ring.js:10-22`; `functions/clip.js:38-50`
- **Root cause (VERIFIED):** `consent` appears in `firestore.rules` only in
  comments and in the `consents/`/`revocations/` authorship rules — never as
  a condition on a call, clip, message or photo write. Both Cloud Functions
  push on any well-formed room/clip write with no consent read.
- **Fix (VM-writable):** enforce consent server-side, one of:
  - (a) rules `get()` on the grantee's live cert before allowing `calls`
    RINGING transitions and `ptt`/`chat`/`photos` creates; or
  - (b) `onCallRoomWritten` / `onPttClipWritten` suppress the push when no
    live CALL grant covers the callee (push suppression only — the write
    itself would still land, so (a) is preferred for the write path).
  - Keep the client gates; server enforcement is additive, not a replacement.
- **Acceptance criteria:**
  - A1. A RINGING write with no live CALL grant is denied by the rules (or,
    under (b), produces no push AND is recorded as suppressed).
  - A2. A clip/chat/photo create with no live grant for its scope is denied.
  - A3. Revocation takes effect server-side within one rules evaluation —
    no "revoked but still ringing" window for non-stock clients.
  - A4. No regression: a live grant still permits the same writes (existing
    49 rules tests still pass + new cases).
- **Verification steps:**
  - V1. Host: rules emulator with new revocation cases (grantee revoked →
    RINGING denied; clip denied; chat denied; photo denied) — laptop CI.
  - V2. Device leg: parent revokes CALL on the parent phone; child (stock
    build) attempts a call → denied; a direct Firestore write with the
    child's anonymous credentials → denied by the rules (operator console /
    emulator-backed check, not a stock-build-only test).
  - V3. Live: after deploy, `firebase functions:list` + deployed-rules read
    confirm the enforcing rules are the deployed ones (see B-05).
- **What this PR does:** spec only. Note B-02 is distinct from B-01: even
  with a trust root, revocation would still be client-enforced only until
  this fix lands.

### B-03 — FGS promote-failure posts an UNGATED high-importance "Incoming call" notification

- **Files:** `app/src/main/java/com/calldad/fcm/CallForegroundService.kt:100-118`;
  `app/src/main/java/com/calldad/fcm/CallMessagingService.kt:236-270, 98-107`
- **Root cause (VERIFIED):** on `startForeground()` rejection the service
  posts `postIncomingCallFallback` (HIGH importance, lockscreen PUBLIC,
  routes to the ring screen) and returns before `validateAndWatch` — the
  only consent gate — ever runs. The KDoc claiming the gate runs first is
  wrong. The *other* fallback path (`gatedFallback`) is correctly gated.
- **Fix (VM-writable):** either
  - (a) route this branch through the same `hasConsent` /
    `decisionNow(CALL)` check as `gatedFallback`, posting nothing on denial;
    or (b) delete the branch and stay silent (fail closed).
  - Also fix the `postIncomingCallFallback` KDoc, and delete the dead
    `postHeadsUpFallback` wrapper (`CallMessagingService.kt:200-202`, m-01)
    in the same change so a future caller cannot re-wire to the ungated poster.
- **Acceptance criteria:**
  - A1. No code path posts on `CHANNEL_INCOMING_CALL` without a prior
    `decisionNow(CALL)` grant for the current generation.
  - A2. With consent revoked, a forced promote-failure produces no visible
    notification, no ring-screen intent, and a log line recording the
    suppression.
  - A3. The `gatedFallback` path is unchanged and still gated.
- **Verification steps:**
  - V1. Host: unit test forcing the promote-failure branch with consent
    revoked → assert no notification posted; with consent granted → gated
    fallback posts. Laptop CI.
  - V2. Device leg (most likely real-world trigger is UNTESTED): Q8K tablet
    (SDK 30) — `phoneCall` FGS type was introduced in API 34; confirm
    whether `ServiceCompat.startForeground` degrades cleanly or throws on
    SDK 30, and witness the revoked-consent promote-failure case on the
    tablet. Moto G 2025 (SDK 36) as the control.
  - V3. Source-scan pin: a regression test asserting every
    `postIncomingCallFallback` call site is preceded by a consent check
    (note M-15: use `missingDelimiterValue` / `require(start >= 0)` guards —
    a bare `substringAfter` slice passes vacuously).
- **What this PR does:** spec only.

### B-04 — Real device serial in a tracked file at HEAD (new leak, same class as the last one)

- **Files:** `docs/q8k-tablet-reference.md:26`; `tools/verify_project.py:126-131`
- **Root cause (VERIFIED):** the serial `Q8KQ1219PC002109` is printed in a
  tracked file, in a paragraph citing the gate as if it covered it. The gate
  bans only ≥14 *consecutive digits* and `adb-…` mDNS forms; this serial is
  alphanumeric with a longest digit run of 6, so the gate passes it.
- **Fix:**
  1. **Done in this PR:** redact the serial from
     `docs/q8k-tablet-reference.md:26` (replaced with a dated redaction note;
     see the PR body). The file's line 27 ("It is 16 digits…") now refers
     to the redacted value; it was left untouched per the redaction
     instruction (edit only line 26) and is noted here, not silently fixed.
  2. **VM-writable, specced:** widen `verify_project.py`'s serial patterns
     to alphanumeric serial shapes (e.g. `[A-Z0-9]{12,}` tokens in device
     docs, or at minimum the Q8K pattern form), with a regression fixture
     containing a `Q8KQ1219PC002109`-shaped token that the gate must reject.
     Also narrow the `synthetic-only` file-wide exemption (m-24) so a real
     serial in a sentinel-carrying doc cannot pass.
  3. **Glenn's decision:** history rewrite (see §4 item 1). The serial is in
     the **public** repo's history; redaction stops future exposure, it does
     not un-publish it.
- **Acceptance criteria:**
  - A1. No literal device serial remains in any tracked file at the PR head
    (gate run over the full tree).
  - A2. `verify_project.py` fails the gate on an alphanumeric serial of the
    Q8K shape, and its self-test pins that shape.
  - A3. Glenn has ruled on history rewrite (a/b/c — §4 item 1) and the ruling
    is recorded in `docs/REPO_STATE.md`.
- **Verification steps:**
  - V1. Host: `tools/verify_project.py` run + self-test with the new fixture
    — laptop CI (no CI exists yet, see §2).
  - V2. Tree grep for the literal serial and for `[A-Z0-9]{12,}` tokens in
    `docs/*` at the fix's head.
- **What this PR does:** the redaction (1) only. Gate hardening (2) and the
  history decision (3) are specced here, not applied.

### B-05 — "Deployed code now equals the tree" is self-contradictory; deployed backend state is UNKNOWN

- **Files:** `SESSION_HANDOFF.md:74`, `blueprints/CURRENT_STATE.md:252`,
  `blueprints/CHECKLIST.md:194`, `blueprints/ROADMAP.md:25`,
  `docs/q8k-tablet-reference.md:169`, `SPEC_SHEET.json:27`;
  `functions/index.js`; `firestore.rules`
- **Root cause (VERIFIED):** the head commit claims both "rules compiled and
  released" AND "both reported 'no changes detected', which is the proof
  that … the deployed code now equals the tree". Both cannot be true of the
  same deploy. Independently: `functions/index.js` last changed at `79434a7`
  (2026-10-03 — TTL 30s→1h, `collapse_key`, retry) while the last recorded
  functions deploy before that was 2026-09-30; a 2026-10-04 deploy reporting
  "no changes detected" would mean those changes are NOT live — contradicting
  the same sentences' claim that they "are live". Same tension for rules
  (also changed at `79434a7`, after the 2026-10-01 release).
- **Fix — NOT VM-doable. Laptop / operator live check only:**
  1. From the laptop/operator (Firebase console or CLI, project
     `calldad-508d7`): `firebase functions:list` + read the deployed
     Firestore rules + read the deployed function config.
  2. Compare hash-for-hash against the tree at `c9fa31d`
     (`functions/index.js`, `firestore.rules`, `functions/package.json`
     lockfile pins: firebase-functions 7.4.0 / firebase-admin 14.5.0).
  3. Record, in the checklist + `docs/REPO_STATE.md`: region, memory,
     timeout, retry/minInstances as *deployed* (none of these are in code —
     see m-21); whether anonymous auth is the only sign-in method enabled;
     whether App Check is enforced console-side.
  4. If deployed ≠ tree, redeploy from the operator (see §4 item 3 on deploy
     authority) and record the new deploy with its output.
- **Acceptance criteria:**
  - A1. A dated deploy record exists naming the deployed rules/functions
    hashes and stating deployed == tree or deployed ≠ tree with the diff.
  - A2. Region/memory/timeout/retry are recorded as deployed values, not
    assumed from platform defaults (us-central1 / 256 MB are defaults,
    ASSUMED, not verified).
  - A3. The six 2026-10-04 fixes (consent read, chunk ceiling,
    `negotiationRound` reset, ring TTL, retry, `collapse_key`) are each
    confirmed live or confirmed absent — no longer claimed both ways.
- **Verification steps:**
  - V1. Live console/CLI output pasted into the checklist (operator).
  - V2. A test ring/clip against the live project exercising the TTL and
    retry behaviour (device leg, §3).
- **What this PR does:** spec only. `docs/REPO_STATE.md` records
  deployed == tree as UNKNOWN. No prose in this PR asserts a deploy.

### B-06 — No CI + no build evidence for head

- **Files:** repo-wide absence (VERIFIED): `.github` → 404; `actions/runs`
  `total_count: 0`; zero CI config strings in the 249-file tree.
  `blueprints/CHECKPOINTS.md:22-28` (G-BUILD, vc11 only);
  `blueprints/CHECKLIST.md:228`
- **Root cause (VERIFIED):** no workflows, no runs, no other CI config. The
  only "gates" are human/lane-run, local-only host scripts. No build evidence
  for head (vc13) at all: the only build/packaging evidence is G-BUILD for
  **vc11** (`e0cb047`, 2026-10-02, 77 tasks). No gate row anywhere records a
  vc12 or vc13 assemble. Head's ability to compile, package, and install is
  UNTESTED in the record.
- **Fix — two parts:**
  1. **CI workflow (laptop/browser only — see §2).** The token cannot touch
     `.github/workflows/*`. No workflow file is proposed or included in this
     PR; the spec is §2 below.
  2. **vc13 build evidence (laptop, operator):** run
     `clean assembleParentDebug assembleChildDebug` with `--no-build-cache`
     on the laptop, record the task count / executed / from-cache numbers,
     the `output-metadata.json` fingerprints (parent vc13 / child vc13),
     and add a G-BUILD row for vc13 in `blueprints/CHECKPOINTS.md` (do not
     overwrite the vc11 row — append). The claimed vc13 child APK ("built,
     fingerprinted and waiting") gets its fingerprint recorded or the claim
     retracted.
- **Acceptance criteria:**
  - A1. A CI workflow exists on `main`, has run on a PR head, and is green
    (see §2 for the job list).
  - A2. A vc13 assemble row exists with task counts and fingerprints.
  - A3. Until A1 holds, **no PR can satisfy the standing merge rule as
    written** (merge ONLY after CI verified green on the PR head AND the PR
    is MERGEABLE/CLEAN) — that needs an explicit call from Glenn: either
    the rule is suspended for this repo or no merge may happen. Do not leave
    it implicit. This PR is DRAFT and unmergeable under the rule either way.
- **Verification steps:**
  - V1. Workflow run URL + green checks on the PR that introduces it
    (Glenn's browser/laptop).
  - V2. Laptop assemble log pasted into the checklist.
- **What this PR does:** spec only (this section + §2).

---

## 2. CI workflow spec (laptop / browser only — Glenn's step)

No workflow file is included in this PR. The GitHub token available on this
VM cannot touch `.github/workflows/*` (tree creation 404s on those entries
while identical calls succeed for other paths — verified workspace lesson).
Adding CI is a laptop/browser job for Glenn. This section is the build
instruction for that job.

**File:** `.github/workflows/ci.yml` (new).

**Triggers:** `push` and `pull_request` on `main`. (No `workflow_dispatch`
needed; keep the first version minimal.)

**Jobs (one job per gate, so a failure names the gate):**

| Job | Runs | Notes |
|---|---|---|
| `verify` | `python3 tools/verify_project.py` | Host-only; pins 10 dirs + 102 files. Add `tools/validate_opencode_config.py --self-test` here once M-17 is fixed (wired gate) — do not add it before the script is wired, or the job will fail on the unwired script's network fetch. |
| `unit` | `:app:testParentDebugUnitTest :app:testChildDebugUnitTest` | JDK 17, Android SDK 35, Gradle 8.13. Must parse and compare counts: fail if either flavor runs 0 tests or the per-flavor count ≠ 290 (M-19 — exit-code-only verdicts are what let `8f47512` through). |
| `lint` | `:app:lintParentDebug :app:lintChildDebug` | 0 errors both flavors. |
| `functions` | `node --test functions/*.test.js` | Node 22. Must assert 13/13 (6 ring + 7 clip), not just exit 0. |
| `rules` | `tools/rules-test/` (Firestore emulator) | 49/49. Needs a JVM on PATH (Studio JBR or equivalent) — the emulator refuses to start without one, which is how the suite once went missing. Pin the emulator deps: `tools/rules-test/package.json` uses `^` ranges with no lockfile in the tree (m-20) — commit a lockfile or pin exact versions in this job. |
| `assemble` | `clean assembleParentDebug assembleChildDebug --no-build-cache` | The only step that has ever caught a non-compiling tree. Record task counts + fingerprints as job output. |

**Runner / environment:** `ubuntu-latest`; JDK 17 (Temurin); Android SDK
with `compileSdk 35`; Node 22. `google-services.json` is gitignored and
operator-placed — the assemble job needs it or a documented stub path; do
not commit a real one. TURN creds come from `local.properties` (gitignored);
leave empty for CI (STUN-only default) and record that.

**Branch protection (same browser step):** `main` is currently unprotected
(`protected: false`) — every one of the 99 commits landed by direct push.
Once CI exists, protect `main`: require the CI jobs green + PR review before
merge. Until then, nothing enforces the standing merge rule mechanically.

**Acceptance:** the workflow runs green on a PR head (not just on `main`),
and the run is linked from `docs/REPO_STATE.md`. Red stays open — a red
workflow blocks the merge; it does not get deleted or bypassed.

---

## 3. Device legs (operator + devices — Glenn's call on the child device)

**Fleet truth at head (CLAIM, per repo docs; no device access from this VM):**

| Device | Role | Build | Installed | State |
|---|---|---|---|---|
| Moto G 2025 | Parent | vc13 / 0.3.3-parent | 2026-10-04 15:01:20 | Installed; peer store still holds the retired BLU View 5's UID |
| Q8K tablet (MASTERTECH / Unisoc sp7731e, SDK 30, Android 11) | Child | vc12 / 0.3.2-child | 2026-10-03 16:38:44 | Fresh install, unpaired, no anonymous Firebase account, no consent grant |
| BLU View 5 | — (retired) | vc11 / 0.3.1 | 2026-10-02 | Out of the pair; left untouched, do not install to it |

**Pairing state: NOT PAIRED.** The Q8K is a fresh install; the Moto's peer
store holds the retired BLU UID. Operator must re-scan the QR parent→child.
Until then nothing pairs; a stale BLU room will simply never connect. First
launch after re-pair will look "broken" by design (fail-closed consent: no
grant → no call) — the head commit itself warns this "looks exactly like a
broken app".

**Child-device availability — Glenn's call (see §4 item 2).** The Q8K was on
loan, "gone after 2026-10-10" — that date is ~8 weeks past at audit date
(2026-12-07); no tree update since 2026-10-04 records its return or continued
availability. The daughter's real device (a tablet at home) was never the Q8K.
The entire vc13-child / re-pair / kill-switch witness plan depends on a child
device existing. Do not let the handoff keep saying "replug the tablet" as if
it were on the bench.

**Witness matrix (all UNWITNESSED — carried forward, not reset away):**

1. Re-pair Moto + Q8K (or replacement child device); install the vc13 child
   APK (claimed "built, fingerprinted and waiting" — record the fingerprint
   or retract the claim, B-06).
2. Kill switch end-to-end on device — never witnessed on any build. This is
   the last item of the witness matrix and the single most important leg.
3. Every `SPEC_SHEET` §2 feature on any build after vc7 (the only proven E2E
   call is vc7, 2026-09-30).
4. K12 screen-off PTT; K21 keyguard (locked-phone ring must not trap the
   grown-up); K17 fresh pairing; K11 remainder (killed-app ring, force-stop,
   doze, no-answer, lost-peer end, game sync mid-call); ICE restart recovery;
   a real photo sent and verified; chat surviving restart.
5. B-03 leg: revoked-consent promote-failure on the Q8K (SDK 30) vs Moto G
   (SDK 36) — see B-03 V2.
6. B-01 leg: cross-grant attempt from the child phone after the trust-root
   fix — see B-01 V2.

**Recording:** each witnessed item gets a dated checklist row with the
operator's evidence (what was seen, on which build, on which device). An
install is not a witness. A host-suite green is not a witness.

---

## 4. Glenn-decision items (artifact-chain §(f) — options + recommendation; NOT applied in this PR)

### (1) The Q8K serial in the tree (F10 / B-04)

- **Options:** (a) redact the serial from `docs/q8k-tablet-reference.md:26`
  and rotate nothing (serial alone is low-risk, but the file is public on
  GitHub); (b) redact + rewrite history (force-push — violates RULES §1.4's
  no-rebase-public-history rule, needs explicit operator order); (c) leave it
  and record an accepted exception.
- **Recommendation: (a)** — redact in place with a dated note, and separately
  harden `verify_project.py`'s pattern to catch alphanumeric serial shapes.
  History rewrite for a device serial is disproportionate; but note the repo
  is public, so the serial is already exposed — redaction stops future
  exposure, it does not un-publish it.
- **Done in this PR:** the (a) redaction itself (line 26 only). The history
  half of (b) vs (a) is still Glenn's call — the redaction note says so.

### (2) The Q8K is gone (F11)

- **Options:** (a) Glenn confirms the tablet is back / a replacement child
  device exists — then the vc13-child install + re-pair + witness matrix
  unblocks; (b) the witness matrix waits for the daughter's real tablet at
  home — then the Q8K-dependent rows (vc13 child install, K11 remainder on
  SDK 30) move to BLOCKED with the real device named; (c) buy/borrow a
  replacement 32-bit/SDK-30-class tablet — the Q8K was the only sub-API-31
  device, and K12/K21 on API 30 is otherwise untestable.
- **Recommendation: (a) or (b) — Glenn's call; do not let the handoff keep
  saying "replug the tablet" as if it were on the bench.**

### (3) Deploy authority (F1/F17 / M-16)

- **Options:** (a) remove the allow (default — restores RULES §1.5a, lane
  never deploys, operator deploys); (b) keep a standing narrow `ask` allow
  for exactly `firebase deploy --only firestore:rules,functions` and amend
  RULES §1.5a + AGENTS.md to say so (the lane *can* deploy this one command,
  operator still approves each run); (c) keep it temporarily until a named
  next deploy, with an expiry date.
- **Recommendation: (a)** — the allow's own comment and two checklist rows
  already decided this twice; (b) is defensible but requires amending
  canonical law, which is a bigger decision than the deploy it served.
- **Not applied in this PR:** the allow (`opencode.json:38`) is still present
  at head, and `blueprints/CHECKLIST.md:196` is still unchecked. Removing it
  would pre-empt this decision. The DocTruth pin widening (ban any
  non-`"deny"` deploy rule) and the `LESSONS_LEARNED.md` pin-description fix
  ride with whichever option Glenn picks.

### (4) G-AUDIT numbers (F5 / M-25)

- The two files cannot both be right. Recount-verified (`^\s*@Test` at each
  ref): `c440ad4` = 269/flavor (538) · `79434a7` = 278 (556) ·
  `5c446ac` = 283 (566) · head = 290 (580).
  `CHECKPOINTS.md:32` says 580/290 + 49/49 for G-AUDIT on `c440ad4`;
  `CHECKLIST.md:193` says 556/278 + 44/44 for the same run.
- **Options:** (a) accept the CHECKPOINTS arithmetic (269 → 283 → 290;
  G-AUDIT = 566 total, 49/49) and correct `CHECKLIST.md:193` to 566/283/49/49
  with "fourteen regressions"; (b) accept CHECKLIST (556/278, nine
  regressions, 44/44) and correct CHECKPOINTS.
- **Recommendation: (a)** — it is the only account consistent with the
  G-NAMES row (`CHECKLIST.md:192`: "290 is 283 plus seven") and with the head
  tree (290). But the *emulator* count at G-AUDIT (44 vs 49) cannot be settled
  from the tree — Glenn or the coordinator should confirm from the 2026-10-02
  session record before the correction lands.
- **Not applied in this PR:** both G-AUDIT rows are left exactly as they are.

### (5) D6–D9 (F21 / m-33)

- **Options:** close D7/D8 as decided (they are, in RULES §1.7a); carry D6
  (ratify §1.7a) into the live Open decisions; close or carry D9 (comments
  law) explicitly.
- **Recommendation: close D7/D8 with a one-line entry each pointing at RULES
  §1.7a; move D6 and D9 into the live Open decisions section.** Leaving
  decided items open trains readers to ignore the list.
- **Not applied in this PR:** the only record of D6–D9 is still
  `SESSION_HANDOFF.md:762-768`, below the `## ARCHIVE` banner.

### (6) Orphaned Firestore data (F29 / m-36)

- `ring/dad` doc + per-call rooms, recorded 2026-09-20, never resolved.
- **Options:** (a) operator deletes them from the console (they are dead
  data, nobody reads them); (b) leave them (harmless, but they are the exact
  "orphan" class K18 was created to kill).
- **Recommendation: (a)** — a console delete by the operator; record it in
  the checklist when done.

---

## 5. MAJOR + MINOR fix directions (compact — full evidence in the audit)

Code fixes are VM-writable unless marked otherwise. Every one needs laptop
CI green on its PR head + the device leg where one is listed; "verify" here
means the host gate that proves it, not a prose claim.

### MAJOR (M-01 – M-30)

| ID | Fix (file:line) | Verify |
|---|---|---|
| M-01 stale-ring freshness | Apply `CallRoom.isFreshRing` (90 s) in the FGS liveness listener + `finishDeniedRing` (`CallForegroundService.kt:213-230`) | Unit + device leg: delayed push (Doze / 1 h TTL) must not ring a dead call |
| M-02 offline revocation | Persist last-seen revocation/grant with a short local TTL, or fail closed after a bounded offline window (`ConsentStore.kt:219-261`) | Unit (offline clock) + device leg: revoke while child offline → calls stop within the window |
| M-03 Helper VOICE stale-true + listener leak | Start consent in `HelperViewModel.init`; add `ConsentStore.stop()`, call from `onCleared`; reset `voiceAllowed=false` on exit | Unit + device leg: revoke with Helper closed → mic stays shut on re-entry |
| M-04 public TURN default | Provision the private relay the KDoc describes; consider `IceTransportsType.RELAY` when it exists (`WebRtcConfig.kt:35-50`) | Glenn re-confirmation (K8) + device leg: mobile-data call via private relay |
| M-05 no unpair path | ParentGate-guarded "Forget pairing" calling `SecurePeerStore.clear()` | Unit + device leg: mis-pairing correctable without reinstall |
| M-06 room-delete orphans | Recursive delete (Cloud Function on room delete, or client subcollection sweep before deleting the parent doc) | Rules emulator (subcollections gone) + live console check |
| M-07 ParentGate brute-force | Persist strike count + cooldown across opens (DataStore + timestamp), and/or device credential instead of arithmetic | Unit + device leg: 3 wrong answers → cooldown survives reopen |
| M-08 wakeup latency ~29 s | Overlap the waits (consent probe + liveness listener concurrent with auth); log push-to-ring latency | Unit + device leg: measure push-to-ring on cold process |
| M-09 status-transition matrix | Allowed-transition set in `firestore.rules:62-91` (no ENDED/DECLINED → RINGING/CONNECTED at same seq) | Rules emulator: resurrection + re-ring cases (currently untested) |
| M-10 push fan-out | Server-side throttle / per-room write cap / Functions dedup beyond `collapseKey` | Rules + functions tests: seq-loop and clip-loop produce bounded pushes |
| M-11 photo chunk bytes | Rule tying `sum(chunk bytes) <= totalBytes` and chunk count to manifest; per-room cap | Rules emulator: 8 MB-per-photoId case denied |
| M-12 pushToCallee retry | Retry bound / dead-letter; token type check in code (`functions/index.js:58-105`); `users/{uid}` allowlist (M-14) | Functions tests: non-string token + vanished doc → no retry loop |
| M-13 inverted `set()` comments | Correct the comments in `firestore.rules:70-71` and `SignalingClient.kt:54-55` (non-merging `set()` *replaces*; the reset clause stays) | Doc review; emulator tests unchanged and still passing |
| M-14 `users/{uid}` allowlist | `hasOnly`, `fcmToken is string`, size bound (`firestore.rules:7-10`) | Rules emulator: arbitrary fields / non-string token denied |
| M-15 vacuous `substringAfter` | Guard ~50 sites with `missingDelimiterValue` / `require(start >= 0)` (pattern exists in `WiringRegressionTest.kt:75-85`); fix the two `-1` ordering asserts (`ConsentEnforcementRegressionTest.kt:336, 849-857`) | Mutation check: rename the anchor → test goes red |
| M-16 spent deploy allow | Remove `opencode.json:38` + tick `CHECKLIST.md:196` + widen the DocTruth pin to ban any non-`"deny"` deploy rule + fix `LESSONS_LEARNED.md` pin description | Gate run + self-test; Glenn decision §4(3) first |
| M-17 config gate unwired | Add `validate_opencode_config.py --self-test` to the `gate` tool's `verify` step + a CHECKPOINTS row, OR delete the script and record why | Gate run: unloadable `opencode.json` goes red |
| M-18 `prove_gates_bite.py` | Extend to lint/functions/rules/config + the `gate.ts` wrapper; replace hardcoded Windows paths | The proof script itself, run on laptop |
| M-19 exit-code-only verdicts | Parse + compare counts in `gate.ts` (unit 290/flavor, functions 13, rules 49); assemble is the only compile proof — keep it a gate step | Mutation check: 0-test run goes red |
| M-20 manifest K21 flags | Remove `showWhenLocked`/`turnScreenOn` from `AndroidManifest.xml:46-47`, or add a test that reads the manifest | Unit test opening the manifest; device leg K21 |
| M-21 `check_control_bytes.py` | Make `verify_project.py` import it (single implementation) OR delete it + correct its docstring; fail loudly (not green "none") with no git | Gate run without git → red/warning, never vacuous green |
| M-22 CHECKLIST:239 false row | Retracted in this PR (struck-through + CORRECTION appended) — see REPO_STATE | — (done) |
| M-23 fleet staleness | Retired in part in this PR (snapshot notes in CURRENT_STATE, README Status, SPEC_SHEET.json, flash/smoke); remainder specced in REPO_STATE | — (partly done) |
| M-24 deployed-rules version | Settled only by the B-05 live check; prose cannot fix it | B-05 V1 |
| M-25 G-AUDIT collision | Glenn decision §4(4); do not correct either row until it lands | — (specced) |
| M-26 "no §2 on hardware" | Reword to "nothing on any build after vc7" in `README.md:57`, `docs/device-profiles.md:16`, `SESSION_HANDOFF.md:95`, `blueprints/CHECKPOINTS.md:7` | Doc review |
| M-27 device-profiles pairing | Delete the "No re-pair needed" bullet (`docs/device-profiles.md:13`) — it contradicts the file's own pairing paragraph — and fix the title + "Both are now on vc12" | Doc review; device leg: re-pair works |
| M-28 redaction/privacy claims | Negate inline: `CALL_DAD_MASTER_BLUEPRINT.md:42`, `docs/sovereign-comms-reuse-map.md:30`, `docs/firebase-firestore-plan.md:14` (chat/PTT/photo live in Firestore; RULES §1.7a) | Doc review |
| M-29 stale 44/44 counts | Fixed in part in this PR (SPEC_SHEET.json gates → 49/49; CURRENT_STATE "Last gates" correction note; SESSION_HANDOFF:122 pointer); remainder (CURRENT_STATE:140/:298, firebase-firestore-plan) in the follow-up doc-truth pass | Doc review |
| M-30 names fix vc12 | Fixed in this PR (`docs/q8k-tablet-reference.md:187` → vc13) | — (done) |

### MINOR (m-01 – m-53) — fix directions

| ID | Fix |
|---|---|
| m-01 dead `postHeadsUpFallback` | Delete it (`CallMessagingService.kt:200-202`) — one wiring mistake from re-opening B-03. With B-03. |
| m-02 `hasConsent` waits forever | Mirror the 15 s timeout, fail closed (`CallMessagingService.kt:118-125`). |
| m-03 wasted authored-certs query | Drop the third `.get()` in `decisionNow` (`ConsentStore.kt:469-500`). |
| m-04 PTT queue unbounded while revoked | Gate per event in the listener, or bound the channel and drop (`VoiceClipPttEngine.kt:78, 355-404`). |
| m-05 PTT prune doc/code | Pick one number (24 h doc vs 30 d code, `VoiceClipPttEngine.kt:298-304` vs `:504`) and make the KDoc match. |
| m-06 chat link TLD gaps | Broaden the TLD list or reject any `\w+\.[a-z]{2,}` run (`ChatText.kt:46-51`). Rendering is inert, so low priority. |
| m-07 photo orphan chunks | Delete written chunks on manifest failure; enforce count/total before fetching (`PhotoClient.kt:285-360`). |
| m-08 chat prune unbounded | `.limit(MAX_WINDOW + 1)` the prune scan, or page it (`ChatClient.kt:282-296`). |
| m-09 WebRTC trusts room SDP/ICE | Assert expected SDP type per call-site; don't default `sdpMLineIndex` to 0 (`WebRTCClient.kt:249-288`). |
| m-10 ring ownership steal | Only re-tag ownership when the ring is not already owned, or when the new owner is the service (`CallAudioManager.kt:45-48`). |
| m-11 dead config | Delete `CALLEE_UID` BuildConfig field; re-enable `-Xskip-metadata-version-check` or pin Firebase to a metadata-compatible version. |
| m-12 plaintext stores | Note ADR-003's trigger in ADR-018's revisit conditions; keep the KDoc warning adjacent to the `SecurePeerStore` name. No encryption work now. |
| m-13 `durationMs` unbounded | Range in the rules (`firestore.rules:108-115`); rules test. |
| m-14 chat receipts | Type-check `deliveredAt`/`readAt is timestamp`; deletion of a receipt field must not be in the allowlist (`firestore.rules:155-162`). |
| m-15 calls no allowlist | `hasOnly` + per-side writer binding on SDP/ICE + ICE array size bound (`firestore.rules:47-91`). |
| m-16 pairings no allowlist | `hasOnly` + nonce format/length + stable peerUid/nonce across updates (`firestore.rules:381-390`). |
| m-17 revocations | Pre-revocation and cross-revocation: rules cannot `get()` other docs, so pin client-side (with B-01's trust-root fix) and add rules tests. |
| m-18 ring `seq: -1` | Return `null` for a non-int seq instead of `-1` (`functions/ring.js:22`). |
| m-19 clip `collapse_key` | Add `collapseKey` for `ptt_clip` (`functions/index.js:82`). |
| m-20 rules-test gaps | Add cases: M-09 transitions, M-06 orphans, M-11 chunk bytes, m-13–m-17 holes, seq-jump / ring-spam, non-int types, `users` validation. Pin the emulator deps (lockfile). |
| m-21 functions defaults | Pin region/memory/timeout/minInstances in code (`firebase.json` / `setGlobalOptions`); add a scheduled cleanup/TTL for `ptt`/`chat`/`photos`/`revocations`. |
| m-22 no App Check | Evaluate App Check; record the decision. One layer (anonymous UID) today. |
| m-23 client/rules mismatches | Both fail closed; align `grant()`/`revoke()` with the rules (`ConsentStore.kt:285, 331-338` vs `firestore.rules:349-350`). |
| m-24 `synthetic-only` exemption | Narrow to fixture paths, or to the matched line, not the whole file (`tools/verify_project.py:203`). With B-04. |
| m-25 no-git scan fallback | Scan all tracked-by-manifest files for content, not just `REQUIRED_FILES`, when git is absent (`tools/verify_project.py:181`). |
| m-26 config negative control | Run `--self-test` by default in the wired gate; commit a cached schema so offline runs work (M-17). |
| m-27 consent signature deferred | Same decision as B-01's trust root (ADR-017). Do not count as a second BLOCKER. |
| m-28 `.gitignore` | Add `*.pem` / `*.key`. |
| m-29 exported MainActivity | Intent-extra token or sender check for `ACTION_INCOMING_CALL` / `ACTION_RING_FALLBACK`, or record the acceptance. |
| m-30 TURN creds in APK | Note the APK-extraction property in the KDoc alongside "DO NOT log" (`WebRtcConfig.kt:55-67`). |
| m-31 GameScreen DOM storage | Disable `domStorageEnabled` unless the game needs it (`GameScreen.kt:75`). |
| m-32 K21 unregistered | **Done in this PR:** K21 registry row added to `blueprints/CURRENT_STATE.md` (renumbered nothing). |
| m-33 D6–D9 orphaned | Glenn decision §4(5). |
| m-34 G-C11 ×3 / G-C9 missing | One canonical G-C11 row (CHECKPOINTS, reconnect fix, GREEN 2026-10-01), other two marked superseded-by-reference; note "G-C9 was never assigned — do not reuse the number". Specced (touches gate-evidence rows; needs the G-AUDIT decision §4(4) first). |
| m-35 `gate.ts` verify branch | `r.out \|\| r.err` → concatenation, matching the unit/lint branches. Specced (code change; with the gate-hardening batch). |
| m-36 orphaned Firestore data | Glenn decision §4(6) — operator console delete. |
| m-37 auditor fleet lists | Make the three fleet lists agree (`sweep.md`, `calldad-conventions/SKILL.md`, `RULES.md` §1.5b); fix the "four live state records" count in `handoff-writer.md`. |
| m-38 "(14 tests)" stale | **Done in this PR** (LESSONS_LEARNED:80, CHECKLIST:229, CHECKPOINTS:63 → 27 with the date the count changed, original kept). |
| m-39 firebase-firestore-plan | Fix "Contracts 10–12" (no Contract 12 exists), 44 → 49, deploy date, `negotiationRound` monotonic-within-generation wording, closed room field set. Follow-up doc-truth pass. |
| m-40 ARCHITECTURE pointer | `firestore.rules:116` → `:130` for the chat stanza. One line. |
| m-41 "74 real keep rules" | 74 is the line count; 13 `-keep` rules (`CURRENT_STATE.md:299`). One number. |
| m-42 setup-android-studio | "AGP 8.13.2" is phantom (AGP 8.7.2; 8.13 is Gradle); rules date 2026-10-01 → 2026-10-04 claim (see B-05). |
| m-43 kid-safe-ux | No `LazyVerticalGrid` — six doors in Rows/Column, not a 2×2 grid; vc carry vc12/vc13; "LAN drop" → ICE-restart phrasing. |
| m-44 MASTER blueprint Opus | One inline negation: shipped walkie-talkie is AAC (ADR-016), not Opus ≤2min. |
| m-45 FCM_WAKEUP §5B | Record the `phoneCall` → `microphone` proposal as not-applied, or drop it. |
| m-46 "no suite compiles" | Reword (9×): the gate *tool* once reported green over a failing compile; the flavored test tasks do compile the main source set. |
| m-47 SPEC_SHEET wakeup ADR | **Done in this PR** (ADR-016 → ADR-007/ADR-013/ADR-015). |
| m-48 "(9 tests)" stale | **Done in this PR** (CHECKPOINTS:30 → 11 with the date the count changed, original kept). |
| m-49 auditor stale + heartbeat | Count **done in this PR** (`:21` → 49 cases). The `:41` heartbeat line + adding "heartbeat/stale-takeover windows" to the DocTruth banned list ride with the gate-hardening batch (specced). |
| m-50 ROADMAP Phase 5 | Close the anonymous-sign-in item with a pointer to the device evidence (`SESSION_HANDOFF.md` 2026-09-20 blocks). |
| m-51 SPEC_SHEET §7 LAN | **Done in this PR** (inline negation appended). |
| m-52 LESSONS Doze threshold | Delete or annotate the "20-minute stale threshold" (no such threshold exists in the tree). |
| m-53 SESSION_HANDOFF:25 date | **Done in this PR** (2026-10-01 → 2026-10-04). |

---

## 6. What this PR reset vs what is specced (summary)

**Reset in this PR** (full file:line list in `docs/REPO_STATE.md` §9):
serial redaction (B-04, line 26); session-start retractions (M-22);
version-tail and count corrections (M-23/M-30/m-38/m-47/m-48/m-49/m-53);
K21 registry row (m-32); SPEC_SHEET.json fleet/deployed/gates/citation fixes;
SPEC_SHEET.md §7 negation (m-51); README Status snapshot note; flash/smoke
fleet corrections; ROADMAP Phase 7 snapshot note; CURRENT_STATE "Last gates"
correction note.

**Specced, not applied** (code, gate, deletion, or Glenn-decision — each with
its reason in `docs/REPO_STATE.md` §9): `opencode.json:38` allow removal +
DocTruth pin widening (Glenn §4(3)); `gate.ts` verify branch (m-35);
`validate_opencode_config.py` wiring/deletion (M-17);
`check_control_bytes.py` dedupe/deletion (M-21); G-AUDIT numbers (M-25,
Glenn §4(4)); G-C11 canonicalisation + G-C9 note (m-34); D6–D9 (m-33,
Glenn §4(5)); orphaned Firestore data (m-36, Glenn §4(6));
`docs/device-profiles.md` "No re-pair needed" deletion (M-27 — a deletion,
and it sits inside the pairing contradiction Glenn's device decision
governs); the remaining doc-truth cluster (M-24/M-26/M-28, m-39–m-46,
m-50, m-52); all B-01/B-02/B-03 code fixes above.

**Renumbered nothing.** K21 is K21; G-C9 stays missing; no gate, ADR, BP,
K-issue or contract number was reused or reassigned. No history was rewritten.
No file was silently deleted.
