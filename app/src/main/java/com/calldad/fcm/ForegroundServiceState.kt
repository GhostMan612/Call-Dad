// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// fcm/ForegroundServiceState.kt — the FGS state machine (B-03, Signal's pattern)
// Location: app/src/main/java/com/calldad/fcm/ForegroundServiceState.kt
package com.calldad.fcm

/**
 * Where the foreground service is in its lifecycle (B-03).
 *
 * The service used to treat `startForeground()` as a boolean: it either
 * worked, and the ring proceeded, or it was rejected, and the service posted
 * an ungated fallback and died — before the consent gate ever ran. There was
 * no state to consult, so there was nothing stopping the loud path from
 * running after a failed promotion, and nothing distinguishing "a second
 * push while already ringing" from "a fresh start".
 *
 * This machine is Signal's shape, not Linphone's repair-notification
 * philosophy: the service knows what state it is in, promotion failure is a
 * value the caller must handle ([PromoteOutcome]) rather than a boolean
 * that invites a shortcut, and the loud notification is gated on the state
 * ([mayPostLoud]) rather than on "we got this far in the function".
 *
 * Pass 3 (REA 2026-12-08) corrected the citation: Signal's onCreate()
 * promotion (29796f5, 2023-05-05) was an experiment, reverted 48 days
 * later by 68042fc ("No longer call startForeground in onCreate",
 * 2023-06-22). The state machine itself was introduced AFTER the revert
 * in 9af888a (2023-07-12) and is intact at Signal HEAD a9e65a59
 * (2026-12-03), where onCreate() logs only and promotion happens in
 * onStartCommand() only. Cite 68042fc + HEAD, never 29796f5.
 */
enum class FgsState {
    /** Not running. The only state from which a start is fresh. */
    STOPPED,
    /** Promoted and running. May post loud. */
    STARTED,
    /** Stop requested (stopSelf called); destruction has not run yet. */
    STOPPING,
    /** A second start arrived while already running. May post loud — the
     * service IS foregrounded; the new generation retires the old ring's
     * resources and re-validates from scratch. */
    RESTARTING
}

/** Why a promotion failed. The ladder in CallForegroundService retries only
 * on [SECURITY] (a different foreground-service type may be permitted where
 * `phoneCall` was not); the other four go straight to the gated fallback.
 * Each of the four pass-3 failures (REA 2026-12-08, Android 14 / targetSdk
 * 35) is a distinct value, never folded into [OTHER]: a generic catch is
 * how a missing type or a missed deadline would have been misread as a
 * background-start refusal and "fixed" by retrying the wrong thing. */
enum class PromoteFailure {
    /** The platform refused the `phoneCall` type (missing permission or a
     * type the manifest does not declare). */
    SECURITY,
    /** The platform refused to start a foreground service right now
     * (background-start restriction). */
    START_NOT_ALLOWED,
    /** The service declared no foreground-service type (or the type
     * argument was 0): `MissingForegroundServiceTypeException`, API 34+.
     * A sibling of [START_NOT_ALLOWED] under
     * `ServiceStartNotAllowedException`, not a subclass of it — the two
     * must be caught separately. */
    MISSING_TYPE,
    /** The service did not call `startForeground()` within a few seconds
     * of `startForegroundService()`. The platform type is the @hide
     * `android.app.RemoteServiceException$ForegroundServiceDidNotStartInTimeException`,
     * delivered by the system as a process crash, so the service matches
     * it by class name (see CallForegroundService.tryPromote) instead of
     * naming it in a catch clause. Distinct from [OTHER] on purpose:
     * the fix is "promote sooner", not "retry the start". */
    DID_NOT_START_IN_TIME,
    /** Anything else that escaped the promotion. */
    OTHER
}

/**
 * How loud the ring may be, once consent and liveness have both passed
 * (pass 3, REA 2026-12-08). FULL is the normal path; the other two are the
 * degraded-ringing branch for a device that will not show the full call
 * UI. Degraded is still a ring — audio + vibration always run — it is
 * only the notification that steps down, never the call itself.
 */
enum class RingMode {
    /** Loud notification + full-screen intent + audio/vibration. */
    FULL,
    /** Loud notification without the full-screen intent (heads-up only)
     * + audio/vibration. Full-screen-intent special access (API 34+) is
     * denied or unavailable. */
    NO_FULL_SCREEN_INTENT,
    /** `POST_NOTIFICATIONS` denied (API 33+): the drawer shows nothing,
     * so the ring is audio + vibration only, plus a best-effort
     * low-importance notification on the silent channel. Never the
     * high-importance call channel. */
    DEGRADED
}

/**
 * The result of a promotion attempt. A failure is a VALUE, not a boolean:
 * a boolean says "it did not work" and leaves the caller to invent a
 * recovery, which is how the ungated fallback got written. A value says
 * why, and the ladder handles each reason exactly once.
 */
sealed interface PromoteOutcome {
    data object Promoted : PromoteOutcome
    data class Failed(val failure: PromoteFailure) : PromoteOutcome
}

/**
 * The foreground service's lifecycle, as pure transitions. No Android types:
 * the service owns one instance and drives it from `onStartCommand`,
 * `shutDown`, and `onDestroy`, and the unit test drives it directly.
 */
class CallServiceStateMachine {

    var state: FgsState = FgsState.STOPPED
        private set

    /**
     * A start arrived. From STOPPED it is a fresh start; from STARTED or
     * RESTARTING it is a second push while already ringing, so the state
     * becomes RESTARTING; from STOPPING (a start racing a stop on the same
     * instance) it re-starts.
     */
    fun onStartRequested(): FgsState {
        state = when (state) {
            FgsState.STOPPED -> FgsState.STARTED
            FgsState.STARTED, FgsState.RESTARTING -> FgsState.RESTARTING
            FgsState.STOPPING -> FgsState.STARTED
        }
        return state
    }

    /**
     * A stop was requested (stopSelf). From STARTED or RESTARTING the
     * service is now STOPPING; from STOPPED or STOPPING nothing changes.
     */
    fun onStopRequested(): FgsState {
        state = when (state) {
            FgsState.STARTED, FgsState.RESTARTING -> FgsState.STOPPING
            FgsState.STOPPED, FgsState.STOPPING -> state
        }
        return state
    }

    /** A promotion failed. The service is not foregrounded; it is STOPPED. */
    fun onPromoteFailed(): FgsState {
        state = FgsState.STOPPED
        return state
    }

    /** The service was destroyed. Whatever it was doing, it is STOPPED now. */
    fun onStopped(): FgsState {
        state = FgsState.STOPPED
        return state
    }

    /**
     * Whether the loud (high-importance, full-screen) notification may be
     * posted. Only while the service is foregrounded — STARTED or
     * RESTARTING. A failed promotion (STOPPED) or a service on its way out
     * (STOPPING) must never post loud, because loud is the thing the
     * consent gate exists to control.
     */
    fun mayPostLoud(): Boolean = state == FgsState.STARTED || state == FgsState.RESTARTING
}
