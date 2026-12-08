import { tool } from "@opencode-ai/plugin"
import { spawnSync } from "node:child_process"

const PY = "C:\\venv-hub\\venv\\Scripts\\python.exe"

/**
 * Java for the Firestore emulator, per AGENTS.md ("Android Studio `jbr`").
 *
 * This exists because of a real failure, not a hypothetical one. The emulator
 * refuses to start without a JVM, it does so by exiting non-zero, and the gate
 * simply had no `rules` suite at all -- so an entire security gate could go
 * unreported while the tool printed "GATES GREEN". Hardcoding the documented
 * path is the fix that makes the suite actually run in this lane.
 */
const JBR = "C:\\android\\Android Studio\\jbr"

import { existsSync, readdirSync, readFileSync } from "node:fs"
import { join } from "node:path"

/**
 * M-19: exit code 0 is not a verdict. Gradle exits 0 on a suite that ran
 * ZERO tests (a misconfigured filter, a deleted test class), node exits 0
 * on a `--test` run whose summary lines were never read, and the rules
 * emulator exits 0 on a run whose `# pass` count was never compared. Every
 * gate below therefore parses its own machine-readable output and requires
 * the counts to agree with green — a PASS now means "the expected tests
 * ran and none failed", not "something exited 0".
 */

/** `node --test` summary lines: `# pass 17`, `# fail 0`, `# tests 17`. */
function parseNodeCounts(text: string): { pass: number; fail: number; tests: number } | null {
  const get = (key: string): number | null => {
    const m = text.match(new RegExp(`^# ${key} (\\d+)$`, "m"))
    return m ? Number(m[1]) : null
  }
  const pass = get("pass")
  const fail = get("fail")
  const tests = get("tests")
  if (pass === null || fail === null || tests === null) return null
  return { pass, fail, tests }
}

/** Sum JUnit `<testsuite tests/failures/errors>` attributes across a results dir. */
function sumJUnit(dir: string): { tests: number; failures: number; errors: number } | null {
  if (!existsSync(dir)) return null
  let tests = 0
  let failures = 0
  let errors = 0
  let files = 0
  for (const name of readdirSync(dir)) {
    if (!name.endsWith(".xml")) continue
    const text = readFileSync(join(dir, name), "utf8")
    const tag = text.match(/<testsuite\b[^>]*>/)
    if (!tag) return null
    const attr = (key: string): number | null => {
      const m = tag[0].match(new RegExp(`${key}="(\\d+)"`))
      return m ? Number(m[1]) : null
    }
    const t = attr("tests")
    const f = attr("failures")
    const e = attr("errors")
    if (t === null || f === null || e === null) return null
    tests += t
    failures += f
    errors += e
    files++
  }
  if (files === 0) return null
  return { tests, failures, errors }
}

/** Count `severity="Error"` issues in a lint XML report. Null when unreadable. */
function countLintErrors(file: string): number | null {
  if (!existsSync(file)) return null
  const text = readFileSync(file, "utf8")
  return (text.match(/severity="Error"/g) ?? []).length
}

type Run = { code: number; out: string; err: string }

function run(
  argv: string[],
  cwd: string,
  timeoutMs = 900_000,
  env?: Record<string, string>,
): Run {
  const r = spawnSync(argv[0], argv.slice(1), {
    cwd,
    encoding: "utf8",
    timeout: timeoutMs,
    maxBuffer: 64 * 1024 * 1024,
    shell: true,
    windowsHide: true,
    env: env ? { ...process.env, ...env } : process.env,
  })
  return {
    code: r.status ?? -1,
    out: r.stdout ?? "",
    err: r.stderr ?? (r.error ? String(r.error) : ""),
  }
}

function tail(text: string, n = 25): string {
  const lines = text.split(/\r?\n/).filter((l) => l.trim().length > 0)
  return lines.slice(-n).join("\n")
}

function cmdline(argv: string[]): string {
  return argv.join(" ")
}

