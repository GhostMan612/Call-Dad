# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Call-Dad scaffold gate (stdlib only). Run with hub python as-is:
C:\\venv-hub\\venv\\Scripts\\python.exe tools\\verify_project.py
Checks tree + required files, bans secret files and secret markers in every
tracked text file, and enforces the Genesis header on tracked .kt/.py files.
Never builds.

Studio-note: the human builds in Android Studio, so Studio-generated local
artifacts (build/, .gradle/, local.properties, gradle-daemon-jvm.properties,
app/google-services.json) are EXPECTED on disk and gitignored. The secret
check therefore targets git-TRACKED files (index + HEAD via `git ls-files`);
only when git is unavailable does it fall back to a strict on-disk scan that
skips known Studio output dirs.
"""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REQUIRED_DIRS = ["blueprints", "blueprints/blueprint-sections", "blueprints/decisions",
                 "docs", "tools", "assets", "app", ".opencode/agents",
                 ".opencode/commands", "fixtures"]
REQUIRED_FILES = ["AGENTS.md", "RULES.md", "SESSION_HANDOFF.md", "CLAUDE.md",
                  "README.md", "SPEC_SHEET.md", "SPEC_SHEET.json", ".gitignore",
                  "local.properties.template",
                  "blueprints/CALL_DAD_MASTER_BLUEPRINT.md", "blueprints/ROADMAP.md",
                  "blueprints/CURRENT_STATE.md", "blueprints/CHECKLIST.md",
                  "blueprints/CHECKPOINTS.md", "blueprints/ARCHITECTURE.md",
                  "blueprints/blueprint-sections/BP-01-skeleton.md",
                  "blueprints/blueprint-sections/BP-02-voice.md",
                  "blueprints/blueprint-sections/BP-03-chat-remote.md",
                  "blueprints/blueprint-sections/BP-04-photo-video.md",
                  "blueprints/blueprint-sections/BP-05-hardening.md",
                  "blueprints/decisions/ADR-001-minSdk.md",
                  "blueprints/decisions/ADR-002-signaling.md",
                  "blueprints/decisions/ADR-003-sqlcipher.md",
                  "docs/setup-android-studio.md", "docs/device-profiles.md",
                  "docs/firebase-firestore-plan.md", "docs/kid-safe-ux.md",
                  "docs/sovereign-comms-reuse-map.md",
                  "blueprints/decisions/ADR-004-toolchain.md",
                  "blueprints/decisions/ADR-005-webrtc.md",
                  "blueprints/decisions/ADR-006-phase4-qa.md",
                  "blueprints/decisions/ADR-007-phase5.md",
                  "blueprints/GEMINI_HANDOFF.md",
                  "app/src/main/java/com/calldad/pairing/SecurePeerStore.kt",
                  "app/src/main/java/com/calldad/data/signaling/SignalingModels.kt",
                  "app/src/main/java/com/calldad/data/session/FamilySession.kt",
                  "app/src/main/java/com/calldad/fcm/PushTokenRegistrar.kt",
                  "app/src/main/java/com/calldad/pairing/PairingPayload.kt",
                  "app/src/main/java/com/calldad/ui/components/ParentGate.kt",
                  "app/src/main/java/com/calldad/ui/components/VideoRenderer.kt",
                  "app/src/main/java/com/calldad/ui/screens/CallState.kt",
                  "app/src/main/java/com/calldad/navigation/AppNavigation.kt",
                  "app/src/main/java/com/calldad/navigation/Routes.kt",
                  "app/src/main/java/com/calldad/MainActivity.kt",
                  "app/build.gradle.kts", "gradle/libs.versions.toml",
                  "settings.gradle.kts", "build.gradle.kts",
                  "app/src/test/java/com/calldad/CallStateTest.kt",
                  "app/src/test/java/com/calldad/CallStateTransitionTest.kt",
                  "app/src/test/java/com/calldad/SignalingModelsTest.kt",
                  "app/src/test/java/com/calldad/PairingPayloadTest.kt",
                  "app/src/test/java/com/calldad/KeywordBotTest.kt",
                  "app/src/test/java/com/calldad/RoutesTest.kt",
                  "app/src/test/java/com/calldad/SimulatedPttEngineTest.kt",
                  "functions/ring.js", "functions/ring.test.js",
                  "functions/consent.js", "functions/consent.test.js",
                  "functions/clip.js", "functions/clip.test.js",
                  "tools/rules-test/rules.test.js", "tools/rules-test/package.json",
                  "blueprints/decisions/ADR-015-pair-rooms.md",
                  "blueprints/decisions/ADR-016-ptt-voice-clips.md",
                  "app/src/main/java/com/calldad/data/signaling/SignalingClient.kt",
                  "app/src/main/java/com/calldad/webrtc/WebRTCClient.kt",
                  "app/src/main/java/com/calldad/ui/screens/CallViewModel.kt",
                  "app/src/main/java/com/calldad/ui/screens/CallScreen.kt",
                  "app/src/main/java/com/calldad/CallDadApplication.kt",
                  "app/src/main/java/com/calldad/fcm/CallMessagingService.kt",
                  "app/src/main/java/com/calldad/fcm/CallForegroundService.kt",
                  "app/src/main/AndroidManifest.xml",
                  "firestore.rules", "firebase.json",
                  "functions/index.js", "functions/package.json",
                  "blueprints/decisions/ADR-008-phase6-ptt.md",
                  "app/src/main/java/com/calldad/ptt/PttEngine.kt",
                  "app/src/main/java/com/calldad/ptt/SimulatedPttEngine.kt",
                  "app/src/main/java/com/calldad/ptt/VoiceClipPttEngine.kt",
                  "app/src/main/java/com/calldad/ptt/PttAudioManager.kt",
                  "app/src/main/java/com/calldad/ui/screens/PttViewModel.kt",
                  "app/src/main/java/com/calldad/ui/screens/PttScreen.kt",
                  "blueprints/decisions/ADR-009-phase7-game.md",
                  "app/src/main/java/com/calldad/game/GameWebRtcBridge.kt",
                  "app/src/main/assets/game.html",
                  "app/src/main/java/com/calldad/ui/screens/GameScreen.kt",
                  "blueprints/decisions/ADR-010-phase8-game.md",
                  "app/src/main/java/com/calldad/webrtc/ConnectionState.kt",
                  "blueprints/decisions/ADR-011-phase9-voice.md",
                  "app/src/main/java/com/calldad/audio/CallAudioManager.kt",
                  "app/src/main/java/com/calldad/helper/KeywordBot.kt",
                  "app/src/main/java/com/calldad/ui/screens/HelperViewModel.kt",
                  "app/src/main/java/com/calldad/ui/screens/HelperScreen.kt",
                  "blueprints/decisions/ADR-012-phase10-flavors.md",
                  "blueprints/decisions/ADR-013-phase11-rooms.md",
                  "blueprints/decisions/ADR-014-pairing.md",
                  "blueprints/FCM_WAKEUP_BLUEPRINT.md",
                  "LESSONS_LEARNED.md",
                  "app/src/main/java/com/calldad/pairing/ModuleAvailabilityCheck.kt",
                  "app/src/main/java/com/calldad/pairing/QrGenerator.kt",
                  "app/src/main/java/com/calldad/ui/screens/PairingViewModel.kt",
                  "app/src/main/java/com/calldad/ui/screens/PairingScreen.kt",
                  "app/src/main/res/xml/backup_rules.xml",
                  "app/src/main/res/xml/data_extraction_rules.xml"]
BANNED_NAMES = ["google-services.json", "local.properties", ".env",
                "keystore.properties"]
BANNED_SUFFIXES = (".keystore", ".jks")
BANNED_STRINGS = ["AIza", "BEGIN PRIVATE KEY"]
# A signing password ASSIGNED a value (the template's empty placeholder is fine).
BANNED_PATTERNS = [re.compile(r"RELEASE_STORE_PASSWORD=[^\s#]")]

# RULES 1.5a: never a real device serial in a committable file. The law existed
# for two sessions while six tracked files violated it, so prose is not enough.
# Both real forms are matched: a USB serial (>=14 digits) and an adb-mDNS
# serial (adb-<ALNUM>-<...>._adb-tls-connect._tcp). Synthetic fixtures are the
# documented exception, per the same synthetic-data rule as every other test.
#
# There is no permitted hardcoded device model either: `device-evidence` maps
# the parent/child roles from the model field of `adb devices -l` at run time.
BANNED_PATTERNS += [
    re.compile(r"(?<![0-9])[0-9]{14,}(?![0-9])"),
    re.compile(r"adb-[A-Za-z0-9]{6,}-[A-Za-z0-9]+"),
]
SYNTHETIC_SENTINEL = "synthetic-only"
TEXT_SUFFIXES = {".md", ".kt", ".kts", ".py", ".js", ".json", ".toml", ".xml",
                 ".html", ".rules", ".properties", ".template", ".txt", ".yml", ".yaml"}
GENESIS = "As Above, So Below. As Within, So Without."
SELF = "tools/verify_project.py"
# Studio output dirs skipped by the fallback on-disk scan.
SKIP_DIRS = {"build", ".gradle", ".cxx", ".idea", "captures",
             ".externalNativeBuild", "__pycache__", ".git"}


def tracked_files():
    """Paths tracked in the git index/HEAD, relative to ROOT. None if no git."""
    try:
        out = subprocess.run(
            ["git", "ls-files"], cwd=ROOT, capture_output=True,
            text=True, timeout=30)
    except (OSError, ValueError):
        return None
    if out.returncode != 0:
        return None
    return [l for l in out.stdout.splitlines() if l]


def main() -> int:
    errors = []
    for d in REQUIRED_DIRS:
        if not (ROOT / d).is_dir():
            errors.append(f"missing dir: {d}")
    for f in REQUIRED_FILES:
        if not (ROOT / f).is_file():
            errors.append(f"missing file: {f}")
    tracked = tracked_files()
    if tracked is None:
        for p in ROOT.rglob("*"):
            if not p.is_file():
                continue
            if any(part in SKIP_DIRS for part in p.relative_to(ROOT).parts):
                continue
            rel = str(p.relative_to(ROOT))
            if p.name in BANNED_NAMES:
                errors.append(f"banned file present: {rel}")
            if p.suffix in BANNED_SUFFIXES:
                errors.append(f"banned keystore present: {rel}")
    else:
        for rel in tracked:
            name = Path(rel).name
            if name in BANNED_NAMES:
                errors.append(f"banned file TRACKED by git: {rel}")
            if Path(rel).suffix in BANNED_SUFFIXES:
                errors.append(f"banned keystore TRACKED by git: {rel}")
    scan = tracked if tracked is not None else REQUIRED_FILES
    for rel in scan:
        p = ROOT / rel
        if rel == SELF or not p.is_file():
            continue
        if p.suffix not in TEXT_SUFFIXES and p.name not in {".gitignore", ".gitattributes"}:
            continue
        # Read as BYTES first. A literal control byte (0x00, 0x1F) in a source
        # file makes git treat it as binary, which silently breaks grep, diff and
        # review on that exact file -- and it was found inside a comment in
        # ChatText.kt explaining why control characters matter. Reading with
        # errors="replace" would have hidden it rather than reporting it, so the
        # check is byte-level and explicitly does NOT excuse itself.
        raw = p.read_bytes()
        if b"\x00" in raw:
            errors.append(f"NUL byte in {rel} (git will treat it as binary)")
        text = raw.decode("utf-8", errors="replace")
        for s in BANNED_STRINGS:
            if s in text:
                errors.append(f"banned string {s!r} in {rel}")
        for pat in BANNED_PATTERNS:
            m = pat.search(text)
            if m and SYNTHETIC_SENTINEL not in text:
                errors.append(f"banned secret/device-identity pattern in {rel}: {m.group(0)!r}")
        if p.suffix in {".kt", ".py"} and GENESIS not in text[:400]:
            errors.append(f"missing Genesis header: {rel}")
        # Same class as the NUL byte, one step quieter: a C0 control or DEL that
        # git does not treat as binary but that still breaks grep -P, diff
        # highlighting, and any reviewer who opens the file. Tab, LF and CR are
        # legitimate in text.
        bad = [
            (i, b) for i, b in enumerate(raw)
            if (b < 0x20 and b not in (0x09, 0x0A, 0x0D)) or b == 0x7F
        ]
        if bad:
            first = bad[0]
            line_no = raw[:first[0]].count(b"\n") + 1
            errors.append(
                f"literal control byte 0x{first[1]:02X} in {rel}:{line_no} "
                f"({len(bad)} total) -- write the ESCAPE TEXT, not the raw byte"
            )
    for f in (ROOT / "fixtures").rglob("*") if (ROOT / "fixtures").is_dir() else ():
        if f.is_file() and f.suffix in TEXT_SUFFIXES:
            if SYNTHETIC_SENTINEL not in f.read_text(encoding="utf-8", errors="replace"):
                errors.append(f"fixture lacks the synthetic-only sentinel: {f.relative_to(ROOT)}")
    if errors:
        print("VERIFY FAIL:")
        for e in errors:
            print(f"  - {e}")
        return 1
    mode = "git-tracked" if tracked is not None else "on-disk"
    print(f"VERIFY PASS ({mode}): {len(REQUIRED_DIRS)} dirs + {len(REQUIRED_FILES)} files, no secrets.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
