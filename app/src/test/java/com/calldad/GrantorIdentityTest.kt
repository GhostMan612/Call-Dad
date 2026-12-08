// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// GrantorIdentityTest.kt — only the paired parent may grant (B-01).
// Location: app/src/test/java/com/calldad/GrantorIdentityTest.kt
package com.calldad

import com.calldad.consent.ConsentCert
import com.calldad.consent.ConsentDecision
import com.calldad.consent.ConsentDenial
import com.calldad.consent.ConsentGate
import com.calldad.consent.ConsentScope
import com.calldad.consent.ConsentStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * B-01: the rules' `grantorIsThePeer` only proves the grantor is the OTHER
 * member of the pair, so either member may author a cert naming the other —
 * and a child who authors a cert naming the parent becomes grantor on their
 * own phone and holds every scope (the cross-grant). The server-side identity
 * (a pairing-recorded parent UID) is ADR-017's trust root and is still
 * Glenn's decision; these tests pin the client-side mitigation that replaces
 * it for stock builds:
 *
 *   1. the grown-up's build flavor is `parent`, and only that flavor;
 *   2. a grant from the expected grantor (the grown-up) is still GRANTED;
 *   3. a cross-grant — the child authoring a cert naming the parent, read on
 *      the parent's phone — confers nothing (WRONG_PARTY);
 *   4. a grant from the peer that is NOT the expected grantor is WRONG_PARTY;
 *   5. with no expected grantor known, the previous peer-issued behaviour
 *      is preserved (callers that do not know the grown-up's UID keep
 *      working);
 *   6. the flavor gate is wired through the store and the screen, so the
 *      gate cannot be removed from one layer without this test noticing.
 *
 * The gate itself is pure (no Firestore), so tests 2–5 run it directly.
 * Test 6 is a literal-contains source scan — the same technique
 * DocTruthRegressionTest and ConsentScreenSafetyTest use — because the
 * flavor gate lives in a property initialiser, not in a pure function.
 */
class GrantorIdentityTest {

    private companion object {
        const val DAD = "dad-uid"
        const val KID = "kid-uid"
        const val NOW = 1_000_000L
    }

    private fun grant(
        grantorUid: String,
        granteeUid: String,
        grantSeq: Int = 1,
        scopes: Set<ConsentScope> = setOf(ConsentScope.CALL)
    ) = ConsentCert(
        id = "grant-$grantSeq",
        grantorUid = grantorUid,
        granteeUid = granteeUid,
        scopes = scopes,
        grantedAtMs = 0L,
        expiresAtMs = Long.MAX_VALUE,
        grantSeq = grantSeq
    )

    @Test
    fun parentFlavorIsTheGrantorFlavor() {
        assertTrue(ConsentStore.isParentFlavor("parent"))
        assertFalse(ConsentStore.isParentFlavor("child"))
        assertFalse(ConsentStore.isParentFlavor(""))
        assertFalse(ConsentStore.isParentFlavor("Parent"))
        assertFalse(ConsentStore.isParentFlavor("parent "))
    }

    @Test
    fun grantFromTheExpectedGrantorIsGranted() {
        // The normal case: Dad grants Kid, read on Kid's phone, where the
        // grown-up is the peer. Nothing about B-01 may break this.
        val decision = ConsentGate.forAction(
            certs = listOf(grant(DAD, KID)),
            actorUid = KID,
            peerUid = DAD,
            scope = ConsentScope.CALL,
            nowMs = NOW,
            expectedGrantorUid = DAD
        )
        assertTrue(decision is ConsentDecision.Granted)
    }

    @Test
    fun crossGrantConfersNothingOnTheParentsDevice() {
        // The B-01 case: the child authors a cert naming the parent, read on
        // the PARENT's phone. The expected grantor there is the parent
        // themselves (ConsentStore.expectedGrantorUid on the parent flavor),
        // which the rules make impossible for a grant to carry — so the
        // cross-grant is WRONG_PARTY and confers no scope.
        val decision = ConsentGate.forAction(
            certs = listOf(grant(KID, DAD)),
            actorUid = DAD,
            peerUid = KID,
            scope = ConsentScope.CALL,
            nowMs = NOW,
            expectedGrantorUid = DAD
        )
        assertTrue(decision is ConsentDecision.Denied)
        assertEquals(
            ConsentDenial.WRONG_PARTY,
            (decision as ConsentDecision.Denied).reason
        )
    }

    @Test
    fun grantFromPeerButNotExpectedGrantorIsWrongParty() {
        // The peer check alone is not enough: a grant from the paired peer
        // that is not the known grown-up must be denied, not granted.
        val decision = ConsentGate.forAction(
            certs = listOf(grant(DAD, KID)),
            actorUid = KID,
            peerUid = DAD,
            scope = ConsentScope.CALL,
            nowMs = NOW,
            expectedGrantorUid = KID
        )
        assertTrue(decision is ConsentDecision.Denied)
        assertEquals(
            ConsentDenial.WRONG_PARTY,
            (decision as ConsentDecision.Denied).reason
        )
    }

    @Test
    fun nullExpectedGrantorPreservesPeerIssuedBehaviour() {
        // Callers that do not know the grown-up's UID keep the previous
        // behaviour: a grant from the paired peer is enough.
        val decision = ConsentGate.forAction(
            certs = listOf(grant(DAD, KID)),
            actorUid = KID,
            peerUid = DAD,
            scope = ConsentScope.CALL,
            nowMs = NOW
        )
        assertTrue(decision is ConsentDecision.Granted)
    }

    @Test
    fun theGrantorGateIsWiredThroughStoreAndScreen() {
        val store = File("src/main/java/com/calldad/consent/ConsentStore.kt")
            .readText()
        assertTrue(
            "ConsentStore must derive grantor-hood from authorship AND the parent flavor",
            store.contains("isGrantor = snap.documents.isNotEmpty() && isParentBuild")
        )
        assertTrue(
            "ConsentStore.grant must refuse from a non-parent build",
            store.contains("require(isParentBuild)")
        )
        assertTrue(
            "ConsentStore must pass the expected grantor into the gate",
            store.contains("expectedGrantorUid(me, peer)") &&
                store.contains("expectedGrantorUid(ownUid, peerUid)")
        )
        val screen = File("src/main/java/com/calldad/ui/screens/ConsentScreen.kt")
            .readText()
        assertTrue(
            "ConsentScreen must carry the parent-flavor flag in its state",
            screen.contains("val isParentFlavor: Boolean = false")
        )
        assertTrue(
            "ConsentScreen must gate the grant controls on the parent flavor",
            screen.contains("if (state.isParentFlavor)")
        )
    }
}
