import io
import json
from pathlib import Path
import tempfile
import unittest
import zipfile

from release_licenses import (
    archive_notices, audit_runtime, digest, make_bundle,
    verify_packaged_assets, write_license_zip,
)


def zip_bytes(entries):
    data = io.BytesIO()
    with zipfile.ZipFile(data, "w") as archive:
        for name, content in entries.items():
            archive.writestr(name, content)
    return data.getvalue()


class ReleaseLicenseTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        for name in (
            "LICENSE", "THIRD_PARTY_NOTICES.md",
            "third_party/licenses/quickjs/LICENSE",
            "third_party/licenses/c-vector/LICENSE",
            "third_party/grammalecte/LICENSE.txt",
            "third_party/grammalecte/LICENSE.fr.txt",
            "third_party/grammalecte/UPSTREAM.json",
            "third_party/quickjs-kt/UPSTREAM.json",
        ):
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text("test " + name, encoding="utf-8")
        self.cache = self.root / "cache"
        self.key = ("example.group", "example", "1.0")
        self.path = self.cache.joinpath(*self.key, "cache-id", "example.aar")
        self.path.parent.mkdir(parents=True)
        self.path.write_bytes(zip_bytes({
            "classes.jar": zip_bytes({"META-INF/NOTICE": b"nested notice", "A.class": b"ignore"}),
            "META-INF/LICENSE": b"license",
        }))
        self.sha = digest(self.path.read_bytes())
        self.bom = {"components": [{
            "purl": "pkg:maven/example.group/example@1.0?type=aar",
            "group": self.key[0], "name": self.key[1], "version": self.key[2],
            "licenses": [{"license": {"id": "Apache-2.0"}}],
            "hashes": [{"alg": "SHA-256", "content": self.sha}],
        }]}
        self.pins = {self.key: {"example.aar": {self.sha}}}

    def test_nested_notice_and_deterministic_bundle(self):
        self.assertEqual(dict(archive_notices(self.path.read_bytes())), {
            "META-INF/LICENSE": b"license", "classes.jar!/META-INF/NOTICE": b"nested notice",
        })
        bundle = make_bundle(self.root, [self.path])
        duplicate = self.root / "renamed.aar"
        duplicate.write_bytes(self.path.read_bytes())
        self.assertEqual(bundle, make_bundle(self.root, [duplicate, self.path]))
        index = json.loads(bundle["licenses/runtime-index.json"])
        self.assertEqual(len(index[self.sha]), 2)
        first, second = self.root / "one.zip", self.root / "two.zip"
        write_license_zip(first, bundle)
        write_license_zip(second, bundle)
        self.assertEqual(first.read_bytes(), second.read_bytes())

    def test_binary_matches_pin_and_cache(self):
        rows, files = audit_runtime(self.bom, self.pins, self.cache)
        self.assertEqual(rows[0]["sha256"], self.sha)
        self.assertEqual(files[self.sha], self.path)
        with self.assertRaisesRegex(ValueError, "not pinned"):
            audit_runtime(self.bom, {self.key: {"example.aar": {"0" * 64}}}, self.cache)
        self.path.write_bytes(b"corrupted")
        with self.assertRaisesRegex(ValueError, "absent from Gradle cache"):
            audit_runtime(self.bom, self.pins, self.cache)

    def test_apk_missing_or_modified_notice_rejected(self):
        expected = make_bundle(self.root, [self.path])
        apk = self.root / "app.apk"
        entries = {"assets/" + name: content for name, content in expected.items()}
        apk.write_bytes(zip_bytes(entries))
        verify_packaged_assets(apk, expected)
        entries["assets/licenses/LICENSE"] = b"changed"
        apk.write_bytes(zip_bytes(entries))
        with self.assertRaisesRegex(ValueError, "license assets differ"):
            verify_packaged_assets(apk, expected)
        del entries["assets/licenses/LICENSE"]
        apk.write_bytes(zip_bytes(entries))
        with self.assertRaisesRegex(ValueError, "missing="):
            verify_packaged_assets(apk, expected)


if __name__ == "__main__":
    unittest.main()
