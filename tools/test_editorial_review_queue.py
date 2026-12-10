import json
from pathlib import Path
import tempfile
import unittest
from editorial_review_queue import queue


class QueueTest(unittest.TestCase):
    def test_priority_and_sources(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            draft = root / "content" / "draft"
            draft.mkdir(parents=True)
            def entry(id_, cat, sources, steps):
                return {"id": id_, "categoryId": cat, "locale": "es", "title": id_,
                        "sources": sources, "steps": steps, "reviewStatus": "demo"}
            entries = [entry("equip", "equipment", [], []),
                       entry("water_a", "water", [{"url": "https://example.org"}], [{"assetId": "diagram_a"}]),
                       entry("water_b", "water", [], [{"assetId": "photo_a"}, {"assetId": None}])]
            (draft / "test.json").write_text(json.dumps(entries), encoding="utf-8")
            rows = queue(root)
            self.assertEqual([r["id"] for r in rows], ["water_b", "water_a", "equip"])
            self.assertEqual(rows[0]["photos"], 1)
            self.assertEqual(rows[1]["diagrams"], 1)
            self.assertEqual(rows[1]["source_count"], 1)
            self.assertTrue(all(r["status"] == "demo" for r in rows))

    def test_empty(self):
        with tempfile.TemporaryDirectory() as temp:
            self.assertEqual(queue(Path(temp)), [])


if __name__ == "__main__":
    unittest.main()
