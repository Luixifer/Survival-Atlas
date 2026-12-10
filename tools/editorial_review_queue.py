"""Export a deterministic editorial review queue (read-only).
Priority is a routing hint, not a medical assessment or an approval.
"""
import argparse
from collections import Counter
import csv
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
SAFETY_CATEGORIES = frozenset("fire water shelter navigation plants rescue first_aid weather mobility environments home".split())


def queue(root):
    rows = []
    for path in sorted((root / "content" / "draft").glob("*.json")):
        for entry in json.loads(path.read_text(encoding="utf-8")):
            sources = entry.get("sources") or []
            steps = entry["steps"]
            category = entry["categoryId"]
            priority = 1 if category in SAFETY_CATEGORIES else 2
            rows.append(dict(priority=priority, category=category, locale=entry["locale"],
                             id=entry["id"], title=entry["title"], source_count=len(sources),
                             photos=sum((s.get("assetId") or "").startswith("photo_") for s in steps),
                             diagrams=sum((s.get("assetId") or "").startswith("diagram_") for s in steps),
                             status=entry["reviewStatus"], source_file=str(path.relative_to(root)),
                             next_action="Añadir y comprobar fuentes" if not sources else "Comprobar fuentes y revisar contenido",
                             source_urls=" | ".join(s["url"] for s in sources)))
    return sorted(rows, key=lambda x: (x["priority"], x["source_count"] != 0, x["category"], x["locale"], x["id"]))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=ROOT)
    parser.add_argument("--csv", action="store_true")
    args = parser.parse_args()
    rows = queue(args.repo)
    if args.csv:
        fields = ["priority", "category", "locale", "id", "title", "source_count", "photos", "diagrams", "status", "source_file", "next_action", "source_urls"]
        writer = csv.DictWriter(sys.stdout, fieldnames=fields, lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
    else:
        print(json.dumps({"total": len(rows), "without_sources": sum(not r["source_count"] for r in rows),
                          "by_priority": dict(Counter(r["priority"] for r in rows)), "entries": rows},
                         ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
