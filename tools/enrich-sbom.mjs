#!/usr/bin/env node

import fs from "node:fs";
import { execFileSync } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { enrichReleaseMetadata, readReleaseContext } from "./sbom-release-metadata.mjs";

const scriptDirectory = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(scriptDirectory, "..");

const input =
    process.argv[2] ??
    path.join(root, "build/reports/cyclonedx/bom.json");

const output =
    process.argv[3] ??
    path.join(root, "build/reports/sbom/grammalecte-android.cdx.json");

const metadataFile = path.join(root, "tools/grammalecte.env");

function fail(message) {
    console.error(message);
    process.exit(1);
}

function parseEnvironmentFile(file) {
    const values = {};

    for (const rawLine of fs.readFileSync(file, "utf8").split(/\r?\n/)) {
        const line = rawLine.trim();

        if (!line || line.startsWith("#")) {
            continue;
        }

        const separator = line.indexOf("=");

        if (separator === -1) {
            fail("Invalid metadata line: " + line);
        }

        const key = line.slice(0, separator).trim();
        const value = line.slice(separator + 1).trim();

        values[key] = value;
    }

    return values;
}

function requireValue(values, name) {
    const value = values[name];

    if (!value) {
        fail("Missing Grammalecte metadata: " + name);
    }

    return value;
}

if (!fs.existsSync(input)) {
    fail("CycloneDX input not found: " + input);
}

if (!fs.existsSync(metadataFile)) {
    fail("Grammalecte metadata not found: " + metadataFile);
}

const metadata = parseEnvironmentFile(metadataFile);

const version = requireValue(metadata, "GRAMMALECTE_VERSION");
const commit = requireValue(metadata, "GRAMMALECTE_COMMIT");
const repository = requireValue(
    metadata,
    "GRAMMALECTE_REPOSITORY",
).replace(/\.git$/, "");

const bom = JSON.parse(fs.readFileSync(input, "utf8"));

if (!Array.isArray(bom.components)) {
    fail("CycloneDX document has no components array.");
}

if (!Array.isArray(bom.dependencies)) {
    fail("CycloneDX document has no dependencies array.");
}

const engineComponents = bom.components.filter(
    (component) => component.name === "engine-grammalecte",
);

if (engineComponents.length !== 1) {
    fail(
        "Expected exactly one engine-grammalecte component, found: " +
            engineComponents.length,
    );
}

const engineRef = engineComponents[0]["bom-ref"];

if (!engineRef) {
    fail("engine-grammalecte component has no bom-ref.");
}

const grammalecteRef =
    "pkg:github/algoo/grammalecte@" + commit;

const grammalecteComponent = {
    type: "library",
    group: "algoo",
    name: "grammalecte",
    version,
    scope: "required",
    "bom-ref": grammalecteRef,
    purl: grammalecteRef,
    description:
        "Vendored French spelling and grammar engine and Graphspell dictionaries.",
    licenses: [
        {
            license: {
                name: "GPL-3.0",
            },
        },
    ],
    externalReferences: [
        {
            type: "vcs",
            url: repository + "/tree/" + commit,
        },
    ],
    properties: [
        {
            name: "grammalecte-android:vendored",
            value: "true",
        },
        {
            name: "grammalecte-android:upstream-commit",
            value: commit,
        },
    ],
};

bom.components = bom.components.filter(
    (component) => component["bom-ref"] !== grammalecteRef,
);

bom.components.push(grammalecteComponent);

// CycloneDX may retain the requested annotations:13.0 component
// even though Gradle resolves the release runtime to 23.0.0.
// This normalization is intentionally version-specific.
const staleAnnotations = bom.components.find(
    (component) =>
        component.group === "org.jetbrains" &&
        component.name === "annotations" &&
        component.version === "13.0",
);

