# Call-Dad startup splash screen — spec + build record

**Authorization:** Glenn, main chat 7 Dec 2026 ~22:16 CST — every app gets a custom
startup splash screen; HuntingDog P6 is the template (three layers, pick what fits).
**Repo:** GhostMan612/Call-Dad, base main `c9fa31d` (2026-10-04).
**Status: DRAFT PR only — UNVERIFIED on this VM.** No Android SDK and no CI exist here,
so nothing in this PR has been compiled, linted, or run. Laptop Gradle gate
(`assembleDebug` + lint) and a device check (Moto G parent, Q8K child API 30) are
required before merge. Merging is governed by the standing rule (CI green on the PR
head AND MERGEABLE/CLEAN); Call-Dad has no CI, so this PR cannot merge until a
CI workflow exists (laptop/browser-only).

## Layers built (2 of 3)

### Layer 1 — launch theme windowBackground drawable (API 26–30, pre-draw window 31+)
- `app/src/main/res/drawable/splash_background.xml` — layer-list: `splash_background`
  colour, centred 96dp CallGreen disc (`splash_disc.xml`), centred 48dp white call
  glyph (`ic_call.xml`, existing asset). Layer-list item width/height needs API 23+;
  minSdk is 26.
- `app/src/main/res/values/colors.xml` — `splash_background` #FDF7F0 (warm cream,
  the existing `warm_cream` value under its own name so the night override cannot
  leak into anything else), `call_green` #2E7D32.
- `app/src/main/res/values-night/colors.xml` — `splash_background` #121212, matching
  the Compose dark scheme background (`DarkColors` in `ui/theme/Theme.kt`).
  Dark variant exists because the app HAS a dark Compose scheme; see "Not built".
- `Theme.CallDad` keeps `android:windowBackground` `@color/warm_cream` (unchanged).

### Layer 2 — SplashScreen API (androidx.core:core-splashscreen 1.0.1, backported to API 23+)
- `gradle/libs.versions.toml` — `splashscreen = "1.0.1"`,
  `androidx-core-splashscreen = { group = "androidx.core", name = "core-splashscreen", ... }`.
- `app/build.gradle.kts` — `implementation(libs.androidx.core.splashscreen)`.
- `app/src/main/res/values/themes.xml` — `Theme.CallDad.Starting` (parent
  `Theme.SplashScreen`): `windowSplashScreenBackground` `@color/splash_background`,
  `windowSplashScreenAnimatedIcon` `@drawable/ic_call` (white glyph),
  `windowSplashScreenIconBackgroundColor` `@color/call_green` (green disc behind it),
  `windowSplashScreenAnimationDuration` 1000, `postSplashScreenTheme`
  `@style/Theme.CallDad`.
- `app/src/main/AndroidManifest.xml` — `MainActivity` gets
  `android:theme="@style/Theme.CallDad.Starting"` (application theme unchanged).
- `app/src/main/java/com/calldad/MainActivity.kt` — `installSplashScreen()` called
  before `super.onCreate()`; no `setKeepOnScreenCondition` is set, so the splash
  can never hang — it dismisses when the first frame draws. The old
  "No splash / onboarding" comment is updated to record Glenn's override:
  the splash is transient and system-owned, adds no tap and no extra screen
  between launch and "Call Dad"; onboarding is still absent.

## Layer 3 — NOT built (launch composable)
No Lottie or Coil dependency exists, and no full-bleed image asset exists. A Compose
launch screen would duplicate layers 1–2 and add a delay/tap risk on the path a
6-year-old uses to call Dad. If a real animated launch image ever exists, add it
here — but it must reuse the same assets and fade into `AppNavHost` with no tap.

## Assets: existing vs needs designing
- **Existing, wired:** `ic_call.xml` (white Material call glyph, already the
  incoming-call notification icon) and `CallGreen` #2E7D32 ("green = Dad" in the
  feature-identity palette, `ui/theme/Color.kt`). The disc + glyph are a
  composition of existing assets, not a new logo.
- **Needs designing (separate task, NOT in this PR): a real app logo / launcher
  icon.** The repo has NO logo drawable, NO `mipmap` launcher-icon dirs, and the
  manifest sets no `android:icon`. When a logo is designed, it replaces `ic_call`
  as `windowSplashScreenAnimatedIcon` and in `splash_background.xml`, and the
  `windowSplashScreenBrandingImage` slot can be filled then. Do not invent one
  in this PR.

## Modes
- **Dark:** built (values-night, #121212) to match the existing Compose dark scheme.
- **Red-light:** NOT built — no red-light mode exists anywhere in the app; there
  is nothing to match. If one is ever added, add a `values-night` red variant of
  `splash_background` alongside it.
- **Flavours:** parent (blue) / child (pink) Compose palettes are unchanged; the
  launch layer is deliberately flavour-neutral warm cream (dark: #121212) so a
  child who learned "green means call Dad" sees the same splash on either device.
  No flavour source sets exist (`src/parent`, `src/child` do not exist), so
  flavour-specific splash drawables would need new source sets — out of scope.

## Device notes
- **Q8K child, API 30:** Android 12 system splash does not exist below API 31.
  `core-splashscreen` backports the API: on API 26–30 the splash is the Layer 1
  `windowBackground` layer-list shown until the first frame. Must be checked on
  the Q8K — the backport path is the one the child actually uses.
- **Moto G parent, API 33+:** full SplashScreen API path; icon is masked to a
  circle by the system, glyph + green disc are sized for that.

## Verification owed (laptop / device)
1. `./gradlew assembleDebug` + lint — splashscreen 1.0.1 resolves against the
   frozen toolchain (AGP 8.7.2 / compileSdk 35).
2. Cold start on Moto G: warm-cream splash with green disc + white glyph, no
   white/black flash, dismisses without a tap.
3. Cold start on Q8K (API 30): backport splash shows, same image, no crash.
4. Night mode on either device: dark (#121212) splash, same glyph.
5. Incoming-call (FGS) path unchanged — splash must not delay or swallow a ring.
