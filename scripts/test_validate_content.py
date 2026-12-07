import json
import shutil
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import validate_content as validator


class EditorialValidationTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        content = Path(directory.name) / "content"
        shutil.copytree(validator.CONTENT, content)
        self.enterContext(patch.object(validator, "CONTENT", content))
        self.demo = content / "draft" / "demo.json"

    def test_reference_catalog(self):
        self.assertEqual(16, validator.validate())

    def test_rejects_duplicate_ids(self):
        cards = json.loads(self.demo.read_text())
        cards.append(cards[0])
        self.demo.write_text(json.dumps(cards))
        with self.assertRaisesRegex(SystemExit, "ID/categoría"):
            validator.validate()

    def test_rejects_unavailable_asset(self):
        cards = json.loads(self.demo.read_text())
        cards[0]["steps"][0]["assetId"] = "missing"
        self.demo.write_text(json.dumps(cards))
        with self.assertRaisesRegex(SystemExit, "Recurso"):
            validator.validate()

    def test_rejects_unreviewed_approved_content(self):
        cards = json.loads(self.demo.read_text())
        card = dict(cards[0], id="fire-approved-01", reviewStatus="approved")
        (validator.CONTENT / "approved" / "fire.json").write_text(json.dumps([card]))
        with self.assertRaisesRegex(SystemExit, "Revisión"):
            validator.validate()
