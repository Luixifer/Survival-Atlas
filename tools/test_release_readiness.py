"""Unit tests for the commercial inventory gate."""
import json
from pathlib import Path
import tempfile
import unittest
from release_readiness import assess, CATEGORIES, MINIMUM


class ReadinessTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        for folder in ("approved", "draft"):
            (self.root / "content" / folder).mkdir(parents=True)

    def write(self, folder, entries):
        (self.root / "content" / folder / "test.json").write_text(json.dumps(entries), encoding="utf-8")

    def reviewed(self):
        categories = sorted(CATEGORIES)
        return [dict(id=f"entry_{i}", locale=locale, categoryId=categories[i % len(categories)],
                     reviewStatus="approved", reviewerRole="test fixture", revisionDate="2026-01-01",
                     sources=[{"title": "test fixture"}])
                for locale in ("es", "en") for i in range(MINIMUM)]

    def test_empty_fails(self):
        self.assertFalse(assess(self.root)["ready"])

    def test_drafts_do_not_count(self):
        self.write("draft", [dict(id="demo", locale="es", reviewStatus="demo")])
        r = assess(self.root)
        self.assertEqual(r["draft"], {"es": 1})
        self.assertFalse(r["ready"])

    def test_complete_paired_fixture_passes_inventory_only(self):
        self.write("approved", self.reviewed())
        self.assertTrue(assess(self.root)["ready"])

    def test_unmatched_translations_fail(self):
        items = self.reviewed()
        items[-1]["id"] = "unmatched"
        self.write("approved", items)
        self.assertFalse(assess(self.root)["ready"])

    def test_missing_metadata_fails(self):
        items = self.reviewed()
        items[0]["reviewerRole"] = None
        self.write("approved", items)
        self.assertFalse(assess(self.root)["ready"])

    def test_duplicate_fails(self):
        items = self.reviewed()
        items.append(items[0].copy())
        self.write("approved", items)
        self.assertFalse(assess(self.root)["ready"])


if __name__ == "__main__":
    unittest.main()
