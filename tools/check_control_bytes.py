#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Scan tracked text files for literal control bytes and report them.

Wired into the `verify` step of `.opencode/tools/gate.ts` (it used to run
nowhere): a stray 0x00 or 0x1F in a .kt file turns it into a "binary" file
for git, which silently breaks grep, diffs, and code review on exactly the
file most likely to be safety-critical.
"""
import os
import subprocess
import sys

SKIP_DIRS = {".git", "build", ".gradle", "node_modules", ".idea"}
EXTS = {".kt", ".kts", ".py", ".js", ".ts", ".json", ".md", ".rules", ".html",
        ".pro", ".toml", ".yml", ".yaml", ".xml", ".gradle", ".properties"}
# 0x09 tab, 0x0A LF, 0x0D CR are legitimate in text.
ALLOWED = {0x09, 0x0A, 0x0D}


def tracked_files(root):
    """Tracked paths under root, or None when the list cannot be obtained.

    None (not []) on purpose: an empty list is what a caller gets for a
    healthy repo with no matching files, and conflating "could not list"
    with "nothing to check" is how this script printed a vacuous green over
    zero files on a non-git directory (M-21). Callers must fail loudly on
    None instead of treating it as a pass.
    """
    try:
        out = subprocess.run(
            ["git", "ls-files", "-z"],
            cwd=root, capture_output=True, check=True,
        ).stdout
    except (OSError, subprocess.CalledProcessError):
        return None
    return [p.decode("utf-8", "replace") for p in out.split(b"\0") if p]


def scan(root):
    """Control-byte findings, or None when nothing could be scanned.

    None covers both vacuous cases: the file list could not be obtained
    (not a git repo, or git failed) and zero scannable files were found.
    Either way a "none found" verdict would be a lie, so the caller must
    fail loudly rather than print it.
    """
    files = tracked_files(root)
    if files is None:
        return None
    findings = []
    scanned = 0
    for rel in files:
        base = os.path.basename(rel)
        if os.path.splitext(base)[1].lower() not in EXTS:
            continue
        if any(part in SKIP_DIRS for part in rel.split("/")):
            continue
        path = os.path.join(root, rel)
        if not os.path.isfile(path):
            continue
        scanned += 1
        try:
            with open(path, "rb") as fh:
                data = fh.read()
        except OSError:
            continue
        line = 1
        for offset, byte in enumerate(data):
            if byte == 0x0A:
                line += 1
                continue
            if byte in ALLOWED:
                continue
            # Everything printable is fine. The suspects are C0 controls and DEL.
            if byte >= 0x20 and byte != 0x7F:
                continue
            findings.append((rel, line, offset, byte))
            if len(findings) > 40:
                return findings
    if scanned == 0:
        return None
    return findings


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.getcwd()
    findings = scan(root)
    if findings is None:
        print("CONTROL BYTES: UNKNOWN — could not list tracked files, or no "
              "scannable files were found.")
        print("Refusing a vacuous green: run this inside the repo (or pass "
              "the repo root). A scan that checked nothing must never report "
              "that nothing was found.")
        return 2
    if not findings:
        print("CONTROL BYTES: none")
        return 0
    print("CONTROL BYTES: %d finding(s)" % len(findings))
    for rel, line, offset, byte in findings:
        print("  %s:%d byte 0x%02X at offset %d" % (rel, line, byte, offset))
    print(
        "\nA literal control byte makes git treat the file as binary, which "
        "silently\nbreaks grep, diff and review on it. Write the ESCAPE TEXT "
        "(\\x00) inside a\ncomment, never the raw byte -- exactly the mistake "
        "ChatText.kt:57 made,\nin a comment explaining why control bytes matter."
    )
    return 1


if __name__ == "__main__":
    sys.exit(main())