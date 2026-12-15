"""Deterministic release license assets and verification against the runtime SBOM."""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import urllib.parse
import xml.etree.ElementTree as ET
import zipfile


NS = {"v": "https://schema.gradle.org/dependency-verification"}
LEGAL = re.compile(
    r"(^|[./_-])(licen[cs]es?|notice[s]?|copying|copyright|"
    r"third[-_ ]?party|dependencies|al2\.0|lgpl2\.1)([./_-]|$)",
    re.IGNORECASE,
)
ARCHIVE_SUFFIXES = {".jar", ".aar"}
PREFIX = "licenses/"


def digest(data):
    return hashlib.sha256(data).hexdigest()


def json_bytes(value):
    return (json.dumps(value, indent=2, sort_keys=True, ensure_ascii=True) + "\n").encode()


def require(condition, message):
    if not condition:
        raise ValueError(message)


def tracked_files(root):
    paths = [root / "LICENSE", root / "THIRD_PARTY_NOTICES.md"]
    paths += sorted(p for p in (root / "third_party/licenses").rglob("*") if p.is_file())
    paths += [
        root / "third_party/grammalecte/LICENSE.txt",
        root / "third_party/grammalecte/LICENSE.fr.txt",
        root / "third_party/grammalecte/UPSTREAM.json",
        root / "third_party/quickjs-kt/UPSTREAM.json",
    ]
    require((root / "third_party/licenses/quickjs/LICENSE").is_file(), "Missing QuickJS license")
    require((root / "third_party/licenses/c-vector/LICENSE").is_file(), "Missing c-vector license")
    files = {}
    for path in paths:
        data = path.read_bytes()
        require(bool(data), "Empty license or provenance file: " + str(path))
        relative = path.relative_to(root).as_posix()
        files[PREFIX + relative] = data
    return files


def archive_notices(data, prefix="", depth=0):
    """Preserve notices verbatim, including notices inside AAR classes/libs JARs."""
    require(depth <= 4, "Unexpected nested archive depth: " + prefix)
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        for member in sorted(archive.infolist(), key=lambda entry: entry.filename):
            if member.is_dir():
                continue
            name = member.filename
            source = prefix + name
            if Path(name).suffix.lower() in ARCHIVE_SUFFIXES:
                require(member.file_size <= 256 * 1024 * 1024, "Oversized nested archive: " + source)
                yield from archive_notices(archive.read(member), source + "!/", depth + 1)
            elif LEGAL.search(name):
                require(member.file_size <= 16 * 1024 * 1024, "Oversized license: " + source)
                yield source, archive.read(member)


def make_bundle(root, archives):
    files = tracked_files(root)
    index = {}
    for path in archives:
        require(path.suffix.lower() in ARCHIVE_SUFFIXES, "Unexpected runtime artifact: " + str(path))
        data = path.read_bytes()
        sha = digest(data)
        if sha in index:
            continue
        notices = []
        for source, content in archive_notices(data):
            if not content:
                continue
            target = PREFIX + "runtime/" + digest(content) + ".txt"
            files[target] = content
            notices.append({"member": source, "file": target})
        index[sha] = sorted(notices, key=lambda x: (x["member"], x["file"]))
    require(bool(index), "No resolved runtime archives")
    files[PREFIX + "runtime-index.json"] = json_bytes(index)
    return files


def write_assets(root, output, archives):
    files = make_bundle(root, archives)
    directory = output / "licenses"
    if directory.exists():
        require(directory.is_dir() and not directory.is_symlink(), "Invalid license output directory")
        shutil.rmtree(directory)
    for name, data in files.items():
        path = output / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    print("Bundled license assets:", len(files))


def read_pins(path):
    tree = ET.parse(path)
    require(tree.findtext("v:configuration/v:verify-metadata", namespaces=NS) == "true",
            "Gradle metadata verification must remain enabled")
    pins = {}
    for component in tree.findall("v:components/v:component", NS):
        key = tuple(component.attrib[field] for field in ("group", "name", "version"))
        pins[key] = {
            artifact.attrib["name"]: {sha.attrib["value"] for sha in artifact.findall("v:sha256", NS)}
            for artifact in component.findall("v:artifact", NS)
        }
    return pins


def cached_files(cache, key):
    require(all(re.fullmatch(r"[A-Za-z0-9_.+-]+", field) and field not in {".", ".."} for field in key),
            "Unexpected Maven coordinate: " + str(key))
    return sorted(p for p in cache.joinpath(*key).glob("*/*") if p.is_file())


