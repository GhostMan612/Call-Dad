// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// SourceSliceGuardTest.kt — the negative controls for the M-15 guards.
//
// These tests prove the guards BITE: every `SourceSlices` helper must FAIL
// LOUDLY when its anchor is absent, instead of returning the whole file
// (what `substringAfter`/`substringBefore` do) or -1 (what `indexOf` does).
// If any of these tests starts passing the wrong way — i.e. a helper stops
// throwing — the regression suites it protects are green for nothing.
package com.calldad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SourceSliceGuardTest {

    @Test
    fun sliceFailsWhenEitherMarkerIsAbsent() {
        val source = "fun a() { ring() } fun b() { stop() }"
        // Start marker absent: substringAfter would have returned the whole file.
        try {
            SourceSlices.slice(source, "fun missing()", "fun b()")
            fail("slice must fail when the start marker is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        // End marker absent: substringBefore would have returned the whole file.
        try {
            SourceSlices.slice(source, "fun a()", "fun missing()")
            fail("slice must fail when the end marker is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        // Both present: the slice is exactly the anchored region.
        assertEquals(" { ring() } ", SourceSlices.slice(source, "fun a()", "fun b()"))
    }

    @Test
    fun afterAndBeforeFailWhenTheirMarkerIsAbsent() {
        val source = "fun a() { ring() }"
        try {
            SourceSlices.after(source, "fun missing()")
            fail("after must fail when its marker is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        try {
            SourceSlices.before(source, "fun missing()")
            fail("before must fail when its marker is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        assertTrue(SourceSlices.after(source, "fun a()").contains("ring()"))
        assertTrue(SourceSlices.before(source, "ring()").contains("fun a()"))
    }

    @Test
    fun requireIndexFailsInsteadOfReturningMinusOne() {
        val source = "fun a() { ring() }"
        // -1 < any position, so a bare indexOf ordering assert passes with
        // the checked call deleted. requireIndex must throw instead.
        try {
            SourceSlices.requireIndex(source, "decisionNow(")
            fail("requireIndex must fail when the token is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        assertTrue(SourceSlices.requireIndex(source, "ring()") >= 0)
    }

    @Test
    fun functionBodyFailsWhenTheFunctionIsGone() {
        val source = "fun a() { ring() }\nfun b() { stop() }"
        try {
            SourceSlices.functionBody(source, "fun missing()")
            fail("functionBody must fail when the function is absent")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        // And when present it returns the brace-matched body, comments stripped.
        val body = SourceSlices.functionBody(source, "fun a()")
        assertTrue(body.contains("ring()"))
        assertTrue(!body.contains("stop()"))
    }
}
