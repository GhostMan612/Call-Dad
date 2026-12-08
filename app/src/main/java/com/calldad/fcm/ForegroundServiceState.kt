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
 * `phoneCall` was not); the other two go straight to the gated fallback. */
enum class PromoteFailure {
    /** The platform refused the `phoneCall` type (missing permission or a
     * type the manifest does not declare). */
    SECURITY,
    /** The platform refused to start a foreground service right now
     * (background-start restriction). */
    START_NOT_ALLOWED,
    /** Anything else that escaped the promotion. */
    OTHER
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
