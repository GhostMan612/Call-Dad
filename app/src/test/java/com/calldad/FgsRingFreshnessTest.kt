// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// Host tests for M-01: the killed-app ring path applies the same freshness
// window the in-app path already has.
//
// WHY THIS IS A SOURCE-SCAN TEST. The FGS liveness listener needs a live
// Firestore snapshot and a foreground service; neither exists on a host JVM.
// What can be pinned here is that the service READS the room's `updatedAt`
// and passes it through `CallRoom.isFreshRing` in BOTH places a ring is
// decided — the liveness listener in `validateAndWatch` and the transaction
// read in `finishDeniedRing` — so a refactor that drops either check fails
// the suite instead of silently re-opening the stale-ring hole.
//
// The freshness window itself (`isFreshRing`, 90 s, unknown timestamps are
// not fresh) is unit-tested directly in `SignalingModelsTest`; this file
// pins only that the FGS path USES it.
//
// GUARDED SLICES (audit M-15). Every slice below requires its anchors to
// exist: a renamed or deleted function fails the test loudly instead of
// passing vacuously over a whole-file slice.
package com.calldad

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FgsRingFreshnessTest {

    private fun read(path: String): String {
        val file = listOf(File(path), File("app", path)).firstOrNull(File::exists)
        checkNotNull(file) { "could not find " + path }
        return file.readText()
    }

    private val service = read("src/main/java/com/calldad/fcm/CallForegroundService.kt")

    /** Slice between two markers; fails loudly if either anchor is absent. */
    private fun slice(source: String, startMarker: String, endMarker: String): String {
        val start = source.indexOf(startMarker)
        require(start >= 0) {
            "no '$startMarker' — this test is now vacuous and must be updated, not deleted"
        }
        val end = source.indexOf(endMarker, start + startMarker.length)
        require(end > start) {
            "no '$endMarker' after '$startMarker' — this test is now vacuous and must be updated, not deleted"
        }
        return source.substring(start, end)
    }

    @Test
    fun fgsLivenessListenerAppliesFreshness() {
        val listener = slice(
            service,
            "addSnapshotListener { snap, err ->",
            "val confirmed = withTimeoutOrNull(LIVE_CONFIRM_MS)"
        )
        assertTrue(
            "the FGS liveness check must apply isFreshRing, or a delayed push rings a dead call",
            listener.contains("CallRoom.isFreshRing")
        )
        assertTrue(
            "freshness must be read off the room's own updatedAt, not the push",
            listener.contains("getTimestamp(\"updatedAt\")")
        )
    }

    @Test
    fun deniedRingTeardownAppliesFreshness() {
        val teardown = slice(
            service,
            "private suspend fun finishDeniedRing",
            "private fun shutDown()"
        )
        assertTrue(
            "finishDeniedRing must apply isFreshRing, or a stale push can end a superseded room",
            teardown.contains("CallRoom.isFreshRing")
        )
        assertTrue(
            "finishDeniedRing must read updatedAt from the transaction snapshot",
            teardown.contains("getTimestamp(\"updatedAt\")")
        )
    }

    @Test
    fun freshnessWindowIsTheSharedOneNotALocalCopy() {
        // A second local constant (a second "90_000" in the service) would
        // drift from CallRoom.RING_FRESH_MS the first time either changes.
        // The service must call the shared function, not re-implement it.
        assertTrue(
            "the service must not carry its own freshness constant",
            !service.contains("RING_FRESH_MS")
        )
    }
}
