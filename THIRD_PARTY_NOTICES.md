# Third-party notices

This document lists third-party components included in or used at runtime by
Grammalecte Android.

Test-only dependencies and build-only tools are not listed here. This inventory describes the current source tree; published releases retain the notices and SBOM from their immutable tags.

## Grammalecte

- Project: Grammalecte
- Upstream: https://github.com/algoo/grammalecte
- Version: 2.3.0
- Commit: `47af2080202e647110e5199ebd5d4b51d2bd51db`
- License: GPL-3.0
- Purpose: French spelling and grammar engine and Graphspell dictionaries

The vendoring script builds the upstream JavaScript distribution from source
instead of downloading an opaque prebuilt artifact.

The exact vendored revision is recorded in:

- `tools/grammalecte.env`
- `third_party/grammalecte/UPSTREAM.json`
- `engine-grammalecte/src/main/assets/grammalecte/UPSTREAM.txt`

Upstream Grammalecte license files are preserved under:

    third_party/grammalecte/

## QuickJS-KT

- Project: quickjs-kt
- Upstream: https://github.com/dokar3/quickjs-kt
- Maven artifact: `io.github.dokar3:quickjs-kt:1.1.3`
- Android artifact: `io.github.dokar3:quickjs-kt-android:1.1.3`
- Version: 1.1.3
- Upstream tag revision reviewed: `f2d55d019c32d41ae7f55f51b855821385fc9e96`
- License: Apache-2.0
- Purpose: Kotlin/Android binding used to execute the embedded Grammalecte JavaScript engine

License text:

    third_party/licenses/quickjs-kt/LICENSE.txt

### Embedded QuickJS

QuickJS-KT embeds the QuickJS native engine.

- Project: QuickJS
- Upstream: https://github.com/bellard/quickjs
- Commit used by QuickJS-KT 1.1.3:
  `25197744030a9659b5a6e6f861ae78981b5fce07`
- Upstream VERSION: 2026-06-04
- License: MIT
- Copyright: Fabrice Bellard and Charlie Gordon

License text:

    third_party/licenses/quickjs/LICENSE

### Embedded c-vector

QuickJS-KT uses c-vector in its JNI/native binding layer.

- Project: c-vector
- Upstream: https://github.com/eteran/c-vector
- Commit used by QuickJS-KT 1.1.3:
  `774773d4cb1e66dd736e90e7f482d4f22af464c6`
- License: MIT
- Copyright: Evan Teran

License text:

    third_party/licenses/c-vector/LICENSE

The upstream v1.1.3 Git tree and CMake configuration confirm these native revisions. Both native revisions are unchanged from QuickJS-KT 1.1.0. The QuickJS-KT and QuickJS license blobs match the committed license texts exactly; c-vector matches after whitespace normalization. Machine-readable provenance is recorded in `third_party/quickjs-kt/UPSTREAM.json`. Published Maven artifact provenance is checked separately by the release audit, including an independent Maven Central AAR download and SHA-256 comparison. This is not a source-to-binary rebuild of QuickJS-KT.

## Kotlin standard library

- Project: Kotlin
- Upstream: https://github.com/JetBrains/kotlin
- Maven artifact: `org.jetbrains.kotlin:kotlin-stdlib:2.4.21`
- Version: 2.4.21
- License: Apache-2.0

License text:

    third_party/licenses/kotlin/LICENSE.txt

The Kotlin standard library contains code derived from additional
open-source projects. Their upstream notices are preserved under:

    third_party/licenses/kotlin/third_party/

This includes:

- GWT-derived collections code — Apache-2.0
- ThreeTenBP-derived time code — BSD-3-Clause
- Guava-derived unsigned-number code — Apache-2.0
- Boost-derived JVM math code — Boost Software License 1.0

## Kotlin Coroutines

- Project: kotlinx.coroutines
- Upstream: https://github.com/Kotlin/kotlinx.coroutines
- Maven artifact: `org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0`
- Version: 1.11.0
- License: Apache-2.0

License and NOTICE files:

    third_party/licenses/kotlinx-coroutines/LICENSE.txt
    third_party/licenses/kotlinx-coroutines/NOTICE.txt

## JetBrains annotations

- Project: JetBrains Java Annotations
- Upstream: https://github.com/JetBrains/java-annotations
- Resolved Maven artifact: `org.jetbrains:annotations:23.0.0`
- Version: 23.0.0
- License: Apache-2.0

Some dependency metadata requests version 13.0, but Gradle resolves the runtime
dependency to 23.0.0. Only the resolved 23.0.0 artifact is distributed.

License text:

    third_party/licenses/jetbrains-annotations/LICENSE.txt

## AndroidX and Jetpack Compose

- Project: AndroidX / Jetpack Compose / Material 3
- Upstream: https://android.googlesource.com/platform/frameworks/support/
- Maven groups: `androidx.*`
- Compose BOM: `androidx.compose:compose-bom:2026.12.00`
- Activity Compose: 1.13.0
- Exact resolved Compose, Material and Lifecycle versions: see the generated release runtime SBOM. The candidate inventory and notices must be reviewed before publication.
- License: Apache-2.0
- Purpose: Android UI components, theming, navigation support,
  lifecycle handling, accessibility and supporting Android libraries

This inventory includes transitive AndroidX runtime dependencies.
Their exact resolved coordinates and versions are recorded in the
CycloneDX SBOM. The Compose compiler plugin is build-only and is not
part of the release runtime inventory.

License text:

    third_party/licenses/apache-2.0/LICENSE.txt

## Kotlin Serialization

- Project: kotlinx.serialization
- Upstream: https://github.com/Kotlin/kotlinx.serialization
- Resolved artifacts: `kotlinx-serialization-core`,
  `kotlinx-serialization-core-jvm` and `kotlinx-serialization-bom`
- Version: 1.7.3
- License: Apache-2.0
- Purpose: Transitive Kotlin serialization runtime dependency

License and upstream NOTICE files:

    third_party/licenses/apache-2.0/LICENSE.txt
    third_party/licenses/kotlinx-serialization/NOTICE.txt

## Additional Apache-2.0 runtime dependencies

### Guava ListenableFuture

- Project: Google Guava
- Upstream: https://github.com/google/guava
- Maven artifact: `com.google.guava:listenablefuture:1.0`
- License: Apache-2.0

### JSpecify

- Project: JSpecify
- Upstream: https://github.com/jspecify/jspecify
- Maven artifact: `org.jspecify:jspecify:1.0.0`
- License: Apache-2.0

Shared Apache-2.0 license text:

    third_party/licenses/apache-2.0/LICENSE.txt

## Release distribution

The release APK includes this document, the project's license, the preserved
upstream texts listed above, and the license/NOTICE entries from resolved
runtime archives under assets/licenses/. The runtime index identifies each
original archive SHA-256 and notice member path. The release audit verifies
those bytes against the original archives and the runtime SBOM, and produces
a separate license bundle and audit report for publication. The release tag
and the immutable upstream references identify the corresponding source.
See docs/release.md for the required final review.

## Maintenance

Review this document whenever:

- a runtime dependency is added, removed or upgraded;
- the embedded Grammalecte revision changes;
- QuickJS-KT changes version;
- QuickJS-KT changes its native QuickJS or c-vector revisions;
- the final packaged native libraries change.

The dependency versions used by the project are declared in:

    gradle/libs.versions.toml

The generated runtime dependency inventory is available as a CycloneDX SBOM.
