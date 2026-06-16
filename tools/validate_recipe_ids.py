#!/usr/bin/env python3
"""Validate that every item id referenced by generated recipes/tags exists.

Spec §12.4 / §15.1: "No generated recipe should reference a missing item."
Item registries are derived from each mod's item model filenames (authoritative for
the registry path) plus a vanilla allowlist. Run after `gradlew runData`.
"""
import json, os, sys, glob

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEP = os.path.join(os.path.dirname(ROOT), ".ld-depbuild")
GEN = os.path.join(ROOT, "src", "generated", "resources")

def models_to_ids(repo_assets, namespace):
    d = os.path.join(repo_assets, namespace, "models", "item")
    return {f"{namespace}:{os.path.basename(p)[:-5]}" for p in glob.glob(os.path.join(d, "*.json"))}

# Authoritative item sets from each mod's item models.
fd  = models_to_ids(os.path.join(DEP, "fd-120", "src", "main", "resources", "assets"), "farmersdelight")
fd |= models_to_ids(os.path.join(DEP, "fd-120", "src", "generated", "resources", "assets"), "farmersdelight")
lm  = models_to_ids(os.path.join(DEP, "lycanites-1201", "src", "main", "resources", "assets"), "lycanitesmobs")
ld  = models_to_ids(os.path.join(ROOT, "src", "main", "resources", "assets"), "lycanitesdelight")
ld |= models_to_ids(os.path.join(GEN, "assets"), "lycanitesdelight")

# Vanilla items referenced by our recipes/diets (1.20.1) — all standard.
vanilla = {f"minecraft:{n}" for n in [
    "bone","egg","kelp","sweet_berries","brown_mushroom","red_mushroom","honey_bottle",
    "sugar","rotten_flesh","mushroom_stew","apple","bowl",
    "blaze_powder","snowball","glow_berries","milk_bucket","bucket"]}

known = fd | lm | ld | vanilla

def collect_item_ids(obj, out):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k in ("item", "id") and isinstance(v, str):
                out.add(v)
            else:
                collect_item_ids(v, out)
    elif isinstance(obj, list):
        for v in obj:
            collect_item_ids(v, out)

missing, checked, files = [], set(), 0
for path in glob.glob(os.path.join(GEN, "**", "*.json"), recursive=True):
    if ".cache" in path:
        continue
    rel = os.path.relpath(path, GEN)
    # Only recipes and item tags carry item references we own.
    if "recipes" not in rel and "tags/items" not in rel:
        continue
    files += 1
    with open(path) as fh:
        data = json.load(fh)
    ids = set()
    collect_item_ids(data, ids)
    for i in ids:
        checked.add(i)
        if i not in known:
            missing.append((rel, i))

print(f"validated {files} files, {len(checked)} distinct item ids")
print(f"  farmersdelight items known: {len(fd)} | lycanitesmobs: {len(lm)} | lycanitesdelight: {len(ld)}")
if missing:
    print(f"\nFAIL — {len(missing)} missing references:")
    for rel, i in sorted(set(missing)):
        print(f"  {rel}: {i}")
    sys.exit(1)
print("\nPASS — no missing item references.")
