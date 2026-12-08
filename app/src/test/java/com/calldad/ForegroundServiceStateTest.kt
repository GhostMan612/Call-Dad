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
import com.calldad.fcm.RingMode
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
 *
 * Pass 3 (REA 2026-12-08) added the four failure states, the
 * degraded-ringing branch, and the citation correction: Signal's onCreate()
 * promotion was reverted by 68042fc, so the pattern is cited as 68042fc +
 * HEAD, never 29796f5 (tests 8–11).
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

    @Test
    fun promoteFailureHasFourDistinctPass3States() {
        // Pass 3 (REA 2026-12-08): each of the four platform failures is a
        // distinct handled state, never folded into OTHER — a missing type
        // or a missed deadline misread as "not allowed right now" would be
        // "fixed" by retrying the wrong thing.
        val values = PromoteFailure.values().toSet()
        assertTrue(values.contains(PromoteFailure.SECURITY))
        assertTrue(values.contains(PromoteFailure.START_NOT_ALLOWED))
        assertTrue(values.contains(PromoteFailure.MISSING_TYPE))
        assertTrue(values.contains(PromoteFailure.DID_NOT_START_IN_TIME))
        assertTrue(values.contains(PromoteFailure.OTHER))
        assertEquals(5, values.size)
        assertTrue(
            "MISSING_TYPE and DID_NOT_START_IN_TIME must be distinct from each other and from OTHER",
            PromoteFailure.MISSING_TYPE != PromoteFailure.DID_NOT_START_IN_TIME &&
                PromoteFailure.MISSING_TYPE != PromoteFailure.OTHER &&
                PromoteFailure.DID_NOT_START_IN_TIME != PromoteFailure.OTHER
        )
        val missing: PromoteOutcome = PromoteOutcome.Failed(PromoteFailure.MISSING_TYPE)
        val late: PromoteOutcome = PromoteOutcome.Failed(PromoteFailure.DID_NOT_START_IN_TIME)
        assertEquals(PromoteFailure.MISSING_TYPE, (missing as PromoteOutcome.Failed).failure)
        assertEquals(PromoteFailure.DID_NOT_START_IN_TIME, (late as PromoteOutcome.Failed).failure)
    }

    @Test
    fun theServiceCatchesAllFourPass3Failures() {
        val service = File("src/main/java/com/calldad/fcm/CallForegroundService.kt")
            .readText()
        assertTrue(
            "a missing foreground-service type must be caught as MISSING_TYPE, not OTHER",
            service.contains("catch (e: MissingForegroundServiceTypeException)") &&
                service.contains("PromoteOutcome.Failed(PromoteFailure.MISSING_TYPE)")
        )
        assertTrue(
            "a background-start refusal must still be caught as START_NOT_ALLOWED",
            service.contains("catch (e: ForegroundServiceStartNotAllowedException)") &&
                service.contains("PromoteOutcome.Failed(PromoteFailure.START_NOT_ALLOWED)")
        )
        assertTrue(
            "a permission/type refusal must still be caught as SECURITY",
            service.contains("catch (e: SecurityException)") &&
                service.contains("PromoteOutcome.Failed(PromoteFailure.SECURITY)")
        )
        assertTrue(
            "the missed promotion deadline must be a distinct DID_NOT_START_IN_TIME, " +
                "matched by class name because the platform type is @hide, never OTHER",
            service.contains("TIMEOUT_EXCEPTION_CLASS_NAME") &&
                service.contains("PromoteOutcome.Failed(PromoteFailure.DID_NOT_START_IN_TIME)")
        )
        assertTrue(
            "only a SECURITY failure may retry as mediaPlayback; MISSING_TYPE and " +
                "DID_NOT_START_IN_TIME go straight to the gated fallback",
            service.contains("if (outcome.failure == PromoteFailure.SECURITY)")
        )
    }

    @Test
    fun degradedRingingBranchExists() {
        val state = File("src/main/java/com/calldad/fcm/ForegroundServiceState.kt")
            .readText()
        assertTrue(
            "the ring mode must be modelled, not a boolean",
            state.contains("enum class RingMode") &&
                state.contains("FULL") &&
                state.contains("NO_FULL_SCREEN_INTENT") &&
                state.contains("DEGRADED")
        )
        val service = File("src/main/java/com/calldad/fcm/CallForegroundService.kt")
            .readText()
        assertTrue(
            "the service must resolve the ring mode from the two gates, " +
                "never assume the full call UI is available",
            service.contains("private fun resolveRingMode(): RingMode") &&
                service.contains("canUseFullScreenIntent()") &&
                service.contains("Manifest.permission.POST_NOTIFICATIONS")
        )
        assertTrue(
            "the ring must still be attempted in degraded mode — audio + " +
                "vibration run, only the notification steps down",
            service.contains("promoteNotification(callId, seq, ringMode)") &&
                service.contains("CallAudioManager.startRinging(applicationContext, CallAudioManager.OWNER_SERVICE)")
        )
        assertTrue(
            "a degraded ring must post on the low-importance channel, never " +
                "the high-importance call channel",
            service.contains("ringMode == RingMode.DEGRADED") &&
                service.contains("CallDadApplication.CHANNEL_RING_PENDING_CONSENT")
        )
        assertTrue(
            "a denied full-screen intent must drop the intent, not crash",
            service.contains("if (ringMode == RingMode.FULL)") &&
                service.contains("setFullScreenIntent(fullScreenPi, takeOverScreen)")
        )
    }

    @Test
    fun noBootCompletedRestartAndSignalCitationIs68042fc() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertFalse(
            "no BOOT_COMPLETED restart of the phoneCall FGS: API 35 bans it at targetSdk 35",
            manifest.contains("BOOT_COMPLETED")
        )
        val service = File("src/main/java/com/calldad/fcm/CallForegroundService.kt")
            .readText()
        assertFalse(
            "the service must not register a BOOT_COMPLETED receiver",
            service.contains("android.intent.action.BOOT_COMPLETED")
        )
        val state = File("src/main/java/com/calldad/fcm/ForegroundServiceState.kt")
            .readText()
        assertTrue(
            "the Signal pattern is cited as 68042fc + HEAD, never 29796f5 as current practice",
            state.contains("68042fc") && state.contains("never 29796f5")
        )
        assertTrue(
            "the service carries the same citation correction",
            service.contains("68042fc")
        )
    }
}
