# Call-Dad round-2 spec-only items (2026-12-08)

Six MAJOR findings from the 2026-12-07 adversarial audit that round 2 did NOT
fix in code, because each one needs a device, a server-side design, or Glenn's
decision before code is the right move. Each section states the finding, why it
is spec-only, the recommended fix design, and the acceptance criteria that
would close it. Nothing in this file changes behaviour; it is the work order
for the next round that can do these.

Source audit: `~/workspace/your_files/call-dad-adversarial-audit-2026-12-07.md`
(all file:line refs below are at head `c9fa31d` unless noted). Round-2 code PRs
are #40–#55; the M-22–M-30 doc leftovers are PR #56.

---

## M-02 — Revocation is not enforced while offline

**Finding.** All three consent listeners drop cached snapshots without touching
state (`ConsentStore.kt:219, 242, 261`: `if (snap.metadata.isFromCache)
return@addSnapshotListener`). The one-shot `decisionNow` (used only by the
FGS/fallback paths) correctly denies on cache (`:487-488`), but the long-lived
`scopes`/`decision` flows that gate every in-app feature simply keep their
last server value. Nothing in `recompute` re-checks revocation against a
clock, and grant expiry is the only time-based denial — a 30-day grant
(`DEFAULT_VALIDITY_MS`, `ConsentStore.kt:557`) stays live for up to 30 days
offline.

**Impact.** A child whose phone is offline (airplane mode, Wi-Fi off) when the
parent revokes keeps calling, walkie-talkieing, chatting and photo-sharing
until the phone next reaches Firestore. Revocation is a network event, not a
local one.

**Why spec-only.** The fix is a product decision disguised as a code change:
how long may a child keep a grant with no server contact? Too short and a
dead zone bricks the app; too long and revocation is fiction offline. That
number is Glenn's call, and the behaviour can only be proven on a device that
is actually offline — no VM run can show it.

**Recommended design.**
1. Persist the last-seen revocation/grant state (highest revocation seq per
   scope + the server timestamp it was observed at) in DataStore at every
   `recompute`.
2. Give the `scopes`/`decision` flows a bounded offline window (proposed:
   24 h since the last successful server snapshot; Glenn to confirm): past
   the window, all scopes read denied until Firestore is reachable again.
   The FGS/fallback paths already deny on cache — extend that shape, do not
   invent a second one.
3. On reconnect, the first server snapshot re-grants only what the server
   still grants; a revocation observed while offline must win over a grant
   cached before it (seq comparison, never timestamp comparison).

**Acceptance criteria.**
- Airplane-mode device test: revoke on the parent, wait out the window, the
  child cannot call / PTT / chat / photo-share; re-grant + reconnect restores
  them.
- No regression: a phone offline for less than the window keeps working.
- A unit test pins the window boundary (frozen clock, synthetic snapshot
  ages) — the device test proves the behaviour, the unit test pins the
  number.

**Decision owed (Glenn):** the offline window length. Proposed 24 h.

---

## M-04 — Shipped default routes real child video through a public TURN relay with published credentials

**Finding.** `WebRtcConfig.kt:89-93`:
`DEFAULT_TURN = "turn:openrelay.metered.ca:80,turn:openrelay.metered.ca:443,turn:openrelay.metered.ca:443?transport=tcp"`,
user/pass `openrelayproject` / `openrelayproject`. The file's own KDoc
(`:35-42`) states the trade plainly: *"a third party sits in the media
path… it is NOT acceptable for anything involving real child media over an
untrusted network, and the credential is long-lived and extractable from the
APK."* `buildRtcConfig` (`WebRTCClient.kt:377-384`) sets
`iceTransportsType = ALL` (host + srflx + relay) with no `TURN`-only or
`RELAY`-only option, so host candidates carrying local IPs are also exchanged
through the pair room.

