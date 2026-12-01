# Roadmap

## Phase 0 — Foundation

- [x] Modular Gradle project
- [x] Pure `GrammarEngine` contract
- [x] Native Android `SpellCheckerService`
- [x] QuickJS adapter boundary
- [x] JavaScript bridge contract test
- [x] UTF-16 / emoji regression coverage
- [x] Pinned Grammalecte vendoring workflow
- [x] Offline-only permission invariant
- [x] CI, lint, dependency updates, issue and PR templates
- [x] Architecture decision records
- [x] Committed Gradle wrapper

## Phase 1 — Functional local correction engine

- [x] Vendor Grammalecte 2.3.0 generated JavaScript assets
- [x] Embed Graphspell dictionaries
- [x] Initialize the full Grammalecte runtime in QuickJS
- [x] Validate real spelling corrections
- [x] Validate real grammar corrections
- [x] Validate the engine on a physical Android device
- [x] Validate native correction in a stock Android `EditText`
- [x] Validate Android `SuggestionSpan` integration
- [x] Confirm local operation without `INTERNET` permission
- [x] Add an automated packaged-engine smoke test performing real spelling and grammar corrections
- [x] Run automated instrumentation on API 26, API 30 and API 35
- [ ] Broaden physical-device compatibility validation across older Android versions
- [x] Measure cold engine initialization and correction latency

Exit criterion: an installable APK performs local French spelling and grammar correction without network access.

## Phase 2 — Coverage across Android applications

### Native SpellCheckerService

- [x] Validate native Android text fields
- [x] Validate SMS editing
- [x] Identify applications that bypass the Android spell-checker framework
- [x] Add an end-to-end Android framework test for `SpellCheckerService`
- [x] Build and publish a reproducible compatibility matrix
- [x] Test additional messaging and mail applications
- [x] Test additional Chromium/WebView editors

### PROCESS_TEXT fallback

- [x] Add Android `ACTION_PROCESS_TEXT`
- [x] Add the **Corriger avec Grammalecte** selection action
- [x] Display detected issues and explanations
- [x] Allow individual suggestion replacement
- [x] Return corrected text to writable callers
- [x] Copy corrected text when the caller exposes a read-only selection
- [x] Validate the workflow in Firefox
- [x] Identify applications that ignore returned `PROCESS_TEXT` replacement
- [x] Add automated `ACTION_PROCESS_TEXT` exposure coverage

### IME / InputConnection fallback

- [x] Add a Grammalecte `InputMethodService`
- [x] Read selected text through `InputConnection`
- [x] Run the same local Grammalecte engine from the IME
- [x] Display issues and correction choices
- [x] Apply corrected text directly through `InputConnection`
- [x] Validate clean replacement in Samsung Notes
- [x] Validate clean replacement in Firefox
- [x] Validate clean replacement in SMS
- [x] Add a basic user-friendly IME activation and selection flow
- [x] Add an easy way to return to the previous keyboard
- [x] Review QuickJS execution serialization inside the IME
- [x] Add automated IME integration tests where practical
  - [x] Cover IME discovery, permission and metadata
  - [x] Cover IME lifecycle and selected-text replacement through `InputConnection`

Accessibility-based replacement remains intentionally out of scope. The IME/InputConnection path is the preferred generic fallback for editable fields.

Exit criterion: correction remains usable in common editable applications even when `SpellCheckerService` or `PROCESS_TEXT` replacement is unavailable.

## Phase 3 — User controls

