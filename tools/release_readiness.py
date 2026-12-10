"""Report editorial readiness; --require-ready blocks an incomplete commercial bundle.

The thresholds follow the beta/commercial baseline in MASTER_SURVIVAL_ATLAS.md.
This is an inventory gate, not a medical, technical, legal or human review.
"""
import argparse
from collections import Counter
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
CATEGORIES = frozenset("fire water knots shelter navigation plants tracking fishing bushcraft rescue first_aid weather equipment mobility environments home".split())
REQUIRED_LOCALES = ("es", "en")
MINIMUM = 300


def assess(root):
    counts = Counter()
    drafts = Counter()
    coverage = {locale: set() for locale in REQUIRED_LOCALES}
    ids = {locale: set() for locale in REQUIRED_LOCALES}
    issues = []
    for folder, expected in (("approved", "approved"), ("draft", "demo")):
        for path in sorted((root / "content" / folder).glob("*.json")):
            for entry in json.loads(path.read_text(encoding="utf-8")):
                locale = entry["locale"]
                if entry["reviewStatus"] != expected:
                    issues.append(f"{path.name}/{entry['id']}: unexpected review status")
                    continue
                if folder == "draft":
                    drafts[locale] += 1
                    continue
                if not entry.get("reviewerRole") or not entry.get("revisionDate") or not entry.get("sources"):
                    issues.append(f"{path.name}/{entry['id']}: missing review metadata")
                    continue
                if locale in ids:
                    if entry["id"] in ids[locale]:
                        issues.append(f"{locale}/{entry['id']}: duplicate")
                        continue
                    ids[locale].add(entry["id"])
                    coverage[locale].add(entry["categoryId"])
                counts[locale] += 1
    for locale in REQUIRED_LOCALES:
        if counts[locale] < MINIMUM:
            issues.append(f"{locale}: {counts[locale]}/{MINIMUM} reviewed entries")
        absent = sorted(CATEGORIES - coverage[locale])
        if absent:
            issues.append(f"{locale}: missing categories: {', '.join(absent)}")
    if len(ids["es"] & ids["en"]) < MINIMUM:
        issues.append(f"Matched ES/EN entries: {len(ids['es'] & ids['en'])}/{MINIMUM}")
    return {"ready": not issues, "approved": dict(counts), "draft": dict(drafts),
            "paired_es_en": len(ids["es"] & ids["en"]), "issues": issues}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=ROOT)
    parser.add_argument("--require-ready", action="store_true")
    args = parser.parse_args()
    report = assess(args.repo)
    print(json.dumps(report, ensure_ascii=False, indent=2))
    if args.require_ready and not report["ready"]:
        print("Commercial bundle blocked: editorial baseline not met.", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
