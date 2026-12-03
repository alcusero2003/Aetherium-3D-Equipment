#!/usr/bin/env python3
"""Strict structural QA for the AETHERIUM 3D equipment resource bundle.

Run after Genesis 2 assets have been generated and copied into this repository.
This validates Minecraft item-model JSON, geometry, UVs, texture bindings and PNGs.
It deliberately does not claim to validate worn-player armor rendering; that has
its own in-game acceptance gate.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("src/main/resources/assets/aetherium")
CATALOGS = {
    "forja": ROOT / "catalog" / "forja.json",
    "armaduras": ROOT / "catalog" / "armaduras.json",
}
MODELS = ROOT / "models" / "item"
TEXTURES = ROOT / "textures" / "item"
ITEM_DEFS = ROOT / "items"


def fail(message: str) -> None:
    raise SystemExit(f"ASSET QA FAILED: {message}")


def read_json(path: Path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        fail(f"Invalid JSON {path}: {exc}")


def validate_catalog(name: str, path: Path) -> list[dict]:
    if not path.is_file():
        fail(f"Missing catalog: {path}")
    data = read_json(path)
    entries = data.get("assets")
    if not isinstance(entries, list) or not entries:
        fail(f"{name} catalog has no assets")
    seen = set()
    for entry in entries:
        asset_id = entry.get("id", "")
        prefix = name + "/"
        if not isinstance(asset_id, str) or not asset_id.startswith(prefix):
            fail(f"Invalid {name} asset id: {asset_id!r}")
        model_name = asset_id[len(prefix):].strip()
        if not model_name or model_name in seen or "/" in model_name:
            fail(f"Duplicate or invalid {name} id: {asset_id}")
        seen.add(model_name)
    return entries


def validate_asset(name: str, entry: dict) -> tuple[int, int]:
    asset_id = entry["id"]
    stem = asset_id.split("/", 1)[1]
    model_path = MODELS / f"{stem}.json"
    texture_path = TEXTURES / f"{stem}.png"
    definition_path = ITEM_DEFS / f"{stem}.json"

    if not model_path.is_file():
        fail(f"{asset_id}: missing model {model_path}")
    if not texture_path.is_file():
        fail(f"{asset_id}: missing texture {texture_path}")
    if not definition_path.is_file():
        fail(f"{asset_id}: missing 1.21.4 item definition {definition_path}")

    model = read_json(model_path)
    textures = model.get("textures", {})
    if not isinstance(textures, dict) or not textures:
        fail(f"{asset_id}: missing texture bindings")
    if not any(value == f"aetherium:item/{stem}" for value in textures.values()):
        fail(f"{asset_id}: model does not bind its own texture")

    elements = model.get("elements")
    if not isinstance(elements, list) or len(elements) < 3:
        fail(f"{asset_id}: model has insufficient 3D geometry ({len(elements or [])} elements)")

    face_count = 0
    for index, element in enumerate(elements):
        start, end = element.get("from"), element.get("to")
        if not (isinstance(start, list) and isinstance(end, list) and len(start) == 3 and len(end) == 3):
            fail(f"{asset_id}: element {index} has invalid bounds")
        if any(not isinstance(v, (int, float)) for v in start + end):
            fail(f"{asset_id}: element {index} has non-numeric bounds")
        if any(a >= b for a, b in zip(start, end)):
            fail(f"{asset_id}: element {index} has zero/negative volume")
        faces = element.get("faces", {})
        if not isinstance(faces, dict) or not faces:
            fail(f"{asset_id}: element {index} has no faces")
        for direction, face in faces.items():
            if direction not in {"north", "south", "east", "west", "up", "down"}:
                fail(f"{asset_id}: invalid face direction {direction}")
            if face.get("texture") not in textures and not str(face.get("texture", "")).startswith("#"):
                fail(f"{asset_id}: face references undeclared texture")
            uv = face.get("uv")
            if not isinstance(uv, list) or len(uv) != 4 or any(not isinstance(v, (int, float)) for v in uv):
                fail(f"{asset_id}: invalid UV on {direction} face")
            if face.get("texture") == "#texture" and uv != [0, 0, 32, 32]:
                fail(f"{asset_id}: incorrect 32x32 UV atlas")
            face_count += 1

    definition = read_json(definition_path)
    target = definition.get("model", {}).get("model")
    if target != f"aetherium:item/{stem}":
        fail(f"{asset_id}: item definition points to {target!r}")

    try:
        with Image.open(texture_path) as image:
            image.verify()
        with Image.open(texture_path) as image:
            if image.mode != "RGBA":
                fail(f"{asset_id}: texture must be RGBA, got {image.mode}")
            if image.size != (32, 32):
                fail(f"{asset_id}: expected 32x32 texture, got {image.size}")
            if image.getchannel("A").getbbox() is None:
                fail(f"{asset_id}: texture is fully transparent")
    except SystemExit:
        raise
    except Exception as exc:
        fail(f"{asset_id}: unreadable PNG: {exc}")

    return len(elements), face_count


def main() -> None:
    counts = {}
    total_elements = 0
    total_faces = 0
    for name, catalog_path in CATALOGS.items():
        entries = validate_catalog(name, catalog_path)
        elements = faces = 0
        for entry in entries:
            e, f = validate_asset(name, entry)
            elements += e
            faces += f
        counts[name] = len(entries)
        total_elements += elements
        total_faces += faces
        print(f"PASS {name}: {len(entries)} assets, {elements} 3D elements, {faces} faces")

    if counts["forja"] != 250:
        fail(f"expected 250 forge entries, found {counts['forja']}")
    if counts["armaduras"] != 20:
        fail(f"expected 20 armor pieces, found {counts['armaduras']}")
    print(
        "PASS AETHERIUM equipment bundle: "
        f"{counts['forja']} forge items + {counts['armaduras']} armor pieces; "
        f"{total_elements} elements; {total_faces} faces."
    )
    print("NOTE: this is resource validation, not proof of worn-armor rendering or in-game visual fit.")


if __name__ == "__main__":
    main()
