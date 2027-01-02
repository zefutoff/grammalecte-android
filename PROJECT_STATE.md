# Grammalecte Android - Project State

> **Latest verified checkpoint:** 2027-01-02 (Europe/Paris).
> **Repository:** https://github.com/zefutoff/grammalecte-android
> **Reference `main` commit:** `f431e81933c3dfa718b32abe161f6f578fcf0ffa` (linguistic research merge).
> **Historical context:** Earlier 2026-12-03, 2026-12-01, 2026-11-30, 2026-11-27 (keyboard compatibility), 2026-11-24 (rule settings and dictionary), 2026-11-22, 2026-11-21, 2026-11-15 and 2026-11-07 checkpoints below are retained for traceability; their former status statements are not current.
> **Change policy:** Verify live GitHub state before operations; this documentation records evidence, not approval to merge, close issues, release builds or change CI.

## Current operational checkpoint — 2027-01-02 (linguistic research)

- #159 merged at `f431e81933c3dfa718b32abe161f6f578fcf0ffa` with maintainer approval; all four PR workflows passed. Post-merge checks pending verification.
- JVM and Android API 26/35/37 feasibility confirmed for formatter, conjugator and lexical lookup. 214 instrumentation executions passed; exploratory metrics in `docs/linguistic-tools-research.md`. No production changes.
- Next feature sequence: #162 formatter, #163 conjugator, #164 lexical analysis. Feature-specific physical tests, option isolation, production performance and release packaging checks remain outstanding. Keep Algoo pin unchanged pending upstream reply; thesaurus deferred.
- #158 research closure pending explicit acceptance of remaining validation allocation.

## Current operational checkpoint — 2027-01-02 (F-Droid resubmission)

