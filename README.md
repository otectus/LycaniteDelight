# Lycanite Delight

**Monster ecology through cuisine.** A Forge 1.20.1 cross-mod integration that turns the
dimensional beasts of **[Lycanites Mobs](https://www.curseforge.com/minecraft/mc-mods/lycanites-mobs)**
into ingredients, prepared cuts, and meals for **[Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight)** —
so hunting monsters and cooking dinner become the same gameplay loop.

> Player & pack-maker guides live in the [Documentation Hub](docs/README.md) (start with
> [Getting Started](docs/GETTING_STARTED.md)). Architecture & design ground-truth: [`LycaniteDelight.md`](LycaniteDelight.md).

## Documentation

- **[Documentation Hub](docs/README.md)** — Full index of player and pack-maker guides
- **[Getting Started](docs/GETTING_STARTED.md)** — Requirements, installation, first 10 minutes, and advancements
- **[Butchery & Cuts](docs/BUTCHERY_AND_CUTS.md)** — Cutting board recipes, knife-kill drops, quality grades, and cut stats
- **[Cooking & Feasts](docs/COOKING_AND_FEASTS.md)** — Monster Stock, Elemental Spice, marinades, hero dishes, treats, platters, and 4-serving feasts
- **[Elemental Attunement](docs/ELEMENTAL_ATTUNEMENT.md)** — All seven cuisines, palate thresholds, tradeoffs, and the HUD
- **[Diets, Feeding & Ecology](docs/DIETS_AND_ECOLOGY.md)** — Diet tags, favorite foods, pet/mount feeding, Kitchen Warmth, Spriggans, and pantry loot
- **[Configuration](docs/CONFIGURATION.md)** — Complete server & client TOML reference
- **[Compatibility](docs/COMPATIBILITY.md)** — Optional mod integrations, CraftTweaker API, sync, and upstream notes
- **[Pack Authors](docs/PACK_AUTHORS.md)** — Datapack & resource-pack customization with copy-pasteable JSON examples
- **[FAQ & Troubleshooting](docs/FAQ.md)** — Common questions and bug-report checklist

---

## What it does

You hunt a Lycanites creature, **butcher** its meat on a Farmer's Delight cutting board into
a prepared cut, **cook** that cut in a cooking pot, and **eat** the result to survive what the
world throws at you next — then go hunt again. Lycanite Delight builds every edge of that loop:

- **Butchery** — every Lycanites raw and cooked meat has a knife-gated cutting recipe into its
  own species-matched cut (including dedicated Chupacabra Flank, Kathoga Loin, and Cooked
  Cephignis Fillet cuts). A direct knife kill of a butcherable creature also rolls a **quality-graded**
  cut (Prime / Pristine, scaling with knife tier and Looting) plus creature byproducts, delivered
  through `LivingDropsEvent` for Lycanites Butchery and Immersive Tanning compatibility (with
  end-of-tick fallback on `0.0.9-alpha`).
- **Cooking** — `monster_stock` plus Farmer's-Delight cooking-pot routes for Lycanites' own hero
  foods (Battle Burrito, Seashell Maki, Caecilian Ramen, Blood Chili, Tropical Curry, Moss Pie,
  Pale Soup), diet-themed treats, and `elemental_spice` (craftable from fire/frost essences,
  cut from elemental charges, or looted from ruined portals) — 92 recipes in total.
- **Elemental Marinades** — convert a prepared cut into a fire / frost / brine / shade / venom-cured
  cut, both a safe-ification of risky meat and the gateway into a cuisine family.
- **Elemental Attunement** — sustaining a diet from one element family builds a standing payoff
  for that element. All seven cuisines are active: Fire/Frost/Tide/Shade/Hive give damage
  resistance (fire, freezing, drowning, withering, stings), Toxin resists Lycanites `acid`/`ooze`
  damage and shrugs off poison, and Verdant mends wounds. Fire⇄Frost also carries an opposite-element
  vulnerability. Attunement builds over a couple of meals and fades over ~20 minutes.
- **Event Platters** — feast-tier dishes cooked ahead of an event for a themed counter-buff:
  Emberguard Roast (Fire Resistance), Stormwatch Chowder (Water Breathing), Nightwatch Custard
  (Night Vision), Plague Doctor's Broth (cleanses poison/wither + Regeneration). Buffs run on a
  shared cooldown; eating returns the bowl.
- **Raw and cooked cuts** — twelve matched raw/cooked cut pairs plus `Cooked Cephignis Fillet`,
  with furnace, smoker, and campfire recipes. Existing prepared-meat recipes accept both raw and
  cooked cuts; the original raw item IDs are preserved.
- **Serving dishes** — four distinct 3D feasts with matching hitboxes and four visible portions.
  Eating removes a portion, applies Elemental Attunement and Kitchen Warmth, and returns a single
  bowl on the final serving. Breaking an untouched feast returns it; breaking a partial feast returns
  a bowl, so placing it again cannot refill the food. All 42 food/feast textures use a consistent 16×16 style.
- **Diet & ecology bridges** — Farmer's Delight crops and meals become valid food for all ten
  Lycanites diets through auditable bridge tags, plus per-creature favorite-food tags, pet/mount
  feeding support, Rich Soil Spriggan thinning, and Kitchen Warmth.
- **Advancements** — six advancements (Field Dressing, Stockmaker, Elemental Palate, Set the
  Table, Dungeon Pantry, and Feast Before Fury) plus recipe-book unlocks guide the loop.

Everything is **datapack-driven where possible** and every behavior is **config-gated**.

### Attunement at a glance

| Cuisine | Palate | Tier-1 / Tier-2 payoff |
|---|---|---|
| Fire | Fire | −20% / −40% fire damage · vulnerable to frost at T2 |
| Frost | Frost | −20% / −40% freezing damage · vulnerable to fire at T2 |
| Water | Tide | −20% / −40% drowning damage |
| Shadow | Shade | −20% / −40% wither damage |
| Swarm | Hive | −20% / −40% sting damage *(vanilla `sting` by default; datapack-extensible)* |
| Poison | Toxin | −20% / −40% `acid`/`ooze` damage · 50% / 100% chance to shrug off poison |
| Nature | Verdant | slow Regeneration pulse while hurt (every 15s / 10s) |

## Requirements

| | |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge 47.2.20+ (`[47,)`) |
| Java | 17 |
| **Required** | [Lycanites Mobs](https://www.curseforge.com/minecraft/mc-mods/lycanites-mobs) `0.0.9-alpha`+ (`[0.0.9-alpha,)`) · [Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight) `1.3.2` (`[1.2,)`) |
| Optional | JEI · EMI · AppleSkin · CraftTweaker |

Both required mods must be present — Lycanite Delight is a compatibility layer, not a standalone
content mod.

## Installation

1. Install Forge 47.2.20+ for Minecraft 1.20.1.
2. Drop Lycanites Mobs (1.20.1) and Farmer's Delight `1.3.2` into your `mods/` folder.
3. Drop `lycanitesdelight-1.20.1-0.4.1.jar` in alongside them.
4. Launch. Recipes appear in JEI/EMI; server behavior is tunable in `<world>/serverconfig/lycanitesdelight-server.toml` (or `defaultconfigs/lycanitesdelight-server.toml` for new worlds).

## Status

**This is the `0.4.1` release.** It adds compatibility for Lycanites Butchery via `LivingDropsEvent`,
adds dedicated Chupacabra/Kathoga/Cephignis cuts and cooked-meat cutting paths, makes Elemental Spice
obtainable in survival, fixes Hero Food recycle exploits and Feast/Kitchen/Spriggan/Feeding/Tooltip
bugs, and restores clean line endings and metadata. Existing item and registry IDs are preserved.
See [`CHANGELOG.md`](CHANGELOG.md) for the complete fix list and earlier releases.

Passed build and data checks: `./gradlew build`, `./gradlew runData`,
`python3 tools/validate_recipe_ids.py`, `python3 tools/validate_assets.py`,
`python3 tools/check_feast_assets.py`, and `python3 -m unittest discover -s tools -v`.
No in-game playtesting was run for this release.
The asset checker verifies every texture's 16×16 dimensions, local model/texture references,
UV and geometry bounds, and the four distinct serving states for each feast.

**Known upstream limitation.** Both Lycanites Mobs `0.0.9-alpha` and `0.1.0-alpha` exhibit the upstream crash during mod construction on a
**dedicated server** (loading a client-only class on the server dist). This aborts before our
data loads, so dedicated-server playtesting remains blocked until a future upstream Lycanites
build resolves it. The data layer (recipes, tags, advancements) is schema-validated
against Farmer's Delight's own working recipes.

## Building from source

The two required mods are consumed as locally-built deobfuscated jars (not redistributed here).
Build them from the sibling repos first:

```bash
./tools/build-deps.sh        # builds + stages both deobf jars into localdeps/ (Maven layout)
./gradlew build              # compiles + jars Lycanite Delight  -> build/libs/
./gradlew runData            # regenerates data/assets into src/generated/resources
python3 tools/validate_recipe_ids.py   # asserts no missing items, tags, entities, or damage types
python3 tools/validate_assets.py       # verifies 16x16 art, model references, UVs and serving states
python3 tools/check_feast_assets.py    # verifies generated feast assets match FeastGeometry.java
python3 -m unittest discover -s tools  # runs validator regression tests
```

`build-deps.sh` checks out `LycanitesMobs@1.20.1-dev` and `FarmersDelight@1.20` into throwaway
git worktrees, so your working checkouts are untouched. JDK 17 must be at
`/usr/lib/jvm/java-17-openjdk` (or set `JAVA17`). The required-mod jars and all build output are
`.gitignore`d — this repo carries only source and generated resources.

## Project layout

```
src/main/java/com/lycanitedelight/
  bridge/     isolated cross-mod API proxy (CreatureFeedingProxy)
  registry/   DeferredRegisters — items, blocks, effects, triggers, creative tab, elements, loot
  content/    food model & feast blocks — effect families, elemental palate, harmonizer, platter, feast geometry
  event/      Forge-bus handlers — attunement, butchery drops & eat bonus, crop/Spriggan, feeding, kitchen warmth
  config/     server + client ForgeConfigSpec
  client/     tooltip rendering + attunement HUD
  net/        server -> client palate sync packet
  compat/     optional integrations (CraftTweaker)
  data/       datagen providers (recipes, tags, damage-type & entity tags, advancements, loot, models, lang)
src/main/resources/    mods.toml, textures
src/generated/resources/   committed datagen output (the shipped datapack)
docs/                  player, server-owner, and pack-author documentation
tools/                 build-deps.sh, validate_recipe_ids.py, validate_assets.py, check_feast_assets.py
```

**Architecture rule:** `registry`/`content`/`data` packages never import Lycanites or Farmer's
Delight classes directly — foreign symbols are referenced by `ResourceLocation` / data, and any
unavoidable direct API use lives strictly under `bridge/`.

## Roadmap

`0.3.0` built out the remaining core roadmap — feeding & pet/mount feed bridges, diet treats,
kitchen warmth, crop/Spriggan tuning, placeable feast blocks, dungeon pantry loot, a server→client
attunement HUD, Lycanites-typed toxin damage coverage, and a CraftTweaker butchery seam — and
`0.4.1` hardens those systems, fixes cross-mod recipe/tag/gameplay bugs, and adds Lycanites
Butchery drop compatibility. See `CHANGELOG.md` for the full list.

Still deferred (see `LycaniteDelight.md` §16):

- JEI / EMI dedicated plugin surfaces (recipes already show via standard recipe types)
- Create / Immersive Engineering processing integration (behind a stable core)
- Live dedicated-server playtest pass once an upstream Lycanites Mobs build resolves the server-boot crash

## Credits & license

Lycanite Delight is an independent compatibility mod. It is not affiliated with or endorsed by
the authors of Lycanites Mobs or Farmer's Delight; both are required separately and are **not**
redistributed in this repository.

- **Lycanites Mobs** by Lycanite — creatures, meats, and the elemental/event systems this mod cooks with.
- **Farmer's Delight** by vectorwing — the cutting board, cooking pot, and culinary framework.

Original code and assets in this repository © 2026 MythicModder. All rights reserved unless a
`LICENSE` file states otherwise. The current meat textures were supplied by the project owner;
remaining food art was generated or crafted to match those sprites as the style reference.
