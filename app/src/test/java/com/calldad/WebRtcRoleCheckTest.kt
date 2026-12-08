// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// WebRtcRoleCheckTest.kt — the peer connection must not accept SDP/ICE it
// was not expecting (audit m-09).
//
// WHY THIS IS A SOURCE-SCAN TEST. WebRTCClient needs a real PeerConnection,
// so its branches are not reachable from a host JVM test. These tests read
// the client's own source and assert the invariants: a remote description
// whose type does not match the role the caller expects is rejected BEFORE
// it reaches libwebrtc, and a remote ICE candidate that cannot be routed to
// an m-line is rejected instead of being silently pinned to m-line 0 (the
// audio line).
package com.calldad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WebRtcRoleCheckTest {

    private fun read(path: String): String {
        val file = listOf(File(path), File("app", path)).firstOrNull(File::exists)
        checkNotNull(file) { "could not find " + path }
        return file.readText()
    }

    private val client = read("src/main/java/com/calldad/webrtc/WebRTCClient.kt")
    private val vm = read("src/main/java/com/calldad/ui/screens/CallViewModel.kt")

    @Test
    fun setRemoteDescriptionRejectsTheWrongRole() {
        // The signature must carry the expected role, and the body must
        // compare against it and return false BEFORE touching the peer
        // connection — not merely log and continue.
        assertTrue(
            "setRemoteDescription must take the expected SdpType",
            client.contains("suspend fun setRemoteDescription(") &&
                client.contains("expected: SdpType")
        )
        val body = SourceSlices.functionBody(client, "suspend fun setRemoteDescription(")
        val checkAt = SourceSlices.requireIndex(body, "if (remote.type != expected)")
        val pcAt = SourceSlices.requireIndex(body, "val pc = peerConnection")
        assertTrue(
            "the role check must come BEFORE the peer connection is touched",
            checkAt < pcAt
        )
        assertTrue(
            "a mismatched description must be rejected, not applied",
            body.contains("return false")
        )
    }

    @Test
    fun addRemoteIceCandidateRejectsUnroutableCandidates() {
        // A blank sdp is not a candidate, and a candidate with NEITHER sdpMid
        // NOR sdpMLineIndex cannot be routed to an m-line at all. The old
        // `?: 0` silently pinned it to m-line 0.
        val body = SourceSlices.functionBody(client, "fun addRemoteIceCandidate(")
        assertTrue(
            "a blank ICE candidate must be rejected",
            body.contains("candidate.sdpCandidate.isBlank()")
        )
        assertTrue(
            "a candidate with neither sdpMid nor sdpMLineIndex must be rejected",
            body.contains("candidate.sdpMid == null && candidate.sdpMLineIndex == null")
        )
        assertFalse(
            "a missing sdpMLineIndex must not default to m-line 0",
            body.contains("sdpMLineIndex ?: 0")
        )
        assertTrue(
            "a missing sdpMLineIndex with a mid set must use -1",
            body.contains("candidate.sdpMLineIndex ?: -1")
        )
    }

    @Test
    fun everyCallSitePassesTheRoleItExpects() {
        // Two offer sites (answerCall, renegotiation) and two answer sites
        // (renegotiation answer, applyAnswerAndConnect). A call site that
        // passes no role, or the wrong role, defeats the check above.
        val offerSites = Regex("""setRemoteDescription\(offer, SdpType\.OFFER\)""").findAll(vm).count()
        val answerSites = Regex("""setRemoteDescription\(answer, SdpType\.ANSWER\)""").findAll(vm).count()
        assertEquals("two call sites must expect an OFFER", 2, offerSites)
        assertEquals("two call sites must expect an ANSWER", 2, answerSites)
        assertFalse(
            "no call site may call setRemoteDescription without a role",
            Regex("""setRemoteDescription\((offer|answer)\)""").containsMatchIn(vm)
        )
    }
}