- GitLab MR [!54224](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224) reopened; fork commit `6d6f51106f14a20d8396e3a254fc6c907b804b0e` targets published stable 1.1.0/code 6. [Pipeline 3273865406](https://gitlab.com/Zefut/fdroiddata/-/pipelines/3273865406) passed all nine jobs. Independent build verified reference APK, allowed signer and v2/v3 signatures; unsigned SHA-256 `7544e59508f813c5d40211d549c6042329073e4aa02cae3cc12ccaf6807c25d0`.
- Eligibility exception requested in GitLab note 4619943841, citing 280 APK downloads (not unique users). Await maintainer decision; daily monitoring enabled. #85 and #141 remain open; no catalog inclusion yet.
- #157 merged at `215d0f72df704ac19632ca83adf102e963c640a2`; post-merge CI and CodeQL passed. Separate linguistic-tools investigation #158/#159 is not part of F-Droid submission.

## Historical operational checkpoint — 2027-01-02 (dependency maintenance)

- #155 merged at `3a72b501119440eb4be775817b9275124b7aace2`; post-merge CI and CodeQL passed. F-Droid recipe targets the immutable published v1.1.0 tag; upstream validation and submission remain pending.
- #152 merged at `20c1bf6eba3ccf63c01d8f8e502d0313f71cd524`; four PR workflows and post-merge CI/CodeQL passed. CodeQL action v4.39.7.
- #147 merged at `b1a358f333dd518119d6cf5e27b44caa10cbca72`; ktlint 15.0.0, all PR checks passed.
- #146 merged at `0ef3230a20bc5f36741a96cde8e84ecd40331cb7`; final PR CI 53299515017, CodeQL 53299515042 and instrumentation 53299515052 passed. QuickJS-KT 1.1.3, Compose BOM 2026.12.00, Kotlin retained at 2.4.21 because CodeQL rejects 2.5.0. Combined verification metadata has 973 components. QuickJS provenance updated. Post-merge CI and CodeQL passed for #147, #146 and #156. On 2027-01-02 maintainer confirmed 7/7 physical DEV smoke checks at `caeed3ea2c7f94c3c15026876590b6d35c5ac48d`: startup, native spelling, grammar, selected-text correction, keyboard suggestions/correction, offline operation and visual regression check. Published APK unchanged.
- Next: validate F-Droid recipe against the published tag, submit upstream. #85 and #141 remain open.

## Historical operational checkpoint — 2027-01-01 (v1.1.0 published)

- [Stable v1.1.0](https://github.com/zefutoff/grammalecte-android/releases/tag/v1.1.0) published 2027-01-01 16:21:06 UTC, versionCode 6. Tag verified at exact signed source `6ae1db7923279626b831e345c6121beb5979af89`; GitHub asset digests match accepted APK, SBOM, audit and license archive. SHA256SUMS present.
- #153 and #154 merged; post-merge CI and CodeQL passed. Eight French screenshots updated on main; English gallery unchanged. Signed tag predates screenshot updates.
- F-Droid recipe update proposed below; upstream lint/scanner/build/reconstruction and submission pending. #141 and #85 remain open. Dependabot #152/#147 green at previous heads, #146 CodeQL failure; recheck before merging.

## Historical operational checkpoint — 2027-01-01 (signed stable accepted, publication pending)

- Exact signed source: `6ae1db7923279626b831e345c6121beb5979af89` (#151, documentation only after #150). Post-merge CI 49647480621/49650150394 and CodeQL 49647480630/49650150048 passed.
- Signed workflows 49790430295 and [53035456208](https://github.com/zefutoff/grammalecte-android/actions/runs/53035456208) produced identical APK SHA-256 `c9a28f9b883c06d43ad2d7197ecaf1507bde7377264c69d94966fa3807124dbd`. Official signer unchanged, no INTERNET, F-Droid reconstruction identical per workflow. Downloaded artifact 18357679744 independently matched archive digest and ZIP integrity; audit source/APK/SBOM hashes match, 114 SBOM components, 107 Maven components, 67 binary archives, 21 license assets, eight native libraries. See stable acceptance notes.
- Maintainer approved reduced stable functional campaign because runtime code/dependencies unchanged from accepted RC2. On 2027-01-01 physical RC2-to-stable migration passed data/settings retention and native correction after restart; initial missing underlines/SuggestionSpan recovered without settings changes. ADB showed enabled selected Grammalecte service connected, Samsung keyboard active; cause unknown, no code fix. Direct v1.0.0-to-stable API 26 migration: all five checks accepted, including post-reboot native correction. Device results maintainer-reported. Separate stable fresh install and RC2-to-stable AVD not repeated under approved reduced scope; RC2 evidence retained.
- Publication pending; tag must target exact signed source above, not later documentation commits. Keep #141 open until distribution complete; F-Droid #85 follows. No unrelated dependency merges.

## Historical operational checkpoint — 2026-12-15 (stable merged, signing pending)

- #149 merged at `fb7ceb9984e746092576c2e8dd68a0a00ca88710`; RC2 functional acceptance recorded (30/30 manual + 211 automated checks). Post-merge CI 49643416474 and CodeQL 49643416536 passed. Maintainer authorized the remaining stable release steps, contingent on final checks.
- [#150](https://github.com/zefutoff/grammalecte-android/pull/150) merged at `1bbfe46d7967ac81e857baebc75aa5cb357673f5` with maintainer authorization. VersionName 1.1.0/versionCode 6, unchanged RC2 runtime dependencies and production package. All candidate checks passed: CI, CodeQL, 211 instrumented tests, byte-identical unsigned APK SHA-256 `7544e59508f813c5d40211d549c6042329073e4aa02cae3cc12ccaf6807c25d0`. Audit artifact 16930421988 checked: 67 binary Maven archives, 21 license/provenance assets, independent QuickJS AAR SHA-256 matches; all eight native library bytes match their source archives per report. Exact merge tree matches tested PR head.
- Post-merge checks: [CI 49647480621](https://github.com/zefutoff/grammalecte-android/actions/runs/49647480621) (in_progress at checkpoint), [CodeQL 49647480630](https://github.com/zefutoff/grammalecte-android/actions/runs/49647480630) (in_progress at checkpoint). Sign exact stable source only after green checks. Preserve RC2 environments; validate direct v1.0.0-to-stable migration on a separate AVD, RC2-to-stable on existing API 26 AVD and physical device, and a fresh-install smoke. Final signed distribution audit and public tag/release remain pending; F-Droid recipe follows exact accepted stable artifacts. See [stable acceptance notes](docs/releases/v1.1.0.md). Do not merge unrelated Dependabot updates or this documentation checkpoint before signing.

## Historical operational checkpoint — 2026-12-15 (signed RC2 functionally accepted)

- [#148](https://github.com/zefutoff/grammalecte-android/pull/148) squash-merged with maintainer authorization at `643a8e13236fc4c6a4a35773deeb9d93c1fc4869`. Main versionName 1.1.0-rc2 / versionCode 5; production package and signer unchanged. QuickJS-KT 1.1.0, Grammalecte 2.3.0, minSdk 26. The accepted signed RC1 remains immutable.
- PR head `7f08923ac827e9dc4ba54f4fddfe2463dadbce92`: CI, CodeQL and all 211 instrumentation tests passed without failures/errors/skips; API 35/37 initial repository failures cleared on rerun. Two independent unsigned builds of the tested PR checkout were byte-identical (SHA-256 `64fc8bbfe47955e95c70dea30f273b089dc7b2b16d22d7a2f8f317ed1797f39f`); debug and unsigned release APK permission checks passed. Reviewed SBOM contains 114 components with versioned project modules, pinned QuickJS/c-vector revisions and no missing license entries or dangling refs. See [RC2 notes and acceptance](docs/releases/v1.1.0-rc2.md).
- Post-merge [CI 49037059907](https://github.com/zefutoff/grammalecte-android/actions/runs/49037059907) and [CodeQL 49037059870](https://github.com/zefutoff/grammalecte-android/actions/runs/49037059870) passed. [Signed release 49038234821](https://github.com/zefutoff/grammalecte-android/actions/runs/49038234821) passed on the exact RC2 commit. Independently checked downloaded archive, APK and SBOM hashes, archive integrity and manifest identity/no-INTERNET. APK SHA-256 `0583012f5ec0301197c507807feb2a4a55a7f0e59f582e710d60e603e08f9553`; signer unchanged per workflow. F-Droid reconstruction identical. SBOM 114 components, SHA-256 `817d4ce787c376d198e798211becf535dbd1d19d93da455882a4eec4aaf6752d`. Artifact 16644276980 expires 2026-12-26 23:11:26 UTC. See RC2 acceptance notes.
- Maintainer confirmed 20/20 signed RC1-to-RC2 migration checks on 2026-12-15 (10 API 26 emulator, 10 physical phone), covering in-place installation, retained dictionary/rules/preferences, dictionary search and CRUD, spelling/grammar, selected-text and IME correction, offline operation and reboot persistence. Reported functional acceptance; no independent device logs or new exact phone OS build supplied. See RC2 acceptance notes.
- Maintainer confirmed 10/10 fresh signed RC2 installation checks on separate AVD `grammalecte-fresh-rc2` on 2026-12-15. Supplied ADB transcript shows no prior package, successful install, versionCode 5/versionName 1.1.0-rc2 and MainActivity launch. Combined 30/30 manual acceptance checks; 211 automated instrumentation tests. No regression reported. Keep the two AVDs and phone data intact for stable migration. See RC2 acceptance notes.
- #141 remains open: final distribution notices (native/Grammalecte license texts not separately identified inside the APK; verify accompanying distribution) and dependency provenance, and stable versionCode 6 or higher with its own acceptance. #50 and #85 remain separate. At that historical checkpoint no tag/publication or F-Droid resubmission had been authorized.
- #143 merged at `e0de942b14fa8b4af61c2c64fd7064c4fc9fe9ca` with RC1 acceptance evidence. Dependabot #145/#146/#147 remain open and excluded from RC2. #145/#147 prior checks green; #146 corrected at `6a6247087e14ec97580ba042e048c83b334ecc01` but CodeQL 2.27.6 explicitly does not support Kotlin 2.5.0. Maintainer agreed to defer #146; retain CodeQL. Recheck live PR state before acting.

## Historical operational checkpoint — 2026-12-12 (RC1 signed upgrade and physical acceptance)

- Maintainer confirmed all 13 API 26 signed migration checks from published v1.0.0 to 1.1.0-rc1 on 2026-12-12: in-place installation, retained dictionary/rules/preferences/activation, dictionary search and CRUD, spelling/grammar, selected-text and IME correction, offline operation and persistence after reboot. These are reported results, not independently observed device logs. See [RC1 acceptance](docs/releases/v1.1.0-rc1-acceptance.md).
- Signed RC1 remains source `678d5f23e2b092d4eb8ac5f25650572a3d475325`, workflow 47205142048, APK SHA-256 `0a9d33ab3afe35da8c92679824ef717d75a0bb1ac1dde7fda810f17aa2a8e083`. Physical signed upgrade and smoke now accepted (16/16 checklist items) on Samsung Galaxy S21 Ultra SM-G998B, including data retention, correction paths, offline operation, themes, enlarged fonts, navigation/accessibility and restart. Exact OS build and individual device logs were not supplied. Fresh signed install remains unverified; carry forward to the next candidate.
- [#144](https://github.com/zefutoff/grammalecte-android/pull/144) merged 2026-12-09 at `fbc09bb06d77c2c1fbeb1b613f2eea98ddab0d06`: QuickJS-KT 1.0.18 → 1.1.0 and verification metadata. Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/48363708605) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/48363708601) succeeded. The signed RC1 tests do not cover the new runtime. Review upstream native revisions and license notices, regenerate/reconcile the SBOM, and repeat release and device checks on a new candidate containing #144. Proposed 1.1.0-rc2/versionCode 5, followed by stable versionCode 6 or higher; do not reuse the RC1 identity.
- Open PRs at checkpoint: #143 (this documentation), Dependabot #145/#146/#147. No unrelated merge authorized. #141 remains open, as do #50 and #85. No new release or F-Droid submission authorized.

## Historical operational checkpoint — 2026-12-03 (signed 1.1.0-rc1)

- [#142](https://github.com/zefutoff/grammalecte-android/pull/142) squash-merged with maintainer authorization at `678d5f23e2b092d4eb8ac5f25650572a3d475325`; main versionName 1.1.0-rc1/versionCode 4. Prior #140 documentation-only merge `d4f19d5b` and #139 post-merge CI/CodeQL succeeded.
- Candidate PR checks all passed, including 211 executed instrumentation tests and byte-identical unsigned builds. Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/47203681150) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/47203681030) succeeded.
- Protected [Signed release](https://github.com/zefutoff/grammalecte-android/actions/runs/47205142048) passed on the merge SHA; certificate fingerprint, v2/v3 signing, offline APK permissions and F-Droid-style reconstruction verified. Downloaded artifact hashes and binary manifest checked. APK SHA-256 `0a9d33ab3afe35da8c92679824ef717d75a0bb1ac1dde7fda810f17aa2a8e083`. Artifact expires 2026-12-17. Full evidence: [RC1 acceptance](docs/releases/v1.1.0-rc1-acceptance.md).
- [#141](https://github.com/zefutoff/grammalecte-android/issues/141) remains open: signed upgrade from public v1.0.0 on API 26 emulator and physical device, offline correction and data preservation not yet tested. SBOM gaps and exhaustive provenance/NOTICE review remain stable release gates.
- Open issues #50 and #85 remain separate. No published tag or release created; v1.0.0 remains immutable. No F-Droid resubmission or monitoring restart authorized.

## Historical operational checkpoint — 2026-12-01 (personal dictionary search #136)

- [PR #139](https://github.com/zefutoff/grammalecte-android/pull/139) **squash-merged** at [`389389b1`](https://github.com/zefutoff/grammalecte-android/commit/389389b1d086534a96d9f16b791ce77d8bc34138) with explicit maintainer authorization. The personal dictionary now offers persistent local case-insensitive substring search, clear action, result counts, distinct empty/no-match states and a dedicated Material 3 (+) add dialog. Query preservation, existing validation, filtered edit/remove and offline persistence are retained. No engine, dependency or permission changes; unreleased changelog updated.
- Tested PR head `c25b51ca9702f1ed22cc4676ee29c2a0e7b8a110`: [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46752425471), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46752425440) and [instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/46752425455) passed. API 26: 61 app + 8 spellchecker; API 35: 63 + 8; API 37.0: 63 + 8. Total 211 executed tests with no failures, errors or skips; both Debug and unsigned Release APKs passed the no-INTERNET check. A legacy accessibility test was corrected to check the separate count and feedback live regions; the initial API 26 dependency-resolution failure on the corrected head passed on retry without source or dependency changes.
- [Physical DEV acceptance](https://github.com/zefutoff/grammalecte-android/pull/139#issuecomment-7327923002) confirmed by the maintainer on 2026-12-01: all 21 checklist items, including a populated dictionary, search/clear, filtered mutations, cancellation, invalid/duplicate inputs, restart persistence, themes, large text, long words, keyboard/scrolling, FAB placement and TalkBack. Device model and OS build were not recorded; results are maintainer-reported.
- [Issue #136](https://github.com/zefutoff/grammalecte-android/issues/136) **closed as completed**, with all six acceptance criteria checked and evidence linked. Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46760542236) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46760542253) were in progress at the initial checkpoint; final conclusions must be verified before closing this documentation update.
- [PR #138](https://github.com/zefutoff/grammalecte-android/pull/138) was merged at `8eb3e8c67affaf8f620fae8505bcdb25d01a2c35`; post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46747962966) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46747963197) passed. Scheduled F-Droid polling is suspended; manual dispatch is retained. The waiting-period start and renewed submission date still require confirmation.
- Live register after #139 merge: #50 and #85 remain open, #136 and #120 are completed. No other open PR was found before this documentation change. No new release was published; preserve the immutable v1.0.0/versionCode 3 and separate versioning, signing, reproducibility, upgrade and distribution gates for the next release.

## Historical operational checkpoint — 2026-12-01 (F-Droid monitoring)

- #137 merged at `08fc3b68` after CI and CodeQL passed; both Debug and unsigned Release APK permission checks passed on its PR head. Post-merge checks are not independently confirmed here.
- Maintainer authorized suspension of scheduled F-Droid polling until renewed submission; target late December 2026, subject to confirmation of the waiting-period start. Stable v1.0.0 was published on 2026-10-31 (three calendar months later: 2027-01-31). No upstream resubmission or release is authorized by this change. Preserve manual dispatch and restore/retarget the monitor after resubmission. #85 remains open; #50 is independent and remains open.

## Historical operational checkpoint — 2026-12-01 (maintenance audit)

- Current base `main`: #135 merged at `7809cb80`, documentation only. No open PR was found before this maintenance branch was created. #89 and #120 remain completed; the latest accepted functional change is #134.
- Independently checked job conclusions: #134 post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46736538047) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46736538123) succeeded; #130 post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46517343410) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46517343487) succeeded. #135 pre-merge checks also passed according to its merge checkpoint. No fresh physical acceptance or new signed release is claimed.
- Open issues: [#136](https://github.com/zefutoff/grammalecte-android/issues/136) searchable personal dictionary and dedicated add action (next functional enhancement, separate PR and physical DEV acceptance); [#50](https://github.com/zefutoff/grammalecte-android/issues/50) known Samsung Messages host limitation (independent physical probe reproduced insertion; IME replacement works; precise host cause unknown, no speculative fix); [#85](https://github.com/zefutoff/grammalecte-android/issues/85) F-Droid, earlier January 2027 plan superseded by the checkpoint above, last monitor snapshot closed/not merged; closure reason and current catalog status unverified.
- Dependency inventory verified against source: AGP 9.5.3, Kotlin 2.4.21, Gradle 9.6.1, Compose BOM 2026.11.01, activity-compose 1.13.0, QuickJS-KT 1.0.18, coroutines 1.11.0, compileSdk 37.1 (app), targetSdk 36, minSdk 26. Weekly Gradle and Actions Dependabot configuration remains active; no pending update PR was found. Wrapper checksum and dependency metadata verification remain configured; signature verification is disabled, with SHA-256 checks used. Independent upstream checksum provenance, vulnerability advisories and exhaustive latest-version comparison were not verified in this audit. No dependency changes proposed.
- Residual branches: 13 examined (excluding main). Six documentation branches and five feature branches exactly match the recorded heads of merged PRs #125/#121/#123/#132/#135/#133 and #107/#118/#124/#134/#128 respectively; one documentation branch `docs/issue117-material3-merged-state` is an ancestor of main (0 ahead); `fix/issue34-keyboard-suppression-diagnostics` exactly matches closed unmerged #119, explicitly superseded by #128. All are cleanup candidates; no branch deletion performed (connector lacks ref deletion). Preserve PR records and recheck heads immediately before deletion. Squash merges explain divergent commit ancestry.
- Changelog, roadmap and F-Droid status reconciled in this maintenance change. Keep published v1.0.0/versionCode 3 immutable; choose a fresh version and validate signing, reproducibility, SBOM, upgrade and distribution separately before the next release.

## Historical operational checkpoint — 2026-12-01 (personal dictionary editing #120)

- [PR #134](https://github.com/zefutoff/grammalecte-android/pull/134) **squash-merged** at [`a876f2a3`](https://github.com/zefutoff/grammalecte-android/commit/a876f2a34e0f936989e7c2e2460a525e15b08c8f) after explicit maintainer authorization. The personal dictionary now offers per-word editing in a prefilled Material 3 dialog with save/cancel, shared input validation, accessible duplicate feedback and a single offline engine replacement. Rejected replacements retain the original stored dictionary; no new dependencies or permissions. The changelog was updated.
- Tested head `28f6235d5db629e94b2a9245661847fb985aa8b8` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46522844262), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46522844301), [instrumentation API 26/35/37.0](https://github.com/zefutoff/grammalecte-android/actions/runs/46522844323) and [vendored engine smoke](https://github.com/zefutoff/grammalecte-android/actions/runs/46522844192). Each emulator's connected-test step succeeded.
- [Physical DEV acceptance](https://github.com/zefutoff/grammalecte-android/pull/134#issuecomment-7324498068) was confirmed by the maintainer on 2026-12-01: editing, duplicate conflicts, invalid inputs, cancellation, restart persistence, light/dark themes, enlarged fonts and existing add/remove operations. Device OS build was not recorded and device results were not independently reproduced. [Issue #120](https://github.com/zefutoff/grammalecte-android/issues/120) was closed as completed after merge, with acceptance evidence recorded in the issue.
- Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46736538047) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46736538123) on `a876f2a3` subsequently completed successfully (verified 2026-12-01).
- The previous dependency checkpoint was followed by documentation-only PR #133, merged at `d3665cf2`; its [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46519184304) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46519184335) passed. This is the base used for #134.
- Remaining tracked issues: [#50](https://github.com/zefutoff/grammalecte-android/issues/50) (Samsung Messages host limitation) and [#85](https://github.com/zefutoff/grammalecte-android/issues/85) (F-Droid submission; January revisit planned). The prior #120 deferred status is superseded. No open code PR was observed after #134 merge. No signed release or publication is implied; retain independent release versioning, reproducibility, signing and distribution gates.

## Historical operational checkpoint — 2026-11-30 (dependency update #130)

- [PR #130](https://github.com/zefutoff/grammalecte-android/pull/130) **squash-merged** at [`b7fcf649`](https://github.com/zefutoff/grammalecte-android/commit/b7fcf649ce4958a66be3d7c0b721627c6bb30709) with explicit maintainer authorization. AGP `9.5.2` → `9.5.3`, Compose BOM `2026.09.00` → `2026.11.01` (Compose 1.13), and `compileSdk` 37.0 → 37.1 in all three Android modules. `minSdk` 26, `targetSdk` 36, Gradle 9.6.1 and package identities remain unchanged. The release toolchain documentation was updated.
- Initial builds were blocked by missing verification metadata and the new Compose minimum compile SDK; a Kotlin DSL formatting failure was corrected. Added 277 SHA-256 entries from Gradle runner output, with no removal or weakening of existing verification metadata. Generated file blob IDs were matched; independent upstream checksum verification was not performed. The temporary diagnostic workflow was removed and the original CI workflow restored.
- Final PR head `6c974eacdca99b88311fabafab8a6d7d9db0eda1` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46515361617), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46515361660), [instrumentation API 26/35/37.0](https://github.com/zefutoff/grammalecte-android/actions/runs/46515361569), and [vendored engine smoke](https://github.com/zefutoff/grammalecte-android/actions/runs/46515361824). CI passed lint, unit tests, performance and stress checks, SBOM, Debug and unsigned Release builds, including both APK no-`INTERNET` checks. The tested merge candidate incorporated #128; the intervening `main` change `3f298cba` was documentation-only.
- Post-merge checks on `b7fcf649`: [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46517343410) **passed**; [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46517343487) **passed** (final conclusions verified 2026-12-01).
- This is a dependency/toolchain merge, **not** a new physical-device acceptance or signed release. Keep a targeted DEV smoke check of the updated UI and Android integrations, release reproducibility, signing, licensing and distribution acceptance as separate gates.
- Live GitHub register at the checkpoint: no open code PRs; open issues [#50](https://github.com/zefutoff/grammalecte-android/issues/50) (Samsung Messages host limitation), [#85](https://github.com/zefutoff/grammalecte-android/issues/85) (F-Droid submission; January revisit previously planned) and [#120](https://github.com/zefutoff/grammalecte-android/issues/120) (deferred dictionary editing). #89 and #126 are completed. No automatic release or issue closure follows #130.

## Keyboard diagnostic checkpoint — 2026-11-30 (PR #128 merge)

- [PR #128](https://github.com/zefutoff/grammalecte-android/pull/128) squash-merged at `0b5f389`; [issue #126](https://github.com/zefutoff/grammalecte-android/issues/126) closed as completed after verification. The selected IME's public `InputMethodInfo.suppressesSpellChecker()` declaration is read on API 31+, independently of editor focus. Older versions report unknown. The warning appears on home, correction status and advanced diagnostics and refreshes on keyboard switching.
- Tested head `a8bc53e` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217490), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217539) and [instrumentation API 26/35/37](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217456). Physical DEV acceptance on a Samsung phone with FUTO Keyboard **v0.1.30**, Samsung Keyboard and the synthetic test IME was confirmed on 2026-11-30: warning visibility and persistence, switching, light/dark themes, native suggestions with Samsung Keyboard, selected-text correction and correction IME. Exact OS build was not recorded. See the acceptance checkpoint in #128.
- Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46513399677) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46513399620) passed on `0b5f389`; Debug and unsigned Release APK logs confirm no `android.permission.INTERNET`. No new physical run on the merge commit is claimed.
- [PR #119](https://github.com/zefutoff/grammalecte-android/pull/119) closed without merging as superseded by #128. The validated separate warning and actual direct-test results are retained; the draft's short-circuit and callback-specific messages, duplicate test fixture and obsolete hypothesis are not adopted. [Decision](https://github.com/zefutoff/grammalecte-android/pull/119#issuecomment-7292246589).
- Upstream [FUTO #1334](https://github.com/futo-org/android-keyboard/issues/1334) remains open. Detection is not a suppression bypass or a FUTO fix. No signed release or publication is implied. Dependency PR #130 is now merged as recorded above; dictionary editing #120 remains deferred.

## Selected-text correction checkpoint — 2026-11-30

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **Selected-text correction / PR #124 / issue #117** | [PR #124](https://github.com/zefutoff/grammalecte-android/pull/124) was **squash-merged** into `main` at [`3ae8e83f`](https://github.com/zefutoff/grammalecte-android/commit/3ae8e83fcd1796d27e09be5a10704e1867de2ec2) on 2026-11-30, after explicit maintainer authorization. Active `ProcessTextActivity` now uses Compose Material 3. Editable host results, read-only copy, separate clipboard fallback, original selection and revision-safe suggestions, asynchronous engine lifecycle and metadata-only diagnostics are preserved by design and tested. | [Issue #117](https://github.com/zefutoff/grammalecte-android/issues/117) is **closed as completed** after verification of the successor `main` checks. The known Samsung Messages limitation [#50](https://github.com/zefutoff/grammalecte-android/issues/50) remains separate. |
| **Automated and physical acceptance** | Final PR head `f1ac2bf1b23b7f994d745743b607c094b79eb2f2` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/45513200367), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/45513200483) and [instrumentation API 26/35/37](https://github.com/zefutoff/grammalecte-android/actions/runs/45513200362); both Debug and unsigned Release APKs passed the no-`INTERNET` check. The maintainer [reported full physical DEV acceptance](https://github.com/zefutoff/grammalecte-android/pull/124#issuecomment-7290649743) on 2026-11-30 covering supported hosts, replace/copy/fallback, suggestion reanalysis, navigation, themes, scaling, keyboard, scrolling and accessibility. A dark-theme screenshot accompanies the reported acceptance; it does not independently prove every host outcome. | Post-merge [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46504573824) passed on `3ae8e83f`. Its [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46504572999) was canceled by the subsequent workflow-only #129 merge, not a confirmed code failure. On successor `main` `efa0e958`, [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46505211062) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46505211449) both **passed**; CI logs confirm both Debug and unsigned Release APKs omit `android.permission.INTERNET`. |
| **Material 3 modernization / parent #89** | All six active app screens are migrated via [#96](https://github.com/zefutoff/grammalecte-android/pull/96) (home and diagnostics), [#104](https://github.com/zefutoff/grammalecte-android/pull/104) (correction status), [#107](https://github.com/zefutoff/grammalecte-android/pull/107) (setup), [#118](https://github.com/zefutoff/grammalecte-android/pull/118) (dictionary), [#122](https://github.com/zefutoff/grammalecte-android/pull/122) (rules), and [#124](https://github.com/zefutoff/grammalecte-android/pull/124) (selected-text correction). Individual physical acceptance is recorded; representative before/after light/dark screenshots are attached to #96. The parent acceptance checklist and evidence were verified, and [issue #89](https://github.com/zefutoff/grammalecte-android/issues/89) is **closed as completed**, along with children #103, #106, #115, #116 and #117. | No remaining screen migration under #89. Diagnostics deliberately retain native `EditText`/`TextView` through Compose interoperability to test the Android spellchecker; the system picker activity has no custom screen. Native IME and system integration are not required to be rewritten in Compose. Independent host/keyboard issues and optional enhancements remain separate. |
| **Other active work** | [PR #127](https://github.com/zefutoff/grammalecte-android/pull/127) was verified merged; #34 remains historical; #126 and #128 are completed as recorded above. [PR #129](https://github.com/zefutoff/grammalecte-android/pull/129) is merged at `efa0e958` (CodeQL action update only); post-merge CI and CodeQL passed. [PR #130](https://github.com/zefutoff/grammalecte-android/pull/130) has since merged as recorded above. [PR #119](https://github.com/zefutoff/grammalecte-android/pull/119) is closed without merge as superseded by #128. [#120](https://github.com/zefutoff/grammalecte-android/issues/120) is the deferred dictionary editing enhancement. | The Material 3 migration is complete. Review dependency PRs separately. No automatic merge of unrelated work. |
| **Release status** | #124 is an accepted DEV feature and a code merge, **not** a new signed or published release. Offline operation and the production/DEV identity boundary remain invariants. | Keep versioning, signing, release acceptance and distribution independent. |

The earlier checkpoints below remain historical; their pending selected-text UI migration statements are superseded by this checkpoint.

---

## Issue #34 checkpoint — 2026-11-27 (FUTO Keyboard identified)

The reporter [confirmed on the physical Pixel 9](https://github.com/zefutoff/grammalecte-android/issues/34#issuecomment-7218591383) that **FUTO Keyboard** was suppressing native system spelling suggestions: switching to the **AOSP keyboard** immediately restored them on GrapheneOS Android 17. This is a keyboard-dependent compatibility finding, not a confirmed Grammalecte engine defect or a GrapheneOS-wide failure. FUTO's [upstream issue #1334](https://github.com/futo-org/android-keyboard/issues/1334) says the Android system spellchecker is disabled by default starting with FUTO `0.1.26` due to multilingual underline behavior; the reporter [also contributed there](https://github.com/futo-org/android-keyboard/issues/1334#issuecomment-7218703935). The exact framework mechanism on this device has not been traced independently.

**State:** [issue #34](https://github.com/zefutoff/grammalecte-android/issues/34) was verified **closed as completed** on 2026-11-27. [PR #125](https://github.com/zefutoff/grammalecte-android/pull/125) was squash-merged at `7e90179f` after CI and CodeQL passed on its head. Post-merge [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46060705046) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46060705041) also passed on `7e90179f`. The closure records the keyboard-dependent cause and the AOSP workaround, not a FUTO fix or universal GrapheneOS compatibility. The earlier failed `v1.0.0-rc1` session remains historical evidence. The reporter's physical-device result was not independently reproduced on their Pixel 9.

**Next action:** [FUTO #1334](https://github.com/futo-org/android-keyboard/issues/1334) remains open and is now the upstream compatibility tracking target. [Issue #126](https://github.com/zefutoff/grammalecte-android/issues/126) remains open. Its implementation is in draft [PR #128](https://github.com/zefutoff/grammalecte-android/pull/128), not in `main`. It uses the public `InputMethodInfo.suppressesSpellChecker()` declaration on API 31+ so the diagnostic does not depend on editor focus; the live `InputMethodManager.isInputMethodSuppressingSpellChecker()` flag is exercised with an active editor in instrumentation. Older versions report unknown. [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217490), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217539) and [API 26/35/37 instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/46066217456) passed on `a8bc53e5b3449e1dee06dd908e129ea33c259a4b` (API 37 passed after retrying a dependency-resolution failure). Debug and unsigned Release APKs passed the no-`INTERNET` check. Physical DEV acceptance with FUTO and a non-suppressing keyboard, followed by explicit merge authorization, remains required. No engine change, suppression bypass, new permission or release is implied.

---

## Current operational checkpoint — 2026-11-24 (rule settings merge)

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **Rule settings Material 3 / PR #122 / issue #116** | [PR #122](https://github.com/zefutoff/grammalecte-android/pull/122) **squash-merged** into `main` at [`31260ca9`](https://github.com/zefutoff/grammalecte-android/commit/31260ca9b3aa20eac3411b0e00057de9b48ddf13) on 2026-11-24, after explicit maintainer authorization. Its final head `15865aa` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/45492603726), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/45492603201), and [API 26/35/37 instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/45492603214); CI checked that Debug and unsigned Release APKs omit `android.permission.INTERNET`. Maintainer confirmed complete physical DEV-device acceptance on 2026-11-24: dictionary variants, rule toggles and persistence, rule reset, full reset including personal dictionary, document-picker import/export and failures, navigation, contrast/themes and scaling. Active `RuleSettingsActivity` is now Compose Material 3; existing settings/engine persistence remained intact. | Post-merge `main` [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/45494914711) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/45494914541) **passed** on `31260ca9`; CI logs confirmed the Debug and unsigned Release APKs still omit `android.permission.INTERNET`. [Issue #116](https://github.com/zefutoff/grammalecte-android/issues/116) was **closed as completed** after verification. No additional validation or merge gate remains for #116. |
| **Remaining UI / issue #89** | [#89](https://github.com/zefutoff/grammalecte-android/issues/89) is **open**. Home dashboard, correction status, onboarding, personal dictionary and correction-rule settings are migrated to Compose Material 3. The remaining active legacy Views screen is `ProcessTextActivity`, tracked as [#117](https://github.com/zefutoff/grammalecte-android/issues/117). | Build #117 in its **own** PR; preserve Android `ACTION_PROCESS_TEXT`, source-app results, read-only/clipboard behavior, offline privacy and physical-host acceptance. Keep #89 open until acceptance. |
| **Deferred enhancement** | [#120](https://github.com/zefutoff/grammalecte-android/issues/120) tracks editing existing personal-dictionary words. | Out of scope for #122 and #117. |
| **Release status** | #122 is a code merge and physical DEV acceptance, **not** a signed release or publication. | Apply independent release/signing/distribution gates if publishing later. |

This section supersedes earlier operational checkpoints; their historical statuses reflect the state at the time.

---

## Current operational checkpoint — 2026-11-24

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **Personal dictionary UI / PR #118 / issue #115** | [PR #118](https://github.com/zefutoff/grammalecte-android/pull/118) **squash-merged** into `main` at [`f338166d`](https://github.com/zefutoff/grammalecte-android/commit/f338166d008dd9753d1896b5ad69563cd9115fc9) on 2026-11-24; [issue #115](https://github.com/zefutoff/grammalecte-android/issues/115) **closed**. The active personal dictionary screen now uses Compose Material 3. The final PR head `8c9c31c` passed [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/45471604378), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/45471604358), and [Android instrumentation API 26/35/37](https://github.com/zefutoff/grammalecte-android/actions/runs/45471604825). CI confirmed Debug and unsigned Release APKs have no `android.permission.INTERNET`. Physical DEV-device acceptance on 2026-11-24 covered dictionary operations and design, then back-arrow consistency and visible error/duplicate feedback in light and dark themes. | Post-merge `main` CI and CodeQL push runs `45489254692` and `45489254784` are **in progress** at this checkpoint; verify their final conclusions separately. No signed release implied. |
| **Prior documentation / PR #114** | [PR #114](https://github.com/zefutoff/grammalecte-android/pull/114) **already squash-merged** at `aa3d65a` before PR #118; its documentation about setup-guide acceptance and legacy UI remains historical. | This checkpoint supersedes former pending #114/#118 statements; no second merge of #114 is necessary. |
| **Remaining modernization / issue #89** | [Issue #89](https://github.com/zefutoff/grammalecte-android/issues/89) stays **open**. Home dashboard, correction status, setup guide and now personal dictionary are Compose Material 3. Active `RuleSettingsActivity` and `ProcessTextActivity` still use Android Views; their separate issues [#116](https://github.com/zefutoff/grammalecte-android/issues/116) and [#117](https://github.com/zefutoff/grammalecte-android/issues/117) remain to be implemented and validated. Optional existing-word editing in the dictionary is deferred to [#120](https://github.com/zefutoff/grammalecte-android/issues/120). | Continue with #116 then #117 in separate PRs, retaining offline and accessibility invariants; keep #89 open until remaining work is validated. |
| **Publication** | Code merged and device-tested in DEV, but **no new signed app release has been published** as part of #118. | Treat future signed release and distribution as separate gates. |

The 2026-11-22 and older checkpoints below are historical and preserve their originally verified statements.

---

## Current operational checkpoint — 2026-11-22

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **Setup guide Material 3 / PR #107 / issue #106** | [PR #107](https://github.com/zefutoff/grammalecte-android/pull/107) **squash-merged** into `main` at `70331efd` on 2026-11-22, after final maintainer approval. [Issue #106](https://github.com/zefutoff/grammalecte-android/issues/106) is **closed**. The integrated PR head `36ab877` passed CI, CodeQL and Android instrumentation API 26/35/37; CI confirmed Debug and unsigned Release APKs have no `android.permission.INTERNET`. Maintainer reported targeted physical DEV-device acceptance on 2026-11-22, supplementing full functional/visual acceptance reported on 2026-11-18. The setup guide itself uses Compose Material 3; no parallel legacy setup screen remains. | **Post-merge** `main` CI and CodeQL push runs `45076430906` and `45076430928` were **in progress** at the time of this checkpoint. Confirm outcomes; do not label post-merge checks green prematurely. |
| **Remaining UI / issue #89** | [Issue #89](https://github.com/zefutoff/grammalecte-android/issues/89) stays open. `RuleSettingsActivity`, `PersonalDictionaryActivity`, and `ProcessTextActivity` still use Android Views and are active screens, **not** obsolete duplicate implementations. The home dashboard, correction-status screen, and setup guide have already been migrated to Compose. | Plan distinct, minimal Material 3 modernization PRs for remaining screens, preserving existing functionality, accessibility and offline constraints. |
| **Release status** | The PR #107 merge is a **code merge**, not a signed APK release. | Do not imply a new published version or release acceptance. |

The 2026-11-21 and older checkpoints below are historical and preserve their originally verified statements.

---

## Current operational checkpoint — 2026-11-21

**GitHub verified:** `main` advanced from `d84e99ed5f24b0a7ad33ea732c26884984a41281` to `58d4e441ce6e5462a8f104e6d1ef55b011beb1d2` (PR #110) and then `82feff91ca5a96e2ab848e695dafbc26c1ebc00c` (PR #111). Both PRs are **merged**, not merely approved.

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **Dependencies / PR #110** | [PR #110](https://github.com/zefutoff/grammalecte-android/pull/110) **squash-merged** at [`58d4e441`](https://github.com/zefutoff/grammalecte-android/commit/58d4e441ce6e5462a8f104e6d1ef55b011beb1d2). Android Gradle Plugin `9.5.1` → `9.5.2` and CycloneDX Gradle plugin `3.5.1` → `3.6.1`; the corresponding artifact SHA-256 entries were committed to `gradle/verification-metadata.xml`. Strict dependency verification remains enabled. PR-head CI (including unsigned Release and APK privacy checks), CodeQL, and Android instrumentation API 26/35/37 all passed after rerunning two transient artifact-verification failures. | Do not infer a new signed release or physical-device acceptance from build-system test success. |
| **GitHub Actions / PR #111** | [PR #111](https://github.com/zefutoff/grammalecte-android/pull/111) **squash-merged** at [`82feff91`](https://github.com/zefutoff/grammalecte-android/commit/82feff91ca5a96e2ab848e695dafbc26c1ebc00c). `actions/setup-java` updated `6.2.0` → `6.3.0` at an immutable commit in five workflows, with `problem-matcher: true` preserving Java diagnostics annotations. PR-head CI, CodeQL, vendored engine smoke, and Android instrumentation API 26/35/37 all passed. | Review post-merge `main` Actions separately from PR-head successes. |
| **Post-merge quality** | On combined `main` application commit `82feff91`, [CI run 44949957457](https://github.com/zefutoff/grammalecte-android/actions/runs/44949957457) **passed** (quality, performance, stress, SBOM, Debug, unsigned Release and packaged APK privacy check) and [CodeQL run 44949957519](https://github.com/zefutoff/grammalecte-android/actions/runs/44949957519) **passed**. The previous `58d4e441` runs were cancelled by concurrency after the second merge; this is not a code failure. Documentation-only [PR #112](https://github.com/zefutoff/grammalecte-android/pull/112) also passed CI and CodeQL before squash merge at `69718eb6`. | No remaining post-merge CI blocker for #110/#111. Android instrumentation does not automatically run on every `main` push; both PR heads passed API 26/35/37. Future releases still require their separate acceptance and publication gates. |
| **Product / distribution** | These merges update build tooling and GitHub Actions, not the published APK. Existing offline/no-`INTERNET`, release identity, signing and DEV-package invariants remain required; no release was created in this work. The 2026-11-15 product checkpoint below remains the last detailed device/feature acceptance record. | Continue #106/#107 and remaining #89 UI work, retain #34/#50 tracking, revisit #85 F-Droid in January, and keep physical-device/reproducibility/licensing gates for any future publication. |
| **Setup guide Material 3 #106 / PR #107 (draft)** | The previous tested feature head `a626776` passed CI, CodeQL and Android instrumentation on API 26/35/37 (2026-11-10), including packaged APK no-`INTERNET` checks. Physical-device reports on 2026-11-18 confirmed the three Android settings actions, dark-theme presentation of all three steps, spell-checker status refresh and automatic advancement on returning from settings. This is **partial physical-device acceptance**, not validation of the later integrated code. | After integrating `main` at `947676a`, revalidate CI/CodeQL, instrumentation API 26/35/37, and offline APK privacy. Physical checks still required: light theme, maximum font/display scaling and scrolling, **Plus tard/Terminer** navigation, and step restoration on rotation. Keep #107 draft and #106 open; do not merge before acceptance. |

---

## Current operational checkpoint — 2026-11-15

This checkpoint incorporates PR #108 over the 2026-11-10 operational snapshot. Historical sections below remain unchanged for traceability; their former open-PR states and counts are not current.

| Area | Verified state | Next action / gate |
| --- | --- | --- |
| **`main` / UI #89** | [PR #96](https://github.com/zefutoff/grammalecte-android/pull/96) **merged** via squash at `c62f1b5e` on 2026-11-10. The Material 3 **home dashboard** is now on `main`; other secondary screens remain to be modernized. | Keep [issue #89](https://github.com/zefutoff/grammalecte-android/issues/89) open and plan secondary-screen work separately. |
| **Correction status UI #103 / PR #104** | [PR #104](https://github.com/zefutoff/grammalecte-android/pull/104) **merged** via squash at `72625ed6` on 2026-11-10. Material 3 status screen accepted on a physical DEV device: light/dark themes, Android settings/IME actions, status refresh, maximum font/display scaling, scrolling and back navigation. PR head `77b0544` passed CI, CodeQL and Android instrumentation; CI logs confirm Debug and unsigned Release APKs omit `android.permission.INTERNET`. [Issue #103](https://github.com/zefutoff/grammalecte-android/issues/103) was **closed** on 2026-11-10. | Keep #89 open for remaining screens; no #103 closure action is pending. |
| **PR #96 validation** | PR head `70c9f9068f5a3174b421f92415757f58cce9247f` passed CI, CodeQL and Android instrumentation. Prior physical-device home-screen acceptance was reported as passed. Maintainer's local `make unsigned-release` succeeded (119 tasks), and the final APK permissions check found no `INTERNET` permission. | Check the **post-merge `main`** quality runs separately; PR-head green checks are not post-merge evidence. |
| **Runtime / licensing** | Audit reported 110 Maven coordinates, 109 Apache-2.0 POM license declarations and one undeclared Guava ListenableFuture POM. Existing third-party notices include QuickJS-KT (Apache-2.0), QuickJS and c-vector (MIT). Local Release APK inventory showed `libquickjs.so` and `libandroidx.graphics.path.so` for arm64-v8a, armeabi-v7a, x86 and x86_64. | No proven license defect. Before **publication**, verify binary provenance and how recipients obtain applicable licenses, notices and source; POM metadata alone is not legal sign-off. |
| **Dependencies / PR #108** | [PR #108](https://github.com/zefutoff/grammalecte-android/pull/108) **squash-merged** at `29579a1c` on 2026-11-15. Compose BOM `2026.06.01` → `2026.09.00`, QuickJS-KT `1.0.15` → `1.0.18`, and `compileSdk` 36 → 37 in the three Android modules; `minSdk` 26 and `targetSdk` 36 unchanged. Strict Gradle artifact checksums retained and deprecated IME show flags corrected for API 37. PR head `16a78b6` passed CI (including unsigned Release privacy check), CodeQL, vendored engine smoke, and API 26/35/37 Android instrumentation. | Post-merge `main` CI [run 43768925393](https://github.com/zefutoff/grammalecte-android/actions/runs/43768925393) and CodeQL [run 43768925440](https://github.com/zefutoff/grammalecte-android/actions/runs/43768925440) **passed** on `29579a1c`. PR/emulator acceptance does not replace a physical-device check, release reproducibility, distribution licensing review or a new signed release. |
| **Other open work** | Issues [#34](https://github.com/zefutoff/grammalecte-android/issues/34) (GrapheneOS reporter follow-up), [#50](https://github.com/zefutoff/grammalecte-android/issues/50) (Samsung Messages host limitation), [#85](https://github.com/zefutoff/grammalecte-android/issues/85) (F-Droid), [#89](https://github.com/zefutoff/grammalecte-android/issues/89) (remaining UI) and [#106](https://github.com/zefutoff/grammalecte-android/issues/106) (Material 3 setup guide) remain **open** on 2026-11-15. [PR #107](https://github.com/zefutoff/grammalecte-android/pull/107) remains **draft**; no device acceptance or merge is implied. F-Droid MR !54224 was last reported closed, not merged; January revisit planned. | Continue #106/#107 and device validation separately; do not reopen F-Droid prematurely. |
| **Published release** | Latest previously verified published version: signed `v1.0.0` (2026-10-31). The #96 merge is **not** a new published release. | New version, signed assets and full release acceptance required for publication. |

**Project invariants:** offline correction with no `android.permission.INTERNET`, no Accessibility Service replacement, pinned Grammalecte/QuickJS boundary, stable production identity/signing, separate `.dev` package. Distinguish merged code, device acceptance and published releases.

**Next priorities:** continue issue #89 via #106/#107 and remaining settings screens; preserve #34/#50 evidence; revisit F-Droid in January; validate the updated QuickJS/Compose runtime on a physical DEV device and complete release reproducibility/licensing review before publishing a new version.

---

## Historical operational summary — audit of 2026-11-07 (not a live status)

**Snapshot:** 2026-11-07, referenced to `main` commit `ef44eb57aab45513e84379a970a9279df10c74d2`. Before an operation, compare this reference with the actual GitHub head, relevant issues/PRs and CI checks; this section is not a live dashboard.

| Area | Verified current position | Next responsible action / completion gate |
| --- | --- | --- |
| **Shipped baseline** | Signed `v1.0.0` is published (2026-10-31). Post-release fixes #92-#95 are merged into `main`, **not shipped** in that APK. | Do not republish changed code as `1.0.0`; prepare a distinct version, changelog and release validation when appropriate. |
| **Primary delivery: UI #89 / PR #96** | Compose Material 3 **home screen only** is on `feat/issue89-home-ui` (`b218562a`); no merge. Latest-head checks have no valid execution, and the earlier Android 17 emulator failed to boot. | Restore CI availability; require latest-head CI, CodeQL, instrumentation on API 26/35/37, theme/scale/a11y evidence, screenshots and dependency notices **before proposing a merge**. Keep #89 open for the secondary screens. |
| **P0: CI availability** | Several recent Actions jobs failed before running any steps; a billing/credit explanation is plausible but **not verified** through GitHub. Last verified green `main` push checks are from 2026-11-04. | Confirm runner/billing availability; rerun only missing relevant checks. Separate startup failures from actual test failures. |
| **P0: F-Droid #85** | The tracked `fdroiddata !54224` was reported **closed, not merged** on 2026-11-03. The closure reason and F-Droid catalog publication are unverified. | Read upstream closure feedback, agree whether to repair/reopen/resubmit, then correct the F-Droid docs and monitoring decision. Do not claim catalog inclusion. |
| **Other open work** | #34: physical Pixel 9 / GrapheneOS session failure not reproduced in an emulator. #50: Samsung Messages `PROCESS_TEXT` insertion issue reproduced, IME fallback works. #97/#99: dependency PRs await meaningful checks. | Preserve #34/#50 and existing test evidence; avoid speculative fixes or merges. Review dependency PRs after CI recovers. |
| **Acceptance debt** | #88 was merged/closed but PR #95 still lists some unconfirmed manual onboarding checks; #90/#91 have documented closure evidence. | Reconcile #88 checks without repeating already passed tests; reopen #90/#91 only for new regression evidence. |

**Non-negotiable constraints:** offline correction (no `INTERNET` permission), no Accessibility Service replacement, pinned vendored Grammalecte/QuickJS boundary, stable released app identity/signing certificate, and separate `.dev` package. A green CI result is not by itself physical-device acceptance or publication authorization.

**Next checkpoint:** record verified Actions recovery, a documented upstream F-Droid decision, a #96 acceptance decision, or any merge/release that materially changes the project state. This documentation-only PR must **remain unmerged until the maintainer explicitly approves it**.

## 1. Evidence standard and limits

Evidence categories used below:

- **Verified (GH):** repository content, GitHub issue/PR state, commits, release metadata, workflow runs or downloaded job logs queried on 2026-11-07.
- **Documented (repo):** claims recorded in the repository's tests, compatibility matrix, release documents or PR descriptions. These are not necessarily independently rerun during this audit.
- **Reported (conversation/device):** earlier project discussion or physical-device reports, not retested in this audit.
- **Pending/unverified:** requires another check or access to an unavailable source.

Scope limitations:

- Available project conversation excerpts were reviewed; a complete, independently searchable archive of every previous project chat was **not** available.
- The maintainer's local working trees, ADB devices and full current test environment were **not** inspected.
- No tests or builds were executed during this audit.
- Current GitHub Actions billing/credits and the platform-level reasons for unstarted jobs were **not** accessible.
- Direct access to GitLab merge request discussion and its closure reason was unavailable; the last recorded GitLab status is from GitHub issue #85, dated 2026-11-03.
- The initial audit was read-only. Follow-up authorization covers only a dedicated documentation PR for this file; it does not authorize an issue change, workflow rerun, PR merge or release.

Source-of-truth order: current GitHub code and metadata; concrete CI logs and test reports; dated repository documents; dated device reports; conversation recollections. Do not replace a device-specific failure with emulator success, or a successful build with unproven functional acceptance.

## 2. Repository snapshot

| Item | State on 2026-11-07 | Evidence |
| --- | --- | --- |
| Visibility / default branch | Public; `main` | [Repository](https://github.com/zefutoff/grammalecte-android) |
| `main` head | `ef44eb57aab45513e84379a970a9279df10c74d2` | [Commit](https://github.com/zefutoff/grammalecte-android/commit/ef44eb57aab45513e84379a970a9279df10c74d2) |
| Latest published stable release | `v1.0.0`, published 2026-10-31; signed APK, CycloneDX SBOM, SHA256SUMS | [Release](https://github.com/zefutoff/grammalecte-android/releases/tag/v1.0.0) |
| App identity | `fr.zefut.grammalecte`, versionName `1.0.0`, versionCode `3` on `main` | [`app/build.gradle.kts`](app/build.gradle.kts) |
| Permanent development variant | `fr.zefut.grammalecte.dev`; can coexist with production; not a store release | [PR #93](https://github.com/zefutoff/grammalecte-android/pull/93) |
| Android support | minSdk 26; targetSdk / compileSdk 36 | [`app/build.gradle.kts`](app/build.gradle.kts) |
| Core toolchain | Gradle 9.6.1; AGP 9.5.0; Kotlin 2.4.21; JDK 17 | [`gradle/`](gradle/), [`gradle/libs.versions.toml`](gradle/libs.versions.toml) |
| Embedded linguistic engine | Grammalecte 2.3.0, upstream commit `47af2080202e647110e5199ebd5d4b51d2bd51db` | [`tools/grammalecte.env`](tools/grammalecte.env) |
| Issues | 8 total: **4 open**, 4 closed | [Issue tracker](https://github.com/zefutoff/grammalecte-android/issues) |
| Pull requests | 90 total: **3 open**, 81 merged, 6 closed without merge | [PR tracker](https://github.com/zefutoff/grammalecte-android/pulls) |

**Existing remote branches (4, verified):**

| Branch | Head | Role |
| --- | --- | --- |
| `main` | `ef44eb57` | Default branch; newer than public v1.0.0 |
| `feat/issue89-home-ui` | `b218562a` | Open PR #96: home dashboard modernization |
| `dependabot/github_actions/github-actions-fffcf8739d` | `e8a2cf68` | Open PR #97 |
| `dependabot/gradle/gradle-minor-patch-a390ea5798` | `ef207661` | Open PR #99 |

The absence of old feature branches from this list does not imply their changes are absent; the associated PRs were merged.

## 3. Implemented and accepted product baseline

The public `v1.0.0` release is real and available. Its repository documentation records a signed APK acceptance, a reproducible build check, a signed RC1-to-stable upgrade test, and a released SBOM. The actual published asset was not re-signed or rehashed in this audit.

### 3.1 Correction functionality

- **Native `SpellCheckerService`:** spelling/grammar proposals through Android framework integration when host editors use that API. Validated in native fields, not universally across apps.
- **`ACTION_PROCESS_TEXT`:** selected-text correction with individual suggestions and explanations, returning corrected text to compatible editable hosts; explicit **Copy and return** fallback when replacement is unavailable.
- **Correction-focused IME / `InputConnection`:** explicit selected-text correction and direct replacement with a return-to-previous-keyboard workflow. The IME is intentionally **not** a general-purpose typing keyboard.
- All three consume the same `GrammarEngine` model and embedded QuickJS/Grammalecte runtime. No correction requests require network access.
- IME/PROCESS_TEXT engine access is serialized; stale selections/results are rejected. IME correction is disabled for sensitive/password input types.

### 3.2 User controls and distribution features

- Rule category options; persistent dictionary choice (all/classic/1990 reform); personal dictionary; reset; versioned preferences import/export. Personal dictionary content is intentionally excluded from preferences export.
- Activation/status UI for native spellchecker and IME, first-run help, French copy, accessibility adjustments, light/dark handling and launcher identity.
- Signed release process, reproducible unsigned builds, F-Droid metadata/Fastlane assets, third-party notices, CycloneDX SBOM, package/privacy checks.

### 3.3 Post-release changes merged into `main`

These changes have been merged **after** the published `v1.0.0` tag and must not be described as shipped in that specific APK:

| PR | Merged change | Evidence / caution |
| --- | --- | --- |
| [#92](https://github.com/zefutoff/grammalecte-android/pull/92) | Native suggestion popup contrast fix | Issue #90 closed after physical light/dark check and successful CI/CodeQL/instrumentation |
| [#93](https://github.com/zefutoff/grammalecte-android/pull/93) | Permanent side-by-side DEV variant | Builds, identity/privacy checks and Galaxy S21 activation documented |
| [#94](https://github.com/zefutoff/grammalecte-android/pull/94) | Compact IME actions | Issue #91 closed; Galaxy S21 manual and instrumentation checks recorded |
| [#95](https://github.com/zefutoff/grammalecte-android/pull/95) | Three-step, state-aware onboarding | Issue #88 closed; outstanding manual acceptance items remain noted in PR body |

Other major previously merged work includes engine/IME integration and safety, compatibility tests, Android 17 and Android 8 coverage, release reproducibility, licensing/SBOM, F-Droid submission preparation and v1.0.0 release documentation. Representative PRs: [#43](https://github.com/zefutoff/grammalecte-android/pull/43), [#53](https://github.com/zefutoff/grammalecte-android/pull/53), [#57](https://github.com/zefutoff/grammalecte-android/pull/57), [#58](https://github.com/zefutoff/grammalecte-android/pull/58), [#59](https://github.com/zefutoff/grammalecte-android/pull/59), [#60](https://github.com/zefutoff/grammalecte-android/pull/60), [#62](https://github.com/zefutoff/grammalecte-android/pull/62), [#63](https://github.com/zefutoff/grammalecte-android/pull/63), [#74](https://github.com/zefutoff/grammalecte-android/pull/74), [#78](https://github.com/zefutoff/grammalecte-android/pull/78), [#82](https://github.com/zefutoff/grammalecte-android/pull/82).

## 4. Established architecture and project decisions

These are accepted decisions, not proposals to revisit without new evidence:

1. **Four modules:** `core`, `engine-grammalecte`, `spellchecker`, `app`, with a pure Kotlin `GrammarEngine` contract ([ADR 0001](docs/adr/0001-modular-boundaries.md)).
2. **Embed QuickJS-KT** to run generated upstream Grammalecte JavaScript; no separate Python runtime on Android ([ADR 0002](docs/adr/0002-quickjs-runtime.md)).
3. **Pin the upstream engine to an immutable commit** and vendor assets reproducibly ([ADR 0003](docs/adr/0003-upstream-pinning.md)).
4. **No Accessibility Service** for automatic text replacement; use Android standard text APIs and document host limitations ([ADR 0004](docs/adr/0004-no-accessibility-mvp.md), [ADR 0006](docs/adr/0006-ime-inputconnection-fallback.md)).
5. **Strict offline/privacy invariant:** no `android.permission.INTERNET`, cloud correction API or runtime downloads; inspect the final packaged APK ([ADR 0005](docs/adr/0005-offline-privacy-invariant.md)).
6. **IME safety:** serialized runtime, content/selection revalidation before commits, no edits to sensitive fields; maintain synthetic-only test fixtures.
7. **Distribution identity:** release package `fr.zefut.grammalecte` is stable; isolated `fr.zefut.grammalecte.dev` for ongoing development; keep release signing certificate stable.
8. **Build/release process:** Gradle wrapper updated manually; CI and local checks share `make` targets; publish only a versioned, validated and signed artifact from an immutable tag. A green CI run alone does not satisfy functional acceptance.

References: [`docs/architecture.md`](docs/architecture.md), [`docs/testing.md`](docs/testing.md), [`docs/release.md`](docs/release.md), [`docs/adr/`](docs/adr/).

## 5. Issue register (all eight issues)

| Issue | State | Evidence and next action |
| --- | --- | --- |
| [#34](https://github.com/zefutoff/grammalecte-android/issues/34) | **OPEN**; reopened | Reporter: physical Pixel 9/GrapheneOS 17 (`2026102101`), RC1 cannot open native French spellchecker session. Maintainer's GrapheneOS 17 x86_64 emulator **passes** with both original `22ce813` and newer `fd2db61`. Device/ROM discrepancy unresolved. Reporter has already confirmed explicit French selection; do not ask for it again. Await requested read-only service/package diagnostic or new physical evidence. |
| [#45](https://github.com/zefutoff/grammalecte-android/issues/45) | CLOSED | Generic PROCESS_TEXT result-contract and host fixture coverage completed. |
| [#50](https://github.com/zefutoff/grammalecte-android/issues/50) | **OPEN** | Samsung Messages on Galaxy S21/Android 15 inserts correction after selected text. Independent debug-only provider reproduced it; strongly supports host-side incompatibility, not a proven Samsung internal root cause. IME direct replacement works. Avoid speculative production change; track documented limitation. |
| [#85](https://github.com/zefutoff/grammalecte-android/issues/85) | **OPEN** | F-Droid upstream MR !54224 was last recorded as **closed** (not merged) on 2026-11-03. Root cause and later changes not directly verifiable; determine why it closed before deciding on a new submission. |
| [#88](https://github.com/zefutoff/grammalecte-android/issues/88) | CLOSED | Guided first-run onboarding merged in #95. PR still lists fresh-install, return-from-settings, light theme, enlarged font and API-matrix acceptance checks as outstanding; reconcile this with existing green instrumentation before asserting full acceptance. |
| [#89](https://github.com/zefutoff/grammalecte-android/issues/89) | **OPEN** | App-wide modern visual design. PR #96 is **only the home screen**; setup/status/rules/diagnostics, cross-theme visuals and screenshots remain required. Do not close with #96. |
| [#90](https://github.com/zefutoff/grammalecte-android/issues/90) | CLOSED | Contrast defect resolved by #92; closure comment cites physical light/dark validation and CI/CodeQL/instrumentation passes at API 26/35/37. No basis to reopen without new regression evidence. |
| [#91](https://github.com/zefutoff/grammalecte-android/issues/91) | CLOSED | Oversized IME actions resolved by #94 with manual/CI/instrumentation evidence, including default and enlarged layouts. |

## 6. Pull request register

### Open PRs (all three)

| PR | Head | State and merge gate |
| --- | --- | --- |
| [#96 - Compose Material 3 home](https://github.com/zefutoff/grammalecte-android/pull/96) | `b218562a7633d310071717815687397de7ebf82f` | **Not merged.** CI/CodeQL/instrumentation on latest head did not run successfully. Last substantive API 37 attempt failed to boot the emulator; API 26 and 35 passed on earlier `d104ce59`. Manual visual evidence and dependency provenance review outstanding. |
| [#97 - GitHub Actions updates](https://github.com/zefutoff/grammalecte-android/pull/97) | `e8a2cf68af9f97f61beaff39ea4da5ce16867e3f` | **Not merged.** `setup-java` 6.1.0 -> 6.2.0 and CodeQL action 4.39.1 -> 4.39.3. Revalidate checks after Actions availability is restored. |
| [#99 - Gradle plugin update](https://github.com/zefutoff/grammalecte-android/pull/99) | `ef2076615ad04377be6adb55a2614af2295c9735` | **Not merged.** AGP 9.5.0 -> 9.5.1 for app/library. Revalidate builds, instrumentation and dependency metadata before merge. |

### Closed PRs

- **81 merged:** historical feature, test, CI, hardening, documentation and release changes; the latest four post-release merges are #92-#95 as listed in Section 3.
- **6 closed without merge:** [#1](https://github.com/zefutoff/grammalecte-android/pull/1), [#2](https://github.com/zefutoff/grammalecte-android/pull/2), [#3](https://github.com/zefutoff/grammalecte-android/pull/3), [#4](https://github.com/zefutoff/grammalecte-android/pull/4), [#51](https://github.com/zefutoff/grammalecte-android/pull/51), [#79](https://github.com/zefutoff/grammalecte-android/pull/79). **Important:** #51's independent Samsung Messages probe was tested physically but deliberately not merged; its implementation is not part of `main`.

## 7. Testing and continuous integration evidence

### Coverage and methods

- JVM unit tests: domain model, suggestion/range normalization and Unicode/UTF-16 behavior.
- JavaScript bridge tests with synthetic stubs; real QuickJS/Grammalecte smoke and regression tests for French spelling and grammar.
- Performance regression targets (`make performance-check`) and memory/runtime stress targets (`make stress-check`); documented thresholds are JVM regression budgets, not device performance guarantees.
- Instrumentation suites for spellchecker and application: Android framework registration, real `SpellCheckerService`, `PROCESS_TEXT`, IME selection/replacement, packaged engine and first-run behavior.
- CI Android API 26/35/37.0 on relevant PRs; 26/30/35/37.0 on scheduled/manual runs. `make instrumented` checks that tests actually ran and XML reports contain neither failures nor errors.
- Physical Galaxy S21/Android 15 functional/compatibility checks, including IME, native spellchecker and `PROCESS_TEXT`; separate local GrapheneOS emulator experiments; external Pixel 9 report remains unresolved.
- Build/privacy: `make check`, `make assemble`, `make unsigned-release`, reproducibility, SBOM and packaged APK INTERNET-permission assertions.

### Dated results - do not treat all green runs as latest-head proof

| Date (UTC) | Scope | Result and qualification |
| --- | --- | --- |
| 2026-10-31 | Public v1.0.0 | Signed release published; repo records signed RC1 -> stable upgrade PASS, personal dictionary/settings preserved, F-Droid-style reproducibility and SBOM validation. [Release](https://github.com/zefutoff/grammalecte-android/releases/tag/v1.0.0), [`docs/upgrade-rc1-to-stable-acceptance.md`](docs/upgrade-rc1-to-stable-acceptance.md). |
| 2026-11-03 | PR #92 / issue #90 | Physical light/dark native popup validation plus CI, CodeQL and API 26/35/37 instrumentation passed according to issue closure comment. |
| 2026-11-03 | PR #93 and #94 | CI, CodeQL and instrumentation passed at PR heads; PR descriptions record physical DEV setup and IME sizing validation. |
| 2026-11-03 | PR #95 | [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/41734820788), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/41734820588), [instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/41734820747) successful on `d4acf62f`; remaining hands-on onboarding checks were still listed in the PR. |
| 2026-11-04 | `main` at `ef44eb57` | [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/41889057141) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/41889056685) successful. This is the last observed `main` push quality run, **not** proof that later scheduled runs succeeded. |
| 2026-11-04 | PR #96 at `a501b05` | CI and CodeQL successful, instrumentation unsuccessful. [Runs](https://github.com/zefutoff/grammalecte-android/pull/96/checks). |
| 2026-11-04 | PR #96 at `d104ce59` | [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/41928673511) and [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/41928673463) successful; [instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/41928673547) succeeded on API 26 and 35, **failed on API 37 before tests** (`Timeout waiting for emulator to boot`, ADB connection refused). |
| 2026-11-05 | PR #96 at `b218562a` | Latest head changes Android 17 emulator userdata size. [CI](https://github.com/zefutoff/grammalecte-android/actions/runs/42086089632), [CodeQL](https://github.com/zefutoff/grammalecte-android/actions/runs/42086089642) and [instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/42086089659) all reported failure but jobs expose no executed steps; no valid test conclusion for this head. |
| 2026-11-07 | Scheduled `main` and Dependabot | Scheduled [instrumentation](https://github.com/zefutoff/grammalecte-android/actions/runs/42367794903) and [F-Droid monitor](https://github.com/zefutoff/grammalecte-android/actions/runs/42376207634), plus dependency PR checks, failed without visible steps. Cause **not directly verified**. |

The #96 PR description reports local Samsung Galaxy S21 `make instrumented` success: **8/8 spellchecker** and **46/46 app tests**, plus checks, DEV/debug/release builds, SBOM (117 components) and two identical unsigned release builds. These are **maintainer-documented PR assertions**; XML output and fresh latest-head CI were not independently reproduced in this audit.

**Actions diagnosis:** unstarted jobs and absent job logs are consistent with the previously reported Actions-credit problem, but GitHub billing settings were not available. Do not label these failures as code regressions or mark them resolved until checks on the relevant heads actually execute.

## 8. F-Droid and external distribution

- Github stable release: **published and verified in release metadata**; this does **not** imply F-Droid catalog publication.
- F-Droid upstream submission: [fdroiddata !54224](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224), tracked by [issue #85](https://github.com/zefutoff/grammalecte-android/issues/85).
- Latest recorded GitLab MR snapshot in issue #85: state `closed`, merge status `not_open`, successful prior pipeline, last update `2026-11-03T17:19:26Z`. **This is not a merged/approved inclusion.**
- Direct GitLab discussion, closure explanation, present MR state and current F-Droid catalog status could **not** be verified in this audit.
- [`docs/fdroid.md`](docs/fdroid.md) still describes upstream review as pending and the recipe as RC1-based (versionCode 2), despite the subsequent v1.0.0 stable release (versionCode 3) and closed MR.
- The [F-Droid monitor](.github/workflows/monitor-fdroid.yml) remains scheduled every six hours. Review whether continued polling of this closed MR is useful after learning why it closed; avoid consuming scarce Actions capacity without a clear next step.

## 9. Discrepancies and consistency risks

| Finding | Status | Required decision or correction |
| --- | --- | --- |
| F-Droid documentation says review pending, while issue #85 records closed-not-merged MR | **Verified discrepancy** | Read closure feedback; choose corrected submission path; update docs/monitor only after decision. |
| `docs/release.md` lists AGP **9.4.1** although current `main` uses **9.5.0** | **Verified discrepancy** | Update toolchain snapshot at the next documentation change. Gradle remains 9.6.1. |
| `main` has code changes after `v1.0.0`, while build still names **1.0.0** | **Verified release-process risk** | Never republish modified code under the already published 1.0.0 identity. Plan a new versionName/versionCode and release notes. |
| `[Unreleased]` in `main` CHANGELOG is empty despite post-release merges #92-#95 | **Verified documentation gap** | Record shipped-vs-unreleased changes before the next release. |
| #88 closed although PR #95 still lists manual acceptance tasks | **Traceability gap** | Reconcile with actual device/test evidence; create targeted follow-up only if criteria remain unmet. Do not automatically reopen. |
| #96 has earlier green runs, but latest head has no valid CI/Android 17 results and screenshots are absent | **Merge blocker** | Validate latest head, API matrix, themes, accessibility, screenshots, third-party notices and provenance. |
| GrapheneOS 17 emulator succeeds but physical Pixel 9 user reports failure | **Real environment difference, not contradiction** | Keep #34 open; follow device-specific diagnostics rather than repeating French-locale checks. |
| Samsung Messages failure persists despite general PROCESS_TEXT tests | **Host-specific limitation, not a failed contract** | Keep IME fallback and document supported/unsupported editors; avoid speculative production fix. |
| Multiple recent Actions workflows fail without starting | **Operational blocker, cause unverified** | Verify credits/runner entitlement and rerun only necessary checks after availability returns. |

## 10. Prioritized work queue

| Priority | Work / exit gate | Status |
| --- | --- | --- |
| **P0** | Restore reliable Actions execution (billing/credits check outside GitHub read API); run missing validation on #96 latest head; separate quota failures from real test failures. | **Blocked on external execution availability** |
| **P0** | Investigate upstream F-Droid MR !54224 closure and feedback; choose whether to repair/reopen/submit a replacement; remove stale monitoring and document the true inclusion status. | **External evidence needed** |
| **P1** | Complete #96 home-phase acceptance: green latest-head CI/CodeQL, instrumentation API 26/35/37, real-device checks, light/dark screenshots, enlarged font, a11y, dependency notices; merge only after evidence. Keep #89 open for remaining screens. | **In progress; PR open** |
| **P1** | Reconcile #88 onboarding post-merge manual checks (fresh install, settings return, light/dark, large font and compact/API 26); record evidence or create a narrowly scoped regression issue. | **Evidence gap** |
| **P1** | Review #97/#99 dependency changes, verification metadata, security and API matrix after CI is functional; avoid merging merely because changes are automated. | **PRs open** |
| **P1** | Correct AGP and F-Droid documentation; populate `[Unreleased]`; agree next versionCode/versionName and release gates before publishing new code. | **Pending maintainer review** |
| **P2** | Continue #34 only when reporter/device-side diagnostic or new reproducing evidence arrives; preserve distinction between emulator and physical GrapheneOS. | **Waiting on external evidence** |
| **P2** | Maintain #50 as a documented Samsung Messages host limitation; reconsider issue lifecycle only with evidence and explicit acceptance of the workaround. | **Open, understood limitation** |

Do not perform an automatic release or close #89 based solely on a green PR. Do not repeat already completed #90 or #91 diagnostics unless new regression evidence appears.

## 11. Maintenance protocol for this file

- **Update triggers:** any PR merge/closure, issue status or acceptance change, release/tag publication, F-Droid upstream status change, meaningful device regression report, or resolution of the Actions execution blocker.
- **At each update:** record date/time and exact `main` SHA, current branches and open items, latest run *on each relevant head*, actual test results, decisions, blockers and next action.
- **Evidence:** link to GitHub issue/PR/commit/run and to a test artifact or dated document when available. Distinguish reported, verified and still-pending outcomes.
- **Release discipline:** do not move published tags, replace signed v1.0.0 assets, silently change app identity, introduce INTERNET permission, or close an issue without satisfying its material acceptance criteria.
- **Approval:** the maintainer approved this snapshot for a dedicated documentation PR on 2026-11-07. Check that the PR changes only `PROJECT_STATE.md`; do not merge until a separate, explicit maintainer decision. CI availability and PR creation are not merge authorization.

## 12. Primary reference links

- [Repository / main](https://github.com/zefutoff/grammalecte-android/tree/main)
- [Issues](https://github.com/zefutoff/grammalecte-android/issues), [pull requests](https://github.com/zefutoff/grammalecte-android/pulls), [Actions runs](https://github.com/zefutoff/grammalecte-android/actions)
- [Stable release v1.0.0](https://github.com/zefutoff/grammalecte-android/releases/tag/v1.0.0)
- [`ROADMAP.md`](ROADMAP.md), [`CHANGELOG.md`](CHANGELOG.md), [`docs/testing.md`](docs/testing.md)
- [`docs/compatibility.md`](docs/compatibility.md), [`docs/release.md`](docs/release.md), [`docs/fdroid.md`](docs/fdroid.md)
- [Open UI PR #96](https://github.com/zefutoff/grammalecte-android/pull/96), [F-Droid tracker #85](https://github.com/zefutoff/grammalecte-android/issues/85)