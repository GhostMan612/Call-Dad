// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// Host tests for M-05: the unpair path.
//
// WHY THIS IS A SOURCE-SCAN TEST. Unpairing touches Firestore, DataStore
// and the camera-paired room; none of that exists on a host JVM. What can
// be pinned here is the wiring: `forgetPairing()` really calls
// `SecurePeerStore.clear()`, it ends the live room BEFORE clearing (while
// the peer UID is still known), and the screen offers the action only when
// a peer is actually stored. The device proof — a mis-pairing corrected
// in-app, then a fresh mutual handshake — is a human gate.
//
// GUARDED SLICES (audit M-15). Every slice requires its anchors to exist;
// a renamed or deleted function fails loudly instead of passing vacuously.
package com.calldad

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PairingUnpairTest {

    private fun read(path: String): String {
        val file = listOf(File(path), File("app", path)).firstOrNull(File::exists)
        checkNotNull(file) { "could not find " + path }
        return file.readText()
    }

    private val viewModel = read("src/main/java/com/calldad/ui/screens/PairingViewModel.kt")
    private val screen = read("src/main/java/com/calldad/ui/screens/PairingScreen.kt")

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
    fun forgetPairingClearsThePeerStore() {
        val body = slice(viewModel, "fun forgetPairing()", "private suspend fun endCurrentRoomIfLive()")
        assertTrue(
            "forgetPairing must call SecurePeerStore.clear(), or there is still no unpair path",
            body.contains("store.clear()")
        )
    }

    @Test
    fun forgetPairingEndsTheLiveRoomBeforeClearing() {
        val body = slice(viewModel, "fun forgetPairing()", "private suspend fun endCurrentRoomIfLive()")
        val endAt = body.indexOf("endCurrentRoomIfLive()")
        val clearAt = body.indexOf("store.clear()")
        require(endAt >= 0 && clearAt >= 0) {
            "forgetPairing must both end the room and clear the store — one of them is missing"
        }
        assertTrue(
            "the room must be ended BEFORE the store is cleared, while the peer UID is still known",
            endAt < clearAt
        )
    }

    @Test
    fun unpairButtonIsOfferedOnlyWhenPaired() {
        assertTrue(
            "the pairing screen must offer a Forget action",
            screen.contains("Forget this pairing")
        )
        assertTrue(
            "the Forget action must be gated on a stored peer, not always visible",
            screen.contains("if (hasPeer)")
        )
        assertTrue(
            "the screen must read the stored-peer state from the view model",
            screen.contains("viewModel.hasPeer")
        )
    }
}
