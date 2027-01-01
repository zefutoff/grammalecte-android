import assert from "node:assert/strict";
import test from "node:test";
import { parseReleaseContext, enrichReleaseMetadata, validateReleaseMetadata } from "./sbom-release-metadata.mjs";

const upstream = {
    "version": "1.1.0",
    "repository": "https://github.com/dokar3/quickjs-kt",
    "commit": "7f9b064228a290012309b66bfca10698189ebce6",
    "nativeComponents": [
        {
            "group": "bellard",
            "name": "quickjs",
            "version": "2026-06-04",
            "commit": "25197744030a9659b5a6e6f861ae78981b5fce07",
            "repository": "https://github.com/bellard/quickjs",
            "license": "MIT"
        },
        {
            "group": "eteran",
            "name": "c-vector",
            "version": "774773d4cb1e66dd736e90e7f482d4f22af464c6",
            "commit": "774773d4cb1e66dd736e90e7f482d4f22af464c6",
            "repository": "https://github.com/eteran/c-vector",
            "license": "MIT"
        }
    ]
};
const app = 'versionCode = 5\nversionName = "1.1.0-rc2"\n';
const catalog = 'quickjs = "1.1.0"\n';
const context = parseReleaseContext(app, catalog, upstream);

function fixture() {
    const component = (group, name, version) => {
        const ref = "pkg:maven/" + group + "/" + name + "@" + version;
        return { group, name, version, type: "library", "bom-ref": ref, purl: ref };
    };
    const root = component("unspecified", "grammalecte-android", "unspecified");
    const internals = ["app", "core", "engine-grammalecte", "spellchecker"].map(name =>
        component("grammalecte-android", name, "unspecified"));
    const externalCore = component("androidx.core", "core", "1.19.0");
    const binding = component("io.github.dokar3", "quickjs-kt", "1.1.0");
    const android = component("io.github.dokar3", "quickjs-kt-android", "1.1.0");
    const components = [...internals, externalCore, binding, android];
    const deps = components.map(c => ({ ref: c["bom-ref"], dependsOn: [] }));
    deps[0].dependsOn = [internals[1]["bom-ref"], externalCore["bom-ref"]];
    deps[2].dependsOn = [binding["bom-ref"]];
    deps[5].dependsOn = [android["bom-ref"]];
    return { metadata: { component: root }, components, dependencies: deps };
}

function enriched() {
    const bom = fixture();
    enrichReleaseMetadata(bom, context);
    return bom;
}

test("enriches internal modules and native graph without changing external core", () => {
    const bom = enriched();
    validateReleaseMetadata(bom, context);
    assert.equal(bom.metadata.component.version, "1.1.0-rc2");
    assert.equal(bom.components.length, 9);
    assert.equal(bom.components.find(c => c.group === "androidx.core").version, "1.19.0");
    const snapshot = structuredClone(bom);
    enrichReleaseMetadata(bom, context);
    assert.deepEqual(bom, snapshot);
});

test("rejects stale reviewed metadata and resolved dependency versions", () => {
    assert.throws(() => parseReleaseContext(app, 'quickjs = "1.2.0"\n', upstream), /catalog/);
    const bom = fixture();
    bom.components.find(c => c.name === "quickjs-kt-android").version = "1.0.18";
    assert.throws(() => enrichReleaseMetadata(bom, context), /resolved/i);
});

test("rejects stale internal identity, missing native license and graph edges", () => {
    let bom = enriched();
    bom.components.find(c => c.name === "app").version = "unspecified";
    assert.throws(() => validateReleaseMetadata(bom, context), /internal/);
    bom = enriched();
    bom.components.find(c => c.name === "quickjs").licenses = [];
    assert.throws(() => validateReleaseMetadata(bom, context), /native/);
    bom = enriched();
    bom.dependencies.find(d => d.ref.includes("quickjs-kt-android")).dependsOn = [];
    assert.throws(() => validateReleaseMetadata(bom, context), /Missing dependency edge/);
    bom = enriched();
    bom.dependencies[0].dependsOn.push("stale-ref");
    assert.throws(() => validateReleaseMetadata(bom, context), /dangling/);
});
