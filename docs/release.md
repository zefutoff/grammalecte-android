# Release process

The repository now contains the committed Gradle wrapper and pinned Grammalecte assets required for normal builds.

A public release should still be produced only from a clean checkout and after all release checks below succeed.

## Reproducible unsigned release build

The current reproducibility guarantee covers the unsigned release APK.
Signing is handled separately and is not yet part of this guarantee.

Two builds are considered reproducible when they:

- start from the exact same Git commit;
- use separate source worktrees;
- use the committed Gradle wrapper;
- disable the Gradle build and configuration caches;
- produce byte-for-byte identical APK files.

Run:

    make release-reproducibility

The command builds the application twice from separate temporary Git
worktrees and compares both SHA-256 hashes and the final APK bytes.

The expected artifact is:

    app/build/outputs/apk/release/app-release-unsigned.apk

The initial validation produced identical unsigned APKs from two independent
worktrees.

The current main source-tree build configuration uses:

- Gradle 9.6.1;
- Android Gradle Plugin 9.5.3;
- Kotlin 2.4.21;
- JDK 17;
- compileSdk 37.1;
- targetSdk 36;
- minSdk 26;
- Compose BOM 2026.12.00;
- QuickJS-KT 1.1.3 (native revisions recorded in `third_party/quickjs-kt/UPSTREAM.json`);
- Grammalecte 2.3.0;
- Grammalecte commit 47af2080202e647110e5199ebd5d4b51d2bd51db.

The published v1.1.0 tag uses QuickJS-KT 1.1.0 and Compose BOM 2026.11.01. Later dependency and documentation changes on main are not part of that release.

Gradle dependency verification is enabled through
`gradle/verification-metadata.xml`.

The Gradle distribution checksum is pinned in
`gradle/wrapper/gradle-wrapper.properties`.

### Manual release build

Build the unsigned release APK with:

    ./gradlew :app:assembleRelease \
        --no-daemon \
        --no-build-cache \
        --no-configuration-cache

Verify the offline privacy invariant with:

    ./tools/check-apk-permissions.sh \
        app/build/outputs/apk/release/app-release-unsigned.apk

Record its SHA-256 with:

    sha256sum app/build/outputs/apk/release/app-release-unsigned.apk

The current release build may warn that `libquickjs.so` cannot be stripped.
This is currently non-fatal. The reproducibility check compares the final APK
bytes and therefore still detects differences in the packaged native library.

### Signed release pipeline

The reproducibility procedure above still applies to the unsigned APK.
Signing is performed as a separate step.

Private signing keys must never be committed to the repository.

The expected release signing certificate SHA-256 fingerprint is stored in:

    config/release-signing-cert.sha256

Local signing requires the following environment variables:

    GRAMMALECTE_SIGNING_KEYSTORE
    GRAMMALECTE_SIGNING_KEY_ALIAS
    GRAMMALECTE_SIGNING_STORE_PASSWORD
    GRAMMALECTE_SIGNING_KEY_PASSWORD

Run:

    make signed-release

This command:

1. builds the unsigned release APK with Gradle caches disabled;
2. verifies that the unsigned APK does not request INTERNET permission;
3. signs it with `tools/sign-release-apk.sh`;
4. verifies the APK signature;
5. verifies that the signer certificate matches the committed fingerprint;
6. verifies the privacy invariant again on the signed APK.

The resulting local artifact is:

    app/build/outputs/apk/release/app-release-signed.apk

GitHub Actions also provides the manually triggered workflow:

    .github/workflows/release.yml

The workflow uses the protected `release` environment and is restricted to
the `main` branch. Its signing material is stored only as GitHub environment
secrets.

The workflow uploads the signed APK, SBOM, runtime audit JSON, license ZIP and checksums as GitHub Actions artifacts. It does not create or publish a GitHub Release.

The workflow does not automatically publish a GitHub Release.
The first signed release candidate, `v1.0.0-rc1`, was published
separately with its APK, CycloneDX SBOM and `SHA256SUMS`.
Future releases must preserve the existing signing identity.

## Distribution licenses and runtime provenance

Release builds require Python 3 (standard library only). The Android Gradle
release variant generates assets/licenses from the tracked project license,
THIRD_PARTY_NOTICES.md, vendored license/provenance files, and verbatim
LICENSE/NOTICE/copyright entries in its resolved runtime JAR/AAR archives,
including nested JARs. Entries are deduplicated by SHA-256 and indexed by
original artifact hash and member path; generated assets contain no local
absolute paths or timestamps. No additional downloads are made by this
packaging task.

