# Call-Dad — Canonical Adversarial Audit (deduped synthesis)

- **Repo:** GhostMan612/Call-Dad, public, Kotlin
- **Head audited:** `c9fa31d` = `c9fa31de16ec44f471dbe9a25bf670d2a0869777` (2026-10-04T20:54:09Z, "Deploy the backend, and correct the claim that the lane could not")
- **Date:** 2026-12-07
- **Method:** API-only, no local git. Read-only synthesis of five parallel audit tracks; no PRs created, no repo files modified, no builds/tests run. Every finding below carries exact `file:line` from the tracks and is traceable to the tree at `c9fa31d`.
- **Labels:** VERIFIED = read in the code/tree at this head. ASSUMED = inferred from code + platform behaviour, not device-witnessed. UNTESTED = could not be established from code alone.
- **Verdict: NOT RECONCILED.** 6 BLOCKER · 30 MAJOR · 53 MINOR = 89 unique findings. Nothing in this report has been fixed, merged, or re-verified since the tracks ran.

## Sources (all read in full)

| Track | File | Raw counts |
|---|---|---|
| Android/Kotlin | `~/workspace/call-dad/audit/track-android-kotlin.md` | 3 BLOCKER · 8 MAJOR · 12 MINOR (23) |
| Firebase / Firestore / Functions | `~/workspace/call-dad/audit/track-firebase.md` | 1 BLOCKER · 8 MAJOR · 12 MINOR (21) |
| Testing/QA + Security | `~/workspace/call-dad/audit/track-testing-security.md` | 1 BLOCKER · 8 MAJOR · 12 MINOR (21) |
| Git / CI-CD + Docs-drift | `~/workspace/call-dad/audit/track-gitci-docs.md` | 3 BLOCKER · 10 MAJOR · 11 MINOR (24) |
| Artifact-chain / harness inventory | `~/workspace/call-dad/audit/track-artifact-chain.md` | 35 findings F1–F35, ungraded (6 collisions, 7 orphans, 18 stale claims, 4 false harness assumptions) |
| Health check (facts) | `~/workspace/call-dad/health/health-check.md` | — |
| Cheatsheets sweep (context only) | `~/workspace/call-dad/cheatsheets/cheatsheets-sweep.md` | — |

## Health summary (VERIFIED via API/tree unless marked CLAIM)

- **Head / history:** `main` @ `c9fa31d` (2026-10-04); 99 commits total, 2026-09-19 → 2026-10-04. Head commit is docs-only; last code commit `6d6a287` (2026-10-04T20:18:04Z); last code change `2c2aa42` (2026-10-04T19:53:53Z, vc13 names fix).
- **Idle:** last push 2026-10-04T20:54:15Z → **64 days idle** at audit date. Repo age 78 days; idle for ~81% of its life.
- **Branches / PRs / issues:** 2 branches — `main` @ `c9fa31d`; `main-npzo0d` @ `5bef86b` (2026-09-25), 0 ahead / 28 behind `main`, pure ancestor snapshot, safe to delete. **0 open PRs, 0 PRs ever, 0 open issues, 0 issues ever, 0 tags, 0 releases.** `main` is **unprotected** (`protected: false`).
- **CI:** none. `.github` → 404; `actions/runs` total 0; zero CI config strings in the 249-file tree. Gates are human/lane-run host scripts only. History includes `8f47512` (2026-10-02), a non-compiling tree pushed to `main` with a green gate.
- **Tree:** 249 files; `app/src/main` 58 `.kt` files; `app/src/test` 28 `.kt` test files; `functions/` 5 `.js` files. Source vc13 / 0.3.3 (`app/build.gradle.kts:113-114`); `compileSdk`/`targetSdk` 35, `minSdk` 26; flavors `parent` (`com.calldad.parent`) and `child` (`com.calldad.child`). Toolchain: AGP 8.7.2, Kotlin 2.0.21, Gradle 8.13, Firebase BOM 34.19.0, stream-webrtc-android 1.3.10, CameraX 1.4.2, ML Kit 18.3.1, ZXing 3.5.3, DataStore 1.1.1.
- **Firebase (VERIFIED in code):** project `calldad-508d7` (`.firebaserc`); `firebase.json` points at `firestore.rules` + `functions/`; `functions/index.js` exports both triggers as v2 (`onCallRoomWritten`, `onPttClipWritten`); ring high-priority TTL 1 h with `collapseKey = callId`; clip normal-priority TTL 30 s. **Region/memory NOT in code** — no `.region()`, no `setGlobalOptions`, no memory setting; "v2 / us-central1 / 256MB / nodejs22" rests on the head commit message and prose only (256 MB / us-central1 are platform defaults, ASSUMED). `firestore.rules`: 400 lines, 10 `match` blocks, 34 `allow` statements. Deployed == tree is a CLAIM from the 2026-10-04 deploy record, not re-verifiable from this VM (see B-05).
- **Devices (CLAIM, per repo docs; no device access in any track):** parent Moto G 2025 on **vc13** (installed 2026-10-04 15:01:20); child Q8K tablet on **vc12** (installed 2026-10-03 16:38:44), fresh install, unpaired, no anonymous account, no consent grant; BLU View 5 **retired**, left on vc11. **NOT PAIRED** — Moto still holds the retired BLU's peer UID. Q8K was on loan, "gone after 2026-10-10" — that date is ~8 weeks past; whether the child device is still available is UNKNOWN (no tree update since 2026-10-04).
- **GGUF / LLM: VERIFIED ABSENT.** Repo-scoped search: `gguf` → 0, `ollama` → 0, `llama` → 0; `llm` hits are all `fillMaxSize`/`fillMaxWidth`/`CallMessagingService` substring false positives. No model files, no model-loading code. `SPEC_SHEET.md` §3 lists AI features as a v0.1 non-goal.
- **Kill switch: code-enforced, never device-witnessed.** In-app enforcement landed vc11, wakeup-path gate vc12 — but "no version of this app has ever demonstrably enforced a kill switch" (all docs agree; see Untested).

## Deduped counts

| Track | BLOCKER | MAJOR | MINOR | Total |
|---|---|---|---|---|
| Android/Kotlin | 3 | 8 | 12 | 23 |
| Firebase | 1 | 8 | 12 | 21 |
| Testing/Security | 1 | 8 | 12 | 21 |
| GitCI/Docs | 3 | 10 | 11 | 24 |
| **Raw graded total** | **8** | **34** | **47** | **89** |
| Artifact-chain (ungraded) | — | — | — | 35 (F1–F35) |
| **Deduped unique total** | **6** | **30** | **53** | **89** |

The deduped total (89) coincidentally equals the raw graded total (89): 13 graded findings were absorbed by merges, and 13 artifact-chain-only findings were added (12 fully new minors + 1 surviving F19 sub-claim; see merge table).

### Merge table (what was combined, and why)

| Canonical | Merged sources | Basis |
|---|---|---|
| B-01 cross-grant inversion | Android B2 = Firebase B1 = Testing B1 | Same root cause (no parent identity in rules/client); all three tracks BLOCKER |
| B-02 zero server-side consent | Android B3 (BLOCKER) = Firebase M1 (MAJOR) | Same root cause; **severity disagreement — higher (BLOCKER) kept** |
| M-06 room-delete orphans | Android M6 = Firebase M4 | Same root cause (no recursive delete); both MAJOR |
| M-16 spent deploy allow | Testing MAJOR-2 = GitCI M1 = Artifact F1/F2/F17 | Same live `opencode.json:38` allow + blind pin; all MAJOR |
| B-04 Q8K serial | GitCI B1 = Artifact F10 | Same committed serial; both BLOCKER |
| M-04 public TURN default | Android M4 = Testing M4 | Same shipped default; both MAJOR |
| m-02 peer-UID wait forever | Android m2 = Testing MINOR-9 | Same `first { it != null }` with no timeout; both MINOR |
| m-12 plaintext stores | Android m12 = Testing MINOR-4 | Same plaintext `SecurePeerStore`/`CallLogStore`; both MINOR |
| m-13 PTT durationMs unbounded | Firebase m1 = Testing MINOR-6 (bullet 1) | Same rules hole; both MINOR |
| m-15 calls no allowlist | Firebase m3 = Testing MINOR-6 (bullet 3, ICE array size) | Same rules hole; both MINOR |
| — pairings no allowlist | Firebase m4 = Testing MINOR-6 (bullet 2) | Same rules hole; both MINOR (canonical m-16) |
| m-18 ring seq −1 | Firebase m6 = Testing MINOR-10 | Same `seq: -1` fallback; both MINOR |
| M-14 users no allowlist | Firebase M8 (MAJOR) = Testing MINOR-6 (bullet 4) | Same rules hole; **severity disagreement — higher (MAJOR) kept** |
| M-23 fleet staleness | GitCI M3 = Artifact F12/F13/F31 (+ GitCI m7 folded in) | Same vc11/BLU/"no re-pair" cluster; MAJOR |
| M-24 deployed-rules version | GitCI M4 = Artifact F15 | Same self-contradiction; MAJOR |
| M-25 G-AUDIT collision | GitCI M5 = Artifact F5 | Same gate row, opposite numbers; MAJOR |
| M-26 "no §2 on hardware" | GitCI M6 = Artifact F14 | Same false absolute; MAJOR |
| M-27 device-profiles pairing | GitCI M7 = Artifact F16 | Same self-contradiction; MAJOR |
| M-29 stale 44/44 counts | GitCI M9 = Firebase m8 = Artifact F6/F7/F19-gates | Same 44-vs-49 + stale pointer cluster; **severity disagreement (GitCI MAJOR vs Firebase MINOR) — higher (MAJOR) kept** |
| M-30 names fix vc12 | GitCI M10 = Artifact F25 | Same mis-attribution; MAJOR |
| M-22 CHECKLIST:239 false row | GitCI M2 = Artifact F3 | Same session-start claim + stale allow claim; MAJOR |
| M-17 config gate unwired | Testing MAJOR-3 = Artifact F26 (part) | Same unwired script; MAJOR |
| M-21 check_control_bytes | Testing MAJOR-8 = Artifact F26 (part) | Same unwired duplicate; MAJOR |
| B-06 no CI / no build evidence | GitCI B3 = Artifact F23 | Same missing vc12/vc13 build evidence; BLOCKER |
| m-36 "(14 tests)" stale | GitCI m1 = Artifact F8 | Same stale count; MINOR |
| m-37 firebase-firestore-plan | GitCI m2 = Firebase m8 (schema part) | Same doc, same claims; MINOR |
| — (not a finding) | GitCI m11 (untested-from-tree claims) | Moved to Untested section, not counted |

### Count disagreements between tracks — resolved

