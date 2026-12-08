// Host test for the push-delivery decisions. Run: node --test functions/push.test.js
const test = require("node:test");
const assert = require("node:assert");

const {
  MAX_ATTEMPTS,
  validToken,
  isPermanentTokenError,
  classifyPushError,
  retryDelayMs,
  deadLetterEntry,
} = require("./push");

test("a token must be a non-empty string", () => {
  assert.strictEqual(validToken("synthetic-token"), true);
  assert.strictEqual(validToken(""), false);
  assert.strictEqual(validToken(null), false);
  assert.strictEqual(validToken(undefined), false);
  assert.strictEqual(validToken(123), false);
  assert.strictEqual(validToken({ token: "x" }), false);
});

test("only the two stale-token codes are permanent", () => {
  assert.strictEqual(isPermanentTokenError("messaging/registration-token-not-registered"), true);
  assert.strictEqual(isPermanentTokenError("messaging/invalid-registration-token"), true);
  // invalid-argument is what a non-string token throws — it is NOT permanent,
  // which is exactly why M-12 needs the type check: without it this error
  // was retried as transient forever.
  assert.strictEqual(isPermanentTokenError("messaging/invalid-argument"), false);
  assert.strictEqual(isPermanentTokenError("messaging/quota-exceeded"), false);
  assert.strictEqual(isPermanentTokenError(undefined), false);
});

test("error classification: permanent deletes, everything else retries bounded", () => {
  assert.strictEqual(classifyPushError("messaging/registration-token-not-registered"), "permanent");
  assert.strictEqual(classifyPushError("messaging/invalid-registration-token"), "permanent");
  assert.strictEqual(classifyPushError("messaging/invalid-argument"), "transient");
  assert.strictEqual(classifyPushError("messaging/internal-error"), "transient");
  assert.strictEqual(classifyPushError("some-future-code"), "transient");
  assert.strictEqual(MAX_ATTEMPTS, 3);
});

test("retry delays grow and dead-letter entries carry the failure", () => {
  assert.strictEqual(retryDelayMs(1), 1000);
  assert.strictEqual(retryDelayMs(2), 2000);
  assert.strictEqual(retryDelayMs(99), 2000);
  assert.deepStrictEqual(
    deadLetterEntry(
      { calleeUid: "KIDTEST0001", type: "incoming_call", extra: { callId: "ROOM", seq: "7" }, code: "messaging/internal-error", attempts: 3 },
      1700000000000
    ),
    {
      calleeUid: "KIDTEST0001",
      type: "incoming_call",
      extra: { callId: "ROOM", seq: "7" },
      code: "messaging/internal-error",
      attempts: 3,
      createdAtMs: 1700000000000,
    }
  );
});