def audit_runtime(bom, pins, cache):
    rows = []
    archives = {}
    for component in bom["components"]:
        purl = component.get("purl", "")
        if not purl.startswith("pkg:maven/"):
            continue
        key = tuple(component[field] for field in ("group", "name", "version"))
        kind = urllib.parse.parse_qs(urllib.parse.urlsplit(purl).query).get("type", ["jar"])[0]
        require(key in pins, "Unpinned component: " + purl)
        require(component.get("licenses"), "Missing license: " + purl)
        row = {"purl": purl, "licenses": component["licenses"], "type": kind}
        candidates = cached_files(cache, key)
        if kind == "pom":
            metadata = {
                name: sorted(values) for name, values in pins[key].items()
                if name.endswith((".pom", ".module")) and values
            }
            require(bool(metadata), "No metadata checksum: " + purl)
            row["metadata_pins"] = metadata
            row["verified_cached_metadata"] = [
                p.name for p in candidates
                if p.name in metadata and digest(p.read_bytes()) in metadata[p.name]
            ]
        else:
            require(kind in {"aar", "jar"}, "Unsupported runtime type: " + purl)
            hashes = {h["content"].lower() for h in component.get("hashes", []) if h["alg"] == "SHA-256"}
            require(len(hashes) == 1, "Missing/ambiguous SBOM SHA-256: " + purl)
            sha = next(iter(hashes))
            names = sorted(name for name, values in pins[key].items()
                           if name.endswith("." + kind) and sha in values)
            require(bool(names), "SBOM binary hash not pinned: " + purl)
            matches = [p for p in candidates if p.suffix.lower() == "." + kind and digest(p.read_bytes()) == sha]
            require(bool(matches), "Pinned runtime binary absent from Gradle cache: " + purl)
            row.update(sha256=sha, pinned_artifacts=names, verified_cache_file=matches[0].name)
            archives[sha] = matches[0]
        rows.append(row)
    require(bool(archives), "Empty binary runtime inventory")
    return sorted(rows, key=lambda row: row["purl"]), archives


def verify_packaged_assets(apk, expected):
    with zipfile.ZipFile(apk) as archive:
        actual = {name[len("assets/"):]: archive.read(name) for name in archive.namelist()
                  if name.startswith("assets/" + PREFIX) and not name.endswith("/")}
    missing = sorted(expected.keys() - actual.keys())
    extra = sorted(actual.keys() - expected.keys())
    changed = sorted(name for name in expected.keys() & actual.keys() if expected[name] != actual[name])
    require(not (missing or extra or changed),
            "APK license assets differ: missing=" + str(missing) + " extra=" + str(extra) + " changed=" + str(changed))