export default tool({
  description:
    "Run the Call-Dad repo verification gate for this lane. Executes tools/verify_project.py, the flavored unit-test and lint tasks, the Cloud Function test, AND the Firestore rules emulator suite. Refuses any assemble/install/connected/deploy command. Reports PASS/FAIL/SKIPPED per gate; a skipped SECURITY gate is called out in the verdict rather than reported as green.",
  args: {
    gate: tool.schema
      .enum(["verify", "unit", "lint", "functions", "rules", "all"])
      .default("all")
      .describe(
        "Which gate to run. 'all' = verify + unit + lint + functions + rules (emulator).",
      ),
    gradle_timeout_minutes: tool.schema
      .number()
      .default(20)
      .describe("Timeout for gradle tasks in minutes."),
  },
  async execute(args, context) {
    const cwd = context.directory || context.worktree
    const want = new Set(
      args.gate === "all"
        ? ["verify", "unit", "lint", "functions", "rules"]
        : [args.gate],
    )
    const results: string[] = []
    let failed = 0
    let skipped = 0

    if (want.has("verify")) {
      const r = run([PY, "tools\\verify_project.py"], cwd, 180_000)
      if (r.code === 0) results.push(`verify: PASS\n${tail(r.out, 5)}`)
      else {
        failed++
        results.push(`verify: FAIL (exit ${r.code})\n${tail(r.out || r.err, 30)}`)
      }
    }

    const gradleTasks: Record<string, string[]> = {
      unit: [":app:testParentDebugUnitTest", ":app:testChildDebugUnitTest"],
      lint: [":app:lintParentDebug", ":app:lintChildDebug"],
    }

    for (const key of ["unit", "lint"] as const) {
      if (!want.has(key)) continue
      const argv = [
        "gradlew.bat",
        ...gradleTasks[key],
        "--no-daemon",
        "--console=plain",
      ]
      const r = run(argv, cwd, args.gradle_timeout_minutes * 60_000)
      const label = key === "unit" ? "unit tests" : "lint"
      if (r.code !== 0) {
        failed++
        // Concatenate, never `out || err`. Kotlin writes its `e:` diagnostics to
        // stderr while Gradle writes task lines to stdout, so `||` silently kept
        // the task lines and threw away the only output that said what was
        // wrong -- a FAIL with no reason in it. This gate reported GREEN while
        // compileParentDebugKotlin was failing, and this line is half of why.
        const full = `${r.out}\n${r.err}`
        // 200 lines: a Kotlin compile failure prints a wall of task lines before
        // the diagnostics, and a short tail truncates the error away, which is a
        // lid rather than a tail.
        results.push(`${label}: FAIL (exit ${r.code})\n${cmdline(argv)}\n${tail(full, 200)}`)
        continue
      }
      // Exit 0 is not a verdict (M-19): the counts must agree with green.
      if (key === "unit") {
        const flavors = ["testParentDebugUnitTest", "testChildDebugUnitTest"]
        const parts: string[] = []
        let bad: string | null = null
        for (const flavor of flavors) {
          const counts = sumJUnit(join(cwd, "app", "build", "test-results", flavor))
          if (counts === null) {
            bad = `no JUnit XML found for ${flavor} — the suite may not have run`
            break
          }
          parts.push(`${flavor}: ${counts.tests} tests, ${counts.failures} failures, ${counts.errors} errors`)
          if (counts.tests === 0) bad = `${flavor} ran 0 tests`
          else if (counts.failures > 0 || counts.errors > 0) bad = `${flavor} has failures/errors`
        }
        if (bad) {
          failed++
          results.push(`unit tests: FAIL (exit 0 but ${bad})\n${parts.join("\n")}\n${cmdline(argv)}`)
        } else {
          results.push(`unit tests: PASS\n${parts.join("\n")}`)
        }
      } else {
        const variants = ["parentDebug", "childDebug"]
        const parts: string[] = []
        let bad: string | null = null
        for (const variant of variants) {
          const file = join(cwd, "app", "build", "reports", `lint-results-${variant}.xml`)
          const errors = countLintErrors(file)
          if (errors === null) {
            bad = `no lint report for ${variant} — lint may not have run`
            break
          }
          parts.push(`${variant}: ${errors} Error-severity issues`)
          if (errors > 0) bad = `${variant} has ${errors} Error-severity lint issues`
        }
        if (bad) {
          failed++
          results.push(`lint: FAIL (exit 0 but ${bad})\n${parts.join("\n")}\n${cmdline(argv)}`)
        } else {
          results.push(`lint: PASS\n${parts.join("\n")}`)
        }
      }
    }

    if (want.has("functions")) {
      // ALL THREE files, explicit list. Running only ring.test.js is 6 of
      // 17 tests, and a 6-test result reads as an 11-test regression rather
      // than as a partial run. The directory form is NOT used: node v24
      // treats the directory as a test file and fails.
      const r = run(
        ["node", "--test", "functions/ring.test.js", "functions/clip.test.js", "functions/push.test.js"],
        cwd,
        300_000,
      )
      const combined = r.out + "\n" + r.err
      if (r.code !== 0) {
        failed++
        if (/not recognized|ENOENT/i.test(combined)) {
          skipped++
          results.push(
            "functions: SKIPPED (node not on PATH in this shell) — operator must run `node --test functions/ring.test.js functions/clip.test.js functions/push.test.js` (17 tests: 6 ring + 7 clip + 4 push)",
          )
        } else {
          results.push(`functions: FAIL (exit ${r.code})\n${tail(combined, 40)}`)
        }
      } else {
        // Exit 0 is not a verdict (M-19): the summary counts must agree.
        const counts = parseNodeCounts(combined)
        if (counts === null) {
          failed++
          results.push(`functions: FAIL (exit 0 but no # pass/# fail/# tests summary parsed)\n${tail(combined, 12)}`)
        } else if (counts.fail > 0 || counts.pass !== counts.tests || counts.tests === 0) {
          failed++
          results.push(`functions: FAIL (exit 0 but # pass ${counts.pass} / # fail ${counts.fail} / # tests ${counts.tests})`)
        } else {
          results.push(`functions: PASS\n# pass ${counts.pass} / # fail ${counts.fail} / # tests ${counts.tests}`)
        }
      }
    }

    if (want.has("rules")) {
      // The Firestore rules are the app's real security boundary, so this suite
      // is not optional decoration. It is a SECURITY gate and a SKIP is
      // surfaced loudly in the verdict rather than folded into a green.
      const env = {
        JAVA_HOME: JBR,
        Path: `${JBR}\\bin;${process.env.Path ?? ""}`,
      }
      const r = run(
        [
          "npx",
          "firebase",
          "emulators:exec",
          "--only",
          "firestore",
          "--project",
          "demo-calldad",
          // Explicit file, not the directory form: node v24 treats the
          // directory as a test file and fails (see M-12 note).
          '"node --test rules.test.js"',
        ],
        `${cwd}\\tools\\rules-test`,
        900_000,
        env,
      )
      const combined = r.out + "\n" + r.err
      const nodeCounts = parseNodeCounts(combined)
      const counts = nodeCounts
        ? `# pass ${nodeCounts.pass}  # fail ${nodeCounts.fail}  # tests ${nodeCounts.tests}`
        : (combined.match(/^# (pass|fail|tests) (\d+)$/gm)?.join("  ") ?? "")
      if (r.code === 0) {
        // Exit 0 is not a verdict (M-19): the rules are the security
        // boundary, so a passing run with zero passing tests is a FAIL.
        if (nodeCounts === null) {
          failed++
          results.push(`firestore rules emulator: FAIL (exit 0 but no # pass/# fail/# tests summary parsed)`)
        } else if (nodeCounts.fail > 0 || nodeCounts.pass === 0) {
          failed++
          results.push(`firestore rules emulator: FAIL (exit 0 but ${counts})`)
        } else {
          results.push(`firestore rules emulator: PASS\n${counts}`)
        }
      } else if (/Could not spawn|not recognized|ENOENT/i.test(combined)) {
        skipped++
        results.push(
          "firestore rules emulator: SKIPPED — no JVM/Node on this lane.\n" +
            `  This is a SECURITY gate and has NOT been verified. Run it yourself:\n` +
            `  cd tools\\rules-test; $env:JAVA_HOME="${JBR}"; $env:Path="$env:JAVA_HOME\\bin;$env:Path"; npx firebase emulators:exec --only firestore --project demo-calldad "node --test rules.test.js"\n` +
            tail(combined, 6),
        )
      } else {
        failed++
        results.push(
          `firestore rules emulator: FAIL (exit ${r.code})\n${counts}\n${tail(combined, 40)}`,
        )
      }
    }

    const verdict =
      failed > 0
        ? `${failed} GATE(S) RED`
        : skipped > 0
          ? `GATES GREEN BUT ${skipped} SKIPPED — see below, NOT fully verified`
          : "GATES GREEN (all suites ran)"
    const disclaimer =
      "NOTE: no assemble/install/deploy was run. Device success is unproven until the operator builds, flashes, and witnesses a call."
    return `${verdict}\n\n${results.join("\n\n")}\n\n${disclaimer}`
  },
})
