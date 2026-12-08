// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// Host tests for the Contract 10 PTT honesty fixes (ADR-016 follow-up).
//
// WHY THIS IS A SOURCE-SCAN TEST AND NOT A BEHAVIOUR TEST.
// VoiceClipPttEngine needs a real Context, MediaRecorder, MediaPlayer and a
// live Firestore instance, so its branches are not reachable from a host JVM
// test. Rather than assert tautologies about logic copied into the test (a
// green test that passes no matter what the engine does — the exact defect
// this contract exists to kill), these tests read the engine's own source
// and assert the invariants that were previously violated. If a future edit
// reintroduces any of them, the gate goes red.
//
// The behavioural proof of each invariant is the Contract 10 device matrix in
// blueprints/CHECKPOINTS.md. These are the cheap tripwire.
package com.calldad

import com.calldad.ptt.PttAudioState
import com.calldad.ptt.PttFailureKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PttHonestyTest {

    private val engine = readEngine()

    private fun readEngine(): String {
        val candidates = listOf(
            "src/main/java/com/calldad/ptt/VoiceClipPttEngine.kt",
            "app/src/main/java/com/calldad/ptt/VoiceClipPttEngine.kt"
        )
        val file = candidates.map(::File).firstOrNull(File::exists)
        checkNotNull(file) { "VoiceClipPttEngine.kt not found from ${File(".").absolutePath}" }
        return file.readText()
    }

    // ---- "SENT!" must mean the write actually left the device ----

    @Test
    fun uploadIsAwaited_soAnOfflineSendCannotReportSuccess() {
        // Was: `.add(...)` discarded, so `runCatching` only ever caught the
        // synchronous path and the child got a green "SENT!" for a write that
        // was queued, offline, or rejected by un-deployed rules.
        assertTrue(
            "the ptt upload must be awaited, found no .await() on the add()",
            engine.contains("collection(\"ptt\").add(") ||
                engine.contains("collection(\"ptt\")\n")
        )
        assertTrue(
            "the ptt add() must be awaited before reporting success",
            Regex("""\.add\([\s\S]{0,400}?\)\s*\.await\(\)""").containsMatchIn(engine)
        )
    }

    // ---- delete only after a clip actually played ----

    @Test
    fun deletionIsGatedOnPlaybackCompletion() {
        // Was: `if (roomId != null) deleteClip(...)` ran unconditionally after
        // a runCatching, so a decode failure, a ring interrupt, and the
        // 30-minute staleness sweep each destroyed an unheard message.
        assertTrue(
            "deleteClip must be guarded by a playback-success check",
            Regex("""if\s*\(\s*played\s*\)[\s\S]{0,200}?deleteClip""").containsMatchIn(engine)
        )
        assertFalse(
            "a bare unconditional deleteClip must not exist in the play loop",
            Regex("""_incoming\.value = PttAudioState\.Idle\s*\n\s*if \(roomId != null\) deleteClip""")
                .containsMatchIn(engine)
        )
    }

    @Test
    fun stalenessSweepNoLongerDestroysUnplayedClips() {
        // Was: a clip older than MAX_CLIP_AGE_MS was deleteClip'd without ever
        // entering the play queue — six bedtime messages, each confirmed
        // "SENT!", silently annihilated.
        assertFalse(
            "no age-based clip deletion is allowed",
            engine.contains("MAX_CLIP_AGE_MS")
        )
    }

    @Test
    fun aFailedDeleteReleasesTheIdSoItCanBeRetried() {
        // Was: `deleteClip` had no failure path, so a failed delete left the
        // id in seenClips and the doc became a permanent orphan.
        assertTrue(
            "a failed delete must drop the id from seenClips",
            engine.contains("seenClips.remove(clipId)")
        )
    }

    @Test
    fun listenerErrorsSurfaceInsteadOfBeingSwallowed() {
        // Was: `if (err != null || snap == null) return@addSnapshotListener` —
        // a dead walkie-talkie was indistinguishable from a quiet parent.
        assertFalse(
            "the listener error path must not return silently",
            Regex("""if \(err != null \|\| snap == null\) return@addSnapshotListener""")
                .containsMatchIn(engine)
        )
        assertTrue(
            "a listener failure must emit PttAudioState.Error",
            Regex("""PttAudioState\.Error\(""")
                .let { engine.contains(it) }
        )
    }

    // ---- the 15s cap must not blame the child ----

    @Test
    fun maxDurationHasAnInfoListener_soTheCapIsNotSilent() {
        // Was: setMaxDuration(15_000) with no setOnInfoListener. The recorder
        // self-stopped, stop() then threw, the bytes were deleted, and the
        // child was told they failed to hold the button — after watching a
        // red "TALKING" screen for 30 seconds.
        assertTrue("setMaxDuration is present", engine.contains("setMaxDuration(MAX_CLIP_MS)"))
        assertTrue(
            "setMaxDuration must be paired with setOnInfoListener",
            engine.contains("setOnInfoListener")
        )
        assertTrue(
            "the cap must be tracked",
            engine.contains("recordLimitReached")
        )
    }

    // ---- the bytes must survive a size failure ----

    @Test
    fun bytesAreReadBeforeTheFileIsDestroyed() {
        // Was: `file.readBytes().also { file.delete() }` then the size check —
        // an over-size clip destroyed the recording before deciding it was
        // over-size.
        val readIdx = engine.indexOf("readBytes()")
        val deleteIdx = engine.indexOf("file.delete()", readIdx)
        val sizeIdx = engine.indexOf("MAX_CLIP_BYTES) error", readIdx)
        assertTrue("readBytes() not found", readIdx >= 0)
        assertTrue("the size check must come after the read, not after a delete", sizeIdx > readIdx)
        assertTrue("the file must be deleted explicitly, not via .also{}", deleteIdx > readIdx)
        assertFalse(
            "readBytes must not delete the file inline",
            engine.contains("readBytes().also { file.delete() }")
        )
    }

    // ---- the press/release race ----

    @Test
    fun aNewPressIsBlockedWhileASendIsStillResolving() {
        // Was: isTransmitting cleared synchronously on release, so an
        // impatient press-release-press recorded nothing and then shipped the
        // PREVIOUS clip under the new press's confirmation.
        val vm = readViewModel()
        assertTrue(
            "onPress must also guard on isSending",
            Regex("""fun onPress\(\) \{\s*\n\s*if \(_state\.value\.isTransmitting \|\| _state\.value\.isSending\) return""")
                .containsMatchIn(vm)
        )
    }

    private fun readViewModel(): String {
        val candidates = listOf(
            "src/main/java/com/calldad/ui/screens/PttViewModel.kt",
            "app/src/main/java/com/calldad/ui/screens/PttViewModel.kt"
        )
        val file = candidates.map(::File).firstOrNull(File::exists)
        checkNotNull(file) { "PttViewModel.kt not found" }
        return file.readText()
    }

    // ---- the end of the child's sentence must survive the release ----

    @Test
    fun releasingWaitsForTheEncoderToDrain() {
        // Was: stopTransmitting() called recorder.stop() the instant the finger
        // lifted. MediaRecorder finalises the MPEG-4 container at once and an
        // AAC encoder still holds a priming delay plus unsent frames, so the
        // end of the last word was thrown away on EVERY message. Device-proven
        // 2026-09-30: PTT worked both ways but clipped at the end.
        //
        // Match the real stop call, not the prose: this file's own comment says
        // "MediaRecorder.stop() finalises ...", and a naive indexOf("r.stop()")
        // hits THAT first and reports a false failure.
        val body = SourceSlices.functionBody(engine, "override suspend fun stopTransmitting()")
        val stopIdx = body.indexOf("runCatching { r.stop() }")
        val drainIdx = body.indexOf("delay(ENCODER_DRAIN_MS)")
        assertTrue("the real r.stop() call not found", stopIdx >= 0)
        assertTrue("the drain delay not found", drainIdx >= 0)
        assertTrue(
            "the recorder must not be stopped before the encoder drain delay",
            drainIdx < stopIdx
        )
    }

    @Test
    fun theDrainIsSkippedWhenTheCapAlreadyFinalisedTheClip() {
        // A clip that hit MAX_CLIP_MS is already stopped by the platform;
        // calling stop() again throws. The drain must not run in that case,
        // because the value it guards is the one stop() itself sets.
        assertTrue(
            "the drain must be conditional on !recordLimitReached",
            Regex("""if \(!recordLimitReached\) delay\(ENCODER_DRAIN_MS\)""")
                .containsMatchIn(engine)
        )
    }

    @Test
    fun theDrainIsShortEnoughToStayInsideTheClipCap() {
        // The tail must not push a normal clip past MAX_CLIP_MS, and must be
        // long enough to cover the ~128ms AAC priming delay plus a few frames.
        // NOTE: MAX_CLIP_MS is written 15_000, so the pattern must tolerate the
        // underscore or it silently parses as 15 and every comparison is a lie.
        val drain = Regex("""const val ENCODER_DRAIN_MS = (\d[\d_]*)L""")
            .find(engine)?.groupValues?.get(1)?.replace("_", "")?.toLongOrNull()
        assertTrue("ENCODER_DRAIN_MS not found as a Long literal", drain != null)
        val cap = Regex("""const val MAX_CLIP_MS = (\d[\d_]*)""")
            .find(engine)?.groupValues?.get(1)?.replace("_", "")?.toLongOrNull()
        assertTrue("MAX_CLIP_MS not found", cap != null)
        assertTrue("MAX_CLIP_MS must be 15000, parsed $cap", cap == 15_000L)
        assertTrue(
            "the drain ($drain ms) must be well inside the cap ($cap ms)",
            drain != null && cap != null && drain < cap / 4
        )
        assertTrue(
            "the drain must exceed the ~128ms AAC priming delay",
            drain != null && drain >= 300
        )
    }

    // ---- the contract types must stay reachable ----

    @Test
    fun pttErrorStateIsDeclaredAndReachable() {
        // Was: PttAudioState.Error was declared and handled by the ViewModel
        // but never constructed by any production code — a wired channel with
        // no door, which is how the walkie-talkie could fail silently.
        assertTrue(
            "PttAudioState.Error must remain part of the sealed interface",
            PttAudioState::class.java.declaredClasses.any { it.simpleName == "Error" }
        )
    }

    @Test
    fun pttFailureKindsStillCoverTheContract() {
        val kinds = PttFailureKind.entries.map { it.name }.toSet()
        listOf(
            "AUDIO_CONTENDED",
            "PERMISSION_DENIED",
            "AUDIO_FOCUS_LOST",
            "ENGINE_UNAVAILABLE",
            "TRANSPORT_ERROR",
            "UNKNOWN"
        ).forEach { assertTrue("missing PttFailureKind.$it", kinds.contains(it)) }
    }

    // ---- the receive queue must be bounded while revoked (m-04) ----

    @Test
    fun theReceiveQueueIsBounded() {
        // Was: Channel.UNLIMITED. A revoked phone queued voice clips without
        // end (each up to MAX_CLIP_BYTES) while the player waited out the
        // gate — unbounded memory for messages nobody may ever hear.
        assertFalse(
            "the PTT receive queue must not be UNLIMITED",
            engine.contains("Channel.UNLIMITED")
        )
        assertTrue(
            "the receive queue must drop the oldest buffered clip when full",
            engine.contains("BufferOverflow.DROP_OLDEST")
        )
        assertTrue(
            "the receive queue bound must be 16 clips (16 x 200KB ≈ 3.2MB)",
            engine.contains("MAX_QUEUED_CLIPS = 16")
        )
    }

    @Test
    fun theListenerGatesEachClipWhileRevoked() {
        // Was: inboundAllowed was checked only when the listener ATTACHED. A
        // revocation landing after attach kept queueing clips straight into
        // the player. The gate must be per event, BEFORE the clip is marked
        // seen — otherwise the skipped clip is never swept on re-allow.
        val listener = SourceSlices.slice(engine, "addSnapshotListener", "private fun deleteClip")
        val gateAt = SourceSlices.requireIndex(listener, "if (!inboundAllowed) continue")
        val seenAt = SourceSlices.requireIndex(listener, "seenClips.add(doc.id)")
        assertTrue(
            "the per-event gate must come BEFORE the clip is marked seen",
            gateAt < seenAt
        )
    }

    @Test
    fun reAllowReattachesTheListenerAndSeenSurvivesTheRoom() {
        // The per-event gate above only works if re-allow re-attaches the
        // listener (the fresh snapshot sweeps the skipped clips) and if the
        // seen set is NOT cleared on every attach (which would re-queue clips
        // already buffered or already played).
        val gate = SourceSlices.functionBody(engine, "fun setInboundAllowed(allowed: Boolean)")
        assertTrue(
            "re-allowing must re-attach the listener to sweep missed clips",
            gate.contains("listenForClips(pair)")
        )
        val guardAt = SourceSlices.requireIndex(engine, "if (p?.roomId != lastListenedRoomId)")
        val clearAt = SourceSlices.requireIndex(engine, "seenClips.clear()")
        assertTrue(
            "seenClips must be cleared only when the room changes, not on every attach",
            guardAt < clearAt && clearAt - guardAt < 200
        )
    }
}
