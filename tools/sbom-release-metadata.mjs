import fs from "node:fs";
import path from "node:path";

// Release identity and native provenance supplement the Gradle runtime graph.

function requireMatch(text, pattern, label) {
    const matches = [...text.matchAll(pattern)];
    if (matches.length !== 1) {
        throw new Error("Expected exactly one " + label);
    }
    return matches[0][1];
}

export function parseReleaseContext(appBuild, catalog, upstream) {
    const version = requireMatch(appBuild, /^\s*versionName = "([0-9][A-Za-z0-9.-]*)"\s*$/gm, "Android versionName");
    const versionCode = requireMatch(appBuild, /^\s*versionCode = ([1-9][0-9]*)\s*$/gm, "Android versionCode");
    const quickjsVersion = requireMatch(catalog, /^\s*quickjs = "([0-9][A-Za-z0-9.-]*)"\s*$/gm, "QuickJS-KT version");
    if (upstream.version !== quickjsVersion ||
        upstream.repository !== "https://github.com/dokar3/quickjs-kt" ||
        !/^[a-f0-9]{40}$/.test(upstream.commit)) {
        throw new Error("QuickJS-KT upstream metadata does not match the catalog");
    }
    const expected = ["bellard/quickjs", "eteran/c-vector"];
    if (!Array.isArray(upstream.nativeComponents) ||
        upstream.nativeComponents.length !== expected.length) {
        throw new Error("Expected exactly two QuickJS-KT native components");
    }
    for (const coordinate of expected) {
        const c = one(upstream.nativeComponents, x => x.group + "/" + x.name === coordinate, coordinate);
        if (!/^[a-f0-9]{40}$/.test(c.commit) ||
            typeof c.version !== "string" || !c.version ||
            c.repository !== "https://github.com/" + coordinate ||
            c.license !== "MIT") {
            throw new Error("Invalid native upstream metadata: " + coordinate);
        }
    }
    return { version, versionCode, quickjsVersion, upstream };
}

export function readReleaseContext(root) {
    return parseReleaseContext(
        fs.readFileSync(path.join(root, "app/build.gradle.kts"), "utf8"),
        fs.readFileSync(path.join(root, "gradle/libs.versions.toml"), "utf8"),
        JSON.parse(fs.readFileSync(path.join(root, "third_party/quickjs-kt/UPSTREAM.json"), "utf8")),
    );
}

function one(items, predicate, label) {
    const matches = items.filter(predicate);
    if (matches.length !== 1) {
        throw new Error("Expected exactly one " + label + ", found " + matches.length);
    }
    return matches[0];
}

function releaseComponents(bom) {
    const root = bom.metadata?.component;
    if (!root || root.name !== "grammalecte-android") {
        throw new Error("Missing root project component");
    }
    return [root, ...["app", "core", "engine-grammalecte", "spellchecker"].map(name =>
        one(bom.components, c => c.group === "grammalecte-android" && c.name === name, "internal module " + name),
    )];
}

function projectRef(component, version) {
    const name = component.name === "grammalecte-android"
        ? component.name : "grammalecte-android/" + component.name;
    return "pkg:generic/" + name + "@" + version;
}

function quickjsComponents(bom, context) {
    return ["quickjs-kt", "quickjs-kt-android"].map(name => {
        const c = one(bom.components, x => x.group === "io.github.dokar3" && x.name === name, name);
        if (c.version !== context.quickjsVersion) {
            throw new Error("Resolved " + name + " does not match reviewed upstream version");
        }
        return c;
    });
}

function nativeComponent(source) {
    const ref = "pkg:github/" + source.group + "/" + source.name + "@" + source.commit;
    return {
        type: "library",
        group: source.group,
        name: source.name,
        version: source.version,
        scope: "required",
        "bom-ref": ref,
        purl: ref,
        licenses: [{ license: { id: source.license } }],
        externalReferences: [{ type: "vcs", url: source.repository + "/tree/" + source.commit }],
        properties: [{ name: "grammalecte-android:upstream-commit", value: source.commit }],
    };
}

function addDependency(bom, ref, children) {
    const matches = bom.dependencies.filter(d => d.ref === ref);
    if (matches.length > 1) {
        throw new Error("Duplicate dependency entry: " + ref);
    }
    if (matches.length === 0) {
        bom.dependencies.push({ ref, dependsOn: [...children].sort() });
    } else {
        matches[0].dependsOn = [...new Set([...(matches[0].dependsOn ?? []), ...children])].sort();
    }
}

function setProperty(component, name, value) {
    component.properties = [
        ...(component.properties ?? []).filter(p => p.name !== name),
        { name, value },
    ];
}