if (staleAnnotations) {
    const selectedAnnotations = bom.components.find(
        (component) =>
            component.group === "org.jetbrains" &&
            component.name === "annotations" &&
            component.version === "23.0.0",
    );

    if (!selectedAnnotations) {
        fail("Expected resolved JetBrains annotations 23.0.0.");
    }

    const staleRef = staleAnnotations["bom-ref"];
    const selectedRef = selectedAnnotations["bom-ref"];

    if (!staleRef || !selectedRef) {
        fail("Missing JetBrains annotations component reference.");
    }

    const staleRelation = bom.dependencies.find(
        (dependency) => dependency.ref === staleRef,
    );

    if ((staleRelation?.dependsOn ?? []).length > 0) {
        fail("Cannot safely remove annotations 13.0 with dependencies.");
    }

    bom.components = bom.components.filter(
        (component) => component["bom-ref"] !== staleRef,
    );

    bom.dependencies = bom.dependencies.filter(
        (dependency) => dependency.ref !== staleRef,
    );

    for (const dependency of bom.dependencies) {
        dependency.dependsOn = Array.from(
            new Set(
                (dependency.dependsOn ?? []).map((ref) =>
                    ref === staleRef ? selectedRef : ref,
                ),
            ),
        ).sort();
    }
}

const engineDependency = bom.dependencies.find(
    (dependency) => dependency.ref === engineRef,
);

if (!engineDependency) {
    fail("Dependency entry for engine-grammalecte was not found.");
}

engineDependency.dependsOn = Array.from(
    new Set([
        ...(engineDependency.dependsOn ?? []),
        grammalecteRef,
    ]),
).sort();

if (!bom.dependencies.some(
    (dependency) => dependency.ref === grammalecteRef,
)) {
    bom.dependencies.push({
        ref: grammalecteRef,
        dependsOn: [],
    });
}

enrichReleaseMetadata(bom, readReleaseContext(root));

// Gradle may return cached generator metadata from an earlier workflow.
// Stamp this enrichment's actual checkout and workflow, not the cached run.
const sourceCommit = execFileSync("git", ["rev-parse", "HEAD"], {
    cwd: root,
    encoding: "utf8",
}).trim();
if (!/^[a-f0-9]{40}$/.test(sourceCommit)) {
    fail("Invalid Git source commit");
}
const project = bom.metadata.component;
project.properties = [
    ...(project.properties ?? []).filter(p => p.name !== "grammalecte-android:sourceCommit"),
    { name: "grammalecte-android:sourceCommit", value: sourceCommit },
];
project.externalReferences = [
    ...(project.externalReferences ?? []).filter(r => !["build-system", "vcs"].includes(r.type)),
    { type: "vcs", url: "https://github.com/zefutoff/grammalecte-android/tree/" + sourceCommit },
];
if (process.env.GITHUB_ACTIONS === "true" &&
    process.env.GITHUB_REPOSITORY === "zefutoff/grammalecte-android" &&
    /^[0-9]+$/.test(process.env.GITHUB_RUN_ID ?? "")) {
    project.externalReferences.push({
        type: "build-system",
        url: "https://github.com/zefutoff/grammalecte-android/actions/runs/" + process.env.GITHUB_RUN_ID,
    });
}
bom.metadata.timestamp = new Date().toISOString();

bom.components.sort((left, right) =>
    String(left["bom-ref"] ?? "").localeCompare(
        String(right["bom-ref"] ?? ""),
    ),
);

bom.dependencies.sort((left, right) =>
    String(left.ref ?? "").localeCompare(
        String(right.ref ?? ""),
    ),
);

fs.mkdirSync(path.dirname(output), {
    recursive: true,
});

fs.writeFileSync(
    output,
    JSON.stringify(bom, null, 2) + "\n",
);

console.log("Enriched CycloneDX SBOM written to:");
console.log(output);
console.log();
console.log("Vendored component:");
console.log("  Grammalecte " + version);
console.log("  " + commit);
console.log("  parent: engine-grammalecte");
