"""Validate the version 1 editorial catalog using only the standard library."""
import json
import re
from datetime import date
from pathlib import Path
from urllib.parse import urlparse

ROOT = Path(__file__).resolve().parents[1]
CATEGORIES = "fire water knots shelter navigation plants tracking fishing bushcraft rescue first_aid weather equipment mobility environments home".split()
ID = re.compile(r"[a-z][a-z0-9_]*")


def require(condition, message):
    if not condition:
        raise ValueError(message)


def nonempty(value):
    return isinstance(value, str) and bool(value.strip())


def validate():
    all_entries = {}
    for folder, status in (("approved", "approved"), ("draft", "demo")):
        for path in sorted((ROOT / "content" / folder).glob("*.json")):
            entries = json.loads(path.read_text(encoding="utf-8"))
            require(isinstance(entries, list), f"{path}: se esperaba una lista")
            for entry in entries:
                key = (entry["id"], entry["locale"])
                label = f"{path.name}/{key}"
                require(ID.fullmatch(key[0]) and re.fullmatch(r"[a-z]{2}(?:-[A-Z]{2})?", key[1]), f"{label}: ID e idioma")
                require(key not in all_entries, f"{label}: duplicado")
                require(entry["schemaVersion"] == 1 and entry["reviewStatus"] == status, f"{label}: versión o estado")
                require(entry["categoryId"] in CATEGORIES and entry["difficulty"] in ("Inicial", "Intermedia", "Avanzada"), f"{label}: categoría o dificultad")
                require(type(entry["minutes"]) is int and entry["minutes"] > 0, f"{label}: duración")
                for field in ("title", "summary", "limitations", "type"):
                    require(nonempty(entry[field]), f"{label}: {field}")
                for field in ("tags", "aliases", "environments", "materials", "warnings", "mistakes", "relatedIds"):
                    values = entry[field]
                    require(isinstance(values, list) and all(map(nonempty, values)), f"{label}: {field}")
                require(isinstance(entry["steps"], list) and entry["steps"], f"{label}: guía vacía")
                for step in entry["steps"]:
                    require(nonempty(step["text"]), f"{label}: paso vacío")
                    asset = step["assetId"]
                    if asset is not None:
                        require(ID.fullmatch(asset) and nonempty(step["alt"]), f"{label}: recurso o alt")
                        variants = ("main", "debug") if status == "demo" else ("main",)
                        require(any((ROOT / f"app/src/{variant}/res/{directory}/{asset}.{extension}").is_file()
                                    for variant in variants for directory in ("drawable", "drawable-nodpi")
                                    for extension in ("xml", "webp", "png")), f"{label}: recurso ausente")
                # Photographic drafts must disclose their synthetic origin and have descriptive alt text.
                photo_steps = [step for step in entry["steps"] if (step["assetId"] or "").startswith("photo_")]
                for step in photo_steps:
                    asset = step["assetId"]
                    matches = [ROOT / f"app/src/{variant}/res/drawable-nodpi/{asset}.webp"
                               for variant in (("main", "debug") if status == "demo" else ("main",))]
                    matches = [path for path in matches if path.is_file()]
                    require(len(matches) == 1, f"{label}: foto WebP ausente o duplicada: {asset}")
                    data = matches[0].read_bytes()
                    require(len(data) >= 20 and data[:4] == b"RIFF" and data[8:12] == b"WEBP"
                            and int.from_bytes(data[4:8], "little") + 8 == len(data),
                            f"{label}: contenedor WebP inválido: {asset}")
                    require(len(data) <= 512 * 1024, f"{label}: foto supera 512 KiB: {asset}")
                    require(len(step["alt"].strip()) >= 20, f"{label}: descripción fotográfica insuficiente")
                if photo_steps:
                    disclosure = " ".join([entry["summary"], entry["limitations"], *entry["warnings"]]).lower()
                    require(any(term in disclosure for term in ("recreación", "recreaciones", "generada por ia", "generadas por ia")),
                            f"{label}: falta identificar el origen sintético de las fotos")
                require(isinstance(entry["sources"], list), f"{label}: fuentes")
                for source in entry["sources"]:
                    require(all(nonempty(source[field]) for field in ("organization", "title", "url", "accessDate"))
                            and urlparse(source["url"]).scheme == "https"
                            and urlparse(source["url"]).netloc, f"{label}: fuente inválida")
                    date.fromisoformat(source["accessDate"])
                if status == "approved":
                    require(nonempty(entry["reviewerRole"]) and entry["sources"], f"{label}: revisión o fuentes ausentes")
                    date.fromisoformat(entry["revisionDate"])
                else:
                    require(entry["reviewerRole"] is None and entry["revisionDate"] is None, f"{label}: demo con revisión declarada")
                all_entries[key] = entry
    for (id_, locale), entry in all_entries.items():
        for related in entry["relatedIds"]:
            target = all_entries.get((related, locale))
            require(related != id_ and target is not None, f"{id_}: referencia inválida {related}")
            require(entry["reviewStatus"] != "approved" or target["reviewStatus"] == "approved", f"{id_}: referencia a demo")
        if locale != "es":
            original = all_entries.get((id_, "es"))
            require(original and original["categoryId"] == entry["categoryId"], f"{id_}: traducción sin original equivalente")
    demos = [entry["categoryId"] for (_, locale), entry in all_entries.items()
             if locale == "es" and entry["reviewStatus"] == "demo"]
    require(set(demos) == set(CATEGORIES), "Se necesita al menos una demo en español por categoría")
    print(f"Catálogo válido: {len(all_entries)} fichas, {len(demos)} demos en español.")


if __name__ == "__main__":
    try:
        validate()
    except (ValueError, KeyError, TypeError) as error:
        raise SystemExit(f"Catálogo inválido: {error}")
