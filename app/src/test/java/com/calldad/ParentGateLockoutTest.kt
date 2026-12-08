// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// Host tests for M-07: the ParentGate 3-strike counter survives re-entry.
//
// WHY THIS IS A SOURCE-SCAN TEST. The gate is a Compose screen over a
// DataStore; a host JVM test cannot compose it or drive the keypad. What
// can be pinned here is the wiring: strikes live in a DataStore
// (`ParentGateStore`), three of them lock the gate, the gate reads the
// locked state before offering a question, and a correct answer clears the
// count. The device proof — three wrong answers, reopen, still locked —
// is a human gate.
//
// GUARDED SLICES (audit M-15). Every slice requires its anchors to exist;
// a renamed or deleted function fails loudly instead of passing vacuously.
package com.calldad

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ParentGateLockoutTest {

    private fun read(path: String): String {
        val file = listOf(File(path), File("app", path)).firstOrNull(File::exists)
        checkNotNull(file) { "could not find " + path }
        return file.readText()
    }

    private val gate = read("src/main/java/com/calldad/ui/components/ParentGate.kt")
    private val store = read("src/main/java/com/calldad/ui/components/ParentGateStore.kt")

    @Test
    fun strikesLiveInDataStoreNotInMemory() {
        assertTrue(
            "strikes must be persisted in a DataStore, or re-entry still resets them",
            store.contains("preferencesDataStore(\"parent_gate\")")
        )
        assertTrue(
            "the store must record wrong answers durably",
            store.contains("fun recordWrongAnswer")
        )
        assertTrue(
            "the gate must read the persisted state, not a remember",
            gate.contains("store.observeState()")
        )
        assertTrue(
            "no in-memory strike counter may remain in the gate",
            !gate.contains("mutableIntStateOf(0)")
        )
    }

    @Test
    fun threeStrikesLockTheGate() {
        assertTrue(
            "the lockout threshold must be three strikes",
            store.contains("MAX_STRIKES = 3")
        )
        assertTrue(
            "three strikes must set a lockout timestamp",
            store.contains("LOCKED_UNTIL")
        )
        assertTrue(
            "the gate must close on the third strike",
            gate.contains("ParentGateStore.MAX_STRIKES")
        )
    }

    @Test
    fun lockedGateOffersNoQuestion() {
        assertTrue(
            "the gate must check the locked state before showing a question",
            gate.contains("isLocked(now)")
        )
        assertTrue(
            "a locked gate must say so instead of asking the question",
            gate.contains("Too many wrong answers")
        )
    }

    @Test
    fun correctAnswerClearsStrikes() {
        assertTrue(
            "a correct answer must clear the persisted strike state",
            gate.contains("store.clearOnUnlock()")
        )
        assertTrue(
            "the store must have a clear path",
            store.contains("fun clearOnUnlock()")
        )
    }
}