- **Unit count 580 vs 584 — RESOLVED in favour of 580.** Naive `@Test` grep returns 292 (health-check's 584 = 292×2). The pinned regex `^\s*@Test` gives **290/flavor = 580** (testing track, VERIFIED). The extra 2 are the literal `@Test` strings inside `DocTruthRegressionTest.kt:341,344` itself. `DocTruthRegressionTest.kt:338,346` pins 28 classes / 290 tests / recorded text `580`/`290` in `CURRENT_STATE.md`, `CHECKPOINTS.md`, `SESSION_HANDOFF.md`, `README.md` — all four contain both numbers (VERIFIED). Caveat: the pin counts annotations, not executions, and lives inside the suite it counts.
- **Test-file count 28, not 29 — RESOLVED.** 28 `.kt` files under `app/src/test` (testing track; `DocTruthRegressionTest.kt:338` pins 28). No 29th file exists in the tree.
- **Assemble 77/77 — STALE at head.** The figure traces to the vc11 build of 2026-10-02 (`SESSION_HANDOFF.md:171` / `e0cb047` / `README.md:55`). Head commit message lists only "verify PASS - unit 580 - lint 0 errors - config schema PASS" — no assemble. No gate row records a vc12 or vc13 assemble. Treat as UNTESTED at head.
- **G-AUDIT numbers — tracks disagree with each other AND the recount.** Recount-verified (`^\s*@Test` at each ref): `c440ad4` = 269/flavor (538) · `79434a7` = 278 (556) · `5c446ac` = 283 (566) · head = 290 (580). `CHECKPOINTS.md:32` says 580/290 + 49/49 for G-AUDIT on `c440ad4`; `CHECKLIST.md:193` says 556/278 + 44/44 for the same run. Artifact F5 holds the coherent chain is 269 → 283 (+14, G-AUDIT) → 290 (+7 KidNames, G-NAMES); GitCI M5 holds the +14 landed across `79434a7` (+9) and `5c446ac` (+5), **after** G-AUDIT — i.e. the two tracks disagree on whether the +14 belongs to G-AUDIT. The emulator count at G-AUDIT (44 vs 49) cannot be settled from the tree. See M-25.
- **Artifact F-numbering gaps (method caveat).** The artifact track claims 35 findings F1–F35, but only 30 are defined in its text; F4, F18, F34 never appear, and F11 is referenced (F12 row; §(e) item 2, "the Q8K is gone") but never defined. All 30 defined findings are accounted for in this dedupe; the Q8K-gone fact is carried in Health summary / Untested / What remains, not counted as a finding.

## Severity disagreements (all resolved to the higher severity)

1. **B-02** server-side consent: Android BLOCKER vs Firebase MAJOR → BLOCKER.
2. **M-14** `users/{uid}` allowlist: Firebase MAJOR vs Testing MINOR → MAJOR.
3. **M-29** stale 44/44 counts: GitCI MAJOR vs Firebase m8 MINOR → MAJOR.

---

# BLOCKER (6)

## B-01 — Cross-grant: a child can grant the parent, become "grantor", and hold ALL scopes while the kill switch stops being consulted

- **Severity:** BLOCKER · **Tracks:** Android B2, Firebase B1, Testing B1 (all three BLOCKER — no severity disagreement)
- **Files:** `app/src/main/java/com/calldad/consent/ConsentStore.kt:168-186, 245, 421-430`; `app/src/main/java/com/calldad/ui/screens/ConsentScreen.kt:107-122, 232, 258-264`; `firestore.rules:248-320` (esp. `:305-313`); `tools/rules-test/rules.test.js:506-561` (esp. `:536-554`)
- **Evidence (VERIFIED):**
  ```kotlin
  // ConsentStore.kt:168-186 (recompute) — grantor gets EVERYTHING, revocations ignored
  _scopes.value = if (isGrantor) { ConsentScope.entries.toSet() } else { /* gate through ConsentGate */ }
  // ConsentStore.kt:245 — isGrantor is "have I ever authored a cert here"
  isGrantor = snap.documents.isNotEmpty()   // query: grantorUid == ownUid
  ```
  > `function grantorIsThePeer(data) { ... data.grantorUid == request.auth.uid && data.grantorUid != granteeUid; }` (`firestore.rules:249-256`) — the check is symmetric: it only requires grantor ≠ grantee. Nothing in Firestore says which UID is the grown-up.
  > `test("consent: KNOWN GAP - a cross-grant IS permitted by the rules (needs a trust root)", ... await assertSucceeds(setDoc(doc(consentsOf(KID), DAD), grantDoc(DAD, KID)));` (`rules.test.js:536-540`)
  `ConsentScreen` shows its controls behind only `ParentGate` (ConsentScreen.kt:232, 258-264) — no check that this device is the parent, the parent flavor, or an existing grantor. Grants are `delete: if false` (`firestore.rules:319`), so no parent action recovers it.
- **Attack path (VERIFIED as code-reachable; child behaviour ASSUMED):** on the child's phone, pass `ParentGate` (see M-07 — re-entry resets the 3-strike counter), open Consent ("Grown-ups"), tap "Allow everything". That writes a grant naming the parent as grantee, authored by the child. The child's device now has `isGrantor == true` → all scopes, permanently. A later parental revocation naming the child as grantee cannot touch it. The parent's phone becomes the gated grantee. The kill switch is not merely bypassed — it is **inverted**.
- **Impact:** the single most dangerous finding in this audit. It needs physical access to the child's phone + passing a multiplication question — exactly the threat a kid-safe parental control is for, and the gate guarding it is a 2-digit multiplication with unlimited retries. Note the wakeup path (`decisionNow`, `ConsentStore.kt:469-…`) does *not* take the `isGrantor` branch, so the FGS ring gate would still deny — the bypass is in-app enforcement, not the whole switch. Fix needs the trust root ADR-017 defers (role decided at pairing or a signed credential); the test itself says "Do NOT 'fix' this by adding a role field that any member can also write."
- **Status:** verified in tree (rules + test + client). The 49/49 rules "PASS" *includes* a test asserting this insecure behaviour succeeds.

## B-02 — Zero server-side consent enforcement: every gate is the child's own device policing itself

- **Severity:** BLOCKER · **Tracks:** Android B3 (BLOCKER), Firebase M1 (MAJOR) — **severity disagreement, higher kept**
- **Files:** `firestore.rules:62-101` (calls update), `:106-118` (ptt create), `:130-164` (chat), `:177-232` (photos), `:248-360` (consents/revocations — authorship only); `functions/index.js:69-102`; `functions/ring.js:10-22`; `functions/clip.js:38-50`
- **Evidence (VERIFIED):** the word `consent` appears in `firestore.rules` only in comments and in the `consents/`/`revocations/` subcollection rules, which constrain **who may author** a cert — never whether a call, clip, message or photo may be written while revoked. `calls` update (rules:62-91) checks membership, parties, status vocabulary, seq monotonicity and negotiation-round monotonicity — no consent. `ptt` create (rules:108-115) checks `from == auth.uid`, 200 KB cap, exact fields — no consent. `onCallRoomWritten` / `onPttClipWritten` (functions/index.js:69-102) push to the callee on any well-formed room/clip write, with no consent read. The in-app doc admits it for PTT: *"firestore.rules cannot close this: the PTT room is written by pair membership, so an unenforced client is the only enforcement there is"* (PttViewModel.kt:80-82).
- **Impact:** any non-stock client — a modified build, a script with the child's anonymous-UID credentials (anonymous auth, CallDadApplication.kt:39-56, no account, no password), or a direct Firestore write — can call, send clips, chat and send photos after revocation, and the parent's phone will ring/play/show them (the parent side is ungated by design). Distinct from B-01: even with a trust root, revocation would still be client-enforced only. This is a deliberate architecture (ADR-017 defers the signature; the rules pin authorship, not usage) but it means "revocation blocks all comms" is true only for stock builds.
- **Fix direction:** enforce consent server-side — e.g. a Cloud Function / rules `get()` on the grantee's live cert before allowing `calls` RINGING transitions and `ptt`/`chat`/`photos` creates, or at minimum have `onCallRoomWritten` suppress the push when no live CALL grant covers the callee.

## B-03 — FGS promote-failure posts an UNGATED high-importance "Incoming call" notification

- **Severity:** BLOCKER · **Tracks:** Android B1
- **Files:** `app/src/main/java/com/calldad/fcm/CallForegroundService.kt:100-118`; `app/src/main/java/com/calldad/fcm/CallMessagingService.kt:236-270`
- **Evidence (VERIFIED):**
  ```kotlin
  // CallForegroundService.kt:100-118
  if (!promoted) {
      val callId = intent?.getStringExtra(EXTRA_CALL_ID).orEmpty()
      val seq = intent?.getIntExtra(EXTRA_SEQ, -1) ?: -1
      WebRtcLog.transition("FGS startForeground rejected; posting fallback")
      runCatching { CallMessagingService.postIncomingCallFallback(applicationContext, callId, seq) }
      stopSelf()
      return START_NOT_STICKY
  }
  ```
  `postIncomingCallFallback` (CallMessagingService.kt:236) posts on `CHANNEL_INCOMING_CALL` (`IMPORTANCE_HIGH`, lockscreen `VISIBILITY_PUBLIC`, CallDadApplication.kt:66-77) with title "Incoming call" / "Tap to see who's calling", and its `PendingIntent` routes via `MainActivity.consumeIncomingIntent` (MainActivity.kt:192-204) straight to the ring screen. No consent call anywhere on this path — `validateAndWatch` (which holds the only gate, CallForegroundService.kt:194) never runs.
- **The comment is wrong (VERIFIED):** the companion KDoc on `postIncomingCallFallback` claims *"This notification does NOT bypass the kill switch: it is only posted when the service could not start, and the service's own consent gate runs before it rings."* The gate does **not** run before it here: promotion happens in `onStartCommand` before `validateAndWatch` is ever launched, and this branch returns before launching it. The *other* fallback path (`gatedFallback`, CallMessagingService.kt:98-107) is correctly gated — which makes this one easy to mistake for gated.
- **Impact:** a parent who pulled the kill switch still gets a visible, tappable, lock-screen "Incoming call" on the child's phone whenever `startForeground()` is rejected. The ringtone is lost but the signal — the thing the switch exists to suppress — is delivered. Trigger is uncommon (promote rejection, not the common downgraded-push path) but entirely in the code path the app itself documents as reachable. Most likely real-world trigger is UNTESTED: whether `ServiceCompat.startForeground` with the `phoneCall` FGS type (introduced API 34) degrades cleanly or throws on the API 30 Q8K tablet.
- **Fix direction:** route this branch through the same `hasConsent`/`decisionNow(CALL)` check as `gatedFallback`, or delete the branch and stay silent (fail closed).

## B-04 — Real device serial in a tracked file at HEAD (new leak, same class as the last one)

- **Severity:** BLOCKER · **Tracks:** GitCI B1, Artifact F10 (both BLOCKER)
- **Files:** `docs/q8k-tablet-reference.md:26`; `tools/verify_project.py:126-131`
- **Evidence (VERIFIED):**
  > `**Serial — resolve at run time, never hardcode:** \`Q8KQ1219PC002109\`.` (`docs/q8k-tablet-reference.md:26`)
  The line states the rule and violates it in the same sentence. RULES.md §1.5a: "Never write a real device serial … into a committable file."
- **Gate hole (VERIFIED):** `tools/verify_project.py:126-131` bans only `(?<![0-9])[0-9]{14,}(?![0-9])` (≥14 consecutive digits) and `adb-[A-Za-z0-9]{6,}-[A-Za-z0-9]+` (mDNS form). `Q8KQ1219PC002109` is 16 chars, alphanumeric, longest digit run 6 — **neither pattern matches, so the gate passes it**. `VerifyProjectSelfTest` asserts the patterns exist, not that they cover alphanumeric serials. Artifact track: zero 14+ digit runs exist anywhere else in the tree.
- **Impact:** the exact leak class this repo already fixed twice (six files, then the `device-evidence.ts` hardcoded table) is back, in the head commit, in the file that warns against it. Committed in `c9fa31d` (head, 2026-10-04) — the serial is in the **public** repo's history. Fix: redact the serial from the file (and consider history), and widen the gate pattern to alphanumeric serials. History rewrite needs Glenn's explicit order (violates RULES §1.4's no-rebase-public-history rule); the artifact track recommends redact-in-place, since the serial is already exposed.

## B-05 — "Deployed code now equals the tree" is self-contradictory; deployed backend state is UNKNOWN

- **Severity:** BLOCKER · **Tracks:** GitCI B2
- **Files:** `SESSION_HANDOFF.md:74`, `blueprints/CURRENT_STATE.md:252`, `blueprints/CHECKLIST.md:194`, `blueprints/ROADMAP.md:25`, `docs/q8k-tablet-reference.md:169`, `SPEC_SHEET.json:27` (`on_device_note`); `functions/index.js`; `firestore.rules`
- **Evidence (VERIFIED):** the claim, in one breath: "rules compiled and released to `calldad-508d7`" **and** "both reported 'no changes detected', which is the proof that matters — the deployed code now equals the tree." These cannot both be true of the same deploy. The commit record breaks the second half independently (VERIFIED via API): `functions/index.js` last changed at `79434a7` (2026-10-03) — the TTL 30s→1h, `collapse_key`, and retry-on-transient changes; the last recorded functions deploy before that was 2026-09-30 (CHECKLIST Contract 10 row). So a 2026-10-04 functions deploy reporting "no changes detected" would mean the 2026-10-03 TTL/retry/collapse_key changes are NOT live — directly contradicting the same sentences' claim that those three changes "are live" and "the app is no longer inert." The same tension holds for rules: `firestore.rules` also changed at `79434a7` (after the 2026-10-01 rules release).
- **Impact:** whether the consent-read fix, chunk ceiling, `negotiationRound` reset, ring TTL, retry, and `collapse_key` are actually live **cannot be established from the repo's own evidence**. The "app is no longer inert" conclusion rests on a contradictory proof. Needs a live check (`firebase functions:list`, deployed-rules read) from the laptop/operator — not more prose. The tree itself is VERIFIED to *contain* all six fixes (`firestore.rules`: consent `allow read: if isMember()`, `chunkCount <= 32` at :190, `negotiationRound` generation-reset logic :57-86; `functions/index.js:79,82,87,104` TTL / collapse_key / retry). Containment ≠ deployment. (Firebase track independently records deployed state as UNTESTED: "the repo alone cannot prove what is deployed in project `calldad-508d7`".)

## B-06 — No CI + no build evidence for head

- **Severity:** BLOCKER · **Tracks:** GitCI B3, Artifact F23
- **Files:** repo-wide (absence VERIFIED): `.github/workflows` → 404; `.github` itself → 404; `actions/runs` → `total_count: 0`; tree grep for `.yml` / `.yaml` / `workflow` / `travis` / `circleci` / `jenkins` / `bitrise` / `fastlane` / `appveyor` / `azure-pipelines` / `gitlab-ci` / `drone` / `buildkite` / `teamcity` / `codecov` / `sonar` → zero matches in all 249 files. `blueprints/CHECKPOINTS.md:22-28` (G-BUILD); `blueprints/CHECKLIST.md:228`
- **Evidence (VERIFIED):** no workflows, no runs, no other CI config. The only "gates" are human/lane-run, local-only (`tools/verify_project.py`, `:app:testParentDebugUnitTest :app:testChildDebugUnitTest`, `:app:lintParentDebug :app:lintChildDebug`, `node --test functions/*.test.js`, `tools/rules-test/`). None runs on push/PR; none leaves a record in the repo. No build evidence for head (vc13) at all: the only build/packaging evidence in the docs is G-BUILD for **vc11** (`e0cb047`, 2026-10-02, 77 tasks). CHECKPOINTS.md is honest about this ("This row is the vc11 build; the tree has since moved to vc12 and this evidence does NOT cover it") — but there is **no gate row anywhere for vc12 or vc13**: grep for `vc13|6d6a287|2c2aa42` in `CHECKLIST.md`/`CHECKPOINTS.md` returns nothing. The handoff claims the vc13 child APK is "built, fingerprinted and waiting", but no checkpoint pins a vc13 assemble. Compile-only evidence exists for the vc12-era audit pass (`compileParentDebugKotlin` / `compileChildDebugKotlin` ran, 0 warnings — CHECKLIST.md), which is compilation, not packaging. **Head's ability to compile, package, and install is UNTESTED in the record.**
- **Impact:** under the standing merge rule (merge ONLY after CI is verified green on the PR head AND the PR is MERGEABLE/CLEAN), **no PR can satisfy the rule as written** — there is no CI to be green. Every merge decision on this repo is currently made on lane-reported, human-pasted gate output — exactly the evidence class this repo has already caught lying twice (`8f47512` pushed with a green gate on a non-compiling tree; the `gate` tool's missing rules suite + discarded stderr). Any merge on this repo today is, by definition, a merge without CI green — i.e. either the rule is suspended for this repo or no merge may happen. That needs an explicit call from Glenn. No workflow files may be proposed or touched by this audit (token cannot touch `.github/workflows/*`); adding CI is a laptop/browser job for Glenn; spec only. `main` being unprotected means nothing enforces the rule mechanically either — a push straight to `main` (which is how all 99 commits landed) bypasses every gate by design.

---

# MAJOR (30)

## Code, consent, media & gates — M-01 to M-21

### M-01 — FGS ring has no freshness check: a stale/abandoned RINGING room + a delayed push rings a dead call (up to 1 h late)

- **Severity:** MAJOR · **Tracks:** Android M1
- **Files:** `app/src/main/java/com/calldad/fcm/CallForegroundService.kt:213-230`; `functions/index.js:130-131`; `app/src/main/java/com/calldad/data/signaling/SignalingModels.kt:54, 72-75`
- **Evidence (VERIFIED):**
  ```kotlin
  // CallForegroundService.kt:217-220 — liveness is status+callee+seq only
  val live = snap != null && snap.exists() &&
      snap.getString("status") == "RINGING" &&
      snap.getString("calleeUid") == ownUid &&
      (seq < 0 || snap.getLong("seq")?.toInt() == seq)
  ```
  No `updatedAt` read anywhere in the service. The in-app path does have one — `CallRoom.isFreshRing` (90 s, SignalingModels.kt:54, 72-75), applied only to the first snapshot in `CallViewModel.onNewGeneration` (CallViewModel.kt:666-667) — but the FGS path, the one that runs when the app is dead, never applies it. Ring push TTL is 1 hour (`functions/index.js:131`: `ttl = type === "ptt_clip" ? 30*1000 : 3600*1000`), and a caller that crashes leaves the room `RINGING` with no teardown (`finishCallDetached` is fire-and-forget, SignalingClient.kt:224-240).
- **Impact:** a push delayed by FCM (dead zone, Doze, the documented 1 h TTL) for a call whose caller is long gone still passes liveness and rings the child's phone at full volume for up to 60 s (`RING_TIMEOUT_MS`, CallForegroundService.kt:375). Worst case is a late-night ring for a call that ended an hour ago. Fix: apply `CallRoom.isFreshRing(doc.updatedAtMs, now)` in the FGS liveness listener (and in `finishDeniedRing`'s transaction read).

### M-02 — Revocation is not enforced while offline: the live scopes flow holds the last server-known grant indefinitely

- **Severity:** MAJOR · **Tracks:** Android M2
- **Files:** `app/src/main/java/com/calldad/consent/ConsentStore.kt:219, 242, 261, 487-488`
- **Evidence (VERIFIED):** all three consent listeners drop cached snapshots without touching state:
  ```kotlin
  // ConsentStore.kt:219 (grants), :242 (authored), :261 (revocations)
  if (snap.metadata.isFromCache) return@addSnapshotListener
  ```
  The one-shot `decisionNow` (used only by the FGS/fallback paths) correctly denies on cache (`:487-488`), but the long-lived `scopes`/`decision` flows that gate every in-app feature simply keep their last server value. Nothing in `recompute` re-checks revocation against a clock, and grant expiry is the only time-based denial — a 30-day grant (`DEFAULT_VALIDITY_MS`, ConsentStore.kt:557) stays live for up to 30 days offline.
- **Impact:** a child whose phone is offline (airplane mode, Wi-Fi off) when the parent revokes keeps calling, walkie-talkieing, chatting and photo-sharing until the phone next reaches Firestore. Revocation is a network event, not a local one. Fix: persist the last-seen revocation/grant state with a short local TTL, or make the scopes flow fail closed after a bounded offline window.

### M-03 — Helper VOICE gate goes stale-true across screen exits, and every Helper visit leaks Firestore listeners

- **Severity:** MAJOR · **Tracks:** Android M3
- **Files:** `app/src/main/java/com/calldad/ui/screens/HelperViewModel.kt:88-109, 156-167, 353-361`; `app/src/main/java/com/calldad/ui/screens/HelperScreen.kt:85-94`; `app/src/main/java/com/calldad/consent/ConsentStore.kt:131`
- **Evidence (VERIFIED):** `HelperViewModel` is activity-scoped but its consent collection is started from the screen, not from `init` (`LaunchedEffect(viewModel) { viewModel.start(context, this@LaunchedEffect) }`, HelperScreen.kt:85-94) — every other ViewModel starts consent once in `init` (CallViewModel.kt:224-231, PttViewModel.kt:91-97, ChatViewModel.kt:59-73, PhotoViewModel.kt:50-52). `voiceAllowed` is a plain `var` (HelperViewModel.kt:90) that survives screen exits at its last value. `ConsentStore` has **no `stop()`** — `fun start(context, scope)` (ConsentStore.kt:131) is the only lifecycle method; the three `ListenerRegistration`s are removed only in `onPair(null)`/`listen()`, never on scope cancellation.
- **Impact:** revocation landing while the Helper screen is closed is not observed; on re-entry `voiceAllowed` is stale-`true` until a fresh Firestore round-trip completes, and `onTapToSpeak` (HelperViewModel.kt:156-167) checks only that stale flag — the mic can be opened under a revoked VOICE grant in that window. Each Helper visit adds listeners that live until process death (wakeup/battery leak). Fix: start consent in `HelperViewModel.init`; add `ConsentStore.stop()` and call it from `onCleared`; reset `voiceAllowed = false` on screen exit.

### M-04 — Shipped default routes real child video through a public TURN relay with published credentials

- **Severity:** MAJOR · **Tracks:** Android M4, Testing M4 (both MAJOR)
- **Files:** `app/src/main/java/com/calldad/webrtc/WebRtcConfig.kt:35-50, 89-93`; `app/src/main/java/com/calldad/webrtc/WebRTCClient.kt:370-385`
- **Evidence (VERIFIED):**
  ```kotlin
  // WebRtcConfig.kt:89-93
  const val DEFAULT_TURN = "turn:openrelay.metered.ca:80,turn:openrelay.metered.ca:443,turn:openrelay.metered.ca:443?transport=tcp"
  const val DEFAULT_TURN_USER = "openrelayproject"
  const val DEFAULT_TURN_PASS = "openrelayproject"
  ```
  The file's own KDoc (WebRtcConfig.kt:35-42) states the trade plainly: *"a third party sits in the media path… it is NOT acceptable for anything involving real child media over an untrusted network, and the credential is long-lived and extractable from the APK."* `buildRtcConfig` (WebRTCClient.kt:377-384) sets `iceTransportsType = ALL` (host + srflx + relay) with no `TURN`-only or `RELAY`-only option, so host candidates carrying local IPs are also exchanged through the pair room.
- **Impact:** every mobile-data / symmetric-NAT call routes a 6-year-old's live audio/video through a stranger-operated relay with public credentials anyone can extract from the APK and abuse; the relay sees ciphertext (DTLS-SRTP still holds) plus metadata (IPs, timing, volume). This is a documented operator decision (K8, 2026-09-30), so it is MAJOR not BLOCKER — but it is the largest live privacy exposure in the tree, and the "override via local.properties" path has no evidence of ever being used (no private relay in the tree; `local.properties.template` ships empty TURN values). By the code's own stated standard, the default deployment contradicts its own acceptability criterion — a decision for Glenn to re-confirm, not a silent bug. Fix: provision the private relay the KDoc describes; consider `IceTransportsType.RELAY` when a private TURN exists.

### M-05 — No unpair path: `SecurePeerStore.clear()` is never called; a wrong pairing can only be fixed by reinstall / clear-data

- **Severity:** MAJOR · **Tracks:** Android M5
- **Files:** `app/src/main/java/com/calldad/pairing/SecurePeerStore.kt:43-45`; grep across `app/src/main/java` — zero callers of `clear()`
- **Evidence (VERIFIED):** `clear()` exists (`SecurePeerStore.kt:43-45`: `edit { it.clear() }`) and nothing in the app, navigation, settings or Consent/Pairing screens invokes it. There is no "forget this contact" UI anywhere in the tree. The peer UID is also the room-id input (`FamilySession.kt:33-38`), so a mis-pairing (wrong QR scanned in a hurry, or a phone handed to the wrong grown-up) permanently binds the child's calls, clips, chat and photos to that UID.
- **Impact:** kid-safety: the one-contact allowlist cannot be corrected by the parent who owns the phone; the only remedies are app-data wipe (which also destroys the call log and forces re-pairing + re-granting) or reinstall (new anonymous UID, orphaning the old room — see M-06). Fix: add a ParentGate-guarded "Forget pairing" action that calls `store.clear()` and ends the room.

### M-06 — Deleting a terminal room orphans its subcollections; grants/revocations/clips survive and can resurrect on re-pair

- **Severity:** MAJOR · **Tracks:** Android M6, Firebase M4 (both MAJOR)
- **Files:** `firestore.rules:93-101` (esp. `:100-101`); `functions/index.js:17-31` (esp. `:19-21`); `app/src/main/java/com/calldad/data/signaling/SignalingClient.kt` (no room delete anywhere)
- **Evidence (VERIFIED):**
  > `allow delete: if isMember() && resource.data.status in ['ENDED', 'DECLINED'];` (`firestore.rules:100-101`)
  The comment at `firestore.rules:93-99` says a terminal room "may be removed" so a reinstall "leaves no orphan". But a Firestore document delete does **not** delete subcollections, and nothing in the app or functions performs a recursive delete. `consents/{grantee}` has `allow delete: if false` (rules:319) and revocations `delete: if false` (rules:359) — so after the parent doc is gone, the old grant, the old revocation history, unplayed PTT clips, chat and photos remain addressable under the same room id (rules for subcollections key off `callId.split('_')`, which still resolves). `onCallRoomWritten` returns early when `after` is null (`functions/index.js:19-21`) — no delete handler exists.
- **Impact:** "delete the room" does not delete the room; consent state is stickier than the UI implies, in the direction that can resurrect a revoked-then-re-granted history. If the same pair ever re-pairs (same two UIDs — e.g. after the app-data wipe in M-05), the new room inherits the old room's consent state, including a pre-revocation grant. Also a storage/privacy leak: a family's clips and photos persist after the room is "cleaned up". Fix: recursive delete (Cloud Function on room delete, or client-side subcollection sweep before deleting the parent doc).

### M-07 — `ParentGate` is brute-forceable by re-entry: 3-strike counter resets every time the gate is reopened

- **Severity:** MAJOR · **Tracks:** Android M7
- **Files:** `app/src/main/java/com/calldad/ui/components/ParentGate.kt:52-55, 107-114`
- **Evidence (VERIFIED):**
  ```kotlin
  // ParentGate.kt:52-55
  val a = rememberSaveable { Random.nextInt(6, 10) }
  val b = rememberSaveable { Random.nextInt(12, 20) }
  var wrong by remember { mutableIntStateOf(0) }   // NOT saveable, resets on recomposition
  // :107-114 — on 3rd wrong answer: onCancel() (navigate home); reopening starts over
  ```
  The answer space is tiny: `a ∈ [6,9]`, `b ∈ [12,19]` → products 72–171, and a fresh question is issued on every open. Three guesses per open, unlimited opens, no backoff, no lockout, no attempt logging. Expected cost of guessing through is on the order of a few dozen reopens.
- **Impact:** the gate is the *only* thing standing between a child and both pairing changes and the kill-switch screen (see B-01 — the gate is load-bearing for the whole consent model). It stops a casual 6-year-old; it does not stop a persistent child, an older sibling, or anyone else holding the phone. Fix: persist the strike count + a cooldown across opens (e.g. in DataStore with a timestamp), and/or use a device credential (lock-screen PIN/biometric) instead of arithmetic.

### M-08 — Wakeup latency stack can exceed the caller's patience: up to ~29 s from push to ring vs a 45 s no-answer timeout

- **Severity:** MAJOR · **Tracks:** Android M8
- **Files:** `app/src/main/java/com/calldad/fcm/CallForegroundService.kt:145-156, 232, 375-389`; `app/src/main/java/com/calldad/data/signaling/SignalingModels.kt:57`
- **Evidence (VERIFIED):** sequential, additive waits on the wakeup path — `AUTH_WAIT_MS = 15_000` (auth UID + peer UID, CallForegroundService.kt:145-156, 376), `CONSENT_PROBE_TIMEOUT_MS = 8_000` (ConsentStore.kt:569), `LIVE_CONFIRM_MS = 6_000` (CallForegroundService.kt:232, 389) — worst case ≈ 29 s before `startRinging`, against the caller's `NO_ANSWER_MS = 45_000` (SignalingModels.kt:57). The FGS-start deadline itself is met (promotion is synchronous in `onStartCommand`), so this is latency, not a deadline miss.
- **Impact:** on a cold process with slow auth/Firestore, the callee's phone can start ringing when the caller has ~16 s left, or the caller can give up (publishing ENDED) just as the callee's liveness check is about to pass — a missed call that both sides experience as the other side failing. Fix: overlap the waits (start the consent probe and the liveness listener concurrently with auth resolution); log the actual push-to-ring latency so the budget is measured, not assumed.

### M-09 — No status-transition matrix: ENDED/DECLINED → RINGING/CONNECTED at the same seq is allowed

- **Severity:** MAJOR · **Tracks:** Firebase M2
- **Files:** `firestore.rules:62-91` (esp. `:37-39`)
- **Evidence (VERIFIED):**
  > `function statusValid(data) { return data.status in ['RINGING', 'CONNECTED', 'DECLINED', 'ENDED']; }` (`firestore.rules:37-39`)
  The update rule requires `statusValid`, `seq >= old seq`, and parties frozen *within* a generation — but imposes no allowed-transition set. `ENDED → CONNECTED`, `DECLINED → RINGING`, and `ENDED → RINGING` at the same seq all pass.
- **Impact:** combined with `functions/ring.js:15-19` (`newGeneration = !before || before.seq !== seq || before.status !== "RINGING"`), every `DECLINED/ENDED → RINGING` flip fires a high-priority push with a 1h TTL (`functions/index.js:78-79`). A member can loop `ENDED → RINGING → ENDED` and ring the peer's phone once per cycle with no seq bump, no cooldown, and no new generation. It also resurrects ended calls in any client that trusts `status` alone. No rules test covers any status transition except the happy path.

### M-10 — Unbounded push fan-out: no rate limit on anything that triggers FCM

- **Severity:** MAJOR · **Tracks:** Firebase M3
- **Files:** `firestore.rules:65-66`; `functions/ring.js:15-19`; `functions/clip.js:14-15`; `functions/index.js:78-79`
- **Evidence (VERIFIED):** `ringTarget` fires on every seq bump and every re-entry into `RINGING`; `clipTarget` fires on *every* clip add (`if (before) return null` — add-only, no count/rate). The rules bound clip *size* (200 KB, `firestore.rules:111`) and chat *body* (500 chars, `firestore.rules:139-141`) but bound the *count* of neither, nor of photos/rooms.
- **Impact:** a modified member client can loop `publishOffer` (seq+1 each time), loop `addDoc` clips, or loop chat messages, generating one FCM send per write — high-priority, 1h-TTL rings for the seq loop — plus Firestore write/read billing and listener load on the peer. There is no server-side throttle, per-room write cap, or Functions-side dedup beyond `collapseKey` (rings only, `functions/index.js:82`).

### M-11 — Photo chunk bytes are not tied to the manifest: 8 MB per photoId against an 800 KB manifest, unlimited photoIds

- **Severity:** MAJOR · **Tracks:** Firebase M5
- **Files:** `firestore.rules:183-195, 202-228` (esp. `:166-169`)
- **Evidence (VERIFIED):** manifest requires `totalBytes <= 800000` and `chunkCount <= 32`; each chunk requires `bytes.size() <= 256000` and `index < 32`. No rule checks `sum(chunk bytes) <= totalBytes`, `chunkCount == actual chunk count`, or anything about the number of photo docs. 32 × 256 KB = **8 MB per photoId**, 10× the declared total, and photoIds are auto-id and unbounded.
- **Impact:** the comment at `firestore.rules:166-169` claims "Byte size is capped here so a corrupted or hostile writer cannot fill a family's storage" — the cap is per-chunk and per-photoId, not per-photo or per-room, so a hostile member can still fill storage/billing. Integrity is *not* affected (the digest check rejects such a transfer; `PhotoClient.kt:351-359` fetches chunks unbounded into a `HashMap` before `reassemble` validates, and `PhotoTransfer.kt:93` rejects `> MAX_CHUNKS`). This is a storage/billing hole, and the receiver can be made to download up to 8 MB per photo before validation. No rules test asserts chunk-bytes-vs-totalBytes.

### M-12 — `pushToCallee` rethrows every non-token error with no retry bound, dead-letter, or token type check in code

- **Severity:** MAJOR · **Tracks:** Firebase M6
- **Files:** `functions/index.js:58-105`; `firestore.rules:7-10`
- **Evidence (VERIFIED):**
  > `const token = user.exists ? user.get("fcmToken") : null;` (`functions/index.js:60-62`) — no type check.
  > `} catch (err) { const code = ...; if (code === "messaging/registration-token-not-registered" || code === "messaging/invalid-registration-token") { await userRef.update({ fcmToken: FieldValue.delete() }); } else { logger.error("Push failed, retrying", code); throw err; } }` (`functions/index.js:90-105`)
  The `users/{uid}` rule is bare owner-only `allow read, write` with **no field allowlist or type check**, so an owner (or a modified build) can store `fcmToken` as a number/map. `send()` then throws `messaging/invalid-argument` — not one of the two permanent codes — so it is rethrown as "transient" and retried. Likewise the stale-token branch's `userRef.update(...)` throws `NOT_FOUND` if the doc vanished between the `get` and the `update`, and that throw is also rethrown.
- **Impact:** permanent failures are retried as transient ones, burning invocations and log volume until whatever platform retry limit applies — and no retry limit, timeout, or dead-letter is configured anywhere in the tree (`firebase.json:1-4` has no functions config; `functions/index.js` has no `setGlobalOptions`/retry options). The rethrow-on-transient design is correct only if the platform's retry behaviour matches the comment's assumption; that behaviour is **untested** here (no console access, no config in code).

### M-13 — Load-bearing comments state Firestore `set()` semantics backwards (rules file + client agree with each other, both wrong)

- **Severity:** MAJOR · **Tracks:** Firebase M7
- **Files:** `firestore.rules:67-79` (esp. lines 70-71); `app/src/main/java/com/calldad/data/signaling/SignalingClient.kt:54-60`
- **Evidence (VERIFIED):**
  > `// publishOffer uses a non-merging set() that does NOT delete unmentioned fields, so \`negotiationRound\` SURVIVED into the next call.` (`firestore.rules:70-71`)
  > `// A NON-MERGING set() does not delete unmentioned fields, so without this the previous call's negotiationRound rode along into this generation.` (`SignalingClient.kt:54-55`)
  In Firestore, `set()` without merge **replaces** the document — unmentioned fields *are* deleted. Only `set(..., SetOptions.merge())` preserves them. `publishOffer` is a plain `txn.set(ref, mapOf(...))` (`SignalingClient.kt:45-63`) that *explicitly* writes `"negotiationRound" to 0` (line 60).
- **Impact:** the documented failure mechanism cannot occur via the only seq-bump writer: a non-merging set would have wiped the stale round by itself. The real old-rules failure was the opposite — the explicit round-0 write was *denied* by the old monotonic check. The reset clause in the rules (`firestore.rules:80-86`) is still safe and correct, and the emulator test (`rules.test.js:634-673`) still passes, but the forensic narrative justifying a security-rule clause is inverted in the security file itself — and it predates head (identical text in parent `6d6a287`). Any future edit that reasons from this comment (e.g. "fixing" `publishOffer` to merge, believing non-merge deletes fields) will reason wrongly about exactly the field this clause protects.

### M-14 — `users/{uid}` has no field allowlist: any owner can store arbitrary data, a non-string token, or delete the doc

- **Severity:** MAJOR · **Tracks:** Firebase M8 (MAJOR), Testing MINOR-6 (bullet 4, MINOR) — **severity disagreement, higher kept**
- **Files:** `firestore.rules:7-10`
- **Evidence (VERIFIED):**
  > `match /users/{userId} { allow read, write: if request.auth != null && request.auth.uid == userId; }`
  No `hasOnly`, no `fcmToken is string`, no size bound. (Contrast `ptt`, `chat`, `photos`, `consents`, which all pin their field sets.)
- **Impact:** feeds M-12 (non-string token → retry loop); an owner can also delete their own doc (`write` includes delete), after which `pushToCallee` silently skips every ring (`functions/index.js:63-66` logs "Push skipped: no registered device" with no alert). A side note: `list` on `/users` is denied even for the owner (a collection query must be provably safe for every doc; `uid == userId` cannot be) — only the `EVE` side is tested (`rules.test.js:675-683`).

### M-15 — Unguarded `substringAfter` slices: ~50 source-scan assertions can pass vacuously

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-1
- **Files:** `ConsentEnforcementRegressionTest.kt` (25 sites), `KidNamesRegressionTest.kt:130-140,176,189-190,215-217`, `QuietNotificationTest.kt:52,212,241-242,264-265` (+ its `body()` helper `:51-52`), `IceRestartTest.kt:69,277,378,426`, `ReconnectRegressionTest.kt:32` (+ `body()` `:32-33`), `GenerationCheckedTeardownTest.kt:48,88-89,103-104`, `WiringRegressionTest.kt:220-221`, `PttHonestyTest.kt:190`
- **Evidence (VERIFIED):** Kotlin's `substringAfter(delimiter)` returns the **whole string** when the delimiter is absent; zero call sites pass `missingDelimiterValue` (verified: no matches in any test file). So `slice.contains(X)` passes if the anchor function was renamed/deleted, as long as `X` occurs anywhere in the file. `WiringRegressionTest.kt:75-85` already fixed this *locally* with `require(start >= 0)` in `functionBody()` — and its own KDoc (`:53-70`) documents the trap — but the fix was never applied to the other eight files. Two concrete fail-open instances in the most safety-critical file:
  - `ConsentEnforcementRegressionTest.kt:336`: `svc.indexOf("addSnapshotListener") < svc.indexOf("CallAudioManager.startRinging")` — if `addSnapshotListener` is removed, `indexOf` returns **-1**, which is `<` any ring position: **passes with the liveness check gone**. No separate assert that the listener exists.
  - `ConsentEnforcementRegressionTest.kt:849-857` (`thePttEngineGatesTheSendItselfNotOnlyTheButton`): the ordering assert `indexOf("inboundAllowed") < indexOf("RECORD_AUDIO")` likewise passes (-1) if `inboundAllowed` is absent; it is saved only because an earlier assert in the same test requires presence.
  - `IceRestartTest.kt:77-80`: the guard `assertTrue(offer.isNotBlank())` is worthless — a whole-file slice is never blank.
- **Impact:** the exact failure class this repo documents (a green suite over a broken safety control) is still structurally present in the kill-switch, notification and naming suites. A refactor that renames `startCall`/`onConsentChanged`/`createMessageChannel` can silently void the pin. (Partial mitigation: several `QuietNotificationTest` assertions pair `assertTrue` with an `assertFalse` on the same slice, which would fail on a whole-file slice because the ring channel is HIGH — but that is incidental, not systematic.)

### M-16 — Spent `firebase deploy` exception still live in `opencode.json`; the DocTruth pin is narrower than the rule; AGENTS.md falsely claims it does not exist

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-2, GitCI M1, Artifact F1/F2/F17 (all MAJOR)
- **Files:** `opencode.json:19,38` (blanket `"firebase*deploy*": "deny"` at :19; specific `"firebase deploy --only firestore:rules,functions": "ask"` at :38); `DocTruthRegressionTest.kt:104-145` (`noDeployAllowOutlivesTheDeployItExistedFor`, esp. `:125-145`); `AGENTS.md:84-85`; `blueprints/CHECKLIST.md:196`; `.opencode/commands/flash.md:66,86`; `SESSION_HANDOFF.md:76-79`
- **Evidence (VERIFIED):** the comment above line 38 says the exception "was removed afterwards; remove this one again once the deploy is done, because an allow that outlives its one use is a hole in the law." The deploy is done (2026-10-04, head commit) and the rule is still there at `c9fa31d`. `blueprints/CHECKLIST.md:196` ("Remove the narrow allow again") is an **unchecked** open item. `AGENTS.md:84-85`: "`opencode.json` denies every `firebase*deploy*` for this lane. There is no exception and there is no narrow allow — if you find one, it is a bug, not a permission." **False against the tree.** Deploy authority is split-brained: `.opencode/commands/flash.md:66` §5 says "Run from THIS LANE, not the operator's — `opencode.json` carries a narrow `ask` allow for exactly this command, added 2026-10-03. It worked on the first attempt." The file that authorizes the deploy also orders the allow's removal (`flash.md:86`); the allow is still there.
- **Pin hole (VERIFIED):** `DocTruthRegressionTest.noDeployAllowOutlivesTheDeployItExistedFor` regexes only `"firebase[^"]*deploy[^"]*"\s*:\s*"allow"` — the live allow is `"ask"`, not `"allow"`, so the test passes with the hole present. Whether the specific `"ask"` overrides the blanket `"deny"` depends on opencode's match precedence, which is **not verifiable from the tree** (and `ToolUseDisciplineTest.kt:66-77` admits the test cannot verify precedence). If most-specific/last-match wins, a production deploy is one human "yes" away. `LESSONS_LEARNED.md` overstates the pin as asserting "no `firebase*deploy*` allow exists in `opencode.json`".
- **Impact:** the spent one-use exception outlived its use; the machine pin does not enforce the stated removal rule. This is the second time this exact permission has outlived its use (the file's own comment says so).

### M-17 — The config gate is not wired into any standing gate

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-3, Artifact F26 (part)
- **Files:** `.opencode/tools/gate.ts` (`'all'` = verify + unit + lint + functions + rules; no config step); `tools/verify_project.py` (no `opencode.json` in `REQUIRED_FILES`, no schema check); `tools/validate_opencode_config.py`
- **Evidence (VERIFIED):** `validate_opencode_config.py` itself is well built (string-aware JSONC strip, published-schema validation, 5-case negative control via `--self-test`). But nothing invokes it: not `gate.ts`, not `verify_project.py`, not `.opencode/commands/verify.md`. The head commit's "config schema PASS" is therefore a manual one-off, not an enforced per-run gate. The same file's history (a `"//"` key that stopped every session loading) is exactly the class that needs a wired gate. The script is referenced by nothing except `blueprints/CHECKLIST.md:190` (its own addition note).
- **Impact:** `opencode.json` can regress to unloadable (or re-acquire a deploy allow) with every other gate green.

### M-18 — `prove_gates_bite.py` does not prove what its docstring claims, and is not part of any gate

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-5
- **Files:** `tools/prove_gates_bite.py:54-72` (esp. `:44-45, :55, :58-61`)
- **Evidence (VERIFIED):** docstring says the gate is "verify + unit + lint, exactly as the lane runs it" (`:55`), but `run_gate()` runs only `verify_project.py` + the two unit tasks — **no lint, no functions, no rules, no config gate**. It also explicitly does *not* test the `gate.ts` wrapper ("proving *it* bites is a separate experiment", `:58-61`), which is the wrapper whose caching/out-vs-err behaviour caused the original GREEN-on-broken-tree incident. Hardcoded Windows paths (`ROOT = r"C:\Call-Dad"`, `PY = r"C:\venv-hub\venv\Scripts\python.exe"`, `:44-45`). And it is invoked only "after changing anything about how the gate works" (`.opencode/commands/verify.md`), not per run — so the one real negative control in the repo is not part of the standing gate. Its strengths are real (brace injection, compiler-evidence requirement, byte-for-byte restore) and are not in dispute.
- **Impact:** the "proven to bite" claim covers 2 of 6 gates; lint/functions/rules/config can still go green-but-vacuous without any proof otherwise.

### M-19 — Gate verdicts are exit-code-only; no count is ever parsed or compared

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-6
- **Files:** `.opencode/tools/gate.ts` (unit/lint PASS = `r.code === 0`; functions PASS = `r.code === 0`; rules PASS = `r.code === 0` + a `# pass N` regex printed, not asserted); `tools/verify_project.py` (no test counts, no compile, "Never builds")
- **Evidence (VERIFIED):** a unit run that executed 0 tests, a lint run that skipped a flavor, or a functions run that dropped a file would still exit 0 and read PASS — except for `DocTruthRegressionTest`'s internal 290 pin, which only runs if the suite runs at all (self-referential). `verify.md` itself admits "no suite in this repo compiles the app" and "assembleParentDebug is the only thing that has ever caught that class" — and assemble is an `ask` task, not a gate step. The head claim "clean assemble 77/77" has no re-run evidence at `c9fa31d`.
- **Impact:** the 8f47512 failure mode (green verdict, broken tree) is narrowed to compile errors in the unit source set, not closed. The repo's own history says the compiler is the only thing that ever caught it, and the compiler is still not in the gate.

### M-20 — Manifest still declares `showWhenLocked`/`turnScreenOn`, contradicting the K21 fix; no test reads the manifest

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-7
- **Files:** `app/src/main/AndroidManifest.xml:46-47` (`android:showWhenLocked="true"`, `android:turnScreenOn="true"`); `app/src/main/java/com/calldad/MainActivity.kt:117-127` (runtime `setShowWhenLocked(false)` / `setTurnScreenOn(false)`, API 27+ guarded); `QuietNotificationTest.kt:207-230`
- **Evidence (VERIFIED):** the K21 fix (a ringing call trapping the grown-up on their own lock screen) is pinned only in `MainActivity.kt` source. The manifest still opts in. On API 27+ the `onCreate` calls clear the flags; on API 26 (the `minSdk`) the manifest attributes are no-ops, so behaviour is currently correct — but the *policy* lives in code that can be deleted while the manifest silently re-enables lock-screen takeover, and no test in the tree opens `AndroidManifest.xml`.
- **Impact:** latent reactivation of the exact K21 bug class by a one-line deletion, invisible to the suite. (K21 itself is also unregistered — see m-32.)

### M-21 — `check_control_bytes.py` passes vacuously with no git, and is not wired into any gate

- **Severity:** MAJOR · **Tracks:** Testing MAJOR-8, Artifact F26 (part)
- **Files:** `tools/check_control_bytes.py:23-33,70`
- **Evidence (VERIFIED):** `tracked_files()` returns `[]` on any `OSError`/`CalledProcessError` (i.e. git missing or failing); `scan()` then finds nothing and `main()` prints `"CONTROL BYTES: none"`, exit 0. There is no fallback scan and no warning. It also duplicates the control-byte check already inside `verify_project.py` while being invoked by nothing (`gate.ts` and `verify.md` never call it). Its docstring claims it is "Used by `tools/verify_project.py` as a gate" — false: `verify_project.py` contains no import or reference to it.
- **Impact:** a checkout without git (or a git failure) yields a confident green "none" over zero files scanned.

## Documentation drift (merged GitCI + Artifact) — M-22 to M-30

The nine findings below are the merged GitCI-docs / Artifact-chain drift set. Every distinct stale claim is kept with its file:line; Artifact F-findings are folded in as additional evidence rather than counted twice.

### M-22 — CHECKLIST.md:239 ticked row asserts two known-false things (incl. the retracted "session start" claim)

- **Severity:** MAJOR · **Tracks:** GitCI M2, Artifact F3
- **Files:** `blueprints/CHECKLIST.md:239`; `SESSION_HANDOFF.md:242`; `.opencode/commands/flash.md:72`; `blueprints/CHECKLIST.md:195`; `blueprints/CURRENT_STATE.md:253`
- **Evidence (VERIFIED):** "[x] **Operator: `firebase deploy --only firestore:rules` COMPLETE 2026-10-01.** … (the temporary narrow allow was removed on 2026-10-02 — the deploy is done, and an allow that outlives its one use is a hole in the law, not a permission). The permission set is read at session start, so a config change never affects the session that made it." (a) The first allow was removed 2026-10-02, but a **second** allow was added 2026-10-03 and is still present (`opencode.json:38`). The row's claim reads as current law; it is not. (b) The "read at session start" claim was explicitly corrected as **false** in three other places (`CHECKLIST.md:195`, `SESSION_HANDOFF.md`, `CURRENT_STATE.md` "CORRECTION" blocks) — but left uncorrected here, in a ticked `[x]` row. Artifact F3: `SESSION_HANDOFF.md:242` still states it as live fact too; `flash.md:72` (struck through) retracts it. The head commit message claims it was corrected "in the places I said it" — two places were missed.
- **Impact:** a reader trusting this row re-learns a falsified claim and believes the deploy allow is gone. Related: `CHECKPOINTS.md:36` teaches the same shape about `gate.ts` ("its binary is loaded at session start") with no test behind it.

### M-23 — Fleet/version staleness: "vc11 on both phones" / "BLU is the child" / "No re-pair needed" is wrong everywhere it still appears as current state

- **Severity:** MAJOR · **Tracks:** GitCI M3, Artifact F12/F13/F31 (+ GitCI m7 folded in)
- **Files:** `README.md:11,52`; `AGENTS.md:99,127`; `RULES.md:122,126,155`; `SESSION_HANDOFF.md:41,106`; `blueprints/CURRENT_STATE.md:8,144,193,261,272,290`; `blueprints/ROADMAP.md:25`; `blueprints/CHECKLIST.md:100,166,232,238`; `SPEC_SHEET.json:33,90`; `docs/kid-safe-ux.md`; `blueprints/GEMINI_HANDOFF.md:11`
- **Evidence (VERIFIED truth at head):** source `vc13 / 0.3.3` (`app/build.gradle.kts:113-114`, `SPEC_SHEET.json:24-25`); parent Moto G 2025 on **vc13** (installed 2026-10-04 15:01:20); child Q8K tablet on **vc12** (installed 2026-10-03 16:38:44), fresh install, **unpaired, no anonymous account, no consent grant**; BLU View 5 **retired**, left on vc11, out of the pair.
- **Stale current-state claims (each VERIFIED stale):**
  - `README.md:52` (Status, dated 2026-10-02 but presented as current): "Source and both phones are the same build: `vc11 / 0.3.1`. … installed `-r` so pairing and the consent grant survived. **No re-pair needed.**" Every clause is wrong at head — and "No re-pair needed" is now actively harmful: the Q8K **must** be re-paired.
  - `README.md:11`: "Targets: Moto G 2025 (primary truth device) + BLU View 5."
  - `AGENTS.md:99`: "Devices: Moto G 2025 (primary) + BLU View 5."; `AGENTS.md:127`: "vc11 is now built, installed to both phones, and still unwitnessed."
  - `RULES.md:122,126`: "Moto G 2025 / BLU View 5"; `RULES.md:155`: "Fixed in vc11, which is now built and installed to both phones."
  - `SESSION_HANDOFF.md:41`: "**vc13 is one commit ahead of both devices**" — false; the parent IS on vc13. Only the child is one commit behind. `:106`: "installed on both phones as of 2026-10-02."
  - `blueprints/CURRENT_STATE.md:8`: "including the vc11 installed on both phones."; `:144`: "Both devices now run vc11 / 0.3.1 (table below)"; `:193`: "Source and BOTH target devices are now the same build, **vc12 / 0.3.2**" — contradicts its own device table (parent 13, child 12) three paragraphs above; `:261`: "Re-prove under **vc11**, which is what is on both phones now"; `:272`: "`vc11 / 0.3.1` is on both phones as of 2026-10-02"; `:290`: "vc11 is **now installed on both phones**."
  - `blueprints/ROADMAP.md:25` (Phase 7 line): "vc11/0.3.1 … INSTALLED to both phones 2026-10-02 … **Source and device are the same build for the first time since vc7.** … note the install was `-r` so the existing grant should still be there … a call end-to-end on vc11." All stale at head; the grant sentence is false for the Q8K (fresh install, no grant).
  - `blueprints/CHECKLIST.md:100`: "[ ] v0.1 device proof on Moto G + BLU View 5 (human)."; `:166`: "...the source to vc9 (**now vc11**)"; `:232`: "Do not read this sentence as a claim that the current tree is vc11; **it is vc12**" — the row's own self-correction is now wrong (tree is vc13); same for `:238` ("the tree has since moved to vc12").
  - `SPEC_SHEET.json:90`: `"devices": ["Moto G 2025 (parent, truth)", "BLU View 5 (child)"]` (machine-truth file); `:33` voice_call note: "including the vc11 now installed on both phones"; consent_cert_kill_switch: "INSTALLED ON BOTH PHONES (2026-10-02)."
  - `docs/kid-safe-ux.md` Known gaps: "Both phones now run **vc11 / 0.3.1** (installed 2026-10-02)."
  - `blueprints/GEMINI_HANDOFF.md:11`: "now v0.3.1/vc11 in source and installed on both phones since 2026-10-02" (superseded file, but its own "current state" sentence).
- **Impact:** a cold-start reader/agent plans witness work against the wrong devices, the wrong builds, and the wrong pairing state. The single most operationally dangerous stale line is "No re-pair needed" — following it leaves the pair permanently unconnected (stale BLU room).

### M-24 — Deployed-rules version contradicts itself in the same files

- **Severity:** MAJOR · **Tracks:** GitCI M4, Artifact F15
- **Files:** `blueprints/CURRENT_STATE.md:283` vs `:252`; `SPEC_SHEET.json:87` vs `:27`; `blueprints/CURRENT_STATE.md:140,298`
- **Evidence (VERIFIED):** `blueprints/CURRENT_STATE.md:283`: "**The Firestore rules deployed live are the vc10 set (2026-10-01).**" vs `:252` in the same file: "**RESOLVED 2026-10-04 — the rules ARE deployed.**" `SPEC_SHEET.json:87`: `"deployed": "vc10 ruleset, RELEASED 2026-10-01 …"` vs the same file's `version.on_device_note` (`:27`) claiming the 2026-10-04 deploy. Internal contradiction inside the machine-truth file. Artifact F15: `:283` also says the rules are "emulator-tested (44/44) AND live" while the same file's Backend section says RESOLVED 2026-10-04 and the emulator is 49/49; also `CURRENT_STATE.md:140` ("Deployed 2026-10-01 and 44/44") and `:298` ("44/44 emulator") in the same stale block.
- **Impact:** the deployed rules version is unknowable from the docs. (Tied to B-05: the underlying deploy evidence is contradictory, so neither version can be trusted from prose.)

### M-25 — G-AUDIT gate rows misstate the suite for the commit they name (both files, opposite directions)

- **Severity:** MAJOR · **Tracks:** GitCI M5, Artifact F5
- **Files:** `blueprints/CHECKPOINTS.md:32`; `blueprints/CHECKLIST.md:193` (same gate, same commit `c440ad4`); `blueprints/CHECKLIST.md:192` (G-NAMES row)
- **Evidence (VERIFIED by recounting `^\s*@Test` at each ref via the API):** `c440ad4` = **269/flavor (538)** · `79434a7` = **278 (556)** · `5c446ac` = **283 (566)** · head = **290 (580)**. Rules suite at head = 49 `test(` cases, no skips. `CHECKPOINTS.md:32` (G-AUDIT, 2026-10-02, sweep on `c440ad4`): "unit **580 across both flavors (290 per flavor)** … rules emulator **49/49** … 283 is 269 plus fourteen consent/kid-safety regressions." `CHECKLIST.md:193` (same gate, same commit): "unit **556 across both flavors (278 per flavor)** … rules emulator **44/44**." So for `c440ad4` the true count is 538/269: CHECKPOINTS overstates by 42, CHECKLIST overstates by 18 — and CHECKLIST's 556 is the `79434a7` count (2026-10-03), CHECKPOINTS' 580 is the head count (2026-10-04). Neither file's total matches its own regression arithmetic (269+14=283/flavor → 566 total; 269+9=278/flavor → 556 total), and CHECKPOINTS' G-AUDIT row carries the *later* G-NAMES numbers (580/290/49/49). Artifact F5: the coherent chain per `CHECKLIST.md:192` is 269 → 283 (+14, G-AUDIT) → 290 (+7 KidNames, G-NAMES); CHECKLIST:193's "nine" fits none of it. GitCI M5: the "283 = 269 + 14" derivation misattributes — the +14 landed across `79434a7` (+9) and `5c446ac` (+5), **after** G-AUDIT. (The CHECKLIST G-NAMES derivation, `:192`, is correct: 283 + 7 KidNames = 290.)
- **Impact:** gate-evidence rows do not match the commits they name; reconciling the two files yields three different numbers (538/556/580) for one gate run. A reader cannot tell which suite size any historical gate actually ran. The two tracks disagree on whether the +14 belongs to G-AUDIT; the emulator count at G-AUDIT (44 vs 49) cannot be settled from the tree.

### M-26 — "No §2 feature has ever been exercised on hardware" contradicts the vc7 call in the same breath

- **Severity:** MAJOR · **Tracks:** GitCI M6, Artifact F14
- **Files:** `README.md:57`; `docs/device-profiles.md:16`; `SESSION_HANDOFF.md:95`; `blueprints/CHECKPOINTS.md:7`
- **Evidence (VERIFIED):** `README.md:57`: "**No `SPEC_SHEET` §2 feature has ever been exercised on hardware.** Not one call, text, photo, consent grant or ICE restart on vc11. The only proven E2E call is from vc7." `docs/device-profiles.md:16`: same construction. A vc7 E2E video call **is** a §2 feature exercised on hardware (voice_call, video_call). The true claim — "nothing has been exercised on any build after vc7" — is stated correctly elsewhere (`CURRENT_STATE.md:8`, `SPEC_SHEET.json:27`). The absolute form is false by the docs' own next sentence. `README.md:57` holds both forms in one bullet.
- **Impact:** the unqualified form denies the repo's own proof; the correct qualified form ("on any build after vc7") exists elsewhere in the same files.

### M-27 — `docs/device-profiles.md` contradicts itself on pairing (lines 10 vs 13)

- **Severity:** MAJOR · **Tracks:** GitCI M7, Artifact F16
- **Files:** `docs/device-profiles.md:1,8,10,13`
- **Evidence (VERIFIED):** `:10`: "**Pairing must be redone and has not been done.** The Q8K is a fresh install with no anonymous Firebase account and no peer UID…" `:13` (sub-bullet under "The pair remains two-person by design"): "Installed with `adb install -r`, so the anonymous Firebase account, the paired peer UID … and the child's consent grant survived. **No re-pair needed — and do not re-pair: it would destroy the thing under test.**" `:13` describes the retired BLU's 2026-10-02 `-r` install but sits under the Q8K pair bullet with no date/device qualifier. Also `:1` title still reads "Moto G 2025 (truth) + BLU View 5" while the body retires the BLU, and `:8` "Both are now on `vc12 / 0.3.2`" is stale (parent is vc13).
- **Impact:** following `:13` means never re-pairing — and the pair never connecting. Both cannot be true of the Q8K, which is a fresh install.

### M-28 — Redaction/privacy claims state the opposite of the shipped design

- **Severity:** MAJOR · **Tracks:** GitCI M8
- **Files:** `blueprints/CALL_DAD_MASTER_BLUEPRINT.md:42` (§5); `docs/sovereign-comms-reuse-map.md:30`; `docs/firebase-firestore-plan.md:14`
- **Evidence (VERIFIED):** `CALL_DAD_MASTER_BLUEPRINT.md:42` (§5): "Redaction: chat/PTT/photo/telemetry never leave device to any hub/cloud without explicit parent opt-in." `docs/sovereign-comms-reuse-map.md:30`: "`hub_sync_bridge.py` redaction posture → chat/PTT/photo never sync without parent opt-in." `docs/firebase-firestore-plan.md:14`: "Privacy: media/E2EE keys never via Firebase; kid thread/photo on-device; …"
- **Truth (VERIFIED):** chat lives in `calls/{room}/chat/`, photos in `calls/{room}/photos/`, voice clips in `calls/{room}/ptt/` (ADR-015/016). RULES.md §1.7a records it plainly: PTT clips are written to the pair's Firestore room "**with no parent opt-in, no setting, and no disclosure**" and "§1.7's last bullet is not satisfied by the walkie-talkie as shipped." `SPEC_SHEET.json` records §4 "Chat/voice/photo stay on-device" as deliberately NOT met.
- **Impact:** three docs assert a child-privacy property the shipped app does not have. The MASTER §5 line is in the "frozen v0.1 product spec"; the reuse-map line is un-negated in a HISTORICAL file (the banner does not cover this specific — cf. the lesson pinned by `DocTruthRegressionTest.noHistoricalBannerHidesARejectedStack`).

### M-29 — Stale 44/44 rules counts + a stale count pointer

- **Severity:** MAJOR · **Tracks:** GitCI M9, Firebase m8 (MINOR) — **severity disagreement, higher kept**; Artifact F6/F7/F19-gates
- **Files:** `blueprints/CURRENT_STATE.md:101,140,283,298` (vs `:58` in the same file, which says 49); `SPEC_SHEET.json:96`; `SESSION_HANDOFF.md:121-122` (vs `:64` top row); `docs/firebase-firestore-plan.md:11-13`
- **Evidence (VERIFIED):** tree has **49** `test(` cases in `tools/rules-test/rules.test.js` (no `test.skip`/`test.only`). 49/49 claims (`README.md:54`, `SESSION_HANDOFF.md:66`, `CURRENT_STATE.md:58`, `CHECKLIST.md:192`, CHECKPOINTS G-AUDIT count) are VERIFIED correct. Stale 44/44 in current-state framing: `blueprints/CURRENT_STATE.md:101` ("Last gates" section), `:140`, `:283`, `:298` — while `:58` in the same file says 49. Internal contradiction. `SPEC_SHEET.json:96` (gates): "tools/rules-test (Firestore emulator, 44/44 …)" — wrong in the machine-truth file, with no correction note. `SESSION_HANDOFF.md:121-122`: "Superseded as the current count by the 538 / 269-per-flavor row at the top of this file" — the top row says **580 / 290**. The pointer is stale (538 was true at `313e566`; G-NAMES updated the top row without updating the pointer). Artifact F7: `CURRENT_STATE.md:85-101` "Last gates (2026-10-01 ... against `313e566`)" lists **580/290 unit with 44/44 rules** — no single run produced that combination: 580 came with 49/49 (G-AUDIT, 2026-10-02); 44/44 came with 538 (G-ALL, 2026-10-01). Frankenstein row mixing two runs; header date predates the 580 run. Firebase m8: `docs/firebase-firestore-plan.md:11-13` — "they were added by Contracts 10–12. 44 emulator cases pin the deployed set." — counted **49** `test(` blocks; the same header says "`negotiationRound` is monotonic by rule" with no mention of the per-generation reset, and lists a closed room field set that the rules do not enforce (see m-15).
- **Impact:** the machine-truth file and the "Last gates" section carry a rules count that has been wrong since G-AUDIT (2026-10-02), and a pointer that sends the reader to a row that says something else.

### M-30 — `docs/q8k-tablet-reference.md` mis-attributes the names fix to vc12

- **Severity:** MAJOR · **Tracks:** GitCI M10, Artifact F25
- **Files:** `docs/q8k-tablet-reference.md:187,161`
- **Evidence (VERIFIED):** `:187` checklist: "Game win/lose labelling **on both devices** (fixed in vc12 source — the parent's phone used to congratulate Dad when the child won)." The same file's "Known bugs" section says "**Fixed in vc13**", and the tree agrees: `app/build.gradle.kts` vc13 comment ("THE NAMES WERE WRONG"), commit `2c2aa42` (2026-10-04, "Teach it the right names…"), and `KidNamesRegressionTest.kt` added only in `2c2aa42` (VERIFIED via API path history). The names fix is vc13, not vc12. Also `:161`: "Moto G 2025 (parent, `0.3.2-parent`, installed 16:39:00) is unchanged" — stale; the parent is on vc13 since 2026-10-04 15:01:20. (The file's loan deadline is correct: 2026-10-10 is a Saturday, VERIFIED.)
- **Impact:** a reader attributes the vc13 fix to vc12 and misjudges which build carries it; the parent install line is stale in the same file.

---

# MINOR (53)

## Code, consent, media & gates — m-01 to m-37

### m-01 — Dead, ungated fallback helper is one wiring mistake from re-opening B-03

- **Severity:** MINOR · **Tracks:** Android m1
- **Files:** `app/src/main/java/com/calldad/fcm/CallMessagingService.kt:200-202`
- **Evidence (VERIFIED):** `private fun postHeadsUpFallback(callId, seq) { postIncomingCallFallback(this, callId, seq) }` — calls the public ungated poster directly, has **zero callers** (grep across `app/src/main/java`). It exists beside the gated `gatedFallback` (:98-107) with a near-identical name.
- **Impact:** latent; any future caller wiring to this instead of `gatedFallback` silently reintroduces an ungated ring notification. **Fix:** delete it.

### m-02 — `hasConsent` waits forever for a peer UID (no timeout)

- **Severity:** MINOR · **Tracks:** Android m2, Testing MINOR-9 (both MINOR)
- **Files:** `app/src/main/java/com/calldad/fcm/CallMessagingService.kt:118-125`
- **Evidence (VERIFIED):** `SecurePeerStore(context).observePeerUid().first { it != null }` with no `withTimeoutOrNull`, unlike the FGS's `waitForPeerUid` (15 s, CallForegroundService.kt:154-156) and `decisionNow`'s own 8 s timeout.
- **Impact:** on an unpaired / slow-DataStore phone, the `gatedFallback` coroutine never completes and no fallback notification is ever posted (leaked coroutine; the ring is silently lost rather than loudly lost). **Fix:** mirror the 15 s timeout and fail closed.

### m-03 — `decisionNow` fetches the authored-certs query and throws the result away

- **Severity:** MINOR · **Tracks:** Android m3
- **Files:** `app/src/main/java/com/calldad/consent/ConsentStore.kt:469-500`
- **Evidence (VERIFIED):** three sequential `.get().await()` calls — grants, revocations, **authored** — then `certs = grants + revocations` only. The KDoc explains the callee is only ever the grantee, so the authored read is pure cost on the latency-critical wakeup path (one of the three reads inside the 8 s probe budget).
- **Impact:** slower ring decisions; also the cache check on a useless read can deny a valid ring. **Fix:** drop the authored query.

### m-04 — PTT receive queue is unbounded while revoked; clips pile up in memory

- **Severity:** MINOR · **Tracks:** Android m4
- **Files:** `app/src/main/java/com/calldad/ptt/VoiceClipPttEngine.kt:78, 355-383, 398-404`
- **Evidence (VERIFIED):** `playQueue = Channel<Clip>(Channel.UNLIMITED)` (:78). The listener checks `inboundAllowed` only at attach (:351-354), not per event — after revocation it keeps queueing clips (:366-377) while `runPlayer` waits in `while (!inboundAllowed) delay(250)` (:404).
- **Impact:** a long revocation with an active peer accumulates up to 200 KB per clip in RAM with no bound (contrast the sender-side `MAX_PENDING_CLIPS = 200` prune, :503). Revocation stops playback but not ingestion or memory growth. **Fix:** check the gate per event in the listener, or bound the channel and drop.

### m-05 — PTT prune: doc says 24 h grace, code says 30 days

- **Severity:** MINOR · **Tracks:** Android m5
- **Files:** `app/src/main/java/com/calldad/ptt/VoiceClipPttEngine.kt:298-304` vs `:504`
- **Evidence (VERIFIED):** KDoc — *"the oldest one is older than [UNPLAYED_GRACE_MS] (24h)"*; code — `const val UNPLAYED_GRACE_MS = 30L * 24L * 60L * 60L * 1000L`.
- **Impact:** unplayed clips are retained 30× longer than the documented policy (and the comment at :288-305 also says 24 h). Retention, not safety — but the file's own honesty rules make doc/code drift here a real defect. **Fix:** pick one number and make the KDoc match.

### m-06 — Chat link filter has TLD gaps (mitigated: rendering is inert)

- **Severity:** MINOR · **Tracks:** Android m6
- **Files:** `app/src/main/java/com/calldad/chat/ChatText.kt:46-51` (vs `:20-27`)
- **Evidence (VERIFIED):** `DOT_HOSTISH` covers only `com|net|org|io|co|uk|app|dev|me|ly|tv|xyz|ru|cn|info|biz` — `example.de`, `example.fr`, `example.ca`, `example.gg`, `example.to` etc. pass validation, as does any `scheme:` outside the listed set without `://`.
- **Impact:** low — the app renders bodies as plain `Text` with no `ClickableText`/`autoLink` (ChatText.kt:20-27), so a link that slips through is inert on screen; the hole is the parent being able to send one, not the child tapping one. **Fix:** broaden the TLD list or reject any `\w+\.[a-z]{2,}` run; the rules cannot help (noted in firestore.rules:122-129).

### m-07 — Photo send leaves orphan chunks when the manifest write fails; chunk fetch is unbounded in the client

- **Severity:** MINOR · **Tracks:** Android m7
- **Files:** `app/src/main/java/com/calldad/photos/PhotoClient.kt:285-320, 340-360`
- **Evidence (VERIFIED):** chunks are written one by one (awaited), then the manifest `.set(...)` — if the manifest write fails, the chunks stay with no cleanup and no retry marker. `loadOne` fetches the whole chunk subcollection with a bare `.get()` (:340-360); the rules bound (index < 32, firestore.rules:223) caps the blast radius at 32 × 256 KB, but the client never enforces `chunkCount` before downloading.
- **Impact:** storage leak on failed sends; up to ~8 MB downloaded before the digest check runs. Related to M-11 (rules-side chunk cap) but a distinct client-side defect. **Fix:** delete written chunks on manifest failure; enforce `count <= 32` and `total <= 800_000` before fetching.

### m-08 — Chat prune fetches the entire thread with no limit; unread messages accumulate unboundedly

- **Severity:** MINOR · **Tracks:** Android m8
- **Files:** `app/src/main/java/com/calldad/chat/ChatClient.kt:282-296` (vs `:237-240, :270-276`)
- **Evidence (VERIFIED):** `prune()` runs `.orderBy("createdAt", DESCENDING).get().await().documents` with no `.limit()`; the listener caps at `MAX_WINDOW = 200` (:237-240) but prune's own scan is over every document, and only *read* messages past the window are deleted — unread messages are never pruned by design (:270-276).
- **Impact:** a long unread backlog makes every send pay a full-collection read (cost + latency on a child's phone). **Fix:** `.limit(MAX_WINDOW + 1)` the prune scan, or page it.

### m-09 — WebRTC accepts any remote SDP/ICE from the room with no role check; `sdpMLineIndex` defaults to 0

- **Severity:** MINOR · **Tracks:** Android m9
- **Files:** `app/src/main/java/com/calldad/webrtc/WebRTCClient.kt:249-288`
- **Evidence (VERIFIED):** `setRemoteDescription` maps `SdpType` straight through with no check that an OFFER arrives where an offer is expected (or that the writer is the peer rather than the local side's own echo); `addRemoteIceCandidate` substitutes `sdpMLineIndex ?: 0`.
- **Impact:** low in practice — `CallViewModel` gates application by generation/state (`onNewGeneration`, `maybeApplyRenegotiation`, seq/round guards) and the room is pair-scoped — but the media layer itself trusts the room document completely, so a corrupt/stale SDP in the room is applied rather than rejected at the boundary. Related to m-15 (rules side) but a distinct client-side defect. **Fix:** assert expected SDP type per call-site in `setRemoteDescription` (caller) or in the ViewModel before calling it.

### m-10 — `CallAudioManager.startRinging` lets the app steal the service's ring ownership

- **Severity:** MINOR · **Tracks:** Android m10
- **Files:** `app/src/main/java/com/calldad/audio/CallAudioManager.kt:45-48, 122-126` (vs `:98-102`)
- **Evidence (VERIFIED):** `if (ringtone != null || vibrator != null) { if (owner == OWNER_APP) ringOwner = OWNER_APP; return }` — an app-side ring start while the service owns the ring silently re-tags ownership, after which `stopRinging(OWNER_SERVICE)` (the FGS shutdown path) no longer stops it. The `startRingback` fence (:98-102) shows the ownership concept is otherwise taken seriously.
- **Impact:** a ring that outlives its service shutdown until the app stops it — a stuck-ringtone edge. **Fix:** only re-tag when the ring is not already owned, or when the new owner is the service.

### m-11 — Dead config and build-suppression debt

- **Severity:** MINOR · **Tracks:** Android m11
- **Files:** `app/build.gradle.kts:125-133, 224-231`; `local.properties.template`
- **Evidence (VERIFIED):** `CALLEE_UID` is injected as a BuildConfig field but read by nothing (template: *"SUPERSEDED in Phase 11… Kept as a documented no-op"*); `freeCompilerArgs += "-Xskip-metadata-version-check"` is carried because *"Firebase 24.x ships Kotlin metadata 2.0.21 vs KGP 2.0.21"* — the check that would catch a binary-incompatible Firebase/Kotlin pairing is disabled by hand.
- **Impact:** dead secret-shaped config invites confusion; the metadata suppression converts a compile-time incompatibility into a runtime one. **Fix:** delete `CALLEE_UID`; re-enable the check or pin Firebase to a metadata-compatible version.

### m-12 — Plaintext local stores: ADR-003's own re-open trigger has fired, and `SecurePeerStore`'s name overclaims

- **Severity:** MINOR · **Tracks:** Android m12, Testing MINOR-4 (both MINOR)
- **Files:** `app/src/main/java/com/calldad/history/CallLogStore.kt:30-33`; `blueprints/decisions/ADR-003-sqlcipher.md:29-39`; `blueprints/decisions/ADR-018-local-store.md`; `app/src/main/java/com/calldad/pairing/SecurePeerStore.kt:22-30`; `gradle/libs.versions.toml:32-33`
- **Evidence (VERIFIED):** ADR-003: *"Re-opened by the first local store of real user content… 3. A call log that retains anything longer than the room."* `CallLogStore` is exactly that — up to 100 rows of `{when, outcome, duration}` in plaintext DataStore (`call_log` prefs), retained indefinitely. ADR-018 (2026-10-01, ACCEPTED) re-decides it as DataStore, explicitly trading away encryption. SQLCipher/Room/Tink appear **nowhere** in `app/build.gradle.kts` or `gradle/libs.versions.toml` (grep: zero hits) — the "verify actually wired" answer is **not wired, deliberately**. `SecurePeerStore` is likewise plaintext by documented decision (SecurePeerStore.kt:22-29: "Tink AEAD is NOT used… plaintext peer persistence"; libs.versions.toml:32-33). Testing track: residual risk is limited — a peer UID alone does not authenticate (Firestore auth requires the actual Firebase Auth token), and the log holds no message bodies.
- **Impact:** low on a non-rooted device with `allowBackup=false` + exclusion rules — the exposure is a rooted/lost-device read of a call log and a peer UID. The finding is that ADR-003's trigger fired and was closed by a *different* ADR without a fresh threat note on the log's contents; and a class called `SecurePeerStore` that stores plaintext invites a future reader to assume encryption. **Fix:** none required now; note the trigger in ADR-018's revisit conditions; rename or keep the KDoc warning adjacent to the name. If the log ever gains names or message bodies, the encryption question reopens for real.

### m-13 — PTT `durationMs` has no range in the rules (negative / huge accepted)

- **Severity:** MINOR · **Tracks:** Firebase m1, Testing MINOR-6 (bullet 1) (both MINOR)
- **Files:** `firestore.rules:108-115`; `functions/clip.js:25`
- **Evidence (VERIFIED):** `durationMs is int` only. `clip.js:25` rejects `durationMs <= 0` for the *push*, but the document itself persists with any int value. A negative or multi-hour `durationMs` is a well-formed clip by the rules. No rules test covers it.
- **Impact:** low; the first rules hole in this list with a remotely observable effect (a bogus clip duration reaching the player UI). (Client caps at 15 s; rules don't.)

### m-14 — Chat receipts have no type check and can be retracted

- **Severity:** MINOR · **Tracks:** Firebase m2
- **Files:** `firestore.rules:155-162`
- **Evidence (VERIFIED):** the update rule pins `from`/`body`/`createdAt` and requires `affectedKeys().hasOnly(['deliveredAt', 'readAt'])`, but never checks `deliveredAt`/`readAt is timestamp`. A member can stamp a receipt with a string, a far-future/past timestamp, or *delete* a receipt field (deletion is an affected key too, and it is in the allowlist).
- **Impact:** forged receipt times; receipts can be un-set. Low: receipts are display-only.

### m-15 — Calls create/update have no field allowlist and no per-side writer binding on SDP/ICE

- **Severity:** MINOR · **Tracks:** Firebase m3, Testing MINOR-6 (bullet 3 — ICE array size) (both MINOR)
- **Files:** `firestore.rules:47-51, 62-91`
- **Evidence (VERIFIED):** unlike `ptt`/`chat`/`photos`/`consents`, the room doc rules never call `hasOnly`. `offer`, `answer`, `callerCandidates`, `calleeCandidates`, `updatedAt`, `renegotiating` are unvalidated in type and size; either member may overwrite either side's SDP/ICE at any time within a generation (the client writes its own side by convention — `SignalingClient.kt:247-255` `addIceCandidate(..., byCaller)` — but the rules do not enforce it). Testing track adds: the rules put **no bound on ICE candidate array size** — a member can grow `callerCandidates`/`calleeCandidates` by repeated `arrayUnion`; total size is capped only by the 1 MB document limit, and the reader maps the whole array.
- **Impact:** bounded. Each side consumes the *other's* SDP, so a compromised/modified member client can forge the SDP/ICE the peer's client consumes — attacker-chosen ICE candidates and DTLS fingerprint — redirecting the peer's media. That requires an already-compromised member device, and the room doc is capped at 1 MB by Firestore itself, so this is defence-in-depth, not an open hole. The rules comments themselves invoke the "modified build" threat model for chat (`firestore.rules:122-126`), so the asymmetry is worth noting. Related to m-09 (client side) but a distinct rules-side defect.

### m-16 — Pairings: no field allowlist, nonce is any string, expiry bound is per-write so a handshake can live forever

- **Severity:** MINOR · **Tracks:** Firebase m4, Testing MINOR-6 (bullet 2) (both MINOR)
- **Files:** `firestore.rules:381-390`
- **Evidence (VERIFIED):** create/update require `peerUid is string`, `sessionNonce is string`, `expiresAt` in `(now, now+25m)` — but no `hasOnly` (extra fields free), no nonce length/format (a 1-character nonce is legal; the tests use `"aaaaaaaa:bbbbbbbb"`), and no check that `peerUid` or the nonce is stable across updates. Each *write* is bounded to +25m, but the owner can re-write forever, so the 25-minute bound limits one write, not the handshake lifetime.
- **Impact:** a stale handshake nonce can be kept live indefinitely by its owner; the "secret half of the handshake" is only as strong as the client makes it (nonce generation is client-side; not verified here). Testing track notes extra fields can be stashed on a handshake doc (owner-only write, so self-harm only).

### m-17 — Revocations: pre-revocation and cross-revocation are rules-legal; create ignores existing revocations

- **Severity:** MINOR · **Tracks:** Firebase m5
- **Files:** `firestore.rules:340-351`
- **Evidence (VERIFIED):** `revokesGrantSeq is int && >= 0` with no upper bound — a member can pre-revoke seq 9999 before any such grant exists. `revocationOk` requires only `grantorUid == auth.uid != granteeUid`, so the child *can* revoke the parent's grant (`granteeUid=DAD, grantorUid=KID` passes). And a grant `create` is never checked against the revocation log (rules cannot `get()` other docs) — the kill switch holds only if the client consults revocations (`ConsentGate.forAction`, `ConsentCert.kt:214-220`).
- **Impact:** currently inert in the client — `ConsentStore.kt:250-252` only listens for revocations naming `ownUid`, and the parent short-circuits on `isGrantor` (B-01) — but any future gate that evaluates revocations for the parent's grant would honour a child-authored one. Latent; file it with B-01's trust-root fix. No rules test covers cross-revocation or pre-revocation.

### m-18 — Ring `seq: -1` sentinel bypasses the receiver's freshness check

- **Severity:** MINOR · **Tracks:** Firebase m6, Testing MINOR-10 (both MINOR)
- **Files:** `functions/ring.js:22` (`seq: Number.isInteger(seq) ? seq : -1`); `app/src/main/java/com/calldad/fcm/CallForegroundService.kt:220`
- **Evidence (VERIFIED):** `(seq < 0 || snap.getLong("seq")?.toInt() == seq)` — a ring whose seq was missing/non-integer arrives as `-1` and passes the seq comparison unconditionally. A malformed room write (non-int `seq`) still triggers a push with `seq "-1"`. Unreachable via the rules (create/update require `seq is int`) except through admin writes.
- **Impact:** the room check (`status == "RINGING"`, `calleeUid == ownUid`, `CallForegroundService.kt:217-220`) and the consent check still apply, so this is a staleness hole only: combined with the 1h ring TTL (`functions/index.js:79`), a malformed ring can be accepted without any seq comparison. Returning `null` for a non-int seq would be strictly safer.

### m-19 — `ptt_clip` has no `collapse_key`: a clip flood stacks nudges

- **Severity:** MINOR · **Tracks:** Firebase m7
- **Files:** `functions/index.js:82` (`collapseKey` only for `incoming_call`)
- **Evidence (VERIFIED):** rings collapse per `callId`; clip nudges do not collapse at all, so the M-10 clip flood also stacks one notification per clip on the receiving phone (each gated on consent client-side, `CallMessagingService.kt:152`, and posted low-priority, `CallMessagingService.kt:180-184`).
- **Impact:** notification stacking on the receiving phone during a clip flood.

### m-20 — Rules-test coverage gaps vs the 49/49 claim

- **Severity:** MINOR · **Tracks:** Firebase m9
- **Files:** `tools/rules-test/rules.test.js` (49 tests, lines 47-683)
- **Evidence (VERIFIED by reading):** covered — consent read fix, chunk index bound, round reset, pairing read closure, self-grant denial, append-only revocations, receipt-only chat updates — all genuinely asserted, including the four 2026-10-02 audit gaps (lines 505-683). **Gaps (no test):** M-09 status-transition resurrection/re-ring; M-06 orphan subcollections after room delete; M-11 chunk-bytes-vs-totalBytes; m-13/m-14/m-15/m-16 field/type holes; m-17 cross-/pre-revocation; seq-jump / ring-spam; non-int `seq`/`negotiationRound` types on create/update; `users`-doc field validation; owner list on `/users`. One of the 49 (B-01, line 536) asserts insecure behaviour as a pass. The suite loads the repo file in an emulator (`rules.test.js:29-33`, `fs.readFileSync(... "firestore.rules")`), so it can never catch deployed-vs-tree drift. `tools/rules-test/package.json` uses `^` ranges (`firebase ^10.14.1`, `@firebase/rules-unit-testing ^3.0.4`, `firebase-tools ^13.35.1`) with **no `package-lock.json` in the tree**, so the emulator itself can drift between runs.
- **Impact:** the 49/49 headline is a count, not a coverage verdict; the gaps cluster exactly on the MAJOR findings above. Distinct from M-15 (vacuous assertions in the Kotlin suite) — this is the rules suite's missing cases.

### m-21 — Functions deployment is defaults, not pinned config

- **Severity:** MINOR · **Tracks:** Firebase m10
- **Files:** `firebase.json:1-4`; `functions/index.js:1-11`; `functions/package.json`
- **Evidence (VERIFIED):** `firebase.json` is just `{"firestore": {"rules": "firestore.rules"}, "functions": {"source": "functions"}}` — no region, memory, timeout, `minInstances`, concurrency, or indexes file. `functions/index.js` sets no global options. The claimed `v2 / us-central1 / 256MB / nodejs22` therefore rests on platform defaults, not on code. `nodejs22` *is* pinned (`functions/package.json: "engines": {"node": "22"}`), and the lockfile pins `firebase-functions 7.4.0` / `firebase-admin 14.5.0` exactly (verified in `functions/package-lock.json`). No `minInstances` means the first ring of the day pays a cold start. No scheduled cleanup/TTL exists for `ptt`/`chat`/`photos`/`revocations` (feeds M-06).
- **Impact:** deployed functions behaviour (region, memory, retry, cold start) is assumed from defaults, not declared; whether the *deployed* functions match the defaults is untested here (see B-05).

### m-22 — No App Check; the whole model rests on anonymous-UID unforgeability

- **Severity:** MINOR · **Tracks:** Firebase m11
- **Files:** whole tree (code search for `AppCheck`: 0 hits); `firestore.rules:20-28` (`members()` = `callId.split('_')`)
- **Evidence (VERIFIED):** no `allow read, write: if true` anywhere in the rules (verified by full read of all 400 lines). Auth is anonymous Firebase Auth; a room id is two UIDs joined with `_`, and membership is proved by authenticating *as* one of those UIDs. Anonymous UIDs are server-minted and unguessable, so room-ID guessing alone does not grant access — an attacker who learns a UID still cannot authenticate as it without a credential. That is the correct reading, but it means there is exactly one layer: no App Check, no second factor, no allowlist beyond the pair. `members().size() == 2` also silently assumes UIDs contain no `_` (true for server-minted anonymous UIDs, which are alphanumeric — **assumed**, not verified in this tree; custom UIDs could contain `_`).
- **Impact:** one layer of defence; App Check absence is a documented gap, not an open hole.

### m-23 — Two small client/rules mismatches, both fail-closed

- **Severity:** MINOR · **Tracks:** Firebase m12
- **Files:** `app/src/main/java/com/calldad/consent/ConsentStore.kt:285,331-338` vs `firestore.rules:349-350`
- **Evidence (VERIFIED):** `grant()` client-side permits `granteeUid == ownUid` (line 285) though the rules deny a self-grant — a dead path that can only produce a denial. `revoke()` requires `throughGrantSeq >= 1` (lines 331-338, with a comment explaining why) while the rules allow `revokesGrantSeq == 0` — a seq-0 revocation is a permanent, inert document.
- **Impact:** both fail closed; noted for completeness.

### m-24 — `synthetic-only` sentinel exempts a file from *all* secret/serial checks

- **Severity:** MINOR · **Tracks:** Testing MINOR-1
- **Files:** `tools/verify_project.py:203` (`if m and SYNTHETIC_SENTINEL not in text`)
- **Evidence (VERIFIED):** the exemption is file-wide, not per-match: any file containing `synthetic-only` anywhere skips every banned pattern (API keys, private keys, 14+-digit serials, `adb-…` serials). Nine files in the tree carry the sentinel, including `AGENTS.md`, `RULES.md`, `SESSION_HANDOFF.md`, `blueprints/CHECKLIST.md` — prose docs, not fixtures.
- **Impact:** a real serial pasted into a handoff doc alongside the word "synthetic-only" would pass. Narrow the exemption to fixture paths, or to the matched line, rather than the whole file.

### m-25 — `verify_project.py` no-git fallback scans content of `REQUIRED_FILES` only

- **Severity:** MINOR · **Tracks:** Testing MINOR-2
- **Files:** `tools/verify_project.py:181` (`scan = tracked if tracked is not None else REQUIRED_FILES`)
- **Evidence (VERIFIED):** without git, the banned-name walk covers the disk but the *content* scan (secrets, serials, Genesis headers, control bytes) covers only the ~120 `REQUIRED_FILES` — a new `.kt`/`.py` file added to the tree but not to the manifest is unscanned. (With git present, all tracked files are scanned — the normal path is fine.)
- **Impact:** silent coverage loss in exactly the degraded environment where the gate matters most.

### m-26 — Config-gate negative control is opt-in; gate fails closed on missing network/package

- **Severity:** MINOR · **Tracks:** Testing MINOR-3
- **Files:** `tools/validate_opencode_config.py` (`--self-test` path; `fetch_schema` exit 2; `build_validator` exit 2 if `jsonschema` missing)
- **Evidence (VERIFIED):** the 5-case negative control only runs with `--self-test`; a plain run never proves the checker can go red. Schema is fetched live from `https://opencode.ai/config.json` with no committed cache, so an offline run exits 2 (fail-closed — correct direction, but the gate cannot run).
- **Impact:** vacuity is proven only when someone remembers the flag; combine with M-17 (not wired in at all).

### m-27 — Consent signature deferred (`signedBy` always null); trust rests on rules + auth

- **Severity:** MINOR · **Tracks:** Testing MINOR-5
- **Files:** `app/src/main/java/com/calldad/consent/ConsentCert.kt` (`signedBy` property + KDoc: "ADR-017 decision 1: the signature is deferred… null for every cert the app can currently produce")
- **Evidence (VERIFIED):** the only thing stopping a forged grant is `firestore.rules` `grantorIsThePeer` + Firebase Auth — i.e. the *writer's* authenticated UID, not a cryptographic credential. This is the same trust-root gap as B-01 (cross-grant), recorded as an open ADR-017 decision.
- **Impact:** accepted/documented risk; listed so the two halves of the trust-root gap are not counted twice. Do not count as a second BLOCKER.

### m-28 — `.gitignore` lacks `*.pem` / `*.key`

- **Severity:** MINOR · **Tracks:** Testing MINOR-7
- **Files:** `.gitignore`
- **Evidence (VERIFIED):** covers `.env`, `local.properties`, `keystore.properties`, `*.keystore`, `*.jks`, `google-services.json`, `firebase-service-account*.json`, `RELEASE_*.txt` — good. But `*.pem` and `*.key` are not listed. `gradle.properties` is not ignored, but its content at head holds no secrets (verified: AndroidX/Gradle flags only). `functions/.env` is covered; `.firebaserc` is committed and holds only the project id (`calldad-508d7`, not a secret).
- **Impact:** a stray private key file would not be caught by ignore rules (though `verify_project.py`'s `BEGIN PRIVATE KEY` string ban is a second layer — for tracked *text* files only).

### m-29 — `MainActivity` is exported and trusts custom intent actions from any local app

- **Severity:** MINOR · **Tracks:** Testing MINOR-8
- **Files:** `app/src/main/AndroidManifest.xml:43-44` (`android:exported="true"`, launcher); `app/src/main/java/com/calldad/MainActivity.kt:186-200` (`consumeIncomingIntent`: `ACTION_INCOMING_CALL` / `ACTION_RING_FALLBACK` increment `incomingCallRequest`)
- **Evidence (VERIFIED):** any installed app can send an explicit intent with those actions to the exported activity and drive the ring screen, with no authentication. No call is established (the ViewModel validates the room), so this is UI spoof/confusion on a child's phone, not call hijack. No `startActivity` calls exist anywhere in `app/src/main` (verified) — the "no route out of the sandbox" claim holds otherwise.
- **Impact:** low; consider an intent-extra token or checking the sender, or at least a comment recording the acceptance.

### m-30 — Private TURN credentials compiled into the APK via `BuildConfig`

- **Severity:** MINOR · **Tracks:** Testing MINOR-11
- **Files:** `app/build.gradle.kts` (`TURN_URLS`/`TURN_USER`/`TURN_PASS` → `buildConfigField`); `app/src/main/java/com/calldad/webrtc/WebRtcConfig.kt:55-67`
- **Evidence (VERIFIED):** operator-provisioned private relay credentials travel `local.properties` → `BuildConfig` → APK, where they are extractable. `local.properties` is gitignored and the KDoc forbids logging them, but nothing in the tree notes the APK-extraction property. Default (empty) builds are STUN-only.
- **Impact:** low; note it in the KDoc alongside the existing "DO NOT log" rule if a private relay is ever provisioned. (Distinct from M-04, which is the shipped *public* relay default.)

### m-31 — `GameScreen` enables DOM storage on the game WebView

- **Severity:** MINOR · **Tracks:** Testing MINOR-12
- **Files:** `app/src/main/java/com/calldad/ui/screens/GameScreen.kt:75` (`domStorageEnabled = true`)
- **Evidence (VERIFIED):** harmless in context (asset-only origin, `WebViewAssetLoader`, non-asset requests 403'd, `allowFileAccess=false`, `allowContentAccess=false`, `MIXED_CONTENT_NEVER_ALLOW`, single-method JS bridge removed on release) — but it widens persistent storage for no stated need.
- **Impact:** negligible; disable it unless the game needs it.

### m-32 — K21 unregistered: an open, never-verified, safety-relevant issue with no registry home

- **Severity:** MINOR · **Tracks:** Artifact F20
- **Files:** `blueprints/CURRENT_STATE.md:64-82` (K1–K20 registry — K21 absent); references at `SESSION_HANDOFF.md:190,246`, `blueprints/CHECKLIST.md:162,246`, `blueprints/CURRENT_STATE.md:221,281,301`, `RULES.md:102`, `LESSONS_LEARNED.md:139`
- **Evidence (VERIFIED):** K21 (keyguard takeover — a ringing call trapping the grown-up on their own lock screen) is referenced in seven places but has **no row** in the `CURRENT_STATE.md` known-issue registry (K1–K20 all present). Fixed in vc10 per the K21 fix (runtime `setShowWhenLocked(false)`), NEVER VERIFIED, open since vc9. See also M-20 (the manifest still opts in).
- **Impact:** registry hygiene with safety relevance; the fix is: add a K21 registry row (renumber nothing — it is K21, not a new number).

### m-33 — D6–D9 orphaned in the archive tail

- **Severity:** MINOR · **Tracks:** Artifact F21
- **Files:** `SESSION_HANDOFF.md:762-768` (below the `## ARCHIVE` banner at `:662`, "Do not act on it"); `SESSION_HANDOFF.md:249` (live "Open decisions" section)
- **Evidence (VERIFIED):** the only record of decisions D6–D9 is `SESSION_HANDOFF.md:762-768`. D7 (ML Kit vs ZXing-only) and D8 (TURN provider) are effectively decided in `RULES.md` §1.7a (K9/K8 CLOSED with operator sign-off 2026-09-30) but were never closed as decisions. D6 (§1.7a ratification) is still genuinely open yet absent from the live "Open decisions" section (`SESSION_HANDOFF.md:249`). D9 (comments law vs ~850 lines of rationale comments in the codebase) is unresolved anywhere live. The file's live "Next actions" also sit below the ARCHIVE banner — a reader following the file top-to-bottom hits superseded instructions last.
- **Impact:** decided items left open train readers to ignore the list; one genuinely open decision (D6) has no live home.

### m-34 — G-C11 exists three times with inconsistent status; G-C9 has no row anywhere

- **Severity:** MINOR · **Tracks:** Artifact F22
- **Files:** `blueprints/CHECKLIST.md` (2026-09-30 row; post-`4a5c555` re-run row); `blueprints/CHECKPOINTS.md` (G-C11 GREEN)
- **Evidence (VERIFIED):** `CHECKLIST.md` 2026-09-30 row (verify PASS, 68 unit, rules 22/22); `CHECKLIST.md` post-`4a5c555` re-run row (44/44) marked SUPERSEDED with a rationale about a *different* row ("that row was recorded against a tree that did not compile"); `CHECKPOINTS.md` G-C11 GREEN (2026-10-01, reconnect fix) with no supersession. Same ID, three statuses. Related: **G-C9 has no row anywhere**; G-C10 exists only in `CHECKLIST.md:169`, never in `CHECKPOINTS.md`.
- **Impact:** gate-registry hygiene; fix is one canonical G-C11 row (CHECKPOINTS G-C11, reconnect fix, GREEN 2026-10-01) with the other two marked superseded-by-reference, and a note that G-C9 was never assigned — do not reuse the number.

### m-35 — `gate.ts` verify branch still uses `r.out || r.err`

- **Severity:** MINOR · **Tracks:** Artifact F27
- **Files:** `.opencode/tools/gate.ts` (verify branch)
- **Evidence (VERIFIED):** the exact pattern `LESSONS_LEARNED.md` documents as the bug that hid Kotlin `e:` diagnostics (fixed with concatenation in the unit/lint branches) survives in the verify branch.
- **Impact:** low — `verify_project.py` writes to stdout — but the banned pattern survives in the file it was excised from. Fix for consistency with the unit/lint branches.

### m-36 — Orphaned Firestore data (recorded, never resolved)

- **Severity:** MINOR · **Tracks:** Artifact F29
- **Files:** `SESSION_HANDOFF.md` (2026-09-20, Phase 11)
- **Evidence (VERIFIED):** "old `ring/dad` doc and per-call rooms orphaned in Firestore (dead data, nobody reads them)". No later entry records cleanup.
- **Impact:** not repo data, but the chain's own orphan record with no closure; the exact "orphan" class K18 was created to kill. Operator console delete + a checklist entry when done.

### m-37 — Auditor fleet-list mismatch (minor)

- **Severity:** MINOR · **Tracks:** Artifact F28
- **Files:** `.opencode/commands/sweep.md`; `.opencode/skills/calldad-conventions/SKILL.md`; `RULES.md` §1.5b; `.opencode/commands/handoff-writer.md`
- **Evidence (VERIFIED):** `sweep.md` fans out 6 auditors, omitting `native-dev` and `comms-porter`; `calldad-conventions/SKILL.md` fleet list omits `comms-porter`; `RULES.md` §1.5b lists 8 auditors. `handoff-writer.md` says "You own the four live state records" then lists five files (counts CHECKLIST+CHECKPOINTS as one bullet — nit).
- **Impact:** harness bookkeeping only; the three fleet lists should agree.

## Documentation drift (merged GitCI + Artifact) — m-38 to m-53

### m-38 — `ConsentEnforcementRegressionTest` "(14 tests)" is stale (27 now)

- **Severity:** MINOR · **Tracks:** GitCI m1, Artifact F8
- **Files:** `LESSONS_LEARNED.md:80`; `blueprints/CHECKLIST.md:229`; `blueprints/CHECKPOINTS.md:63` (G-C12)
- **Evidence (VERIFIED):** 27 `@Test` in the file at head (grew at `79434a7` and `5c446ac`). 14 was true at Contract 11 (2026-10-01). CHECKPOINTS G-C12 is a dated historical row (acceptable as history); LESSONS_LEARNED's "Check" presents it as the current check.
- **Impact:** stale count in the current-check text; update the three rows to 27 with the date the count changed.

### m-39 — `docs/firebase-firestore-plan.md`: phantom "Contracts 10–12" + stale counts + imprecise `negotiationRound` line

- **Severity:** MINOR · **Tracks:** GitCI m2, Firebase m8 (schema part)
- **Files:** `docs/firebase-firestore-plan.md:3,9,13`
- **Evidence (VERIFIED):** `:9`: "they were added by Contracts 10–12. 44 emulator cases pin the deployed set." No Contract 12 exists anywhere in the repo (grep: zero hits; commits/docs go to Contract 11). Emulator suite is 49, not 44 (the count part is folded into M-29). Header `:3`: "stanza set released 2026-10-01" is stale against the 2026-10-04 deploy claim (see B-05/M-24). Also `:13`: "`negotiationRound` is monotonic by rule" is imprecise — it is monotonic **within a generation**, resettable when `seq` advances (CHECKLIST.md, `firestore.rules:57-86`) — and the header lists a closed room field set (`{status, seq, callerUid, calleeUid, offer, answer, callerCandidates, calleeCandidates, renegotiating, negotiationRound, updatedAt}`) that the rules do not enforce (see m-15).
- **Impact:** the plan doc misstates the contract lineage, the deploy date, and the rule semantics in three lines.

### m-40 — Stale line pointer: `blueprints/ARCHITECTURE.md`

- **Severity:** MINOR · **Tracks:** GitCI m3
- **Files:** `blueprints/ARCHITECTURE.md`; `firestore.rules:116,130`
- **Evidence (VERIFIED):** "The collection is `chat` (`ChatClient.kt`, and the only chat match in `firestore.rules:116`)." Line 116 is inside the **PTT clip** stanza (`request.resource.data.audio is bytes`); the chat stanza is at `firestore.rules:130`. (The `chat`-not-`messages` claim itself is VERIFIED.)
- **Impact:** one-line pointer fix.

### m-41 — "74 real keep rules" misreads the file's own line count

- **Severity:** MINOR · **Tracks:** GitCI m4
- **Files:** `blueprints/CURRENT_STATE.md:299`; `app/proguard-rules.pro`; `blueprints/ROADMAP.md:14`
- **Evidence (VERIFIED):** `CURRENT_STATE.md:299`: "`app/proguard-rules.pro` is written but UNTESTED — 74 real keep rules (`org.webrtc.**`, …)". The file has **74 lines total** and **13** `-keep` rules. 74 is the line count, not the keep-rule count. (ROADMAP.md:14's "it is 74 lines" is correct.)
- **Impact:** one-number fix.

### m-42 — `docs/setup-android-studio.md`: phantom "AGP 8.13.2" + stale rules date

- **Severity:** MINOR · **Tracks:** GitCI m5
- **Files:** `docs/setup-android-studio.md:7,12`
- **Evidence (VERIFIED):** `:7`: "`app/build/` was first generated under AGP 8.13.2" — phantom version. AGP is 8.7.2; 8.13 is the **Gradle** version (`gradle/libs.versions.toml:2-3`, VERIFIED). (This is the same "AGP 8.13.2" error the 2026-10-02 doc-truth pass already fixed elsewhere.) `:12`: "`firestore.rules` released 2026-10-01" — stale date vs the 2026-10-04 deploy claim.
- **Impact:** two-line fix; the AGP/Gradle confusion already recurred once.

### m-43 — `docs/kid-safe-ux.md`: "2×2 grid" that does not exist + stale vc carry

- **Severity:** MINOR · **Tracks:** GitCI m6
- **Files:** `docs/kid-safe-ux.md:22,24`
- **Evidence (VERIFIED):** `:22` criterion 3: "Home is a fixed no-scroll 2×2 grid (`HomeScreen.kt`)." The code has **no** `LazyVerticalGrid` — its own KDoc (`HomeScreen.kt:95`): "the grid is built from plain Rows inside a Column" — and there are **six** doors (Call/Messages/Pictures/Walkie Talkie/Play Games/Ask Helper; `CURRENT_STATE.md:38`, `ARCHITECTURE.md:20`), which cannot be a 2×2 grid. `:24` criterion 5: "fixed in source at vc9 and carried by vc10 and vc11" — stale at head (vc12/vc13 carry it). Header bullet: "Auto-reconnect on LAN drop" — stale phrasing; the sheet's own gap note corrects it (ICE-restart, network drop, not LAN-only).
- **Impact:** the UX criteria doc describes a home screen that does not exist in the code.

### m-44 — `blueprints/CALL_DAD_MASTER_BLUEPRINT.md:22` (HISTORICAL file): "Opus voice memo ≤2min"

- **Severity:** MINOR · **Tracks:** GitCI m8
- **Files:** `blueprints/CALL_DAD_MASTER_BLUEPRINT.md:22`
- **Evidence (VERIFIED):** "J4 Text/voice-memo: … Opus voice memo ≤2min." Shipped walkie-talkie is AAC clips (ADR-016), not Opus. The journey describes the superseded donor plan without inline negation.
- **Impact:** borderline (banner covers it); needs one inline negation, not a rewrite.

### m-45 — `blueprints/FCM_WAKEUP_BLUEPRINT.md` §5B proposal never applied

- **Severity:** MINOR · **Tracks:** GitCI m9
- **Files:** `blueprints/FCM_WAKEUP_BLUEPRINT.md` §5B; `app/src/main/AndroidManifest.xml:69`
- **Evidence (VERIFIED):** proposed FGS type change `phoneCall` → `microphone`; `AndroidManifest.xml:69` still reads `foregroundServiceType="phoneCall"`. Dormant proposal in a superseded doc — note only, no live claim affected.
- **Impact:** none live; record the proposal as not-applied or drop it.

### m-46 — "No suite in this repo compiles the app" (9×) is imprecise

- **Severity:** MINOR · **Tracks:** GitCI m10
- **Files:** `RULES.md:124`; `AGENTS.md:59`; `CLAUDE.md:6`; `blueprints/CURRENT_STATE.md:93`; `blueprints/CHECKPOINTS.md:34`; `LESSONS_LEARNED.md:132`; `docs/setup-android-studio.md:11`; `app/README.md`; `SESSION_HANDOFF.md:124`
- **Evidence (VERIFIED in the repo's own words; mechanism ASSUMED — AGP task-graph semantics, no Gradle run on this VM):** the flavored unit-test tasks compile the main source set (`compileParentDebugKotlin` is a dependency of the test compile), so the literal claim overstates. What the incident evidence actually supports is "the **gate tool** once reported green over a failing compile" (twice — `LESSONS_LEARNED.md`). The repo's own `tools/prove_gates_bite.py` demonstrates a gate path that exercises `compileParentDebugKotlin` ("baseline PASS → injected `compileParentDebugKotlin FAILED` → restored PASS"), which contradicts the literal claim.
- **Impact:** the operational guidance ("don't trust green without a build") is sound; the stated reason is wrong and could misdirect someone into discounting compile evidence the test tasks do provide.

### m-47 — `SPEC_SHEET.json` stack.wakeup cites "(ADR-016)" — wrong ADR

- **Severity:** MINOR · **Tracks:** Artifact F19 (wakeup-citation sub-claim; the other three F19 sub-claims are folded into M-23/M-24/M-29)
- **Files:** `SPEC_SHEET.json` (stack.wakeup)
- **Evidence (VERIFIED):** ADR-016 is the PTT voice-clips decision (`blueprints/decisions/ADR-016-ptt-voice-clips.md`); wakeup is ADR-007/ADR-013/ADR-015. Wrong citation in the machine-truth file. (The pairing note's "ADR-009 ... does not mention ML Kit" checks out — ADR-009 has no ML Kit mention.)
- **Impact:** one-citation fix in the machine-truth file.

### m-48 — `blueprints/CHECKPOINTS.md:30` — "`DocTruthRegressionTest` (9 tests…) took the suite from 520 to 538" is stale

- **Severity:** MINOR · **Tracks:** Artifact F9
- **Files:** `blueprints/CHECKPOINTS.md:30`
- **Evidence (VERIFIED):** the file has **11** `@Test` at head. (520→538 is +18 = +9/flavor, so the sentence was arithmetically consistent at landing; it is stale now that the file has 11.)
- **Impact:** one-number fix with the date the count changed.

### m-49 — `.opencode/agents/firestore-rules-auditor.md`: stale case count + instruction to audit deliberately-absent features

- **Severity:** MINOR · **Tracks:** Artifact F24
- **Files:** `.opencode/agents/firestore-rules-auditor.md:21,41`
- **Evidence (VERIFIED):** `:21` — "the stanzas added after the 2026-10-01 deploy, which carry **21 of the 44** emulator cases" — emulator is 49 cases at head. `:41` — "heartbeat/stale-takeover windows must be server-enforced" — ADR-015 removed heartbeat and takeover. The auditor is told to audit deliberately-absent features; `DocTruthRegressionTest.noAgentPromptAuditsDeliberatelyAbsentFeatures` bans only the exact strings "heartbeat, takeover" / "takeover guards" / "heartbeat/takeover" — "heartbeat/stale-takeover windows" slips past the pin.
- **Impact:** an agent prompt that misdirects its own auditor; fix the count and drop the heartbeat line, and add the "heartbeat/stale-takeover windows" string to the DocTruth banned list.

### m-50 — ROADMAP Phase 5 open item is stale-open

- **Severity:** MINOR · **Tracks:** Artifact F30
- **Files:** `blueprints/ROADMAP.md` (Phase 5)
- **Evidence (VERIFIED):** "Anonymous sign-in enablement not separately confirmed in console". Device evidence since recorded ("Anonymous auth: signed in" on both phones, `SESSION_HANDOFF.md` 2026-09-20 blocks) effectively confirms it; the item was never closed.
- **Impact:** close the item with a pointer to the device evidence.

### m-51 — `SPEC_SHEET.md` §7 acceptance still demands LAN behavior, never negated

- **Severity:** MINOR · **Tracks:** Artifact F32
- **Files:** `SPEC_SHEET.md` §7
- **Evidence (VERIFIED):** §7 acceptance still demands LAN behavior ("Dad rings on LAN in <3s", "Remote ... via rendezvous relay"). Covered by the HISTORICAL banner, but unlike §2/§5 (negated inline) §7 was never negated — it reads as live acceptance criteria for behavior RULES §1.7a says is not implemented.
- **Impact:** borderline; needs one inline negation, not a rewrite.

### m-52 — `LESSONS_LEARNED.md` Part 2 (Doze): "20-minute stale threshold" that does not exist

- **Severity:** MINOR · **Tracks:** Artifact F33
- **Files:** `LESSONS_LEARNED.md` (Part 2, Doze)
- **Evidence (VERIFIED):** "The 20-minute stale threshold gives a 2.2x margin against the 9-minute cadence". No 20-minute stale threshold exists in the tree (grep `stale` across `app/src/main`, `functions/`, `firestore.rules` finds only unrelated uses). Dead reference to the removed heartbeat design, in the section that claims "nothing here implies we erred".
- **Impact:** a dead reference in the lessons file; delete or annotate it.

### m-53 — `SESSION_HANDOFF.md:25` section header date is stale

- **Severity:** MINOR · **Tracks:** Artifact F35
- **Files:** `SESSION_HANDOFF.md:25`
- **Evidence (VERIFIED):** section header "Where we are (**2026-10-01**, v0.1 feature completion)" — body describes the 2026-10-04 deploy. Stale section date on the file every session reads first.
- **Impact:** one-date fix (2026-10-04).

---

## Explicitly NOT drift (verified as consistent dated history)

Per GitCI track (VERIFIED): historical log sections in `SESSION_HANDOFF.md` (2026-09-19 → 2026-09-30 blocks), dated `CHECKLIST.md` rows (vc5/vc6/vc7/vc10/vc11 flashes, G-C10/G-C11/G-C14 counts), `CHECKPOINTS.md` G-ALL (538/269 at `313e566`) and G-C14 (520/260, 44/44 at `4a5c555`), and `LESSONS_LEARNED.md:63` "emulator-proven at 44/44" (true when written, 2026-10-02). These are dated records of what was true then; the drift is only where undated or current-state text carries the old numbers forward (M-25, M-29, m-38).

---

## Verified-good (spot-checked in code, not just claimed in comments)

Consolidated across tracks; each item names the track that verified it.

- **Name mapping regression is fixed at this head.** `name_of_grown_up` = "Dad", `name_of_child` = "Your kid" (strings.xml:21-22); all five naming sites use the single uniform mapping `blue → name_of_child, else → name_of_grown_up` (CallViewModel.kt:1242-1254, AppNavigation.kt:271-274, ChatScreen.kt:88-89, PttScreen.kt:110-111, GameScreen.kt:88-92 role mapping). Caveat (ASSUMED): the mapping keys off *build flavor*, not pair role — installing the wrong flavor on a phone inverts the names, and nothing in pairing verifies flavor↔role. (Android)
- **In-app consent wiring is thorough.** `startCall`/`answerCall`/`onReRing` re-check CALL (CallViewModel.kt:313, 432, 418); revocation mid-ring/mid-call ends the call and publishes ENDED (CallViewModel.kt:249-261, 680-684); PTT gates press *and* upload *and* playback (PttViewModel.kt:102-118, VoiceClipPttEngine.kt:154, 255, 404); chat/photo listeners are gated, not just their screens (ChatClient.kt:109-118, PhotoClient.kt:189-207); Helper gates VOICE at the tap (HelperViewModel.kt:156-167). Exceptions: Helper (M-03) and the FGS (one-shot by design). (Android; Testing concurs: fail-closed everywhere checked — absence denies, revocation append-only seq ranges, grants `delete: if false`, self-grants impossible by rule.)
- **FGS silent-promotion design is correct.** Promotion uses the `IMPORTANCE_MIN`, `VISIBILITY_SECRET`, silent `ring_pending_consent_v1` channel (CallDadApplication.kt:124-139; CallForegroundService.kt:79-96) and only re-posts loud after consent + server liveness. The hole is the *failure* branch (B-03), not the design. (Android)
- **PTT honesty rules hold.** Upload awaited before "SENT!" (VoiceClipPttEngine.kt:261-282); delete only on playback completion (L409-421); send-side re-gate covers the press-then-revoke race (L248-260). (Android)
- **Photo transfer integrity holds.** Chunks-first/manifest-last, SHA-256 over reassembled bytes, unverified bytes never rendered (PhotoClient.kt:340-404, PhotoTransfer.kt:87-114); chunk index bounded by rules (firestore.rules:211-223); no save-to-gallery/share/ACTION_VIEW anywhere (PhotoScreen.kt:63-65). (Android; Testing concurs.)
- **Game data-channel input is validated at the boundary.** `receiveRemoteGameState` JSON-parses defensively and `applyRemoteState`/`applyCalleeMove` validate board shape, turn and ranges before touching state (game.html:371-397, 469-490). WebView is local-assets-only with a 403 for everything else, `allowFileAccess=false`, `MIXED_CONTENT_NEVER_ALLOW` (GameScreen.kt:121-144); JS bridge is a single send-only method (GameWebRtcBridge.kt:23-30). (Android; Testing concurs: CSP `default-src 'none'`, no `eval`/`fetch`/`WebSocket`/`postMessage`; data channel capped at 1 KB both directions.)
- **Chat content rules hold.** 500-char cap, control-char rejection, link-shape rejection (ChatText.kt:91-101); rules enforce size/fields/server timestamp (firestore.rules:130-164); receipts can only move forward (ChatClient.kt:178-207). (Android; Testing concurs: no `ClickableText`/`LinkAnnotation`/`autoLink`, pinned by `ChatKidSafetyTest.kt:67-89`; no `startActivity`/`ACTION_VIEW` in `app/src/main`.)
- **Logging hygiene holds.** No raw `Log.*` outside `WebRtcLog` in main (grep: zero hits); `WebRtcLog` forbids SDP/ICE/IP/UID logging by design (WebRtcLog.kt:105-120); no FCM token, TURN credential or UID is logged; no hardcoded secrets found in main sources (only the documented public OpenRelay credentials, M-04, and empty-default BuildConfig secrets from gitignored `local.properties`). (Android; Testing concurs: exactly one logging call site in `app/src/main` — `WebRtcLog.transition()`; FCM token never logged; function logs carry type/code only.)
- **Backup/exfiltration posture holds.** `allowBackup=false` (AndroidManifest.xml:30) *and* `backup_rules.xml` / `data_extraction_rules.xml` exclude `datastore/`, all `sharedpref`, all `database` — defence in depth, both files verified. No `READ_MEDIA_IMAGES` (system picker only, MainActivity.kt:62-66); no `ACTION_VIEW`/share intent; Helper refuses the network recognizer and refuses the mic entirely below API 31 (HelperViewModel.kt:129-151). (Android; Testing concurs.)
- **Signalling generation discipline holds.** Seq-guarded teardown everywhere (`finishCall`/`finishCallDetached` transactions, SignalingClient.kt:191-240), negotiation-round reset per generation (:60), stale-answer delete on renegotiation (:132-146), glare auto-answer (CallViewModel.kt:697-699). (Android)
- **Firestore rules spot-checks that hold.** Consent read fix (`allow read: if isMember()`, firestore.rules:297 + tests rules.test.js:566-594); chunk count bound `index < 32` (rules:223 + tests :596-632); round reset (rules:80-86 + tests :634-673 — the *clause* is correct even though its comment's mechanism is wrong, M-13); pairing read closure (rules:375-377 + tests :187-203); FCM validation on receipt (room-id match, consent, live RINGING + callee + seq); clip nudge consent-gated (CallMessagingService.kt:152); no PII in function logs; push hygiene (data-only payloads, no broadcast topic, per-type TTL, `collapse_key` on rings, stale-token deletion limited to the two permanent codes). No `allow read, write: if true` anywhere in the rules (verified by full 400-line read). (Firebase)
- **Functions unit tests count reconciles.** 6 ring + 7 clip = 13 tests (`functions/ring.test.js`, `functions/clip.test.js`), matching the head commit's "functions 13/13" claim. Gaps: no test for the `seq → -1` fallback, no test that `clipTarget` ignores a clip with no `audio`, no test for a 3-segment room id in `clipTarget`. (Firebase)
- **Pairing is sound.** Nonce is `UUID.randomUUID()` (PairingViewModel.kt:79); QR payload validated (PairingPayload.kt:31,47-48, nonce regex `^[A-Za-z0-9-]{8,64}$`); mutual handshake requires the peer's doc to name us with the same derived session nonce (PairingViewModel.kt:147-153); `pairings` rules closed to owner + named peer, 25-min expiry, live handshakes undeletable. (Testing)
- **No secrets in tree (modulo B-04).** `search_code` `AIza` → only `verify_project.py:115` (the ban string). `api_key` → 0 hits. `password=` → templates + ban + docs only. Templates verified empty by byte-length check (`local.properties.template:18-20` all end `=`, no value). No `google-services.json`, `local.properties`, `keystore.properties`, `.env` in the tree. (Testing; method note: `search_code` for `BEGIN PRIVATE KEY` returned 4 files including `CallViewModel.kt`, `HelperViewModel.kt`, `IceRestartTest.kt` — direct blob reads at `c9fa31d` contain **zero** occurrences in those three files; the only occurrence is the ban literal in `tools/verify_project.py:115`. Treat the search-index hits as false positives.)
- **Counts verified from the tree.** Unit 290 `@Test`/flavor (580 both), 28 classes; functions 13/13; rules emulator 49/49; verify "10 dirs + 102 files" (`REQUIRED_DIRS`=10, `REQUIRED_FILES`=102, all present); versionCode 13 / 0.3.3; toolchain pins (AGP 8.7.2 / Kotlin 2.0.21 / Gradle 8.13 / minSdk 26 / compileSdk 35 / Firebase BOM 34.19.0 / stream-webrtc 1.3.10 / CameraX 1.4.2 / ML Kit 18.3.1 / ZXing 3.5.3 / DataStore 1.1.1). Tree contains all six 2026-10-04 deploy fixes. `main-npzo0d` is a pure ancestor snapshot (28 behind / 0 ahead) — safe to delete. (GitCI; Artifact concurs on all counts, and additionally: all 11 referenced short SHAs resolve to real commits; the six 2026-09-22 "line-ending noise" files are pure LF at head; ADR-001–018 all present; BP-01–05 all present; K1–K20 registered.)
- **Helper mic posture.** On-device recognizer only, network fallback removed, API-31 gate, consent scope `VOICE` (pinned by `ConsentEnforcementRegressionTest.kt:432-470`). (Testing)

---

## Untested (could not be established from code alone — do not cite as verified)

- **Deployed == tree.** Whether the deployed rules/functions in `calldad-508d7` equal this tree (B-05). Needs `firebase functions:list` + deployed-rules read from the laptop/operator. Includes: functions region/memory/timeout/retry as deployed (no config in code); whether anonymous auth is the only sign-in method enabled; whether App Check is enforced console-side.
- **Kill switch ever witnessed on a device.** No version of this app has ever demonstrably enforced a kill switch; vc11/vc12 enforcement is installed but still unwitnessed (all docs agree). The wider witness gap: no `SPEC_SHEET` §2 feature has been exercised on hardware on any build after vc7; the only proven E2E call is vc7 (2026-09-30).
- **Test pass/fail.** Counts verified (580/290, 13/13, 49/49), pass status UNTESTED — no unit, lint, functions, or rules-emulator run was performed in any track (no SDK/emulator here). Specifically: "lint 0 errors" both flavors, "0 Kotlin warnings", functions 13/13 pass, rules 49/49 pass.
- **Assemble at head.** "Clean assemble 77/77 tasks, 0 from cache" traces to the vc11 build of 2026-10-02; no vc12/vc13 assemble evidence exists (B-06).
- **API 30 child tablet (Q8K) vs `phoneCall` FGS type.** Manifest declares `FOREGROUND_SERVICE_PHONE_CALL` (AndroidManifest.xml:20); the service promotes with `FOREGROUND_SERVICE_TYPE_PHONE_CALL` guarded only on API ≥ Q (CallForegroundService.kt:96-97). The `phoneCall` type was introduced in API 34; whether `ServiceCompat.startForeground` degrades cleanly or throws on SDK 30 (→ B-03's fallback branch) is UNTESTED. This is the most likely real-world trigger for B-03.
- **Dependency vulnerabilities.** No lockfile audit was performed; versions are pinned (AGP 8.7.2, Kotlin 2.0.21, Firebase BOM 34.19.0, stream-webrtc 1.3.10, CameraX 1.4.2, ML Kit 18.3.1 — libs.versions.toml) but currency/CVE status was not checked.
- **FCM downgrade behaviour.** The "high-priority downgraded to normal" path (CallMessagingService.kt:59-77) relies on exception handlers rather than a priority read, by documented design; actual downgrade frequency on the Moto G / Q8K is unmeasured.
- **Child device availability.** Q8K was on loan, "gone after 2026-10-10" — ~8 weeks past at audit date; no tree update records its return or continued availability. The entire vc13-child / re-pair / kill-switch witness plan depends on it.
- **GitCI m11 items (moved here, not counted as findings):** "77/77 tasks", "0 warnings", "lint 0 errors", deploy details ("rules released", "functions v2/us-central1/256MB/nodejs22", "`firebase functions:list` confirmed") — all live-console or run-output claims, unverifiable from the tree.

---

## Artifact-chain verdict: DIRTY

**Verdict: DIRTY.** Full detail: `~/workspace/call-dad/audit/track-artifact-chain.md` (35 findings F1–F35: 6 collisions, 7 orphans, 18 stale claims, 4 false harness assumptions).

Summary: the chain is not broken in the sense of a missing file or a failed gate pin — the load-bearing counts (290/580 unit, 13/13 functions, 49/49 rules, 10 dirs + 102 files, versionCode 13) all check out against the tree. It is dirty in the sense the addendum asked about: **the harness contradicts itself on deploy authority, the device fleet it describes no longer exists in that form, and ~35 stale claims sit in files the chain itself calls current.** The single most load-bearing defect is not a stale number: a real device serial is committed in `docs/q8k-tablet-reference.md`, and the gate that is supposed to catch serials is blind to its shape (B-04).

Chain inventory (VERIFIED): no INT/EVD/WO/VER scheme exists in this repo; its chain runs on seven ID families — K-issues K1–K21 (K21 unregistered, m-32); ADR-001–ADR-018 (all present, all references resolve); BP-01–BP-05 (all present); G gates G0–G5, G-BUILD (vc11 — vc13 assemble unrecorded, B-06), G-ALL, G-AUDIT (numbers disputed, M-25), G-NAMES, G-C8, G-C10–G-C14 (G-C9 never assigned; G-C11 three rows, m-34); D1–D9 (D6–D9 orphaned, m-33); vc1–vc13 (source vc13/0.3.3); Contracts 7–11 (no Contract 12). All 11 referenced short SHAs resolve. No `REPO_STATE.md` exists on main.

Harness-state assumptions now false (Artifact §(e)): (1) the fleet the harness describes does not exist anymore (M-23); (2) the Q8K is gone — loan ended 2026-10-10, no return recorded, witness matrix blocked pending Glenn's call; (3) deploy authority unresolved — the lane both permits and forbids the same command (M-16); (4) "permission sets are read at session start" is dead but still taught (M-22); (5) the gate tool's blind spots are fixed in code but the *pins* are narrower than the claims (M-16, m-49); (6) two gates exist that no gate runs — `validate_opencode_config.py` and `check_control_bytes.py` (M-17, M-21); (7) "No build for this pass" vs a vc13 build that happened but has no checkpoint row (B-06).

---

## Cheat sheets (context only — not re-audited)

**16 placeable masterbooks, 6 genuine gaps** (Firebase Firestore, Firebase Functions, Firebase Auth, FCM/push notifications, WebRTC calling, child-safety/kid-UX handbooks — none exist in Drive). `docs/handbooks/` does not exist yet; all 16 placeable books are new. Full sweep: `~/workspace/call-dad/cheatsheets/cheatsheets-sweep.md` (52 Drive sets inventoried; GGUF/LLM set verified not-applicable — no GGUF path in this repo).

---

## What remains

### VM-doable (code/doc fixes; need a merge vehicle — see B-06)

- **Immediate hygiene:** remove the narrow deploy allow (`opencode.json:38`) + tick `CHECKLIST.md:196` + widen the `DocTruthRegressionTest` pin to ban any non-`deny` deploy rule; redact the Q8K serial from `docs/q8k-tablet-reference.md:26` + widen `verify_project.py` serial patterns to alphanumeric shapes; retract the session-start claim in the two missed places (`SESSION_HANDOFF.md:242`, `CHECKLIST.md:239`).
- **Gate hardening:** wire `validate_opencode_config.py --self-test` into the gate (or delete it); dedupe `check_control_bytes.py` into `verify_project.py` (or delete it); fix `gate.ts` verify branch (`r.out || r.err` → concatenation); make gate verdicts parse counts; extend `prove_gates_bite.py` to lint/functions/rules/config + the `gate.ts` wrapper; guard the ~50 vacuous `substringAfter` slices (`missingDelimiterValue` / `require(start >= 0)`); narrow the `synthetic-only` exemption; fix the no-git scan fallback.
- **Consent/kill-switch code:** FGS fallback gating (B-03) or delete the branch; Helper consent in `init` + `ConsentStore.stop()` (M-03); persist ParentGate strikes + cooldown (M-07); add a ParentGate-guarded "Forget pairing" action (M-05); recursive room delete (M-06); apply `isFreshRing` on the FGS path (M-01); offline fail-closed window for scopes (M-02); overlap wakeup waits (M-08); delete dead `postHeadsUpFallback` (m-01); drop the wasted authored-certs query (m-03); per-event PTT gate + bounded queue (m-04).
- **Server-side (rules/functions):** status-transition matrix (M-09); push rate limits (M-10); chunk-bytes-vs-manifest rule (M-11); `users/{uid}` field allowlist (M-14); calls `hasOnly` + per-side writer binding (m-15); pairings `hasOnly` + nonce format (m-16); receipt type checks (m-14); `durationMs` range (m-13); `seq: -1` → null (m-18); `collapse_key` for clips (m-19); retry bound / dead-letter for `pushToCallee` (M-12); fix the inverted `set()` comments (M-13); pin functions config (region/memory/timeout/minInstances) in code (m-21).
- **Doc-truth pass:** the whole M-22–M-30 / m-38–m-53 drift cluster is mechanical once the deploy question (B-05) is settled — fleet lines, G-AUDIT numbers, 44/44 counts, §2-hardware wording, privacy claims, K21 registry row, D6–D9 disposition, G-C11 canonicalisation.
- **Handbooks:** place the 16 verified masterbooks under `docs/handbooks/` (no handbooks dir exists yet).

### Laptop / device / browser / Glenn-decision (cannot be done from this VM)

- **CI (Glenn's browser/laptop):** the token cannot touch `.github/workflows/*`. Either spec the workflow for Glenn's laptop/browser or record explicitly that this repo merges without CI green (standing-rule exception). Do not leave it implicit. Until it lands, no merge can satisfy the standing rule (B-06).
- **Deployed backend (laptop/operator):** verify live (`firebase functions:list`, deployed-rules read) — the repo's prose proof is contradictory (B-05). Includes region/memory/retry as deployed and whether App Check / anonymous-only auth hold console-side.
- **Trust root (Glenn's decision, ADR-017):** B-01 cannot be closed in the rules at all without a pairing-time trust root (role in the QR payload or a signed credential); a writable role field would be the same bug wearing a hat. The consent signature (m-27) is the same decision. The private TURN relay (M-04) is likewise a re-confirmation decision (K8).
- **Child device (Glenn's call):** Q8K loan ended 2026-10-10; availability unknown. Options: confirm it is back / a replacement exists (unblocks vc13-child install + re-pair + witness matrix); or the witness matrix waits for the daughter's real tablet at home; or a replacement 32-bit/SDK-30-class tablet (the Q8K was the only sub-API-31 device, and K12/K21 on API 30 is otherwise untestable). Do not let the handoff keep saying "replug the tablet" as if it were on the bench.
- **Device legs (operator + devices):** re-pair Moto + Q8K (or replacement); install vc13 child APK; witness the kill switch end-to-end on device (never witnessed on any build); witness every §2 feature on any build after vc7; K12 screen-off PTT; K21 keyguard; K17 fresh pairing; K11 remainder; ICE restart recovery; a real photo; chat surviving restart. A reset must not launder these into "done" — they are the work.
- **Serial history (Glenn's explicit order if chosen):** history rewrite for the committed serial violates RULES §1.4's no-rebase-public-history rule; redact-in-place is the recommended default (B-04).
- **Branch cleanup (operator write):** delete `main-npzo0d` (`5bef86b`, 28 behind / 0 ahead, pure ancestor).
- **Orphaned Firestore data (operator console):** delete the `ring/dad` doc + per-call rooms (m-36) and record it in the checklist.

---

*Synthesis method note: no local git was used; no PRs were created and no repo files were modified. Where tracks disagreed, the disagreement is recorded above and the higher severity was kept (B-02, M-14, M-29, plus the G-AUDIT count dispute in M-25). The artifact track's F-numbering has gaps (F4, F18, F34 absent; F11 referenced but never defined) — all 30 defined F-findings are accounted for in the canonical list above.*
