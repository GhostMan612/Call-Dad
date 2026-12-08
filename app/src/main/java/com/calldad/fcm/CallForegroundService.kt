// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// fcm/CallForegroundService.kt — killed/background-app ringing service
// Location: app/src/main/java/com/calldad/fcm/CallForegroundService.kt
package com.calldad.fcm

import android.Manifest
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.ForegroundServiceStartNotAllowedException
import android.app.MissingForegroundServiceTypeException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.calldad.CallDadApplication
import com.calldad.MainActivity
import com.calldad.R
import com.calldad.audio.CallAudioManager
import com.calldad.consent.ConsentStore
import com.calldad.data.signaling.CallRoom
import com.calldad.pairing.SecurePeerStore
import com.calldad.webrtc.WebRtcLog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Foreground service of type `phoneCall`, started by [CallMessagingService]
 * when a push arrives while the app is not on screen.
 *
 * ORDER MATTERS, and this was the defect. startForeground() runs FIRST,
 * synchronously in onStartCommand (the FGS-start deadline is strict and a
 * network read before it crashed the app). Validation of the PAIRED room
 * follows, so a push for any other room is dropped. **Then the kill switch is
 * consulted**, then the room is confirmed live FROM THE SERVER, and only then
 * does anything make a sound.
 *
 * That order is the point: this service is the one consent consumer that runs
 * when the app is NOT running, so a gate placed after `startRinging` — or
 * omitted, which is what it was — is a parental control that does not control
 * anything on the path a phone actually takes when it is in a pocket. See
 * [validateAndWatch].
 *
 * B-03: the promotion itself is now a state machine ([CallServiceStateMachine],
 * Signal's pattern) with a failure-returning ladder. A rejected promote used
 * to post the UNGATED fallback poster and die — before `validateAndWatch`
 * ever ran, so a revoked child's phone lit up and buzzed on the
 * high-importance call channel for a call their grown-up had turned off.
 * Promotion failure now returns a [PromoteOutcome.Failed] naming the reason:
 * a SECURITY failure retries once as `mediaPlayback` (a type the platform
 * may permit where `phoneCall` was not); a background-start refusal, a
 * missing type, a missed promotion deadline, or anything else goes straight
 * to the CONSENT-GATED fallback, and the loud notification is gated on
 * [CallServiceStateMachine.mayPostLoud]. The raw poster is never called
 * from this file.
 *
 * Pass 3 (REA 2026-12-08) added the four failure states
 * ([PromoteFailure]) and the degraded-ringing branch ([RingMode]): a
 * denied `POST_NOTIFICATIONS` or a denied full-screen intent steps the
 * notification down instead of silencing the call. Signal citation:
 * 68042fc + HEAD a9e65a59 (see ForegroundServiceState.kt), never 29796f5.
 */
class CallForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var watchJob: Job? = null
    private var registration: ListenerRegistration? = null

    /** The lifecycle machine (B-03). Driven from onStartCommand, shutDown,
     * and onDestroy; see [CallServiceStateMachine]. */
    private val stateMachine = CallServiceStateMachine()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISMISS) {
            shutDown()
            return START_NOT_STICKY
        }

        val callId = intent?.getStringExtra(EXTRA_CALL_ID).orEmpty()
        val seq = intent?.getIntExtra(EXTRA_SEQ, -1) ?: -1
        stateMachine.onStartRequested()
        if (!tryPromoteWithLadder(callId, seq)) {
            // The ladder already moved the machine to STOPPED and posted the
            // consent-gated fallback (or nothing, if consent denied). There
            // is no ring to validate and no service to keep.
            stopSelf()
            return START_NOT_STICKY
        }
        WebRtcLog.transition("FGS started")
        // Retire the previous ring's resources HERE, on the main thread, before a
        // new coroutine can race the assignment. Doing it inside the coroutine was
        // a leak: if two pushes overlapped, job B could finish its identity waits
        // before job A did, write L2, and then have A overwrite `registration`
        // with L1 -- orphaning L2 for the life of the process. A
        // ListenerRegistration is not owned by the coroutine that made it, so
        // cancelling the job never removed it.
        watchJob?.cancel()
        registration?.remove()
        registration = null
        watchJob = scope.launch { validateAndWatch(callId, seq) }
        return START_NOT_STICKY
    }

    /**
     * Promotes the service, with a failure-returning ladder (B-03).
     *
     * A promotion attempt returns a [PromoteOutcome], never a boolean: a
     * boolean says "it did not work" and leaves the caller to invent a
     * recovery, which is how the ungated fallback got written. The ladder:
     *
     *  1. `phoneCall` first (the declared type).
     *  2. On a SECURITY failure only, retry once as `mediaPlayback` — a type
     *     the platform may permit where `phoneCall` was not (and the one the
     *     manifest now also declares). A background-start refusal
     *     (START_NOT_ALLOWED), a missing type (MISSING_TYPE), a missed
     *     promotion deadline (DID_NOT_START_IN_TIME), or anything else is
     *     not retried: retrying a platform "not right now" is how a service
     *     gets into a start loop, and retrying a missing type or a missed
     *     deadline with a different type fixes neither.
     *  3. If both fail, the machine goes to STOPPED and the CONSENT-GATED
     *     fallback is posted ([CallMessagingService.postConsentGatedFallback]).
     *     A revoked child's phone then sees nothing at all — which is the
     *     correct direction to fail — instead of lighting up and buzzing on
     *     the high-importance call channel for a call their grown-up turned
     *     off. The raw poster is never called from this file.
     *
     * Returns true when the service is promoted (either type) and the ring
     * may proceed to [validateAndWatch]; false when the fallback path was
     * taken and the service should stop.
     */
    private fun tryPromoteWithLadder(callId: String, seq: Int): Boolean {
        val phoneCallType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL else 0
        when (val outcome = tryPromote(phoneCallType, callId, seq)) {
            is PromoteOutcome.Promoted -> return true
            is PromoteOutcome.Failed -> {
                WebRtcLog.transition("FGS promote failed (${outcome.failure})")
                if (outcome.failure == PromoteFailure.SECURITY) {
                    val mediaType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
                    if (tryPromote(mediaType, callId, seq) is PromoteOutcome.Promoted) {
                        WebRtcLog.transition("FGS promoted on mediaPlayback fallback type")
                        return true
                    }
                }
            }
        }
        stateMachine.onPromoteFailed()
        WebRtcLog.transition("FGS promotion failed on every type; posting gated fallback")
        runCatching {
            CallMessagingService.postConsentGatedFallback(applicationContext, callId, seq)
        }
        return false
    }

    /**
     * One promotion attempt. The failure is a value, so the caller can
     * decide — and the decision is in exactly one place
     * ([tryPromoteWithLadder]), not smeared across catch blocks.
     *
     * Catch order matters. `MissingForegroundServiceTypeException` and
     * `ForegroundServiceStartNotAllowedException` are siblings under
     * `ServiceStartNotAllowedException` (both extend `IllegalStateException`),
     * so either order between them is reachable — but both must precede the
     * `IllegalStateException` net below, or the distinction between "no
     * type declared" and "not allowed right now" would be swallowed into
     * OTHER. `ForegroundServiceStartNotAllowedException` is a subclass of
     * `IllegalStateException`, so it is caught FIRST: catching the parent
     * first would swallow the distinction between "the platform refused
     * right now" and "something else went wrong".
     *
     * The promotion deadline has no catchable type of its own. The timeout
     * is the @hide `android.app.RemoteServiceException$ForegroundServiceDidNotStartInTimeException`
     * (AOSP `RemoteServiceException.java`), which the system delivers as a
     * process crash via `ActivityThread.scheduleCrash` — it is NOT in the
     * public SDK and cannot be named in a catch clause, so it is matched by
     * class name in the `Throwable` branch instead. That match is a safety
     * net for any synchronous surfacing, not the defense: the defense is
     * that this service promotes synchronously in `onStartCommand`, before
     * any work, which is the order the platform requires. Either way the
     * failure is a distinct [PromoteFailure.DID_NOT_START_IN_TIME], never
     * folded into OTHER and never silently swallowed: the ladder logs it
     * and takes the gated fallback.
     *
     * THE SILENT CHANNEL, ALWAYS. The FGS-start deadline is strict and
     * startForeground must run before any network read, so consent CANNOT
     * be checked first — and the incoming-call channel is IMPORTANCE_HIGH,
     * which means a notification posted here can sound and buzz. That was a
     * kill-switch hole even with the gate in place: a revoked child's phone
     * lit up and vibrated before `validateAndWatch` ever got to say no.
     *
     * So the promotion uses a channel that cannot make noise. If consent
     * allows, `promoteNotification` below reposts the same id on the
     * high-importance channel and the phone behaves normally. If it denies,
     * the child sees nothing at all. No ring, no buzz, no screen — which is
     * what "calling is turned off" has to mean.
     */
    private fun tryPromote(type: Int, callId: String, seq: Int): PromoteOutcome {
        return try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildIncomingCallNotification(silent = true, callId = callId, seq = seq),
                type
            )
            PromoteOutcome.Promoted
        } catch (e: MissingForegroundServiceTypeException) {
            PromoteOutcome.Failed(PromoteFailure.MISSING_TYPE)
        } catch (e: ForegroundServiceStartNotAllowedException) {
            PromoteOutcome.Failed(PromoteFailure.START_NOT_ALLOWED)
        } catch (e: SecurityException) {
            PromoteOutcome.Failed(PromoteFailure.SECURITY)
        } catch (e: IllegalStateException) {
            PromoteOutcome.Failed(PromoteFailure.OTHER)
        } catch (e: Throwable) {
            if (e.javaClass.name == TIMEOUT_EXCEPTION_CLASS_NAME) {
                PromoteOutcome.Failed(PromoteFailure.DID_NOT_START_IN_TIME)
            } else {
                PromoteOutcome.Failed(PromoteFailure.OTHER)
            }
        }
    }

    /**
     * "We could not check" must not be treated as "this is not for you."
     * A 3s DataStore read on a cold process competes with FirebaseApp init and
     * auth restore in the same window, and the timeout logged identically to a
     * spoof — so one slow cold start silently dropped a real ring. We are
     * already a foreground service here; there is no reason to bail in 3s.
     */
    private suspend fun waitForAuthUid(): String? = withTimeoutOrNull(AUTH_WAIT_MS) {
        var uid = FirebaseAuth.getInstance().currentUser?.uid
        while (uid == null) {
            delay(200)
            uid = FirebaseAuth.getInstance().currentUser?.uid
        }
        uid
    }

    private suspend fun waitForPeerUid(): String? = withTimeoutOrNull(AUTH_WAIT_MS) {
        SecurePeerStore(applicationContext).observePeerUid().first { it != null }
    }

    private suspend fun validateAndWatch(callId: String, seq: Int) {
        // A 3s DataStore read on a cold process is not generous: it competes
        // with FirebaseApp init and auth restore in the same window, and a
        // timeout was indistinguishable from a spoof in the log — so a single
        // slow cold start silently dropped a real ring. We are already a
        // foreground service here; there is no reason to bail in 3 seconds.
        val ownUid = waitForAuthUid()
        val peerUid = waitForPeerUid()
        if (ownUid == null || peerUid == null) {
            WebRtcLog.transition("FGS ring dropped: identity unresolved")
            shutDown()
            return
        }
        val pairedRoom = CallRoom.idFor(ownUid, peerUid)
        if (pairedRoom == null || pairedRoom != callId) {
            // Now this IS a genuine mismatch: we know who we are and who we
            // are paired with, and the room is not ours.
            WebRtcLog.transition("FGS ring for unpaired room dropped")
            shutDown()
            return
        }

        // THE KILL SWITCH, ON THE WAKEUP PATH. This is the gate that was missing.
        //
        // Every other consumer reads a consent scope: CallViewModel at the button,
        // at answer, and on the room listener; ChatViewModel and PhotoViewModel on
        // their downloads; PttViewModel before the mic. This service was the one
        // exception, and it is the exception that matters most, because it is the
        // only path that runs when the app is NOT running. A parent who pressed
        // "Turn everything off" would still have heard their child's phone ring at
        // full volume, with the screen lighting up, for up to 45 seconds.
        //
        // It comes BEFORE startRinging and it fails CLOSED: a probe that errors,
        // times out, or reads from cache DENIES. A wrong deny means the call does
        // not ring and a parent tries again; a wrong allow means the control they
        // believe is on is not.
        if (!ConsentStore().decisionNow(callId, ownUid, peerUid).isGranted) {
            // Publish ENDED so the CALLER is not left ringing out to nobody for 45s
            // either. They are the grantor and may always call, but a call their
            // child cannot answer is a lie to them too.
            runCatching { finishDeniedRing(callId, ownUid, seq) }
            WebRtcLog.transition("FGS ring suppressed: consent denied")
            shutDown()
            return
        }

        // Attach the liveness listener BEFORE ringing, and await a SERVER snapshot
        // rather than assuming the push was honest. A push is only a claim: this
        // device may have received it seconds after the call ended, or may not be
        // able to reach Firestore at all (captive portal, VPN, DNS). Ringing first
        // and checking later is how a phone ends up ringing at full volume in a
        // quiet house for a call that is already over.
        registration?.remove()
        registration = null
        val firstLive = CompletableDeferred<Boolean>()
        registration = FirebaseFirestore.getInstance()
            .collection("calls").document(callId)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val live = snap != null && snap.exists() &&
                    snap.getString("status") == "RINGING" &&
                    snap.getString("calleeUid") == ownUid &&
                    (seq < 0 || snap.getLong("seq")?.toInt() == seq)
                // A cached-only snapshot is not evidence the room exists.
                if (snap?.metadata?.isFromCache == false) {
                    if (live) firstLive.complete(true)
                    else {
                        firstLive.complete(false)
                        WebRtcLog.transition("FGS ring no longer live")
                        shutDown()
                    }
                }
            }

        val confirmed = withTimeoutOrNull(LIVE_CONFIRM_MS) { firstLive.await() } ?: false
        if (!confirmed) {
            WebRtcLog.transition("FGS ring unconfirmed by server; staying silent")
            shutDown()
            return
        }

        // Consent allowed AND the room is confirmed live. NOW the ring starts.
        //
        // The mode is degraded, not silent, when the device will not show the
        // full call UI: `POST_NOTIFICATIONS` denied (API 33+) means no drawer
        // notification at all, and a denied full-screen intent (API 34+)
        // means heads-up only. Either way the audio + vibration ring still
        // runs — a permission the parent never granted must not turn a call
        // into silence, and a denied FSI must not crash the ring. See
        // [resolveRingMode].
        val ringMode = resolveRingMode()
        WebRtcLog.transition("FGS ring mode: $ringMode")
        promoteNotification(callId, seq, ringMode)
        CallAudioManager.startRinging(applicationContext, CallAudioManager.OWNER_SERVICE)

        delay(RING_TIMEOUT_MS)
        WebRtcLog.transition("FGS ring timed out")
        shutDown()
    }

    /**
     * Re-posts [NOTIFICATION_ID] as the real incoming-call notification.
     * Only reached after consent and liveness have both passed — and only
     * while the machine says the service is foregrounded (B-03): a failed
     * promotion must never post loud, because loud is the thing the consent
     * gate controls. The [ringMode] decides how loud "loud" is: FULL is
     * the high-importance channel with the full-screen intent,
     * NO_FULL_SCREEN_INTENT is the same notification as a heads-up,
     * DEGRADED is a best-effort low-importance record — never the
     * high-importance channel, which cannot display without
     * `POST_NOTIFICATIONS` and must not be posted ungated. The audio +
     * vibration ring ([CallAudioManager.startRinging]) runs in every mode.
     */
    private fun promoteNotification(callId: String, seq: Int, ringMode: RingMode) {
        if (!stateMachine.mayPostLoud()) {
            WebRtcLog.transition("FGS ring notification withheld: service not started")
            return
        }
        runCatching {
            getSystemService(android.app.NotificationManager::class.java)?.notify(
                NOTIFICATION_ID,
                buildIncomingCallNotification(
                    silent = false,
                    callId = callId,
                    seq = seq,
                    ringMode = ringMode
                )
            )
        }
    }

    /**
     * Which ring the device can actually show (pass 3, REA 2026-12-08).
     *
     * Two independent gates, checked in the order that loses the least:
     * `POST_NOTIFICATIONS` (API 33+) decides whether ANY drawer
     * notification can appear — denial does not stop the FGS from starting,
     * it only hides the notice, so the mode is DEGRADED and the ring falls
     * back to audio + vibration. Full-screen-intent special access (API 34+)
     * is checked with `canUseFullScreenIntent()` and never assumed: the
     * Play default grant depends on a declaration this repo has not
     * verified, and the user can revoke it. Below API 33 / 34 the gates do
     * not exist (notifications are opt-out, FSI is freely available by
     * declaration), so those legs stay FULL.
     *
     * Deliberately NOT the self-managed-calls exemption: it needs all three
     * of `MANAGE_OWN_CALLS` + `ConnectionService` + `registerPhoneAccount()`,
     * and this repo has no `ConnectionService` — so the exemption does not
     * apply and must not be assumed.
     */
    private fun resolveRingMode(): RingMode {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return RingMode.DEGRADED
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm != null && !nm.canUseFullScreenIntent()) {
                return RingMode.NO_FULL_SCREEN_INTENT
            }
        }
        return RingMode.FULL
    }

    /**
     * Ends a ring this device refused to answer because consent denied it, so the
     * caller gets a prompt, honest stop instead of a 45-second silence. Generation
     * checked exactly like every other teardown write: a stale push must not be
     * able to cancel a NEWER call.
     */
    private suspend fun finishDeniedRing(callId: String, ownUid: String, seq: Int) {
        val firestore = FirebaseFirestore.getInstance()
        val ref = firestore.collection("calls").document(callId)
        firestore.runTransaction { txn ->
            val snap = txn.get(ref)
            val live = snap.exists() &&
                snap.getString("status") == "RINGING" &&
                snap.getString("calleeUid") == ownUid &&
                (seq < 0 || snap.getLong("seq")?.toInt() == seq)
            if (live) {
                txn.update(ref, mapOf(
                    "status" to "ENDED",
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
            }
            null
        }.await()
    }

    private fun shutDown() {
        stateMachine.onStopRequested()
        CallAudioManager.stopRinging(CallAudioManager.OWNER_SERVICE)
        registration?.remove()
        registration = null
        watchJob?.cancel()
        runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        isRunning = false
        stateMachine.onStopped()
        registration?.remove()
        scope.cancel()
        super.onDestroy()
    }

    /**
     * @param silent true for the mandatory FGS promotion, which MUST NOT make a
     *   sound: consent has not been checked yet at that point, and the call
     *   channel is IMPORTANCE_HIGH. Carries no title, no full-screen intent and
     *   no category, so a revoked child's phone stays dark and silent until
     *   `promoteNotification` says otherwise. false is the real thing, posted
     *   only after consent AND a server-confirmed live room.
     * @param ringMode how loud the non-silent notification may be (pass 3):
     *   FULL posts on the high-importance channel with the full-screen
     *   intent; NO_FULL_SCREEN_INTENT posts the same notification as a
     *   heads-up; DEGRADED posts a low-importance record on the silent
     *   channel instead — never the high-importance channel. Ignored when
     *   [silent] is true.
     */
    private fun buildIncomingCallNotification(
        silent: Boolean,
        callId: String,
        seq: Int,
        ringMode: RingMode = RingMode.FULL
    ): Notification {
        val fullScreenIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_INCOMING_CALL
            putExtra(EXTRA_CALL_ID, callId)
            putExtra(EXTRA_SEQ, seq)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val fullScreenPi = PendingIntent.getActivity(
            this, REQUEST_CODE_FSI, fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // K21, operator-found: an unconditional full-screen intent is what
        // launches the activity straight over the keyguard, which trapped the
        // grown-up on their own lock screen. Only take the screen over when it
        // is already usable; on a locked phone the notification's CATEGORY_CALL
        // and PRIORITY_MAX still give a full ringscreen entry, and CallAudioManager
        // is still the ringer either way.
        val keyguard = getSystemService(KeyguardManager::class.java)
        val takeOverScreen = keyguard?.isKeyguardLocked != true

        if (silent) {
            return NotificationCompat.Builder(this, CallDadApplication.CHANNEL_RING_PENDING_CONSENT)
                .setSmallIcon(R.drawable.ic_call)
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setOngoing(true)
                .setSilent(true)
                .setContentTitle("")
                .setContentText("")
                .build()
        }

        if (ringMode == RingMode.DEGRADED) {
            // POST_NOTIFICATIONS denied: the drawer will show nothing, so
            // there is nothing to gain — and everything to lose — by posting
            // on the high-importance call channel. Best effort only: a
            // low-importance record on the silent channel, same id, so the
            // ring is visible in the Task Manager and if the permission is
            // later granted. The actual ring is CallAudioManager (ringtone
            // + vibration), which does not need the permission.
            return NotificationCompat.Builder(this, CallDadApplication.CHANNEL_RING_PENDING_CONSENT)
                .setSmallIcon(R.drawable.ic_call)
                .setContentTitle(getString(R.string.incoming_call_title))
                .setContentText(getString(R.string.incoming_call_text))
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setOngoing(true)
                .setAutoCancel(true)
                .setContentIntent(fullScreenPi)
                .setSilent(true)
                .build()
        }

        val builder = NotificationCompat.Builder(this, CallDadApplication.CHANNEL_INCOMING_CALL)
            .setSmallIcon(R.drawable.ic_call)
            .setContentTitle(getString(R.string.incoming_call_title))
            .setContentText(getString(R.string.incoming_call_text))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setAutoCancel(true)
            .setContentIntent(fullScreenPi)
        if (ringMode == RingMode.FULL) {
            builder.setFullScreenIntent(fullScreenPi, takeOverScreen)
        }
        return builder.build()
    }

    companion object {
        const val ACTION_INCOMING_CALL = "com.calldad.INCOMING_CALL"
        private const val ACTION_DISMISS = "com.calldad.DISMISS_INCOMING_CALL"
        private const val EXTRA_CALL_ID = "callId"
        private const val EXTRA_SEQ = "seq"
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_CODE_FSI = 2001
        private const val RING_TIMEOUT_MS = 60_000L
        private const val AUTH_WAIT_MS = 15_000L

        /**
         * How long to wait for a SERVER snapshot confirming the room is really
         * RINGING before giving up on ringing at all.
         *
         * Failing closed here means a missed ring, and that is the correct
         * trade: a ring the child's phone cannot explain is worse than one the
         * parent has to try again. It also covers the captive-portal case, where
         * a push can be delivered over a network that cannot reach Firestore —
         * there the snapshot would only ever come from cache, and a cached
         * snapshot is not evidence the call is still happening.
         */
        private const val LIVE_CONFIRM_MS = 6_000L

        /**
         * Fully-qualified name of the @hide
         * `android.app.RemoteServiceException$ForegroundServiceDidNotStartInTimeException`
         * (pass 3). The type is not in the public SDK, so `tryPromote`
         * matches it by name instead of naming it in a catch clause.
         */
        private const val TIMEOUT_EXCEPTION_CLASS_NAME =
            "android.app.RemoteServiceException\$ForegroundServiceDidNotStartInTimeException"

        /**
         * The ONLY entry point for starting this service: from
         * [CallMessagingService.handleRing] on an FCM push. There is
         * deliberately no `BOOT_COMPLETED` restart of this service anywhere
         * in the app (pass 3, REA 2026-12-08): at targetSdk 35 a
         * `BOOT_COMPLETED` receiver may not launch a `phoneCall` foreground
         * service — the platform throws
         * `ForegroundServiceStartNotAllowedException`. Do not re-add one;
         * a missed call after a reboot is recovered by the next push, not
         * by a boot receiver.
         */
        fun startIncomingCall(context: Context, callId: String, seq: Int) {
            val intent = Intent(context, CallForegroundService::class.java)
                .putExtra(EXTRA_CALL_ID, callId)
                .putExtra(EXTRA_SEQ, seq)
            context.startForegroundService(intent)
        }

        /** Removes the ring notification if it is up (answered/declined in-app). */
        fun dismiss(context: Context) {
            if (!isRunning) return
            runCatching {
                context.startService(
                    Intent(context, CallForegroundService::class.java).setAction(ACTION_DISMISS)
                )
            }
        }

        @Volatile
        var isRunning: Boolean = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        shutDown()
        super.onTaskRemoved(rootIntent)
    }
}