**Impact.** Every mobile-data / symmetric-NAT call routes a 6-year-old's live
audio/video through a stranger-operated relay with public credentials anyone
can extract from the APK and abuse; the relay sees ciphertext (DTLS-SRTP
still holds) plus metadata (IPs, timing, volume). Documented operator
decision (K8, 2026-09-30), so MAJOR not BLOCKER — but the largest live
privacy exposure in the tree, and the "override via local.properties" path has
no evidence of ever being used (`local.properties.template` ships empty TURN
values).

**Why spec-only.** This is Glenn's decision to re-confirm, plus console work
nobody on this VM can do: provisioning a private relay, rotating the
credential, and proving a call works through it. **Do NOT rotate the
openrelay credential from here** — it is public and shared; rotation without
the replacement relay in place would break every mobile-data call.

**Recommended design.**
1. Glenn confirms (or replaces) the K8 decision: private relay vs. accept the
   public default with eyes open.
2. Provision the private relay the KDoc describes; put its URL + credential
   in `local.properties` (gitignored, never in the tree) and wire
   `buildRtcConfig` to prefer it, falling back to the public default only
   when no private relay is configured — and logging that fallback loudly.
3. When a private TURN exists, consider `IceTransportsType.RELAY` so host
   candidates (local IPs) are not exchanged through the pair room at all.
4. Add a rules-independent check: the deployed config must never contain a
   public credential in a release build (a `verify_project.py` assertion on
   the built config, not on source).

**Acceptance criteria.**
- A mobile-data call completes through the private relay with the public
  default removed from the release config; a host-only call still works on
  Wi-Fi.
- The public credential appears nowhere in a release APK (strings scan).
- Glenn's re-confirmation recorded in `docs/REPO_STATE.md` (or the K8
  decision superseded there).

**Decision owed (Glenn):** re-confirm K8, or provision a private relay.
**Do not do from the VM:** rotate credentials; touch any TURN console.

---

## M-06 — Deleting a terminal room orphans its subcollections

**Finding.** `firestore.rules:93-101` lets a member delete a terminal room
(`allow delete: if isMember() && resource.data.status in ['ENDED',
'DECLINED']`), and the comment says a terminal room "may be removed" so a
reinstall "leaves no orphan". But a Firestore document delete does **not**
delete subcollections, and nothing in the app or functions performs a
recursive delete. `consents/{grantee}` has `allow delete: if false`
(rules:319) and revocations `delete: if false` (rules:359) — so after the
parent doc is gone, the old grant, the old revocation history, unplayed PTT
clips, chat and photos remain addressable under the same room id (subcollection
rules key off `callId.split('_')`, which still resolves).
`onCallRoomWritten` returns early when `after` is null (`functions/index.js:
19-21`) — no delete handler exists. `SignalingClient` has no room delete
anywhere.

**Impact.** "Delete the room" does not delete the room; consent state is
stickier than the UI implies, in the direction that can resurrect a
revoked-then-re-granted history. If the same pair ever re-pairs (same two UIDs
— e.g. after the app-data wipe in M-05), the new room inherits the old room's
consent state, including a pre-revocation grant. Also a storage/privacy leak:
a family's clips and photos persist after the room is "cleaned up".

**Why spec-only.** A client-side sweep is impossible under the current rules
(the client cannot delete consents/revocations at all), so the fix must be a
Cloud Function with admin `recursiveDelete` — a deploy, not a code edit, and
the deploy path is decision-gated (B-05: deployed backend state is UNKNOWN).
It also needs a rules change to go with it, and the two must land together.

**Recommended design.**
1. New Cloud Function `onCallRoomDeleted` (Firestore `onDocumentDeleted`
   on `calls/{roomId}`): admin `recursiveDelete` of the room's subcollections
   (`ptt`, `chat`, `photos` + `chunks`, `consents`, `revocations`).
2. Keep the `delete: if false` on consents/revocations for members — the
   function runs as admin, not as a member, so the rules do not need to
   loosen.
3. Until the function is deployed, the rules comment at `:93-99` must stop
   claiming a terminal room "may be removed" with no orphan — annotate it
   stale (same pattern as the M-22–M-30 doc fixes).
