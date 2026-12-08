// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// ManifestLockScreenTest.kt — the manifest must not opt the activity onto
// the lock screen (audit M-20).
//
// K21, operator-found: while a call rang, the app kept drawing over the lock
// screen and the grown-up could not get past it to unlock their own phone.
// `MainActivity.onCreate` runtime-clears both flags
// (`setShowWhenLocked(false)` / `setTurnScreenOn(false)`, API 27+ guarded)
// — but the manifest STILL declared `android:showWhenLocked="true"` and
// `android:turnScreenOn="true"` on the activity, so the platform opted the
// activity in before `onCreate` ever ran and the runtime clear fought a
// declaration that had already taken effect. The manifest is the contract;
// the runtime calls are defence-in-depth, not the fix.
//
// These tests read the manifest itself (same `read()` fallback pattern as
// `QuietNotificationTest`: repo root, else the `app/` module dir), so a
// regression that re-adds either attribute fails here instead of on a
// locked phone.
package com.calldad

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ManifestLockScreenTest {

    private fun read(path: String): String {
        val file = listOf(File(path), File("app", path)).firstOrNull(File::exists)
        checkNotNull(file) { "could not find " + path }
        return file.readText()
    }

    private val manifest = read("src/main/AndroidManifest.xml")
    private val activity = read("src/main/java/com/calldad/MainActivity.kt")

    @Test
    fun manifestDoesNotOptMainActivityOntoTheLockScreen() {
        assertTrue(
            "the manifest must still declare MainActivity, or this test is vacuous",
            manifest.contains("android:name=\".MainActivity\"")
        )
        // Whole-file absence is exactly the claim: the attributes must not
        // appear anywhere in the manifest, in any form.
        assertFalse(
            "AndroidManifest.xml must not declare showWhenLocked — the manifest " +
                "opts the activity in before onCreate runs, so the runtime clear " +
                "in MainActivity cannot undo it",
            manifest.contains("showWhenLocked")
        )
        assertFalse(
            "AndroidManifest.xml must not declare turnScreenOn — same trap as " +
                "showWhenLocked: the declaration takes effect before onCreate",
            manifest.contains("turnScreenOn")
        )
    }

    @Test
    fun mainActivityStillClearsBothFlagsAtRuntime() {
        // Defence-in-depth, pinned so a future cleanup does not delete the
        // runtime calls along with the manifest attributes: if the manifest
        // ever regresses, the runtime clear is the second line of defence,
        // and if the platform ever re-reads the flags, both are off.
        assertTrue(
            "MainActivity must still runtime-clear showWhenLocked, or a manifest " +
                "regression has no second line of defence",
            activity.contains("setShowWhenLocked(false)")
        )
        assertTrue(
            "MainActivity must still runtime-clear turnScreenOn, or a manifest " +
                "regression has no second line of defence",
            activity.contains("setTurnScreenOn(false)")
        )
    }
}
