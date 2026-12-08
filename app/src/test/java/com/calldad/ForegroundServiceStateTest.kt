// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// ForegroundServiceStateTest.kt — the FGS state machine (B-03).
// Location: app/src/test/java/com/calldad/ForegroundServiceStateTest.kt
package com.calldad

import com.calldad.fcm.CallServiceStateMachine
import com.calldad.fcm.FgsState
import com.calldad.fcm.PromoteFailure
import com.calldad.fcm.PromoteOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * B-03: the foreground service used to treat `startForeground()` as a
 * boolean, and a rejected promote posted the UNGATED fallback poster and
 * died — before the consent gate ever ran. The state machine (Signal's
 * pattern) makes promotion failure a value the caller must handle and gates
 * the loud notification on the state, not on "we got this far".
 *
 * The machine itself is pure (no Android types), so these tests run it
 * directly. The wiring — that the service actually drives it and never
 * calls the raw poster — is pinned by a source scan (test 7), the same
 * technique DocTruthRegressionTest and ConsentScreenSafetyTest use.
 */
class ForegroundServiceStateTest {

    @Test
    fun startFromStoppedGoesToStarted() {
        val machine = CallServiceStateMachine()
        assertEquals(FgsState.STOPPED, machine.state)
        assertFalse(machine.mayPostLoud())
        assertEquals(FgsState.STARTED, machine.onStartRequested())
        assertTrue(machine.mayPostLoud())
    }

    @Test
    fun secondStartWhileStartedRestarts() {
        val machine = CallServiceStateMachine()
        machine.onStartRequested()
        assertEquals(FgsState.RESTARTING, machine.onStartRequested())
        assertTrue(machine.mayPostLoud())
        // And a third start while restarting stays restarting.
        assertEquals(FgsState.RESTARTING, machine.onStartRequested())
        assertTrue(machine.mayPostLoud())
    }

    @Test
    fun stopRequestedThenStartGoesToStarted() {
        val machine = CallServiceStateMachine()
        machine.onStartRequested()
        assertEquals(FgsState.STOPPING, machine.onStopRequested())
        assertFalse(machine.mayPostLoud())
        // A start racing a stop on the same instance re-starts.
        assertEquals(FgsState.STARTED, machine.onStartRequested())
        assertTrue(machine.mayPostLoud())
    }

    @Test
    fun promoteFailureReturnsToStopped() {
        val machine = CallServiceStateMachine()
        machine.onStartRequested()
        assertEquals(FgsState.STOPPED, machine.onPromoteFailed())
        assertFalse(machine.mayPostLoud())
        // A failed promotion must never post loud: the service is not
        // foregrounded, and loud is the thing the consent gate controls.
        val outcome: PromoteOutcome = PromoteOutcome.Failed(PromoteFailure.SECURITY)
        assertTrue(outcome is PromoteOutcome.Failed)
        assertEquals(PromoteFailure.SECURITY, (outcome as PromoteOutcome.Failed).failure)
        assertEquals(PromoteOutcome.Promoted, PromoteOutcome.Promoted)
    }

    @Test
    fun stoppedIsTerminalForLoudPosting() {
        val machine = CallServiceStateMachine()
        assertFalse(machine.mayPostLoud())
        machine.onStartRequested()
        machine.onStopRequested()
        assertFalse(machine.mayPostLoud())
        machine.onStopped()
        assertFalse(machine.mayPostLoud())
    }

    @Test
    fun onStoppedReturnsToStoppedFromAnywhere() {
        val machine = CallServiceStateMachine()
        machine.onStartRequested()
        machine.onStartRequested()
        assertEquals(FgsState.RESTARTING, machine.state)
        assertEquals(FgsState.STOPPED, machine.onStopped())
        assertFalse(machine.mayPostLoud())
        // Stopping an already-stopped machine stays stopped.
        assertEquals(FgsState.STOPPED, machine.onStopped())
        assertEquals(FgsState.STOPPED, machine.onStopRequested())
    }

    @Test
    fun theServiceUsesTheMachineAndNeverPostsTheRawFallback() {
        val service = File("src/main/java/com/calldad/fcm/CallForegroundService.kt")
            .readText()
        assertTrue(
            "CallForegroundService must drive the state machine",
            service.contains("private val stateMachine = CallServiceStateMachine()") &&
                service.contains("stateMachine.onStartRequested()") &&
                service.contains("stateMachine.mayPostLoud()")
        )
        assertTrue(
            "a promote failure must go through the consent-gated fallback",
            service.contains("CallMessagingService.postConsentGatedFallback(")
        )
        assertFalse(
            "CallForegroundService must never call the raw fallback poster directly",
            service.contains("CallMessagingService.postIncomingCallFallback")
        )
        val messaging = File("src/main/java/com/calldad/fcm/CallMessagingService.kt")
            .readText()
        assertTrue(
            "the shared gated fallback must exist",
            messaging.contains("fun postConsentGatedFallback(")
        )
        assertFalse(
            "the dead heads-up fallback must be gone (m-01)",
            messaging.contains("postHeadsUpFallback")
        )
        assertTrue(
            "the peer-uid wait in hasConsent must be bounded (m-02)",
            messaging.contains("withTimeoutOrNull(PEER_WAIT_MS)")
        )
    }
}
