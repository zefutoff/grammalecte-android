# F-Droid inclusion status

Grammalecte Android has published signed releases v1.0.0-rc1 and
v1.0.0 on GitHub. F-Droid inclusion is a separate milestone. The last
recorded upstream request was closed without merging on 2026-11-03;
current catalog inclusion has not been independently verified.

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

The developer-signed `v1.0.0-rc1` (versionCode 2) and stable `v1.0.0`
(versionCode 3) APKs are published on GitHub. The existing submission
references RC1, not the stable tag or the current development tree.
F-Droid must independently rebuild and verify matching APK contents
before distributing that developer-signed binary.

## Upstream inclusion request

The submitted F-Droid recipe is tracked in:

https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224

The submission uses:

- application ID `fr.zefut.grammalecte`;
- release candidate `1.0.0-rc1`, versionCode 2;
- a pinned source commit and signing certificate;
- reproducible unsigned APK compilation;
- tag-based update checking.

The inclusion pipeline passed its build, APK, lint, source,
metadata formatting and update-check jobs. The last monitor snapshot in
[issue #85](https://github.com/zefutoff/grammalecte-android/issues/85)
records state `closed`, merge status `not_open`, pipeline `success`
(#3014485243), and last update 2026-11-03 17:19 UTC. The closure reason
and current upstream state have not been independently established.
A successful pipeline is not inclusion approval.

## Remaining work

The maintainer plans to renew the submission in late December 2026,
subject to confirming the applicable waiting period and upstream feedback.
The stable v1.0.0 release was published on 2026-10-31; three calendar
months from that date fall on 2027-01-31. The starting date of any
upstream waiting period must be confirmed before resubmission.

1. Read the upstream closure feedback and confirm whether to reopen the
   original MR or submit a replacement; do not assume why it closed.
2. Select an immutable published release tag and update the recipe as
   appropriate, including its source commit, version, APK URL and certificate.
   Do not point the recipe at unreleased main or reuse a published version
   for changed code.
3. Re-run reproducibility and metadata validation against that signed APK.
4. Address upstream feedback, obtain approval and verify actual catalog publication.
5. Verify the distributed APK and subsequent signature-compatible updates.

The existing monitor targets the closed MR. Scheduled polling is paused
while the submission is deferred; manual dispatch remains available.
Restore or retarget scheduled monitoring only after the renewed upstream
submission is made.
See issue #85 for tracking.

Passing CI alone does not imply acceptance into the official catalog.
