"""Read-only inventory of integrated editorial photo resources. No Android build."""
import argparse
from collections import Counter
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
ASSET = re.compile(r"photo_[a-z0-9_]+")


def inspect_photo(root, asset, status):
    if not ASSET.fullmatch(asset):
        return "nombre_invalido"
    variants = ("main",) if status == "approved" else ("main", "debug")
    paths = [root / "app" / "src" / variant / "res" / "drawable-nodpi" / (asset + ".webp")
             for variant in variants]
    found = [p for p in paths if p.is_file()]
    if len(found) != 1:
        return "ausente" if not found else "duplicada"
    data = found[0].read_bytes()
    if (len(data) < 20 or data[:4] != b"RIFF" or data[8:12] != b"WEBP"
            or int.from_bytes(data[4:8], "little") + 8 != len(data)):
        return "formato_invalido"
    if len(data) > 512 * 1024:
        return "demasiado_grande"
    return "correcta"


def audit(root):
    categories = {}
    detail = []
    issues = []
    referenced = set()
    integrated = set()
    seen = set()
    for folder in ("approved", "draft"):
        for path in sorted((root / "content" / folder).glob("*.json")):
            for entry in json.loads(path.read_text(encoding="utf-8")):
                if entry["locale"] != "es":
                    continue
                key = (entry["id"], entry["locale"])
                if key in seen:
                    raise ValueError(f"Ficha duplicada: {key}")
                seen.add(key)
                category = entry["categoryId"]
                count = categories.setdefault(category, Counter())
                count["fichas"] += 1
                count["pasos"] += len(entry["steps"])
                count["aprobadas"] += int(entry["reviewStatus"] == "approved")
                valid = 0
                expected = 0
                for index, step in enumerate(entry["steps"], 1):
                    asset = step["assetId"]
                    if not asset or not asset.startswith("photo_"):
                        continue
                    expected += 1
                    referenced.add(asset)
                    state = inspect_photo(root, asset, entry["reviewStatus"])
                    if state == "correcta" and len((step.get("alt") or "").strip()) < 20:
                        state = "alt_insuficiente"
                    if state == "correcta":
                        valid += 1
                        integrated.add(asset)
                    else:
                        issues.append({"id": entry["id"], "paso": index,
                                       "recurso": asset, "problema": state})
                count["pasos_con_foto"] += valid
                count["fichas_con_foto"] += int(valid > 0)
                count["fichas_todos_pasos_con_foto"] += int(valid == len(entry["steps"]) and valid > 0)
                detail.append({"id": entry["id"], "categoria": category,
                               "estado_revision": entry["reviewStatus"],
                               "pasos": len(entry["steps"]),
                               "fotos_referenciadas": expected,
                               "pasos_con_foto_valida": valid})
    actual = {p.stem for variant in ("main", "debug")
              for p in (root / "app" / "src" / variant / "res" / "drawable-nodpi").glob("photo_*.webp")}
    totals = Counter()
    for values in categories.values():
        totals.update(values)
    keys = ("fichas", "pasos", "aprobadas", "pasos_con_foto",
            "fichas_con_foto", "fichas_todos_pasos_con_foto")
    return {"totales": {k: totals[k] for k in keys},
            "recursos_referenciados": len(referenced),
            "recursos_integrados_validos": len(integrated),
            "recursos_no_referenciados": sorted(actual - referenced),
            "categorias": {cat: {k: counts[k] for k in keys} for cat, counts in sorted(categories.items())},
            "fichas": detail, "incidencias": issues}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=ROOT)
    parser.add_argument("--json", action="store_true", help="Emit complete machine-readable report.")
    parser.add_argument("--strict", action="store_true", help="Fail if referenced photos are invalid.")
    args = parser.parse_args()
    root = args.repo.resolve()
    if not (root / "content" / "draft").is_dir():
        parser.error("No se encuentra el catálogo editorial.")
    report = audit(root)
    if args.json:
        print(json.dumps(report, ensure_ascii=False, indent=2))
    else:
        totals = report["totales"]
        print(f"Fichas en español: {totals['fichas']}; con al menos una foto integrada: {totals['fichas_con_foto']}")
        print(f"Pasos con foto integrada: {totals['pasos_con_foto']}/{totals['pasos']}")
        print(f"Recursos fotográficos válidos únicos: {report['recursos_integrados_validos']}")
        print(f"Fichas aprobadas por revisión: {totals['aprobadas']}")
        for category, count in report["categorias"].items():
            print(f"{category}: {count['fichas_con_foto']}/{count['fichas']} fichas con foto")
        for issue in report["incidencias"]:
            print(f"ERROR {issue['id']}/{issue['paso']}: {issue['recurso']} ({issue['problema']})")
        print("El informe comprueba archivos y referencias; no certifica exactitud visual ni seguridad.")
    if args.strict and report["incidencias"]:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
