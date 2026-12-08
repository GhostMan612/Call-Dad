/**
 * Pure push-delivery decisions for pushToCallee (functions/index.js).
 * Kept free of Firebase imports so functions/push.test.js runs with plain
 * node — the same pattern as ring.js / clip.js.
 *
 * M-12: pushToCallee used to rethrow every non-token error with no retry
 * bound, no dead-letter and no token type check. A non-string token made
 * send() throw `messaging/invalid-argument` — not a permanent token code —
 * so it was retried as transient forever; the stale-token delete could
 * itself throw NOT_FOUND and be rethrown too; and no retry limit, timeout
 * or dead-letter was configured anywhere. The decisions below are what
 * make the retry bounded and the failure visible instead.
 */
const MAX_ATTEMPTS = 3;

// Backoff between attempts (ms). Small on purpose: a ring is alarm-grade
// and the trigger's own timeout is the real budget, not this.
const RETRY_DELAYS_MS = [1000, 2000];

const PERMANENT_TOKEN_CODES = new Set([
  "messaging/registration-token-not-registered",
  "messaging/invalid-registration-token",
]);

/** A token must be a non-empty string. Anything else is a malformed doc, not a device. */
function validToken(token) {
  return typeof token === "string" && token.length > 0;
}

/** The ONLY failures that are genuinely permanent (the token is dead). */
function isPermanentTokenError(code) {
  return PERMANENT_TOKEN_CODES.has(code);
}

/**
 * "permanent" — delete the token, do not retry. "transient" — retry up to
 * MAX_ATTEMPTS, then dead-letter. Everything that is not a permanent token
 * error is transient by design: a quota blip, a transient 5xx, a partial
 * outage. Unknown codes are transient too — failing closed would silently
 * drop rings, and the dead-letter is the backstop that makes a wrong
 * classification visible.
 */
function classifyPushError(code) {
  return isPermanentTokenError(code) ? "permanent" : "transient";
}

/** Delay before attempt `attempt` (1-based, so attempt 1 waits RETRY_DELAYS_MS[0]). */
function retryDelayMs(attempt) {
  return RETRY_DELAYS_MS[Math.min(attempt - 1, RETRY_DELAYS_MS.length - 1)];
}

/**
 * The dead-letter entry written when every attempt fails. A ring that never
 * landed must be visible in Firestore (where the operator can see it and
 * re-drive it), not only in logs. `createdAtMs` is a plain number so the
 * builder stays pure and testable; the caller stamps the server time.
 */
function deadLetterEntry({ calleeUid, type, extra, code, attempts }, nowMs) {
  return {
    calleeUid,
    type,
    extra: extra || {},
    code: code || "unknown",
    attempts,
    createdAtMs: nowMs,
  };
}

module.exports = {
  MAX_ATTEMPTS,
  RETRY_DELAYS_MS,
  validToken,
  isPermanentTokenError,
  classifyPushError,
  retryDelayMs,
  deadLetterEntry,
};
