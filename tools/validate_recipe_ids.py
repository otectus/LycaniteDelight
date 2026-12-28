#!/usr/bin/env python3
"""Validate that generated recipes, tags, advancements, and loot modifiers have no broken references.

Spec §12.4 / §15.1:
- Every item and item-tag referenced by recipes, item tags, advancements, and GLMs exists.
- Every entity in entity-type feed tags exists in Lycanites Mobs and matches tameable/mountable capability.
- Every damage type in damage-type tags exists in vanilla or Lycanites Mobs.
Run after `gradlew runData`.
"""
import glob
import json
import os
import sys
import zipfile
from pathlib import Path

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEP = os.path.join(os.path.dirname(ROOT), ".ld-depbuild")
GEN = os.path.join(ROOT, "src", "generated", "resources")
LOCALDEPS = os.path.join(ROOT, "localdeps", "local")

# Vanilla items referenced by our recipes/diets (1.20.1) — all standard.
VANILLA_ITEMS = {f"minecraft:{n}" for n in [
    "bone", "egg", "kelp", "sweet_berries", "brown_mushroom", "red_mushroom", "honey_bottle",
    "sugar", "sugar_cane", "rotten_flesh", "mushroom_stew", "apple", "bowl",
    "blaze_powder", "snowball", "glow_berries", "milk_bucket", "bucket",
    "amethyst_shard", "quartz", "emerald", "nether_wart", "magma_cream",
    "packed_ice", "blue_ice",
]}

VANILLA_DAMAGE_TYPES = {"minecraft:wither", "minecraft:wither_skull", "minecraft:sting"}
FORGE_ITEM_TAGS = {"forge:tools/knives"}


def models_to_ids(repo_assets, namespace):
    d = os.path.join(repo_assets, namespace, "models", "item")
    return {f"{namespace}:{os.path.basename(p)[:-5]}" for p in glob.glob(os.path.join(d, "*.json"))}


def jar_models_to_ids(mod_name, namespace):
    """Fallback: read item-model names straight out of the pinned localdeps jar."""
    ids = set()
    prefix = f"assets/{namespace}/models/item/"
    for jar in glob.glob(os.path.join(LOCALDEPS, mod_name, "*", "*.jar")):
        with zipfile.ZipFile(jar) as zf:
            for entry in zf.namelist():
                if entry.startswith(prefix) and entry.endswith(".json"):
                    ids.add(f"{namespace}:{os.path.basename(entry)[:-5]}")
    return ids


def jar_item_tags(mod_name):
    tags = set()
    for jar in glob.glob(os.path.join(LOCALDEPS, mod_name, "*", "*.jar")):
        with zipfile.ZipFile(jar) as zf:
            for entry in zf.namelist():
                parts = entry.split("/")
                if len(parts) >= 5 and parts[0] == "data" and parts[2:4] == ["tags", "items"] and entry.endswith(".json"):
                    ns = parts[1]
                    tag_path = "/".join(parts[4:])[:-5]
                    tags.add(f"{ns}:{tag_path}")
    return tags


def dir_item_tags(data_root):
    tags = set()
    root = Path(data_root)
    if not root.exists():
        return tags
    for path in root.rglob("*.json"):
        rel = path.relative_to(root)
        parts = rel.parts
        if len(parts) >= 4 and parts[1:3] == ("tags", "items"):
            ns = parts[0]
            tag_path = "/".join(parts[3:])[:-5]
            tags.add(f"{ns}:{tag_path}")
    return tags


def load_lycanites_creatures():
    creatures = {}
    for jar in glob.glob(os.path.join(LOCALDEPS, "lycanitesmobs", "*", "*.jar")):
        with zipfile.ZipFile(jar) as zf:
            for entry in zf.namelist():
                if entry.startswith("common/lycanitesmobs/creatures/") and entry.endswith(".json"):
                    data = json.loads(zf.read(entry))
                    name = data.get("name", os.path.basename(entry)[:-5])
                    creatures[f"lycanitesmobs:{name}"] = data
    return creatures


def load_lycanites_damage_types():
    types = set()
    for jar in glob.glob(os.path.join(LOCALDEPS, "lycanitesmobs", "*", "*.jar")):
        with zipfile.ZipFile(jar) as zf:
            for entry in zf.namelist():
                if entry.startswith("data/lycanitesmobs/damage_type/") and entry.endswith(".json"):
                    types.add(f"lycanitesmobs:{os.path.basename(entry)[:-5]}")
    return types


def collect_item_ids(obj, out):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k in ("item", "id", "result", "food") and isinstance(v, str):
                if not v.startswith("#"):
                    out.add(v)
            elif k == "items" and isinstance(v, list):
                for entry in v:
                    if isinstance(entry, str) and not entry.startswith("#"):
                        out.add(entry)
                    else:
                        collect_item_ids(entry, out)
            elif k == "values" and isinstance(v, list):
                # Item tags allow both plain IDs and {id, required} entries.
                for entry in v:
                    if isinstance(entry, str) and not entry.startswith("#"):
                        out.add(entry)
                    else:
                        collect_item_ids(entry, out)
            else:
                collect_item_ids(v, out)
    elif isinstance(obj, list):
        for v in obj:
            collect_item_ids(v, out)


