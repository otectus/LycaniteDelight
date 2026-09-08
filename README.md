# Lycanite Delight

**Monster ecology through cuisine.** A Forge 1.20.1 cross-mod integration that turns the
dimensional beasts of **[Lycanites Mobs](https://www.curseforge.com/minecraft/mc-mods/lycanites-mobs)**
into ingredients, prepared cuts, and meals for **[Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight)** —
so hunting monsters and cooking dinner become the same gameplay loop.

> Design ground-truth: [`LycaniteDelight.md`](LycaniteDelight.md). Detailed mechanic specs
> and implementation plans live under [`docs/superpowers/`](docs/superpowers).

---

## What it does

You hunt a Lycanites creature, **butcher** its meat on a Farmer's Delight cutting board into
a prepared cut, **cook** that cut in a cooking pot, and **eat** the result to survive what the
world throws at you next — then go hunt again. Lycanite Delight builds every edge of that loop:

- **Butchery** — every Lycanites raw meat has a knife-gated cutting recipe into a prepared cut.
  A direct knife kill of a butcherable creature also drops a **quality-graded** cut
  (Prime / Pristine, scaling with knife tier and Looting) plus creature byproducts.
- **Cooking** — `monster_stock` plus Farmer's-Delight cooking-pot routes for Lycanites' own hero
  foods (Battle Burrito, Seashell Maki, Caecilian Ramen, Blood Chili, Tropical Curry, Moss Pie,
  Pale Soup) and new dishes of our own.
- **Elemental Marinades** — convert a prepared cut into a fire / frost / brine / shade / venom-cured
  cut, both a safe-ification of risky meat and the gateway into a cuisine family.
- **Elemental Attunement** — sustaining a diet from one element family builds a standing payoff
  for that element. All seven cuisines are active: Fire/Frost/Tide/Shade/Hive give damage
  resistance (fire, freezing, drowning, withering, stings), Toxin shrugs off poison, and Verdant
  mends wounds. Fire⇄Frost also carries an opposite-element vulnerability. Attunement builds over
  a couple of meals and fades over ~20 minutes.
- **Event Platters** — feast-tier dishes cooked ahead of an event for a themed counter-buff:
  Emberguard Roast (Fire Resistance), Stormwatch Chowder (Water Breathing), Nightwatch Custard
  (Night Vision), Plague Doctor's Broth (cleanses poison/wither + Regeneration). Buffs run on a
  shared cooldown; eating returns the bowl.
- **Raw and cooked cuts** — ten matched meat pairs, with furnace, smoker, and campfire recipes.
  Existing prepared-cut recipes accept the cooked cuts too; the original raw item IDs are preserved.
- **Serving dishes** — four distinct 3D feasts with matching hitboxes and four visible portions.
  Eating removes a portion. Breaking an untouched feast returns it; breaking a partial feast returns
  a bowl, so placing it again cannot refill the food. All food textures use a consistent 16×16 style.
- **Diet & ecology bridges** — Farmer's Delight crops and meals become valid food for all ten
  Lycanites diets through auditable bridge tags, plus per-creature favorite-food tags.
- **Advancements** — Field Dressing, Stockmaker, Elemental Palate, and Set the Table guide the loop.

Everything is **datapack-driven where possible** and every behavior is **config-gated**.

### Attunement at a glance

| Cuisine | Palate | Tier-1 / Tier-2 payoff |
|---|---|---|
| Fire | Fire | −20% / −40% fire damage · vulnerable to frost at T2 |
| Frost | Frost | −20% / −40% freezing damage · vulnerable to fire at T2 |
| Water | Tide | −20% / −40% drowning damage |
| Shadow | Shade | −20% / −40% wither damage |
| Swarm | Hive | −20% / −40% sting damage *(minimal coverage today — more to come)* |
| Poison | Toxin | 50% / 100% chance to shrug off the poison effect |
| Nature | Verdant | slow Regeneration pulse while hurt (every 15s / 10s) |

## Requirements

| | |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge 47.2.20+ |
| Java | 17 |
| **Required** | [Lycanites Mobs](https://www.curseforge.com/minecraft/mc-mods/lycanites-mobs) `0.0.9-alpha` (1.20.1 branch) · [Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight) `1.3.2` |
| Optional | JEI · EMI · AppleSkin · CraftTweaker |

Both required mods must be present — Lycanite Delight is a compatibility layer, not a standalone
content mod.

## Installation

1. Install Forge 47.2.20+ for Minecraft 1.20.1.
2. Drop Lycanites Mobs (1.20.1) and Farmer's Delight `1.3.2` into your `mods/` folder.
3. Drop `lycanitesdelight-1.20.1-0.4.0.jar` in alongside them.
4. Launch. Recipes appear in JEI/EMI; server behavior is tunable in `config/lycanitesdelight-server.toml`.

## Status

**This is an early (`0.4.0`) release.** It refreshes all food art, adds ten cooked cuts, and reworks
the four placeable feasts with visible portions. Existing item and registry IDs are preserved.
See [`CHANGELOG.md`](CHANGELOG.md) for the gameplay fixes and earlier releases.

Passed build and data checks: `./gradlew build`, `./gradlew runData`,
`python3 tools/validate_recipe_ids.py`, and `python3 tools/validate_assets.py`.
No in-game playtesting was run for this release.
The asset checker verifies every texture's 16×16 dimensions, local model/texture references,
UV and geometry bounds, and the four distinct serving states for each feast.
See [the art notes and previews](docs/art/README.md) for the texture source map and visual review.

**Known upstream limitation.** Lycanites Mobs `0.0.9-alpha` crashes during mod construction on
a **dedicated server** (it loads a client-only class on the server dist). This aborts before our
data loads, so dedicated-server playtesting is blocked until the alpha is patched. The data layer
(recipes, tags, advancements) is schema-validated against Farmer's Delight's own working recipes.

## Building from source

The two required mods are consumed as locally-built deobfuscated jars (not redistributed here).
Build them from the sibling repos first:

```bash
./tools/build-deps.sh        # builds + stages both deobf jars into localdeps/ (Maven layout)
./gradlew build              # compiles + jars Lycanite Delight  -> build/libs/
./gradlew runData            # regenerates data/assets into src/generated/resources
python3 tools/validate_recipe_ids.py   # asserts no recipe references a missing item
python3 tools/validate_assets.py       # verifies 16x16 art, model references, UVs and serving states
```

`build-deps.sh` checks out `LycanitesMobs@1.20.1-dev` and `FarmersDelight@1.20` into throwaway
git worktrees, so your working checkouts are untouched. JDK 17 must be at
`/usr/lib/jvm/java-17-openjdk` (or set `JAVA17`). The required-mod jars and all build output are
`.gitignore`d — this repo carries only source and generated resources.

## Project layout

```
src/main/java/com/lycanitedelight/
  registry/   DeferredRegisters — items, effects, creative tab, elements
  content/    food model — effect families, elemental palate, harmonizer, platter item
  event/      Forge-bus handlers — attunement, butchery drops (kill event), butchery eat bonus
  config/     server + client ForgeConfigSpec
  client/     tooltip rendering
  data/       datagen providers (recipes, tags, damage-type tags, advancements, models, lang)
src/main/resources/    mods.toml, textures
src/generated/resources/   committed datagen output (the shipped datapack)
docs/superpowers/      mechanic specs + implementation plans
tools/                 build-deps.sh, validate_recipe_ids.py
```

**Architecture rule:** `registry`/`content`/`data` packages never import Lycanites or Farmer's
Delight classes directly — foreign symbols are referenced by `ResourceLocation` / data, because
Lycanites 1.20.1 is a fast-moving alpha. (A `bridge/` seam is reserved for any unavoidable
direct API use.)

## Roadmap

`0.3.0` builds out most of the remaining roadmap — feeding & pet/mount feed bridges, diet treats,
kitchen warmth, crop/Spriggan tuning, placeable feast blocks, dungeon pantry loot, a server→client
attunement HUD, Lycanites-typed toxin damage coverage, and a CraftTweaker butchery seam. Several of
those hook a moving Lycanites alpha and are flagged **experimental** (compile/datagen/review-verified
only — the dedicated server is still blocked upstream). See `CHANGELOG.md` for the full list.

Still deferred (see `LycaniteDelight.md` §16):

- JEI / EMI dedicated plugin surfaces (recipes already show via standard recipe types)
- Create / Immersive Engineering processing integration (behind a stable core)
- The dedicated-server pass, blocked upstream by the Lycanites `0.0.9-alpha` client-class crash

## Credits & license

Lycanite Delight is an independent compatibility mod. It is not affiliated with or endorsed by
the authors of Lycanites Mobs or Farmer's Delight; both are required separately and are **not**
redistributed in this repository.

- **Lycanites Mobs** by Lycanite — creatures, meats, and the elemental/event systems this mod cooks with.
- **Farmer's Delight** by vectorwing — the cutting board, cooking pot, and culinary framework.

Original code and assets in this repository © 2026 MythicModder. All rights reserved unless a
`LICENSE` file states otherwise. The current meat textures were supplied by the project owner;
the remaining food art was generated with the built-in image generator using those sprites as
the style reference. See [art provenance](docs/art/README.md) for the exact mappings and prompts.
