# F-Droid inclusion status

Stable v1.0.0 and v1.1.0 are published on GitHub. F-Droid inclusion is a separate milestone and remains pending.

## Upstream store metadata

Localized application metadata is maintained directly in the source
repository using the Fastlane-compatible structure:

    fastlane/metadata/android/

The current locales are:

    en-US
    fr-FR

The metadata is validated as part of make check.

Both locales contain descriptions, changelogs, 512x512 PNG icons
and phone screenshots. The English listing currently uses authentic
screenshots of the French-language application interface.
These assets are available in the source repository for future tags.

## Reproducible APK verification

The project provides an F-Droid-style reproducibility check:

    make fdroid-reproducibility

The check:

1. starts from the current committed source revision;
2. creates a clean Git clone;
3. builds the unsigned release APK from that clone;
4. copies the signature from the upstream signed APK with apksigcopier;
5. compares the reconstructed APK byte-for-byte with the upstream APK.

A mismatch causes the check to fail.

## APK signing compatibility

Release APKs are signed with Android Build Tools 34.0.0.

The release signing script intentionally selects this apksigner version rather
than whichever Android Build Tools version happens to be newest on the build
machine.

The expected SHA-256 signing certificate fingerprint is stored in:

    config/release-signing-cert.sha256

Current fingerprint:

    0d8ac9f2341257482c8380be5758169f889e606691787d13edbbb9649a2f3144

## Android VCS metadata

Release builds disable Android Gradle Plugin VCS metadata:

    vcsInfo.include = false

Without this setting, the generated APK can differ according to how the Git
checkout is represented on disk. In particular, normal repositories and Git
worktrees can produce different META-INF/version-control-info.textproto
contents.

The source revision remains independently available through Git tags, release
metadata and the source repository.

## F-Droid build recipe

The Android namespace and application ID are finalized as:

    fr.zefut.grammalecte

This identifier is considered stable and must not change after the first
public release.

The previous development identifier:

    fr.grammalecteandroid.unofficial

was used only by pre-release development builds. Android treats the new
application ID as a different application, so development installations using
the previous identifier do not upgrade in place.

The final F-Droid recipe can now define:

- the final application ID;
- the public Git repository;
- the exact full Git commit for each release;
- the version name and version code;
- the versioned upstream APK location;
- the expected APK signing certificate;
- the Gradle release build procedure.

The renewed upstream recipe targets stable v1.1.0 (versionCode 6), exact source `6ae1db7923279626b831e345c6121beb5979af89`, using JDK 17 and Python 3. The original signer is unchanged.

## Upstream inclusion request

On 2027-01-02, [MR !54224](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224) was reopened. [Pipeline 3273865406](https://gitlab.com/Zefut/fdroiddata/-/pipelines/3273865406) passed all nine jobs, including independent build and verification against the published signed APK and allowed signer. The previous closure concerned project age; an eligibility exception was requested based on 280 APK downloads (not unique users). Daily monitoring is active. Catalog inclusion remains pending maintainer review.

## Remaining work

1. Address upstream feedback and obtain inclusion approval.
2. Verify actual catalog publication and distributed APK.
3. Verify subsequent signature-compatible updates.

See [issue #85](https://github.com/zefutoff/grammalecte-android/issues/85). Passing CI does not imply catalog inclusion. Do not change the published tag or APK.
