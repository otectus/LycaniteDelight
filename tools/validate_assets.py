#!/usr/bin/env python3
"""Validate shipped Minecraft assets without launching the game or installing packages."""
from pathlib import Path
import json
import struct
import sys

ROOT = Path(__file__).resolve().parents[1]
NAMESPACE = "lycanitesdelight"
ROOTS = [ROOT / "src" / source / "resources" / "assets" for source in ("main", "generated")]
errors = []
resources = {}


def check(condition, message):
    if not condition:
        errors.append(message)


for root in ROOTS:
    for path in root.rglob("*"):
        if not path.is_file():
            continue
        key = path.relative_to(root).as_posix()
        check(key not in resources, f"Duplicate resource: {key}")
        resources[key] = path


def local_resource(identifier, category, extension):
    namespace, name = identifier.split(":", 1) if ":" in identifier else ("minecraft", identifier)
    if namespace != NAMESPACE:
        return None
    key = f"{namespace}/{category}/{name}.{extension}"
    check(key in resources, f"Missing resource: {key}")
    return resources.get(key)


models = {}
png_count = 0
for key, path in resources.items():
    if path.suffix == ".png":
        data = path.read_bytes()
        check(data[:8] == b"\x89PNG\r\n\x1a\n", f"Invalid PNG: {key}")
        if len(data) >= 26:
            width, height = struct.unpack(">II", data[16:24])
            check((width, height) == (16, 16), f"Expected 16x16, got {width}x{height}: {key}")
            if "/textures/item/" in key:
                check(data[25] in (4, 6) or (data[25] == 3 and b"tRNS" in data),
                      f"Item texture lacks alpha channel: {key}")
        png_count += 1
    elif path.suffix == ".json":
        try:
            obj = json.loads(path.read_text(encoding="utf-8"))
        except (ValueError, UnicodeError) as exc:
            errors.append(f"Invalid JSON {key}: {exc}")
            continue
        if "/models/" in key:
            models[key] = obj
            if "parent" in obj:
                local_resource(obj["parent"], "models", "json")
            for reference in obj.get("textures", {}).values():
                if not reference.startswith("#"):
                    local_resource(reference, "textures", "png")
            for element in obj.get("elements", []):
                check(all(0 <= lo < hi <= 16 for lo, hi in zip(element["from"], element["to"])),
                      f"Invalid cuboid bounds: {key}: {element}")
                for face in element.get("faces", {}).values():
                    uv = face.get("uv", [])
                    check(len(uv) == 4 and all(0 <= v <= 16 for v in uv), f"Invalid UV: {key}: {uv}")
                    reference = face["texture"]
                    seen = set()
                    while reference.startswith("#") and reference[1:] in obj.get("textures", {}):
                        check(reference not in seen, f"Texture alias cycle: {key}")
                        if reference in seen:
                            break
                        seen.add(reference)
                        reference = obj["textures"][reference[1:]]
                    check(not reference.startswith("#"), f"Unresolved face texture: {key}: {reference}")
        elif "/blockstates/" in key:
            for variant in obj.get("variants", {}).values():
                for model in variant if isinstance(variant, list) else [variant]:
                    local_resource(model["model"], "models", "json")

for feast in ("dragonfire_banquet", "abyssal_seafood_platter", "shadow_supper", "lushstone_garden_pie"):
    path = resources.get(f"{NAMESPACE}/blockstates/{feast}.json")
    check(path is not None, f"Missing feast blockstate: {feast}")
    if path is None:
        continue
    variants = json.loads(path.read_text())["variants"]
    check(set(variants) == {f"servings={i}" for i in range(1, 5)}, f"Incomplete serving states: {feast}")
    counts = []
    for servings in range(1, 5):
        variant = variants.get(f"servings={servings}", {})
        model_path = local_resource(variant.get("model", "minecraft:missing"), "models", "json")
        if model_path is not None:
            obj = json.loads(model_path.read_text())
            check(obj.get("parent") != "minecraft:block/cube_all", f"Placeholder feast cube: {feast}")
            counts.append(len(obj.get("elements", [])))
    check(len(counts) == 4 and all(a < b for a, b in zip(counts, counts[1:])),
          f"Each additional serving must add visible geometry: {feast}: {counts}")

if errors:
    print("FAIL\n" + "\n".join(errors))
    sys.exit(1)
print(f"PASS: {png_count} textures at 16x16, {len(models)} models, all local references, four feast serving sequences.")
