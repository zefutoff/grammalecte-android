# Software Bill of Materials

Grammalecte Android generates a machine-readable CycloneDX Software Bill of
Materials for the runtime contents of the Android release.

## Format

The authoritative generated SBOM is:

    build/reports/sbom/grammalecte-android.cdx.json

It currently uses CycloneDX specification 1.6.

Generate and validate it with:

    make sbom

## Scope

The SBOM is intentionally scoped to components required by the release
runtime.

It includes:

- the Android application and internal Gradle modules;
- QuickJS-KT, its Android runtime and embedded native QuickJS and c-vector;
- Kotlin runtime dependencies;
- kotlinx.coroutines runtime dependencies;
- transitive runtime components selected by Gradle;
- the vendored Grammalecte engine and Graphspell dictionaries.

Test-only dependencies and build tooling are intentionally excluded from the
runtime SBOM.

Examples of excluded components include JUnit, AndroidX Test and the
CycloneDX Gradle plugin itself.

## Gradle dependency inventory

The CycloneDX Gradle plugin generates an aggregate SBOM from the resolved
runtime dependency graphs.

Only runtime configurations relevant to the application release are selected.

Gradle dependency verification remains enabled independently through:

    gradle/verification-metadata.xml

## Vendored Grammalecte

Grammalecte is stored directly in the repository rather than resolved as a
Gradle dependency, so it does not naturally appear in the Gradle dependency
graph.

The project therefore enriches the generated CycloneDX document with the
vendored Grammalecte component.

Its version and immutable upstream commit are read from:

    tools/grammalecte.env

The resulting dependency relationship explicitly records:

    engine-grammalecte
        -> Grammalecte

The SBOM also records the upstream VCS reference, GPL-3.0 license metadata,
vendored status and pinned upstream commit.

## Release identity and embedded native components

The enrichment reads the application versionName/versionCode from
`app/build.gradle.kts`, assigns the shared release version and GPL-3.0-only
license to the root and internal modules, and replaces the Gradle
`unspecified` package identifiers with versioned generic package URLs.
Dependency references are updated consistently.

Reviewed QuickJS-KT and native submodule revisions are recorded in
`third_party/quickjs-kt/UPSTREAM.json`. The catalog and the resolved
QuickJS-KT artifacts must match the reviewed binding version.
QuickJS and c-vector are represented as separate MIT-licensed components
with pinned VCS references linked to quickjs-kt-android. These are source
provenance records, not an independently reproduced upstream AAR build.

The validator rejects missing or duplicate components, stale project versions,
incorrect native revisions/licenses, missing graph edges and dangling references.
Synthetic regression tests are included in `make check`. The enrichment stamps the exact Git checkout and current GitHub Actions run (if applicable), replacing stale cached generator build references.

## Resolved dependency normalization

Gradle resolves `org.jetbrains:annotations:13.0` to `23.0.0`
for the current release runtime.

The CycloneDX generator may list both the requested and the
selected versions. During enrichment, the obsolete 13.0 component
is removed and references are redirected to the resolved 23.0.0
component.

This normalization is specific to the currently verified dependency
versions and must be reviewed when Kotlin or related dependencies
are upgraded.

## Validation

The SBOM validator checks:

- CycloneDX format and specification version;
- presence of the application modules;
- presence of required runtime dependencies;
- absence of known test-only dependencies;
- presence of exactly one Grammalecte component;
- consistency with tools/grammalecte.env;
- the dependency relationship between engine-grammalecte and Grammalecte.

Validation failures cause make sbom to fail.

## Release artifacts

The manual signed-release workflow generates the SBOM from the same source
commit used for the signed APK.

The GitHub Actions release artifact contains:

- the signed APK;
- the signed APK SHA-256 checksum;
- the CycloneDX JSON SBOM;
- the SBOM SHA-256 checksum;
- a runtime audit report and deterministic license ZIP, with their SHA-256 checksums.

The SBOM does not replace THIRD_PARTY_NOTICES.md or the final third-party
license review. Run make release-audit after building the release APK and
SBOM to reconcile original runtime archive bytes, committed verification pins,
packaged license assets and native library inventory. See docs/release.md.
These checks complement, rather than replace, source review and human review
of the actual notice contents.

## Maintenance

Whenever a runtime dependency or vendored component changes:

1. update the project dependency or vendored metadata;
2. regenerate dependency verification metadata when required;
3. run make sbom;
4. inspect the generated dependency inventory;
5. update THIRD_PARTY_NOTICES.md when licensing information changes;
6. run the normal project checks.
