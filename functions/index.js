const { onDocumentWritten } = require("firebase-functions/v2/firestore");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const { logger } = require("firebase-functions");
const { ringTarget } = require("./ring");
const { clipTarget } = require("./clip");
const { evaluateConsent } = require("./consent");

initializeApp();

/**
 * Sends a DATA-ONLY high-priority message to the callee's own device
 * token (users/{calleeUid}.fcmToken). No broadcast topic: nobody else can
 * subscribe and learn when this family calls. The payload is only the
 * room id and generation; the app validates both against its pairing.
 */
exports.onCallRoomWritten = onDocumentWritten("calls/{callId}", async (event) => {
  const callId = event.params.callId;
  const before = event.data?.before?.exists ? event.data.before.data() : null;
  const after = event.data?.after?.exists ? event.data.after.data() : null;
  const target = ringTarget(callId, before, after);
  if (!target) return;
  // m-18: a null seq means the doc was not written through the client (the
  // rules require `seq is int`). There is no generation to ring for.
  if (target.seq === null) {
    logger.info("Push withheld: room write carries no integer seq");
    return;
  }
  // B-02: the trigger used to push on any well-formed write. Consent is now
  // checked before any push is sent — a revoked grant means no ring, even
  // though the room write itself was already gated by the rules (which
  // cannot see revocations). A denial here is not an error: it is the kill
  // switch working, so it logs and returns instead of throwing (a throw
  // would retry the trigger and push the same denied ring again).
  const decision = await evaluateConsent(
    getFirestore(), callId, after.callerUid, target.calleeUid, "CALL",
  );
  if (!decision.allowed) {
    logger.info(`Push withheld: consent denied (${decision.reason})`);
    return;
  }
  await pushToCallee(target.calleeUid, "incoming_call", {
    callId,
    seq: String(target.seq),
  });
});

/**
 * K12: a PTT clip used to be visible only when the app happened to be open on
 * the receiving phone. The clip itself was safe and durable in Firestore, but a
 * parent who sent "goodnight" into a locked phone got no indication at all,
 * which is indistinguishable from the message having failed.
 *
 * A NORMAL-priority, data-only push, deliberately NOT a ring: a voice message
 * arriving at 2am must not wake the house. It carries no audio and no content,
 * only the fact that something is waiting, so nothing about the message is
 * exposed to FCM or to a lock screen.
 */
exports.onPttClipWritten = onDocumentWritten(
  "calls/{callId}/ptt/{clipId}",
  async (event) => {
    const callId = event.params.callId;
    const before = event.data?.before?.exists ? event.data.before.data() : null;
    const after = event.data?.after?.exists ? event.data.after.data() : null;
    const target = clipTarget(callId, before, after);
    if (!target) return;
    // B-02: same consent check as the ring trigger, for the PTT scope. A
    // denied clip push logs and returns; it is not a retryable error.
    const decision = await evaluateConsent(
      getFirestore(), callId, after.from, target.peerUid, "PTT",
    );
    if (!decision.allowed) {
      logger.info(`Push withheld: consent denied (${decision.reason})`);
      return;
    }
    await pushToCallee(target.peerUid, "ptt_clip", { callId });
  },
);

/**
 * B-02: the callable consent seam. The triggers above stay the live push
 * path — the app has no `firebase-functions` client dependency, and wiring
 * the client to this callable while the triggers still exist would
 * double-push. This callable is the seam the client migration will use:
 * the client calls it instead of writing the room, the callable checks
 * consent (including revocations, which the rules cannot see) and pushes
 * exactly what the trigger sends today. Client migration + trigger removal
 * is the follow-up; it is NOT done in this PR.
 *
 * Denials are typed `permission-denied` with the gate's reason in the
 * details, so the client can show the same kid-safe reason the gate
 * produces instead of a generic failure. No retry bound is guessed here:
 * the client must treat a denial as final (retrying a denied consent check
 * is how a kill switch gets worn down) — the bound, if one is ever wanted,
 * belongs in the client migration spec, not in this seam.
 */
