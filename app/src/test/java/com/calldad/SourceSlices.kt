// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// Test helper: guarded source slices for the regression suites (audit M-15).
//
// WHY THIS EXISTS. Kotlin's `substringAfter(delimiter)` returns the WHOLE
// string when the delimiter is absent, and `substringBefore` does the same;
// `indexOf` returns -1. A source-scan assertion built on any of those can
// therefore pass VACUOUSLY: rename or delete the anchored function and the
// slice silently widens to the whole file, where the asserted token usually
// still occurs somewhere. The kill-switch, notification and naming suites
// all carried that shape — ~50 sites across eight files — including two
// ordering asserts in `ConsentEnforcementRegressionTest` that passed with
// the liveness check GONE (-1 is `<` any ring position).
//
// Every helper here FAILS LOUDLY when its anchor is absent (`require`, with
// the missing marker named), so a refactor that voids a pin breaks the
// suite instead of greening it. A slice is only meaningful if you know
// where it starts AND where it ends (count braces) and you are reading
// CODE (strip comments) — see `functionBody`, moved here from
// `WiringRegressionTest`, which was the one file that already did this.
package com.calldad

object SourceSlices {

    /** Slice between two markers; fails loudly if either anchor is absent. */
    fun slice(source: String, startMarker: String, endMarker: String): String {
        val start = source.indexOf(startMarker)
        require(start >= 0) {
            "no '$startMarker' — this test is now vacuous and must be updated, not deleted"
        }
        val end = source.indexOf(endMarker, start + startMarker.length)
        require(end > start) {
            "no '$endMarker' after '$startMarker' — this test is now vacuous and must be updated, not deleted"
        }
        return source.substring(start, end)
    }

    /** Everything before [endMarker]; fails loudly if the marker is absent. */
    fun before(source: String, endMarker: String): String {
        val end = source.indexOf(endMarker)
        require(end >= 0) {
            "no '$endMarker' — this test is now vacuous and must be updated, not deleted"
        }
        return source.substring(0, end)
    }

    /** Everything after [startMarker]; fails loudly if the marker is absent. */
    fun after(source: String, startMarker: String): String {
        val start = source.indexOf(startMarker)
        require(start >= 0) {
            "no '$startMarker' — this test is now vacuous and must be updated, not deleted"
        }
        return source.substring(start + startMarker.length)
    }

    /**
     * Index of a token that MUST be present; fails loudly if absent.
     * Use before an ordering assert (`first < second`): a bare `indexOf`
     * returns -1 when the token is gone, and -1 is `<` anything, so the
     * ordering passes with the check it was meant to pin deleted.
     */
    fun requireIndex(source: String, token: String, fromIndex: Int = 0): Int {
        val at = source.indexOf(token, fromIndex)
        require(at >= 0) {
            "no '$token' — this test is now vacuous and must be updated, not deleted"
        }
        return at
    }

    /**
     * The body of the function whose declaration starts with [signature], with
     * COMMENTS STRIPPED.
     *
     * Brace-matched, so it cannot drift when an unrelated member is added or
     * reordered above it. Comments removed, so a KDoc that names the forbidden
     * construct in order to explain its absence is not read as its presence.
     *
     * Every "does this function still do the forbidden thing" assertion in
     * `WiringRegressionTest` used `substringAfter(sig).substringBefore(otherMarker)`,
     * and that is a trap twice over:
     *
     *  1. **`substringBefore` returns the ENTIRE remaining source when its
     *     delimiter is absent.** Moving the second marker silently widened the
     *     slice to the whole file.
     *  2. The forbidden token was then found *inside a comment* explaining why it
     *     must not appear — so `markVisibleAsRead()` and `BitmapFactory
     *     .decodeByteArray` were both reported as violations of code that
     *     correctly contained neither.
     *
     * Together those made two real regression checks into tests that could only
     * fail, and both had been failing silently behind a green gate. A slice is
     * only meaningful if you know where it ends (count braces) and you are
     * reading CODE (strip comments).
     */
    fun functionBody(source: String, signature: String): String {
        val start = source.indexOf(signature)
        require(start >= 0) {
            "no function starting with '$signature' — this test is now vacuous and " +
                "must be updated, not deleted"
        }
        // An EXPRESSION body (`fun f(): T = expr`) has no brace of its own, and
        // the first `{` after it belongs to something inside the expression — a
        // `filterNot { ... }` lambda, say. Brace-matching from there returns the
        // lambda and nothing else, which silently makes the slice useless.
        //
        // `prepend` is exactly that shape, so this is not hypothetical. Detect a
        // top-level `=` between the signature and the first `{` (paren-depth 0, so
        // a default-argument `=` does not count) and slice to the next member
        // declaration instead.
        val eq = topLevelAssignmentAfter(source, start)
        if (eq >= 0) {
            val end = Regex("""(?m)^\s{4}(?:private|internal|public|override|fun|val|var|@)""")
                .find(source, eq)?.range?.first ?: source.length
            return stripComments(source.substring(eq, end))
        }

        val open = source.indexOf('{', start)
        require(open >= 0) { "'$signature' has no body" }
        var depth = 0
        var i = open
        while (i < source.length) {
            when (source[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        return stripComments(source.substring(open + 1, i))
                    }
                }
            }
            i++
        }
        throw AssertionError("unbalanced braces after '$signature'")
    }

    /** Index of a `=` at paren depth 0 in [source] after [from], or -1. */
    private fun topLevelAssignmentAfter(source: String, from: Int): Int {
        var depth = 0
        var i = from
        while (i < source.length) {
            when (source[i]) {
                '(' -> depth++
                ')' -> depth--
                '=' -> if (depth == 0) return i
                '{', '\n' -> if (source[i] == '{') return -1 // block body, not an expression
            }
            i++
        }
        return -1
    }

    /** Comments out of a source slice. `//` first, so `//` inside `/* */` is safe. */
    private fun stripComments(src: String): String =
        src.replace(Regex("""(?m)//.*$"""), " ")
            .replace(Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), " ")
}
