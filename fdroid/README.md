# F-Droid build recipe candidate

This directory contains a candidate F-Droid build recipe for
Grammalecte Android.

It is not the official fdroiddata repository.

## Target release

The renewed upstream recipe targets stable v1.1.0 (versionCode 6), exact source `6ae1db7923279626b831e345c6121beb5979af89`, using JDK 17 and Python 3. The original signer is unchanged.

Application ID: `fr.zefut.grammalecte`. The historical RC1 recipe is retained locally for traceability.

## Validation and submission

On 2027-01-02, [MR !54224](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/54224) was reopened. [Pipeline 3273865406](https://gitlab.com/Zefut/fdroiddata/-/pipelines/3273865406) passed all nine jobs, including independent build and verification against the published signed APK and allowed signer. The previous closure concerned project age; an eligibility exception was requested based on 280 APK downloads (not unique users). Daily monitoring is active. Catalog inclusion remains pending maintainer review.

See [F-Droid status](../docs/fdroid.md). The authoritative recipe after inclusion will be maintained in fdroiddata. No published tag or release artifact is modified.