4. Alternative considered and rejected: client-side subcollection sweep
   before deleting the parent doc — impossible without loosening the
   consents/revocations delete rules, which would let a member rewrite
   consent history. Do not do this.

**Acceptance criteria.**
- Delete a terminal room on a test project; every subcollection document is
  gone (emulator + live project check).
- Re-pair the same two UIDs afterwards: the new room starts with no grant
  and no revocation history.
- Rules test: a member still cannot delete a consent or revocation directly.

**Blocked on:** a Functions deploy (B-05) — Glenn's call on the deploy path.

---

## M-08 — Wakeup latency stack can exceed the caller's patience

**Finding.** Sequential, additive waits on the wakeup path — `AUTH_WAIT_MS =
15_000` (auth UID + peer UID, `CallForegroundService.kt:145-156, 376`),
`CONSENT_PROBE_TIMEOUT_MS = 8_000` (`ConsentStore.kt:569`),
`LIVE_CONFIRM_MS = 6_000` (`CallForegroundService.kt:232, 389`) — worst case
≈ 29 s before `startRinging`, against the caller's `NO_ANSWER_MS = 45_000`
(`SignalingModels.kt:57`). The FGS-start deadline itself is met (promotion is
synchronous in `onStartCommand`), so this is latency, not a deadline miss.

**Impact.** On a cold process with slow auth/Firestore, the callee's phone can
start ringing when the caller has ~16 s left, or the caller can give up
(publishing ENDED) just as the callee's liveness check is about to pass — a
missed call that both sides experience as the other side failing.