- [x] Grammalecte rule-category settings
- [x] Dictionary choice: all variants / classic / 1990 reform
- [x] Personal dictionary
- [x] Edit existing personal dictionary entries ([#120](https://github.com/zefutoff/grammalecte-android/issues/120))
- [x] Reset-to-default controls
- [x] Import/export of non-sensitive preferences
- [x] Clear status screen for native spell-checker and IME activation

## Phase 4 — Product polish

- [x] Application icon and visual identity
- [x] Improve first-run setup
- [x] Explain the three correction modes in-app
- [x] Improve accessibility of the application UI
- [x] Review all user-facing French strings
- [x] Add compatibility documentation
- [x] Add performance regression tests
- [x] Add memory/runtime stress tests
- [x] Guided three-step onboarding and compact IME actions (#88, #91)
- [x] Complete Material 3 modernization of active application screens (#89)
- [x] Detect selected keyboards declaring system spellchecker suppression on Android 12+ (#126)

## Historical hardening backlog (October 2026 audit)

The initial hardening tasks below are complete. Compatibility tracking
remains separate from production-code changes.

### A — IME correction safety

- [x] Revalidate selected text, not only selection coordinates, before replacement.
- [x] Add regression coverage for changed content at unchanged selection coordinates.
- [x] Review sensitive input types, including password fields, and prevent unintended correction.

### B — PROCESS_TEXT reliability

- [x] Serialize engine creation, analysis and closure across activity lifecycle changes.
- [x] Invalidate stale suggestions when the editable correction text changes.
- [x] Preserve the standard Android PROCESS_TEXT result contract.

### C — Local testing and CI consistency

- [x] Align `make instrumented` with both Android instrumentation modules.
- [x] Add unsigned release build validation to regular CI.
- [x] Review automated coverage for older supported Android API levels.

### Parallel compatibility investigations

- [x] Investigate native spell-checking on GrapheneOS Android 17 (#34): the reporter confirmed FUTO Keyboard suppression and restoration with AOSP; #34 is closed. Upstream [FUTO #1334](https://github.com/futo-org/android-keyboard/issues/1334) remains a compatibility follow-up, not a Grammalecte fix.
- [x] Complete Samsung Messages differential investigation (#50): the independent debug provider reproduced the host-specific insertion; IME replacement works in the tested configuration.
- [ ] Track Samsung Messages compatibility for new evidence or an upstream host fix ([#50](https://github.com/zefutoff/grammalecte-android/issues/50)); no speculative production workaround.

These investigations must distinguish observed device behavior
from assumptions about Android or vendor implementations.

## Phase 5 — Public distribution

- [x] Reproducible release build documentation
- [x] Signed release pipeline
- [x] SBOM / dependency inventory
- [x] F-Droid metadata and reproducibility checks
- [x] Review Android package namespace before stable release
- [x] Final third-party license review
- [x] First stable release (GitHub v1.0.0)
- [ ] Obtain F-Droid catalog inclusion; the last recorded upstream MR !54224 is closed, not merged ([#85](https://github.com/zefutoff/grammalecte-android/issues/85)). Target late December 2026, subject to confirming the waiting-period start; verify closure feedback and choose the submission path before changing the recipe. See [F-Droid status](docs/fdroid.md).

## Phase 6 — Post-v1.0.0 maintenance and next release

Current priorities (2026-12-01; see [PROJECT_STATE.md](PROJECT_STATE.md)):

- [ ] Searchable personal dictionary with dedicated add action ([#136](https://github.com/zefutoff/grammalecte-android/issues/136)): implement in its own PR, automated checks and physical DEV acceptance with a populated dictionary.
- [ ] Broaden physical-device coverage across supported Android versions and host apps as devices become available.
- [ ] Review dependency updates independently through Dependabot; preserve strict checksum verification, offline operation and APK permission checks.
- [ ] Prepare the renewed F-Droid submission for late December 2026, subject to eligibility confirmation (#85); keep scheduled polling paused until submission.
- [ ] Prepare the next release only after scope and acceptance are agreed: choose a new versionName/versionCode, update release notes and Fastlane metadata, validate signed upgrade and reproducibility/SBOM, and publish from an immutable tag. Never replace the published v1.0.0 APK with modified code.

Samsung Messages #50 remains an understood limitation, not a release fix.
A code merge, physical DEV acceptance, signed publication and F-Droid
inclusion are independent milestones.
