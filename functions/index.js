const { onDocumentWritten } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const { logger } = require("firebase-functions");
const { ringTarget } = require("./ring");
const { clipTarget } = require("./clip");
const {
  MAX_ATTEMPTS,
  validToken,
  classifyPushError,
  retryDelayMs,
  deadLetterEntry,
} = require("./push");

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
    await pushToCallee(target.peerUid, "ptt_clip", { callId });
  },
);

/**
 * Sends a data-only message to one device's own token
 * (users/{uid}.fcmToken). No broadcast topic: nobody else can subscribe and
 * learn when this family calls.
 *
 * M-12: the retry is BOUNDED and the failure is VISIBLE. It used to rethrow
 * every non-token error with no retry bound, no dead-letter and no token
 * type check in code — a non-string token made send() throw
 * `messaging/invalid-argument`, which is not a permanent token code, so it
 * was retried as transient until whatever platform retry limit applies;
 * the stale-token delete could itself throw NOT_FOUND (doc vanished between
 * the get and the update) and that throw was rethrown too.
 *
 * Now: a malformed token is removed and the push is skipped (no send, no
 * throw); a permanent token error deletes the token and returns; a
 * transient error is retried at most MAX_ATTEMPTS times with backoff, and
 * then written to `pushDeadLetters` — a ring that never landed is visible
 * in Firestore, not only in logs. NOTHING here rethrows: the trigger's
 * at-least-once redelivery still applies if the function itself crashes,
 * but a handled failure no longer asks the platform to retry the whole
 * invocation on top of the bounded retries inside it.
 */
async function pushToCallee(calleeUid, type, extra) {
  const db = getFirestore();
  const userRef = db.collection("users").doc(calleeUid);
  const user = await userRef.get();
  const token = user.exists ? user.get("fcmToken") : null;
  if (!token) {
    logger.info("Push skipped: no registered device");
    return;
  }
  if (!validToken(token)) {
    // A malformed token is a bad doc, not a device: remove it so the next
    // ring does not throw the same invalid-argument again, and skip.
    // The M-14 rules allowlist stops new ones being written; this clears
    // any that already exist.
    await userRef.update({ fcmToken: FieldValue.delete() }).catch((err) => {
      logger.warn("Malformed device token could not be removed", err?.code || err);
    });
    logger.warn("Push skipped: malformed device token removed");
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
  const collapseKey = type === "incoming_call" ? extra.callId : undefined;
  for (let attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
    try {
      await getMessaging().send({
        token,
        data: { type, ...extra },
        android: { priority, ttl, ...(collapseKey ? { collapseKey } : {}) },
      });
      logger.info("Push sent: " + type);
      return;
    } catch (err) {
      const code = err?.errorInfo?.code || err?.code;
      if (classifyPushError(code) === "permanent") {
        // The ONLY failure that is genuinely permanent. Deleting the token
        // is correct here and only here. Guarded: the doc may have vanished
        // between the get and the update, and a NOT_FOUND there must not
        // turn a handled stale token into a thrown error.
        await userRef.update({ fcmToken: FieldValue.delete() }).catch((updateErr) => {
          logger.warn("Stale device token could not be removed", updateErr?.code || updateErr);
        });
        logger.info("Stale device token removed");
        return;
      }
      // Transient: retry inside the bound, then dead-letter. This used to
      // be a bare rethrow, so the trigger's promise resolved as a failure
      // and the platform retried the whole invocation with no limit and
      // no record of the ring that never landed.
      if (attempt < MAX_ATTEMPTS) {
        logger.warn("Push failed, retrying", code);
        await new Promise((resolve) => setTimeout(resolve, retryDelayMs(attempt)));
        continue;
      }
      logger.error("Push failed after all attempts; dead-lettering", code);
      await db.collection("pushDeadLetters").add(
        deadLetterEntry(
          { calleeUid, type, extra, code, attempts: MAX_ATTEMPTS },
          Date.now()
        )
      ).catch((dlErr) => {
        logger.error("Push dead-letter write failed", dlErr?.code || dlErr);
      });
      return;
    }
  }
}