def write_license_zip(path, files):
    with zipfile.ZipFile(path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        for name, content in sorted(files.items()):
            entry = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            entry.compress_type = zipfile.ZIP_DEFLATED
            entry.external_attr = 0o644 << 16
            archive.writestr(entry, content)


def verify_native_libraries(apk, archives):
    sources = {}
    for sha, path in archives.items():
        if path.suffix != ".aar":
            continue
        with zipfile.ZipFile(path) as archive:
            for name in archive.namelist():
                if name.startswith("jni/") and name.endswith(".so"):
                    target = "lib/" + name[len("jni/"):]
                    require(target not in sources, "Duplicate native runtime library: " + target)
                    sources[target] = {"artifact_sha256": sha, "source_sha256": digest(archive.read(name))}
    results = []
    with zipfile.ZipFile(apk) as archive:
        for name in sorted(archive.namelist()):
            if name.startswith("lib/") and name.endswith(".so"):
                require(name in sources, "Unaccounted native APK library: " + name)
                sha = digest(archive.read(name))
                results.append({"path": name, **sources[name], "apk_sha256": sha,
                                "byte_identical": sha == sources[name]["source_sha256"]})
    require({x["path"] for x in results} == sources.keys(), "Native APK/AAR inventory mismatch")
    require(any(x["path"].endswith("/libquickjs.so") for x in results), "Missing QuickJS native library")
    return results


def verify_quickjs_upstream(rows, pins, cache):
    """Fetch the reviewed Android AAR separately from Maven Central, not the Gradle cache."""
    targets = [row for row in rows
               if row["purl"].startswith("pkg:maven/io.github.dokar3/quickjs-kt-android@")]
    require(len(targets) == 1, "Expected exactly one QuickJS Android artifact")
    target = targets[0]
    version = target["purl"].split("@", 1)[1].split("?", 1)[0]
    key = ("io.github.dokar3", "quickjs-kt-android", version)
    names = set()
    for path in cached_files(cache, key):
        if path.suffix != ".module" or digest(path.read_bytes()) not in pins[key].get(path.name, set()):
            continue
        metadata = json.loads(path.read_text(encoding="utf-8"))
        for variant in metadata.get("variants", []):
            for artifact in variant.get("files", []):
                if artifact.get("name") in target["pinned_artifacts"]:
                    declared = artifact.get("sha256")
                    require(not declared or declared == target["sha256"],
                            "QuickJS published module checksum mismatch")
                    names.add(artifact["url"])
    require(len(names) == 1, "Cannot identify QuickJS AAR URL from verified module metadata")
    name = next(iter(names))
    require(re.fullmatch(r"[A-Za-z0-9_.+-]+\.aar", name) is not None, "Unexpected QuickJS AAR URL")
    url = "https://repo.maven.apache.org/maven2/io/github/dokar3/quickjs-kt-android/" + version + "/" + name
    # Download to a temporary directory, never publish the upstream binary in the audit ZIP.
    with tempfile.TemporaryDirectory() as directory:
        path = Path(directory) / "quickjs.aar"
        subprocess.run(["curl", "--fail", "--location", "--proto", "=https",
                        "--proto-redir", "=https", "--retry", "3", "--connect-timeout", "15",
                        "--max-time", "120", "--silent", "--show-error", "--output", str(path), url],
                       check=True)
        sha = digest(path.read_bytes())
    require(sha == target["sha256"], "Independent Maven Central QuickJS AAR hash mismatch")
    print("Independent QuickJS Maven Central AAR SHA-256 verified:", sha)
    return {"url": url, "sha256": sha, "matches_gradle_pin_and_sbom": True}


def audit(root, sbom_path, apk, cache, output, verify_upstream=False):
    bom = json.loads(sbom_path.read_text(encoding="utf-8"))
    pins = read_pins(root / "gradle/verification-metadata.xml")
    rows, archives = audit_runtime(bom, pins, cache)
    expected = make_bundle(root, archives.values())
    verify_packaged_assets(apk, expected)
    native = verify_native_libraries(apk, archives)
    index = json.loads(expected[PREFIX + "runtime-index.json"])
    for row in rows:
        if row.get("sha256"):
            row["embedded_notices"] = index[row["sha256"]]
    source = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=root, text=True).strip()
    properties = bom["metadata"]["component"].get("properties", [])
    require(any(p["name"] == "grammalecte-android:sourceCommit" and p["value"] == source
                for p in properties), "SBOM source commit mismatch")
    report = {
        "source_commit": source,
        "apk_sha256": digest(apk.read_bytes()),
        "sbom_sha256": digest(sbom_path.read_bytes()),
        "maven_components": rows,
        "native_libraries": native,
        "license_asset_count": len(expected),
        "binary_artifact_count": len(archives),
        "scope": "Resolved runtime archive bytes versus committed Gradle pins and SBOM; "
                 "embedded upstream notice bytes. This is not a source-to-binary rebuild of dependencies.",
    }
    if verify_upstream:
        report["quickjs_maven_central"] = verify_quickjs_upstream(rows, pins, cache)
    output.mkdir(parents=True, exist_ok=True)
    (output / "runtime-audit.json").write_bytes(json_bytes(report))
    write_license_zip(output / "license-bundle.zip", expected)
    print("Release license/provenance audit OK:", len(rows), "Maven components,",
          len(archives), "verified runtime archives,", len(expected), "license assets")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    subparsers = parser.add_subparsers(dest="command", required=True)
    bundle = subparsers.add_parser("bundle")
    bundle.add_argument("--output", type=Path, required=True)
    bundle.add_argument("archives", type=Path, nargs="+")
    check = subparsers.add_parser("audit")
    check.add_argument("--apk", type=Path, required=True)
    check.add_argument("--sbom", type=Path, default=Path("build/reports/sbom/grammalecte-android.cdx.json"))
    check.add_argument("--cache", type=Path, default=Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1")
    check.add_argument("--output", type=Path, default=Path("build/reports/release-audit"))
    check.add_argument("--verify-upstream-quickjs", action="store_true")
    args = parser.parse_args()
    if args.command == "bundle":
        write_assets(args.root, args.output, args.archives)
    else:
        audit(args.root, args.sbom, args.apk, args.cache, args.output, args.verify_upstream_quickjs)


if __name__ == "__main__":
    main()
