#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Prove the repo's own gates can actually FAIL.

`tools/verify_project.py` and the unit suite both reported green in this project
on a tree where real bugs exist. Three separate times:

  - the `gate` tool printed GREEN from a tree where
    `compileParentDebugKotlin` was failing;
  - nine defects shipped through five green gates, four of them features a child
    could not use;
  - a duplicated brace in `ChatViewModel.init` made the app uncompilable, and the
    full gate suite still said GATES GREEN.

Green is only meaningful if it has been seen to go red. This injects a known
defect, asserts the gate FAILS, restores the file byte-for-byte, and asserts green
returns.

## Why the injected defect is a BRACE

An earlier version of this file injected a literal control byte into a comment,
which `verify_project.py` catches by reading bytes. That proved the *scanner*
works, and it proved nothing about the *Kotlin compiler*. The duplicated-brace bug
is exactly the class that walked straight through: a bracket-balance error is
invisible in a diff review, produces forty cascading `Unresolved reference`
symptoms rather than one clear one, and is the single most common way a large
agent-made edit breaks a file.

So the default probe is a compile-breaking syntax error in a .kt file, and it
asserts the gate notices via the COMPILER -- not via a lint rule, not via a byte
scan. `tools/verify_project.py` additionally keeps a byte-level control-byte
check for the narrower hazard it is actually good at finding.
"""
import subprocess
import sys
import time

import os
from pathlib import Path

# Resolved from this file's own location, not a hardcoded drive path:
# the previous version only ran from C:\Call-Dad with a venv at a fixed
# path. CALLDAD_ROOT / CALLDAD_PYTHON override, for a lane that keeps
# the repo or the venv somewhere else.
ROOT = Path(os.environ.get("CALLDAD_ROOT") or Path(__file__).resolve().parents[1])
PY = os.environ.get("CALLDAD_PYTHON") or sys.executable
GRADLE = "gradlew.bat" if (ROOT / "gradlew.bat").exists() else "gradlew"
# Documented Android Studio jbr (see .opencode/tools/gate.ts); JAVA_HOME
# or CALLDAD_JBR wins when set.
JBR_DEFAULT = r"C:\android\Android Studio\jbr"

# A small, harmless, well-tested file. Editing a leaf keeps the blast radius of a
# failed restore obvious.
TARGET = "app/src/main/java/com/calldad/helper/KeywordBot.kt"

# Duplicated opening brace: a brace-balance error, deliberately. Not an
# unresolvable symbol -- that could fail for an unrelated reason and make the
# proof ambiguous.
INJECT = "}\n"


def run_gate():
    """The full standing gate, exactly as the lane runs it.

    verify + unit + lint + functions + rules + config — the same set the
    `gate` tool runs for 'all' (see .opencode/tools/gate.ts). The previous
    version of this function ran verify + unit only while its docstring
    claimed "verify + unit + lint, exactly as the lane runs it": a gate that
    can go red in lint, functions, rules or config was being "proven" by a
    script that never ran those steps.

    Deliberately NOT the `gate` TOOL. That tool is a TypeScript wrapper whose
    own caching behaviour is one of the things under suspicion (see the module
    docstring), so proving *it* bites is a separate experiment. This proves
    the underlying commands bite, which is the thing a reader actually cares
    about.

    Returns a dict: step name -> (returncode, combined output). A step that
    cannot run at all (no JVM for the rules emulator, no node) returns
    code 2 with the reason in its output, so a missing gate reads as a
    failed baseline, never as a pass.
    """
    results = {}

    def run_step(name, argv, timeout, env=None, cwd=None):
        merged_env = dict(os.environ)
        if env:
            merged_env.update(env)
        try:
            proc = subprocess.run(
                argv, cwd=cwd or ROOT, capture_output=True, text=True,
                timeout=timeout, env=merged_env,
            )
            results[name] = (proc.returncode, proc.stdout + "\n" + proc.stderr)
        except FileNotFoundError as exc:
            results[name] = (2, "cannot run %s: %s" % (" ".join(argv), exc))
        except subprocess.TimeoutExpired:
            results[name] = (2, "%s timed out after %ds" % (name, timeout))

    run_step("verify", [PY, "tools/verify_project.py"], 180)
    run_step("unit", [GRADLE, ":app:testParentDebugUnitTest",
                      ":app:testChildDebugUnitTest",
                      "--no-daemon", "--console=plain"], 3600)
    run_step("lint", [GRADLE, ":app:lintParentDebug", ":app:lintChildDebug",
                      "--no-daemon", "--console=plain"], 3600)
    # Explicit file list, not `node --test functions/`. The directory form
    # treats the directory as a test file on node v24 and fails, and an
    # omitted file is a silently unrun suite (ring + clip was 13 tests;
    # push.test.js makes 17).
    run_step("functions", ["node", "--test",
                           "functions/ring.test.js", "functions/clip.test.js",
                           "functions/push.test.js"], 300)
    # The rules emulator needs a JVM. JAVA_HOME (or CALLDAD_JBR) wins; the
    # documented Android Studio jbr is the fallback; without either the
    # step fails the baseline loudly instead of being skipped quietly —
    # the rules are the app's security boundary, not optional decoration.
    jbr = os.environ.get("CALLDAD_JBR") or os.environ.get("JAVA_HOME") or JBR_DEFAULT
    if jbr and Path(jbr).is_dir():
        rules_env = dict(os.environ)
        rules_env["JAVA_HOME"] = jbr
        rules_env["Path"] = str(Path(jbr) / "bin") + ";" + rules_env.get("Path", "")
        run_step("rules", ["npx", "firebase", "emulators:exec", "--only",
                           "firestore", "--project", "demo-calldad",
                           '"node --test tools/rules-test/rules.test.js"'],
                 900, env=rules_env)
    else:
        results["rules"] = (
            2, "no JVM found (set JAVA_HOME or CALLDAD_JBR to the Android "
            "Studio jbr, e.g. %s) — the rules emulator cannot run, so the "
            "baseline is not green" % JBR_DEFAULT)
    run_step("config", [PY, "tools/validate_opencode_config.py"], 180)
    return results


def brief(label, results):
    """One line per step, then the failing lines of verify's own output."""
    failed = [name for name, (rc, _) in results.items() if rc != 0]
    status = "GATE PASS" if not failed else "GATE FAIL (%s)" % ", ".join(failed)
    summary = "  ".join("%s=%d" % (name, rc) for name, (rc, _) in results.items())
    print("  %-28s %s  -> %s" % (label, summary, status))
    for line in results["verify"][1].splitlines():
        if line.strip().startswith("-"):
            print("      %s" % line.strip())


