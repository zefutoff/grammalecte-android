# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the Android integration follows semantic versioning.

## [Unreleased]

### Changed

- Update QuickJS-KT to 1.1.3 and Compose BOM to 2026.12.00 (#146).
- Update ktlint to 15.0.0 (#147) and GitHub Actions dependencies (#152).

## [1.1.0]

Published on 2027-01-01 (versionCode 6).

### Added

- Bundle project and upstream license/NOTICE texts, including notices from resolved runtime archives, in the release APK.
- Verify release runtime binary hashes against the SBOM and committed Gradle verification metadata, and record native library and license asset evidence.

### Changed

- Promote the functionally accepted RC2 improvements to stable with versionCode 6; see the RC1 and RC2 entries for the full feature history.
- Stamp SBOM source and current workflow metadata rather than retaining stale cached build references.

## [1.1.0-rc2]

Internal signed release candidate; 30/30 manual acceptance checks and 211/211 instrumented tests passed on 2026-12-15. Not published.

### Changed

- Updated QuickJS-KT to 1.1.0 and its embedded native QuickJS revision (#144).
- Enriched the release SBOM with project version/license metadata and native QuickJS/c-vector provenance; added regression checks.

## [1.1.0-rc1]

Internal signed candidate; API 26 and physical upgrade acceptance recorded on 2026-12-12. Not published.

### Added

- Permanent side-by-side DEV build (`fr.zefut.grammalecte.dev`) with a
  distinct label and orange launcher icon; the local install helper defaults
  to DEV without replacing the production app (#93).
- Edit existing personal dictionary words in a prefilled dialog, with validation,
  duplicate feedback and a single offline dictionary update (#120, #134).
- Search personal dictionary entries locally, clear filters and see result counts;
  add words through a dedicated dialog without losing the active search (#136).
- Warn when the selected keyboard declares that it disables Android's
  system spellchecker on Android 12 and newer. The warning refreshes when
  changing keyboards and offers a keyboard picker; older Android versions
  report detection as unavailable. Validated with FUTO Keyboard v0.1.30
  and Samsung Keyboard (#126, #128).

### Changed

- Reworked first-run onboarding into three accessible steps with live
  activation status, settings-return refresh and optional IME setup (#88, #95).
- Completed the Jetpack Compose Material 3 migration of the six active app
  screens and advanced diagnostics: home and diagnostics (#96), correction
  status (#104), setup (#107), personal dictionary (#118), correction rules
  (#122) and selected-text correction (#124; parent #89). Light/dark themes, enlarged text, navigation
  and existing Android correction/settings workflows are preserved; the
  diagnostic editor remains native for framework spellchecking tests.
- Moved application instrumentation to the isolated DEV build variant.
- Updated the runtime SBOM validator and third-party notices for
  AndroidX and Jetpack Compose dependencies.
- Upgraded QuickJS-KT to 1.0.18 (#108), Android Gradle Plugin to 9.5.3
  and Compose BOM to 2026.11.01 (Compose 1.13), with compileSdk 37.1
  across Android modules; targetSdk 36 and minSdk 26 remain unchanged
  (#130). Gradle remains 9.6.1.

### Fixed

- Improved the contrast of native spelling suggestion popups in the
  diagnostic editor in dark mode (#90, #92).
- Compacted correction IME actions and spacing while preserving minimum
  48dp touch targets and large-text support (#91, #94).

### Known limitations

- The FUTO Keyboard restriction is diagnosed, not bypassed or fixed upstream
  (#34, #126; futo-org/android-keyboard#1334).
- Samsung Messages can insert a PROCESS_TEXT correction after the original
  selection; the independent provider reproduced this on the tested device.
  Use the validated IME replacement or explicit manual copy/paste fallback (#50).
  The precise host implementation remains unknown.

## [1.0.0]

### Release preparation

- First stable release based on `1.0.0-rc1`.
- No production Android application or Grammalecte engine changes
  have been introduced since RC1.
- Hardened instrumentation validation to reject missing test results.
- Completed F-Droid metadata, release documentation and store assets.

### Known limitations

- GrapheneOS Android 17 native spell-checker issue on a physical
  Pixel 9 was subsequently attributed to FUTO Keyboard (#34); switching
  to AOSP restored suggestions. The upstream restriction remains open
  (futo-org/android-keyboard#1334). The diagnostic was added in v1.1.0.
- Samsung Messages can append PROCESS_TEXT results instead of
  replacing the selection (#50); IME replacement is the tested fallback.

## [1.0.0-rc1]

### Added

- CycloneDX runtime SBOM generation and validation, including the vendored Grammalecte engine and release-workflow artifacts.
- Manual signed-release pipeline with protected GitHub environment secrets, release-certificate fingerprint verification and signed APK artifacts.
- Reproducible unsigned-release build documentation and a two-worktree byte-for-byte APK verification command.
- Real-engine performance regression tests covering QuickJS runtime reuse and tolerant cold-start, sentence and paragraph timing budgets.
- Runtime stress coverage for prolonged Grammalecte analysis, concurrent engine calls, repeated QuickJS lifecycle cycles and retained QuickJS memory growth.
- Initial modular Android project foundation.
- Pure Kotlin `GrammarEngine` abstraction for correction results.
- Native Android `SpellCheckerService` integration.
- Sentence and word suggestion mapping to Android framework objects.
- Grammar and spelling suggestions backed by the real Grammalecte engine.
- Embedded Grammalecte 2.3.0 JavaScript runtime and Graphspell dictionaries.
- QuickJS-KT runtime integration.
- Reproducible, commit-pinned Grammalecte vendoring workflow.
- JavaScript bridge contract tests.
- UTF-16 and emoji offset regression coverage.
- Android `ACTION_PROCESS_TEXT` integration exposed as **Corriger avec Grammalecte**.
- Interactive `PROCESS_TEXT` correction screen with issue messages and individual suggestions.
- Writable `PROCESS_TEXT` replacement support.
- Clipboard fallback for read-only `PROCESS_TEXT` callers.
- Explicit **Copier et revenir** action for editable `PROCESS_TEXT` selections, copying corrected text without changing the source editor.
- Opt-in, metadata-only `GrammalectePT` diagnostics in debuggable builds, without logging selected or corrected text.
- Grammalecte correction IME based on Android `InputMethodService`.
- Selected-text reading and replacement through `InputConnection`.
- Interactive IME correction workflow with per-error suggestions.
- Local debug deployment helper through `tools/run-android.sh`.
- Android instrumentation test workflow.
- Vendored-engine smoke-test workflow.
- Offline-only privacy invariant with no `INTERNET` permission.
- CI checks for privacy, shell scripts, Kotlin formatting, unit tests, Android lint and APK builds.
- Dependabot configuration for Gradle and GitHub Actions dependencies.
- Issue templates, pull-request template and project documentation.
- Architecture decision records.
- Quick Settings access for switching to the Grammalecte correction IME.
- Apply-and-return workflow for restoring the previous keyboard after correction.
- Bulk correction actions in the Grammalecte IME.
- Dark theme support and redesigned application/IME interfaces.
- Real Grammalecte engine regression tests covering representative French corrections.
- Android instrumentation coverage for the packaged Grammalecte engine and spell-checker result mapping.
- Android framework integration tests covering IME discovery, `PROCESS_TEXT` exposure and end-to-end `SpellCheckerService` requests.
- End-to-end IME instrumentation covering Android IME selection, a real editable `InputConnection` and selected-text replacement.
- Opt-in real-engine performance characterization for cold start, sentence analysis and paragraph analysis.
- Reproducible Android application compatibility matrix with a helper for collecting device, Android and application-version metadata.
- Grammalecte rule-option engine API exposing upstream rule groups, French labels, current/default states, option updates and reset support.
- Persistent in-app Grammalecte rule settings shared by the native spell checker, PROCESS_TEXT workflow and correction IME.
- Persistent dictionary selection between all variants, classic orthography and the 1990 reform, shared by all correction modes.
- Persistent personal dictionary with in-app word management, shared by all correction modes.
- Global reset-to-default control restoring the bundled dictionary, Grammalecte rule defaults and clearing the personal dictionary.
- Versioned JSON import/export for non-sensitive correction preferences, using Android's system document picker without storage permissions; the personal dictionary is intentionally excluded.
- Dedicated correction status screen showing the native Android spell-checker and Grammalecte IME activation/selection state, with direct access to the relevant system settings.
- First-run setup guide explaining the three correction modes, showing live activation state and providing direct access to the relevant Android settings; the guide is shown once automatically and remains available from the main screen.
- Application visual identity with adaptive and themed launcher icons, a matching Quick Settings icon, branded accent colors and a concise launcher label.

### Changed

- Finalized the Android namespace and application ID as `fr.zefut.grammalecte` before public distribution; development installs using `fr.grammalecteandroid.unofficial` are treated as a separate Android application.
- Reviewed and normalized user-facing French wording, typography and pluralization across the application, correction IME, setup screens and diagnostics.
- Improved Android UI accessibility with semantic headings, TalkBack live-region announcements, minimum IME touch targets and a large-text IME layout that avoids truncated actions.
- Grammalecte engine initialization now loads conjugation, phonetic and morphology data required by the full grammar engine.
- Android spell-checker sessions now own their QuickJS engine lifecycle.
- Android correction is no longer limited to applications supporting `SpellCheckerService`.
- `PROCESS_TEXT` provides an explicit fallback for selected text.
- `InputMethodService` / `InputConnection` is now the preferred generic fallback for editable fields that bypass native spell checking or ignore `PROCESS_TEXT` replacement.
- Accessibility-based text replacement is not part of the current architecture.
- Gradle wrapper updates are maintained manually so the wrapper version, bootstrap script and verified distribution checksum stay synchronized.
- Local and CI checks now share the same `make check` and `make assemble` entry points.
- Grammalecte vendoring is normalized and checked for reproducible output.
- CI verifies the permissions of the final debug APK in addition to source manifests.
- IME analysis now uses a single serialized background worker so QuickJS engine creation, evaluation and shutdown cannot race during rapid repeated corrections or service destruction.
- The IME now reacts to selection changes while it is already open, allowing text selected after switching keyboards to be analyzed automatically.
- `PROCESS_TEXT` now serializes Grammalecte engine creation, analysis and shutdown on a dedicated worker. Superseded analysis results and callbacks after activity destruction are discarded, while engine shutdown no longer blocks the UI thread.

### Fixed

- `PROCESS_TEXT` now invalidates suggestions after manual edits, rejects obsolete analysis results and prevents stale correction actions from overwriting edited or subsequently restored text.

- Grammalecte JavaScript compatibility issues with QuickJS involving `RegExp.leftContext`.
- Grammalecte module initialization required for grammar suggestions.
- Asset packaging of Graphspell dictionary directories beginning with `_`.
- French spell-checker subtype configuration on Android devices whose primary system locale is not French.
- CI JavaScript bridge test stubs to match the real Grammalecte initialization contract.
- Android API 26 compatibility in the IME by avoiding the API 28-only `mainExecutor`.
- IME selected-text reads no longer block the UI thread on slow `InputConnection` implementations such as Android WebView.
- IME replacement now tracks and restores the analyzed selection range before committing corrected text, while rejecting stale selections.
- IME correction now verifies the current selected text asynchronously before replacement, preventing the reproduced stale-content overwrite when selection coordinates remain unchanged.
- IME correction is disabled for password, visible-password, web-password and numeric-password fields, with pending input work invalidated on editor changes and Android instrumentation regression coverage.

### Known limitations

- Samsung Messages on the tested Galaxy S21 / Android 15 can insert returned `PROCESS_TEXT` corrections immediately after the original selection instead of replacing it (issue #50). An independent debug provider reproduces the symptom; the precise host-side cause remains unconfirmed. IME replacement works in the tested configuration.
- Native spell checking on GrapheneOS Android 17 remains under investigation (issue #34). Successful tests on a standard Android 17 emulator do not establish GrapheneOS compatibility.

### Validated manually

The current development APK has successfully performed real local corrections on a physical Android device using:

- native Android `EditText` fields;
- SMS editing;
- Samsung Notes;
- Firefox text fields.

The following integration paths have been validated during development:

- `SpellCheckerService`;
- `ACTION_PROCESS_TEXT`;
- Grammalecte IME through `InputConnection`.

These results are development observations recorded in the compatibility matrix. They do not establish complete coverage across Android versions, ROMs or application editors.