**Why spec-only.** Timing-sensitive and device-only: the waits overlap (or
don't) differently on a cold process vs. a warm one, on Wi-Fi vs. mobile
data, and no VM run can measure push-to-ring latency. Reordering the waits
without measuring the real stack risks trading one missed call for another.

**Recommended design.**
1. Overlap the waits: start the consent probe and the liveness listener
   concurrently with auth resolution, instead of sequentially; the ring
   starts as soon as all three are satisfied, not after their sum.
2. Log the actual push-to-ring latency (per stage: auth, consent probe,
   liveness confirm) so the budget is measured, not assumed — a
   `WebRtcLog.transition` line per stage with elapsed ms, visible in the
   same log the operator already reads.
3. Do NOT raise `NO_ANSWER_MS` to cover the latency: that trades the
   caller's patience for the callee's slowness and changes the no-answer UX.
   If the measured p95 still exceeds ~20 s after overlapping, bring the
   number back to Glenn with the measurements.

**Acceptance criteria.**
- Cold-process, mobile-data device test: push-to-ring p95 measured and
  recorded (target: under half the 45 s no-answer window, with the stage
  breakdown logged).
- No regression: the FGS promotion deadline still holds; the consent gate
  still runs before the ring (M-01's freshness check is untouched by the
  reorder — the liveness listener must still confirm before `startRinging`).

**Blocked on:** device measurement (Moto G + Q8K, cold process, mobile data).

---

## M-10 — Unbounded push fan-out: no rate limit on anything that triggers FCM

**Finding.** `ringTarget` fires on every seq bump and every re-entry into
`RINGING` (`functions/ring.js:15-19`); `clipTarget` fires on *every* clip add
(`functions/clip.js:14-15`, add-only, no count/rate). The rules bound clip
*size* (200 KB) and chat *body* (500 chars) but bound the *count* of neither,
nor of photos/rooms. There is no server-side throttle, per-room write cap, or
Functions-side dedup beyond `collapseKey` (rings only,
`functions/index.js:82`).

**Impact.** A modified member client can loop `publishOffer` (seq+1 each
time), loop `addDoc` clips, or loop chat messages, generating one FCM send
per write — high-priority, 1h-TTL rings for the seq loop — plus Firestore
write/read billing and listener load on the peer. (M-09's status-transition
matrix, fixed in round-2 PR #43, closes the same-seq `ENDED → RINGING` loop;
the seq-bump loop remains.)

**Why spec-only.** The rules cannot rate-limit (they cannot count writes over
time or sum across documents), so the fix is Functions-side — a deploy, and
the deploy path is decision-gated (B-05). The throttle shape is also a
product decision: too tight and a legitimately chatty child is silenced.

**Recommended design.**
1. Functions-side per-room throttle: a `pushThrottle/{roomId}` doc (admin
   writes only) recording the last push timestamp + a short-window count;
   `ringTarget`/`clipTarget` skip (not queue) a push inside the window and
   log the skip.
2. Proposed limits (Glenn to confirm): rings — at most 1 per 10 s per room,
   with `collapseKey` collapsing the rest; clips — at most 1 per 5 s per
   room, collapsing into a single "message waiting" notification.
3. Rules-side companion (VM-doable once the throttle exists): a per-room
   document-count cap is NOT expressible in rules — do not pretend otherwise;
   the cap lives in Functions, and the rules keep bounding size only.
4. Billing guard: log a daily per-room push count so an abusive loop is
   visible in the Functions log before the bill arrives.

**Acceptance criteria.**
- Emulator test: 20 rapid seq bumps produce ≤ 2 ring pushes; 20 rapid clips
  produce ≤ 4 clip pushes; a single ring/clip still pushes immediately.
- No regression: a normal call (one ring, one answer) and a normal clip
  exchange push exactly once each.

**Decision owed (Glenn):** the throttle windows. Proposed: rings 10 s, clips 5 s.
**Blocked on:** a Functions deploy (B-05).

---

## M-11 — Photo chunk bytes are not tied to the manifest

**Finding.** The manifest requires `totalBytes <= 800000` and `chunkCount <=
32`; each chunk requires `bytes.size() <= 256000` and `index < 32`. No rule
checks `sum(chunk bytes) <= totalBytes`, `chunkCount == actual chunk count`,
or anything about the number of photo docs. 32 × 256 KB = **8 MB per
photoId**, 10× the declared total, and photoIds are auto-id and unbounded.

**Impact.** The comment at `firestore.rules:166-169` claims "Byte size is
capped here so a corrupted or hostile writer cannot fill a family's storage"
— the cap is per-chunk and per-photoId, not per-photo or per-room, so a
hostile member can still fill storage/billing. Integrity is *not* affected
(the digest check rejects such a transfer; `PhotoClient.kt:351-359` fetches
chunks unbounded into a `HashMap` before `reassemble` validates, and
`PhotoTransfer.kt:93` rejects `> MAX_CHUNKS`). This is a storage/billing
hole, and the receiver can be made to download up to 8 MB per photo before
validation.

**Why spec-only.** The rules cannot sum across subcollection documents, so no
rules edit can express `sum(chunk bytes) <= totalBytes`. The fix must be
Functions-side (validate on chunk write, or on manifest completion) or a
client-side receiver cap — and the receiver cap alone does not stop the
billing. Both halves need a deploy decision (B-05).

**Recommended design.**
1. Functions-side (primary): on chunk write, reject (or delete + log) any
   chunk that would take the photo's summed bytes over `totalBytes`, and any
   chunk with `index >= chunkCount`. On manifest completion, verify
   `chunkCount == actual chunk count` and `sum == totalBytes` before the
   photo is marked receivable; a mismatch quarantines the photoId.
2. Client-side (secondary, VM-doable now, but do not ship it as the fix):
   `PhotoClient` should stop fetching chunks once the running total exceeds
   `totalBytes` instead of fetching all of them into a `HashMap` first —
   that bounds the *receiver's* download even while the storage hole stays
   open.
3. Rules comment at `:166-169` must stop claiming the cap prevents filling
   storage — annotate it stale until the Functions check lands.

**Acceptance criteria.**
- Emulator test: a 33rd chunk, a chunk past `totalBytes`, and a manifest
  whose `chunkCount` disagrees with the actual chunks are all rejected /
  quarantined; a well-formed 800 KB photo in 4 chunks still transfers.
- Receiver test: a hostile 8 MB photo costs the receiver at most
  `totalBytes` + one chunk of download.

**Blocked on:** a Functions deploy (B-05) for the primary fix.