export function enrichReleaseMetadata(bom, context) {
    const internal = releaseComponents(bom);
    const [binding, android] = quickjsComponents(bom, context);
    const oldToNew = new Map();
    for (const c of internal) {
        if (!c["bom-ref"] || oldToNew.has(c["bom-ref"])) {
            throw new Error("Missing or duplicate internal component ref");
        }
        const ref = projectRef(c, context.version);
        oldToNew.set(c["bom-ref"], ref);
        c["bom-ref"] = ref;
        c.purl = ref;
        c.version = context.version;
        c.licenses = [{ license: { id: "GPL-3.0-only" } }];
        if (c.name === "app" || c.name === "grammalecte-android") {
            c.type = "application";
            setProperty(c, "grammalecte-android:versionCode", context.versionCode);
        }
    }
    const remap = ref => oldToNew.get(ref) ?? ref;
    for (const dep of bom.dependencies) {
        dep.ref = remap(dep.ref);
        for (const key of ["dependsOn", "provides"]) {
            if (Array.isArray(dep[key])) {
                dep[key] = [...new Set(dep[key].map(remap))].sort();
            }
        }
    }
    for (const c of [binding, android]) {
        setProperty(c, "grammalecte-android:upstream-commit", context.upstream.commit);
    }
    const natives = context.upstream.nativeComponents.map(nativeComponent);
    for (const c of natives) {
        const existing = bom.components.filter(x => x.group === c.group && x.name === c.name);
        if (existing.length > 1 || (existing.length === 1 && existing[0]["bom-ref"] !== c["bom-ref"])) {
            throw new Error("Conflicting native component: " + c.name);
        }
        if (existing.length === 0) {
            bom.components.push(c);
        } else {
            Object.assign(existing[0], c);
        }
        addDependency(bom, c["bom-ref"], []);
    }
    addDependency(bom, internal[0]["bom-ref"], [internal[1]["bom-ref"]]);
    addDependency(bom, android["bom-ref"], natives.map(c => c["bom-ref"]));
}

export function validateReleaseMetadata(bom, context) {
    const internal = releaseComponents(bom);
    const [binding, android] = quickjsComponents(bom, context);
    const hasLicense = (c, id) => c.licenses?.some(x => x.license?.id === id);
    const hasProperty = (c, name, value) => c.properties?.some(x => x.name === name && x.value === value);
    const requireEdge = (parent, child) => {
        const entry = one(bom.dependencies, x => x.ref === parent, "dependency " + parent);
        if (!entry.dependsOn?.includes(child)) {
            throw new Error("Missing dependency edge: " + parent + " -> " + child);
        }
    };
    for (const c of internal) {
        const expected = projectRef(c, context.version);
        if (c.version !== context.version || c["bom-ref"] !== expected ||
            c.purl !== expected || !hasLicense(c, "GPL-3.0-only")) {
            throw new Error("Invalid internal version/license/ref: " + c.name);
        }
        if ((c.name === "app" || c.name === "grammalecte-android") &&
            (c.type !== "application" || !hasProperty(c, "grammalecte-android:versionCode", context.versionCode))) {
            throw new Error("Invalid application versionCode/type: " + c.name);
        }
    }
    for (const c of [binding, android]) {
        if (!hasProperty(c, "grammalecte-android:upstream-commit", context.upstream.commit)) {
            throw new Error("Missing reviewed QuickJS-KT revision: " + c.name);
        }
    }
    requireEdge(internal[0]["bom-ref"], internal[1]["bom-ref"]);
    requireEdge(binding["bom-ref"], android["bom-ref"]);
    for (const source of context.upstream.nativeComponents) {
        const expected = nativeComponent(source);
        const c = one(bom.components, x => x.group === source.group && x.name === source.name, source.name);
        if (c.version !== expected.version || c["bom-ref"] !== expected["bom-ref"] ||
            c.purl !== expected.purl || !hasLicense(c, source.license) ||
            !hasProperty(c, "grammalecte-android:upstream-commit", source.commit) ||
            !c.externalReferences?.some(x => x.type === "vcs" && x.url === source.repository + "/tree/" + source.commit)) {
            throw new Error("Invalid native provenance/license/ref: " + source.name);
        }
        requireEdge(android["bom-ref"], expected["bom-ref"]);
    }
    const refs = [bom.metadata.component, ...bom.components].map(c => c["bom-ref"]);
    if (refs.some(ref => !ref) || new Set(refs).size !== refs.length) {
        throw new Error("Missing or duplicate SBOM component reference");
    }
    const known = new Set(refs);
    const rows = new Set();
    for (const dep of bom.dependencies) {
        if (rows.has(dep.ref) || !known.has(dep.ref) ||
            [...(dep.dependsOn ?? []), ...(dep.provides ?? [])].some(ref => !known.has(ref))) {
            throw new Error("Duplicate or dangling dependency reference: " + dep.ref);
        }
        rows.add(dep.ref);
    }
}