def collect_item_tags(obj, out):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k == "tag" and isinstance(v, str):
                out.add(v.lstrip("#"))
            elif k in ("id", "values") and isinstance(v, str) and v.startswith("#"):
                out.add(v[1:])
            elif k == "values" and isinstance(v, list):
                for entry in v:
                    if isinstance(entry, str) and entry.startswith("#"):
                        out.add(entry[1:])
                    else:
                        collect_item_tags(entry, out)
            else:
                collect_item_tags(v, out)
    elif isinstance(obj, list):
        for v in obj:
            collect_item_tags(v, out)


def is_item_data_path(path):
    # Normalize Windows separators before classifying, including in tests on Unix.
    parts = str(path).replace("\\", "/").split("/")
    return (
        "recipes" in parts
        or "loot_modifiers" in parts
        or "advancements" in parts
        or any(parts[i:i + 2] == ["tags", "items"] for i in range(len(parts) - 1))
    )


def validate_entity_tag_entries(tag_name, values, creatures):
    errors = []
    for entry in values:
        eid = entry.get("id") if isinstance(entry, dict) else entry
        if eid not in creatures:
            errors.append(f"unknown entity {eid}")
            continue
        c = creatures[eid]
        if tag_name == "dog_food_users" and not c.get("tameable"):
            errors.append(f"{eid} in dog_food_users is not tameable")
        if tag_name == "horse_feed_users" and not c.get("mountable"):
            errors.append(f"{eid} in horse_feed_users is not mountable")
    return errors


def main():
    fd = models_to_ids(os.path.join(DEP, "fd-120", "src", "main", "resources", "assets"), "farmersdelight")
    fd |= models_to_ids(os.path.join(DEP, "fd-120", "src", "generated", "resources", "assets"), "farmersdelight")
    lm = models_to_ids(os.path.join(DEP, "lycanites-1201", "src", "main", "resources", "assets"), "lycanitesmobs")
    if not fd:
        fd = jar_models_to_ids("farmersdelight", "farmersdelight")
    if not lm:
        lm = jar_models_to_ids("lycanitesmobs", "lycanitesmobs")
    ld = models_to_ids(os.path.join(ROOT, "src", "main", "resources", "assets"), "lycanitesdelight")
    ld |= models_to_ids(os.path.join(GEN, "assets"), "lycanitesdelight")
    if not fd or not lm:
        print("FAIL — no farmersdelight/lycanitesmobs item models found (checked .ld-depbuild and localdeps/)")
        return 2

    known_items = fd | lm | ld | VANILLA_ITEMS
    known_tags = (
        dir_item_tags(os.path.join(GEN, "data"))
        | jar_item_tags("farmersdelight")
        | jar_item_tags("lycanitesmobs")
        | FORGE_ITEM_TAGS
    )
    creatures = load_lycanites_creatures()
    known_damage_types = VANILLA_DAMAGE_TYPES | load_lycanites_damage_types()

    missing, checked_items, checked_tags, files = [], set(), set(), 0
    for path in Path(GEN).rglob("*.json"):
        rel = path.relative_to(GEN)
        if ".cache" in rel.parts:
            continue
        rel_str = rel.as_posix()
        with path.open(encoding="utf-8") as fh:
            data = json.load(fh)

        if is_item_data_path(rel):
            files += 1
            ids = set()
            collect_item_ids(data, ids)
            for item_id in ids:
                checked_items.add(item_id)
                if item_id not in known_items:
                    missing.append((rel_str, f"missing item: {item_id}"))
            tags = set()
            collect_item_tags(data, tags)
            for tag_id in tags:
                checked_tags.add(tag_id)
                if tag_id not in known_tags:
                    missing.append((rel_str, f"missing item tag: #{tag_id}"))
        elif "tags/entity_types/" in rel_str and creatures:
            files += 1
            for err in validate_entity_tag_entries(path.stem, data.get("values", []), creatures):
                missing.append((rel_str, err))
        elif "tags/damage_type/" in rel_str and known_damage_types:
            files += 1
            for entry in data.get("values", []):
                dt = entry.get("id") if isinstance(entry, dict) else entry
                if dt not in known_damage_types:
                    missing.append((rel_str, f"missing damage type: {dt}"))

    print(f"validated {files} files, {len(checked_items)} distinct item ids, {len(checked_tags)} item tags")
    print(f"  farmersdelight items known: {len(fd)} | lycanitesmobs: {len(lm)} | lycanitesdelight: {len(ld)}")
    if missing:
        print(f"\nFAIL — {len(missing)} validation errors:")
        for rel, err in sorted(set(missing)):
            print(f"  {rel}: {err}")
        return 1
    print("\nPASS — no missing item, tag, entity, or damage-type references.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