def main():
    target = ROOT / TARGET
    with open(target, "rb") as fh:
        original = fh.read()

    print("baseline (this takes a couple of minutes):")
    baseline = run_gate()
    if any(rc != 0 for rc, _ in baseline.values()):
        print("BASELINE IS ALREADY FAILING -- fix that before trusting this proof:")
        brief("baseline", baseline)
        return 1
    brief("baseline", baseline)

    print("\ninjecting a DUPLICATED BRACE into %s:" % TARGET)
    print("    this is a brace-balance error, not a missing import -- a missing")
    print("    symbol could fail for an unrelated reason and muddy the proof.")
    try:
        with open(target, "wb") as fh:
            fh.write(INJECT.encode("ascii") + original)

        injected = run_gate()
        brief("injected", injected)
        u_rc, u_out = injected["unit"]

        if u_rc == 0:
            print("\nPROOF FAILED: the unit gate passed a tree that does not compile.")
            print("This is the exact failure being hunted: a green gate over a")
            print("broken app. Do not trust the gate until this goes red.")
            return 1
        # The compiler must be what complained. A byte-level scanner catching it
        # instead would mean the proof is measuring the wrong thing.
        #
        # Gradle prints its diagnostics to whichever stream the rich console picks
        # and truncates the head of a long run, so accept any of the shapes it
        # uses rather than one literal string -- but require one of them, so a
        # failure for some unrelated reason cannot pass as a proof.
        evidence = ("e: ", "Compilation error",
                    "compileParentDebugKotlin", "compileChildDebugKotlin")
        if not any(tok in u_out for tok in evidence):
            print("\nPROOF INCONCLUSIVE: unit failed but not via the compiler.")
            print("gradle output tail:")
            for line in u_out.splitlines()[-25:]:
                print("      %s" % line)
            return 1
        print("\n  evidence the compiler was the cause:")
        for line in u_out.splitlines():
            if line.startswith("e: ") or "compile" in line and "Kotlin" in line:
                print("      %s" % line.strip())
                break
        else:
            print("      (gradle reported the Kotlin compile task failed)")
    finally:
        with open(target, "wb") as fh:
            fh.write(original)
        time.sleep(0.5)

    restored = run_gate()
    brief("restored", restored)
    if any(rc != 0 for rc, _ in restored.values()):
        print("\nPROOF FAILED: gate did not return to green after restore.")
        return 1
    with open(target, "rb") as fh:
        if fh.read() != original:
            print("\nPROOF FAILED: the file was not restored byte-for-byte.")
            return 1

    print("\nPROVEN: a non-compiling tree turns the gate RED, and it comes back")
    print("green. Run this after changing anything about how the gate works.")
    return 0


if __name__ == "__main__":
    sys.exit(main())