exports.gateAction = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign-in is required.");
  }
  const data = request.data || {};
  const { roomId, action, clipId, seq } = data;
  if (typeof roomId !== "string" || (action !== "CALL" && action !== "PTT")) {
    throw new HttpsError("invalid-argument", "roomId and action CALL|PTT are required.");
  }
  const members = roomId.split("_");
  if (members.length !== 2 || !members.includes(request.auth.uid)) {
    throw new HttpsError("permission-denied", "Caller is not a member of this room.");
  }
  const peerUid = members.find((uid) => uid !== request.auth.uid);
  const scope = action === "CALL" ? "CALL" : "PTT";
  const decision = await evaluateConsent(
    getFirestore(), roomId, request.auth.uid, peerUid, scope,
  );
  if (!decision.allowed) {
    throw new HttpsError(
      "permission-denied",
      "Consent does not cover this action.",
      { reason: decision.reason },
    );
  }
  if (action === "CALL") {
    await pushToCallee(peerUid, "incoming_call", {
      callId: roomId,
      seq: String(Number.isInteger(seq) ? seq : 1),
    });
  } else {
    await pushToCallee(peerUid, "ptt_clip", {
      callId: roomId,
      ...(typeof clipId === "string" ? { clipId } : {}),
    });
  }
  return { ok: true };
});

/**
 * Sends a data-only message to one device's own token
 * (users/{uid}.fcmToken). No broadcast topic: nobody else can subscribe and
 * learn when this family calls. A stale token is deleted rather than retried
 * forever, so one uninstalled phone cannot block the pair's wakeups.
 */
async function pushToCallee(calleeUid, type, extra) {
  const db = getFirestore();
  const userRef = db.collection("users").doc(calleeUid);
  const user = await userRef.get();
  const token = user.exists ? user.get("fcmToken") : null;
  // M-12 (partial): a token that is not a non-empty string is not a token.
  // The old check (`if (!token)`) let a non-string value through to
  // `send()`, which then failed with an opaque error instead of a clean
  // skip. A stored `false`, `0`, or object is a corrupt doc, not a device.
  if (typeof token !== "string" || token.length === 0) {
    logger.info("Push skipped: no registered device token");
    return;
  }

  // A voice message is a notification, not an alarm: normal priority, so it
  // never becomes a wakeup the phone must grant.
  //
  // THE TTL IS PER-TYPE, and it was not. Both messages got `30 * 1000`, so a
  // RING was discarded after 30 seconds: a parent pressing Call Dad while the
  // child's phone sat in a 31-second dead zone got nothing at all, and the call
  // rang out to "No answer yet" — indistinguishable from the kid ignoring it. A
  // ring is an alarm-grade event; it gets an hour to land. A PTT nudge keeps 30s
  // because the clip sits in Firestore indefinitely and a late heads-up would
  // be noise about a message that is no longer new.
  const priority = type === "ptt_clip" ? "normal" : "high";
  const ttl = type === "ptt_clip" ? 30 * 1000 : 3600 * 1000;
  // collapse_key makes a retry replace the pending message for the same call
  // rather than stacking a second notification on the child's screen.
  // m-19: a PTT clip gets the call's collapse key too. The old code only set
  // it for `incoming_call`, so a retried clip stacked a second "something is
  // waiting" notification for the same call.
  const collapseKey = extra.callId;
  try {
    await getMessaging().send({
      token,
      data: { type, ...extra },
      android: { priority, ttl, ...(collapseKey ? { collapseKey } : {}) },
    });
    logger.info("Push sent: " + type);
  } catch (err) {
    const code = err?.errorInfo?.code || err?.code;
    if (code === "messaging/registration-token-not-registered" ||
        code === "messaging/invalid-registration-token") {
      // The ONLY failure that is genuinely permanent. Deleting the token is
      // correct here and only here. M-12 (partial): the delete itself is
      // guarded — a failed cleanup must not throw and retry the whole
      // trigger, which would re-push to a dead token and re-attempt the
      // delete forever.
      try {
        await userRef.update({ fcmToken: FieldValue.delete() });
        logger.info("Stale device token removed");
      } catch (deleteErr) {
        logger.error(
          "Stale device token could not be removed",
          deleteErr?.code || deleteErr,
        );
      }
    } else {
      // Everything else — a quota blip, a transient 5xx, a partial outage — is
      // RETRIED by re-throwing. This used to be swallowed, so the trigger's
      // promise resolved, Firestore considered the event handled, and a ring was
      // lost permanently with no dead-letter and no retry. A missed ring is a
      // child whose parent tried to call them and nothing happened.
      logger.error("Push failed, retrying", code);
      throw err;
    }
  }
}