After building and generating the SBOM, run:

    make release-audit
    make release-audit APK=app/build/outputs/apk/release/app-release-signed.apk AUDIT_ARGS=--verify-upstream-quickjs

The audit compares each binary Maven component's SBOM SHA-256 with committed
Gradle verification metadata and the original archive bytes in Gradle's cache,
checks the final APK's generated license asset contents, accounts for packaged
native libraries and records source/APK/SBOM hashes. POM-only entries record
metadata pins and available verified cached metadata; they are not counted as
distributed binary archives. The optional Maven Central check independently
downloads the QuickJS Android AAR URL from its checksum-verified module
metadata and compares the bytes to the committed pin and SBOM. Release PR
and signed workflows require this check. It does not independently rebuild
upstream binaries from source.

Review build/reports/release-audit/runtime-audit.json and license-bundle.zip
before publication. Publish both along with the exact accepted APK, SBOM and
SHA256SUMS. The release tag must point to the exact signed source commit.
Provide access to corresponding source under the project's GPL license,
including pinned vendored engine source and build scripts; the license bundle
does not replace that obligation. F-Droid must rebuild the same release
including these assets; its recipe needs Python 3 at build time.

## Release checklist

1. CI is green on the target commit.
2. The working tree is clean.
3. `make check` passes.
4. `tools/check-vendor.sh` passes.
5. Regenerating the pinned Grammalecte assets produces no Git diff.
6. `make instrumented` passes on a dedicated Android device or emulator.
   Its XML report validator must confirm that both suites actually ran.
7. The release APK or AAB is built from the exact tagged commit.
8. The packaged application is inspected for unexpected permissions.
9. `tools/check-apk-permissions.sh` confirms that the final APK does not request `android.permission.INTERNET`.
10. The application still satisfies the documented offline-only invariant.
11. Real spelling and grammar correction are smoke-tested on a physical device.
12. `SpellCheckerService`, `PROCESS_TEXT` and IME setup are checked on the target release build.
13. Third-party notices and licenses are reviewed; runtime audit passes, and the final APK contains the verified license assets.
14. The changelog contains all user-visible changes.
15. Release metadata records the Android app version, exact source commit and embedded Grammalecte revision.
16. Signed stable upgrades from published v1.0.0 and the accepted RC, and a fresh-install smoke test, are accepted before publication.

## Build environment

Release documentation should record at least:

- Gradle version;
- Android Gradle Plugin version;
- Kotlin version;
- JDK version;
- compile SDK;
- minimum Android API;
- Grammalecte version;
- pinned Grammalecte commit.

The Gradle wrapper should be used for release builds.

## Gradle wrapper updates

The wrapper version is deliberately maintained manually.

When upgrading Gradle:

1. update `tools/bootstrap-gradle-wrapper.sh`;
2. update its official distribution SHA-256;
3. regenerate the wrapper;
4. review `gradlew`, `gradlew.bat` and `gradle/wrapper/*`;
5. run the complete CI suite;
6. commit the wrapper update as one reviewed change.

Dependabot does not automatically update the Gradle wrapper.

## Versioning

Use semantic versioning for the Android integration.

Grammalecte's version is tracked separately in `tools/grammalecte.env`.

Example:

- Android app `0.3.0`;
- embedded Grammalecte `2.3.0`.

An upstream engine update does not automatically require an Android major version bump unless it changes the integration contract or user-visible compatibility policy.

## Tagging

A release tag should identify exactly the commit used to build the published APK or AAB.

Do not rebuild a published version from a later commit under the same version number.

## First stable release: v1.0.0

Published on 2026-10-31.

- Version: 1.0.0 (versionCode 3)
- Source commit: e1462fd3f2161d4a08c73acca18239e286a29ff0
- Signed release workflow: 41215314326
- Official APK SHA-256:
  43538f909caaf4b91d56146b3176cf168c163c6d171a449d9dfeb1d62424aca7
- Official RC1-to-stable upgrade acceptance: PASS
- F-Droid-style reproducibility: PASS
- CycloneDX SBOM and public checksums: verified

Release:
https://github.com/zefutoff/grammalecte-android/releases/tag/v1.0.0

Known limitations remain documented in issues #34 and #50.

Official F-Droid inclusion remains subject to upstream review:
https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224

Do not move the published tag or replace its signed APK.

## Latest stable release: v1.1.0

Published on 2027-01-01, versionCode 6, exact source `6ae1db7923279626b831e345c6121beb5979af89`. See [release acceptance](releases/v1.1.0.md) and [F-Droid status](fdroid.md). Never move the tag or replace the published APK.
