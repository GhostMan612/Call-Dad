// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// ui/components/ParentGateStore.kt — persistent ParentGate strike state
// Location: app/src/main/java/com/calldad/ui/components/ParentGateStore.kt
package com.calldad.ui.components

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.parentGateStore: DataStore<Preferences> by
    preferencesDataStore("parent_gate")

/**
 * M-07: the ParentGate strike count, persisted.
 *
 * The gate's 3-strike counter used to live in a `remember` — it reset every
 * time the gate was reopened, so three guesses per open with unlimited opens
 * brute-forced a two-digit multiplication (products 72–171) in a few dozen
 * reopens. The counter now lives in DataStore, next to the peer store, and
 * survives re-entry, recomposition and process death.
 *
 * Three strikes lock the gate for [LOCKOUT_MS]. A lockout that has expired
 * resets the count on the next wrong answer, so an old lockout does not
 * permanently brick the gate for the grown-up who owns the phone. A correct
 * answer clears all state: the gate forgets the guesses, not the grown-up.
 *
 * Plaintext by the same decision as `SecurePeerStore` (ADR-018): a strike
 * count is not a secret, and the lockout is a delay, not an authentication.
 * Deleting app data resets it — accepted, and the same as every other
 * DataStore state in this app.
 */
class ParentGateStore(private val context: Context) {

    data class GateState(val strikes: Int, val lockedUntilMs: Long) {
        fun isLocked(nowMs: Long): Boolean = lockedUntilMs > nowMs
    }

    fun observeState(): Flow<GateState> =
        context.parentGateStore.data.map {
            GateState(
                strikes = it[STRIKES] ?: 0,
                lockedUntilMs = it[LOCKED_UNTIL] ?: 0L
            )
        }

    suspend fun currentState(): GateState = observeState().first()

    /**
     * Records one wrong answer and returns the state after it. A lockout
     * that already expired restarts the count at 1 instead of re-locking
     * on the first guess after it.
     */
    suspend fun recordWrongAnswer(nowMs: Long = System.currentTimeMillis()): GateState {
        var result = GateState(0, 0L)
        context.parentGateStore.edit { prefs ->
            val lockedUntil = prefs[LOCKED_UNTIL] ?: 0L
            val strikes = if (lockedUntil != 0L && lockedUntil <= nowMs) {
                prefs.remove(LOCKED_UNTIL)
                1
            } else {
                (prefs[STRIKES] ?: 0) + 1
            }
            prefs[STRIKES] = strikes
            prefs[LAST_WRONG_AT] = nowMs
            if (strikes >= MAX_STRIKES) {
                prefs[LOCKED_UNTIL] = nowMs + LOCKOUT_MS
            }
            result = GateState(strikes, prefs[LOCKED_UNTIL] ?: 0L)
        }
        return result
    }

    /** A correct answer clears all strike state. */
    suspend fun clearOnUnlock() {
        context.parentGateStore.edit { it.clear() }
    }

    companion object {
        /** Wrong answers before the gate locks. */
        const val MAX_STRIKES = 3

        /**
         * Lockout after [MAX_STRIKES] wrong answers. Ten minutes: long
         * enough that guessing through is not a game, short enough that a
         * grown-up who fat-fingered the keypad is not locked out of their
         * own phone for the evening. A duration, not a decision — Glenn can
         * retune it without touching the mechanism.
         */
        const val LOCKOUT_MS = 10 * 60_000L

        private val STRIKES = intPreferencesKey("strikes")
        private val LOCKED_UNTIL = longPreferencesKey("locked_until_ms")
        private val LAST_WRONG_AT = longPreferencesKey("last_wrong_at_ms")
    }
}
