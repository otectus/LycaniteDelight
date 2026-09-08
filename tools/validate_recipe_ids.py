#!/usr/bin/env python3
"""Validate that every item id referenced by generated recipes/tags exists.

Spec §12.4 / §15.1: "No generated recipe should reference a missing item."
Item registries are derived from each mod's item model filenames (authoritative for
the registry path) plus a vanilla allowlist. Run after `gradlew runData`.
"""
import json, os, sys, glob, zipfile
from pathlib import Path

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEP = os.path.join(os.path.dirname(ROOT), ".ld-depbuild")
GEN = os.path.join(ROOT, "src", "generated", "resources")
LOCALDEPS = os.path.join(ROOT, "localdeps", "local")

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

# Vanilla items referenced by our recipes/diets (1.20.1) — all standard.
vanilla = {f"minecraft:{n}" for n in [
    "bone","egg","kelp","sweet_berries","brown_mushroom","red_mushroom","honey_bottle",
    "sugar","rotten_flesh","mushroom_stew","apple","bowl",
    "blaze_powder","snowball","glow_berries","milk_bucket","bucket",
    "amethyst_shard","quartz"]}

def collect_item_ids(obj, out):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k in ("item", "id", "result") and isinstance(v, str):
                if not v.startswith("#"):
                    out.add(v)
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

def is_item_data_path(path):
    # Normalize Windows separators before classifying, including in tests on Unix.
    parts = str(path).replace("\\", "/").split("/")
    return "recipes" in parts or any(parts[i:i + 2] == ["tags", "items"] for i in range(len(parts) - 1))


def main():
    # Model names approximate item registries; source checkouts are preferred, with
    # the pinned dependency jars used when the checkout workspace is unavailable.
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
    known = fd | lm | ld | vanilla
    missing, checked, files = [], set(), 0
    for path in Path(GEN).rglob("*.json"):
        rel = path.relative_to(GEN)
        if ".cache" in rel.parts or not is_item_data_path(rel):
            continue
        files += 1
        with path.open(encoding="utf-8") as fh:
            data = json.load(fh)
        ids = set()
        collect_item_ids(data, ids)
        for item_id in ids:
            checked.add(item_id)
            if item_id not in known:
                missing.append((str(rel), item_id))
    print(f"validated {files} files, {len(checked)} distinct item ids")
    print(f"  farmersdelight items known: {len(fd)} | lycanitesmobs: {len(lm)} | lycanitesdelight: {len(ld)}")
    if missing:
        print(f"\nFAIL — {len(missing)} missing references:")
        for rel, item_id in sorted(set(missing)):
            print(f"  {rel}: {item_id}")
        return 1
    print("\nPASS — no missing item references.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
