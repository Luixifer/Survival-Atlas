import json
from pathlib import Path
from urllib.parse import urlparse

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "content"
CATEGORIES = json.loads((CONTENT / "categories.json").read_text())
FIELDS = {
    "id", "categoryId", "locale", "title", "summary", "objective", "tags",
    "aliases", "difficulty", "environments", "type", "minutes", "materials",
    "warnings", "steps", "limitations", "relatedIds", "sources", "revisionDate",
    "reviewStatus", "reviewerRole", "schemaVersion",
}

def require(condition, message):
    if not condition:
        raise ValueError(message)

def validate():
    try:
        assets = json.loads((CONTENT / "assets.json").read_text())
        seen = {}
        for status in ("draft", "approved"):
            for path in sorted((CONTENT / status).glob("*.json")):
                for card in json.loads(path.read_text()):
                    key = (card["id"], card["locale"])
                    require(set(card) == FIELDS and card["schemaVersion"] == 1, f"Esquema: {key}")
                    require(key not in seen and card["categoryId"] in CATEGORIES, f"ID/categoría: {key}")
                    require(card["reviewStatus"] == status, f"Estado editorial: {key}")
                    for field in ("title", "summary", "objective", "type", "difficulty", "limitations"):
                        require(isinstance(card[field], str) and card[field].strip(), f"{field}: {key}")
                    for field in ("tags", "aliases", "environments", "materials", "warnings", "relatedIds"):
                        require(isinstance(card[field], list) and all(isinstance(item, str) and item.strip() for item in card[field]), f"{field}: {key}")
                    require(bool(card["steps"]), f"Sin pasos: {key}")
                    for step in card["steps"]:
                        require(step["text"].strip(), f"Paso vacío: {key}")
                        asset = step["assetId"]
                        if asset is not None:
                            require(asset in assets and (ROOT / assets[asset]).is_file() and step["alt"], f"Recurso: {key}")
                    for source in card["sources"]:
                        url = urlparse(source["url"])
                        require(url.scheme == "https" and url.netloc and all(source[x] for x in ("organization", "title", "accessDate")), f"Fuente: {key}")
                    if status == "approved":
                        require(all(card[x] for x in ("revisionDate", "reviewerRole", "sources")), f"Revisión: {key}")
                    seen[key] = card
        for (card_id, locale), card in seen.items():
            for related in card["relatedIds"]:
                target = seen.get((related, locale))
                require(related != card_id and target and (card["reviewStatus"] == "draft" or target["reviewStatus"] == "approved"), f"Relación inválida: {card_id} → {related}")
            if locale != "es":
                original = seen.get((card_id, "es"))
                require(original and original["categoryId"] == card["categoryId"], f"Traducción sin original: {card_id}")
        demo = [card["categoryId"] for card in seen.values() if card["reviewStatus"] == "draft" and card["locale"] == "es"]
        require(sorted(demo) == sorted(CATEGORIES), "Se esperaba una ficha demo por categoría")
        return len(seen)
    except (ValueError, KeyError, TypeError) as error:
        raise SystemExit(f"Contenido inválido: {error}") from error

if __name__ == "__main__":
    print(f"Contenido válido: {validate()} fichas.")
