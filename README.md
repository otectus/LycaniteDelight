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
  Knife kills also drop **quality-graded** cuts (Prime / Pristine) and creature byproducts.
- **Cooking** — `monster_stock` plus Farmer's-Delight cooking-pot routes for Lycanites' own hero
  foods (Battle Burrito, Seashell Maki, Caecilian Ramen, Blood Chili, Tropical Curry, Moss Pie,
  Pale Soup) and new dishes of our own.
- **Elemental Marinades** — convert a prepared cut into a fire / frost / brine / shade / venom-cured
  cut, both a safe-ification of risky meat and the gateway into a cuisine family.
- **Elemental Attunement** — sustaining a diet from one element family builds a standing
  resistance to that element (Fire⇄Frost also carries an opposite-element vulnerability),
  turning meals into a strategic stance going into a mob event.
- **Event Platters** — feast-tier dishes (Emberguard Roast, Stormwatch Chowder, Nightwatch
  Custard, Plague Doctor's Broth) cooked ahead of an event for its counter-buff.
- **Diet & ecology bridges** — Farmer's Delight crops and meals become valid Lycanites creature
  food through auditable bridge tags, plus per-creature favorite-food tags.

Everything is **datapack-driven where possible** and every behavior is **config-gated**.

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
3. Drop `lycanitesdelight-1.20.1-0.1.0.jar` in alongside them.
4. Launch. Recipes appear in JEI/EMI; server behavior is tunable in `config/lycanitesdelight-server.toml`.

## Status

**This is an early (`0.1.0`) release.** The full content + data layer is built and verified;
runtime behaviors are implemented but, due to an upstream issue, not yet play-tested on a
dedicated server (see below). See [`CHANGELOG.md`](CHANGELOG.md) for the per-version breakdown.

Verified green on every build: `./gradlew build` (compile) + `./gradlew runData` (datagen) +
`python3 tools/validate_recipe_ids.py` (no missing references — 65 data files, 86 item ids).

**Known upstream limitation.** Lycanites Mobs `0.0.9-alpha` crashes during mod construction on
a **dedicated server** (it loads a client-only class on the server dist). This aborts before our
data loads, so dedicated-server playtesting of the runtime behaviors (attunement damage
reduction, butchery loot drops, eat buffs) is blocked until the alpha is patched. The data layer
(recipes, tags, loot tables) is schema-validated against Farmer's Delight's own working recipes
and is unaffected.

## Building from source

The two required mods are consumed as locally-built deobfuscated jars (not redistributed here).
Build them from the sibling repos first:

```bash
./tools/build-deps.sh        # builds + stages both deobf jars into localdeps/ (Maven layout)
./gradlew build              # compiles + jars Lycanite Delight  -> build/libs/
./gradlew runData            # regenerates data/assets into src/generated/resources
python3 tools/validate_recipe_ids.py   # asserts no recipe references a missing item
```

`build-deps.sh` checks out `LycanitesMobs@1.20.1-dev` and `FarmersDelight@1.20` into throwaway
git worktrees, so your working checkouts are untouched. JDK 17 must be at
`/usr/lib/jvm/java-17-openjdk` (or set `JAVA17`). The required-mod jars and all build output are
`.gitignore`d — this repo carries only source and generated resources.

## Project layout

```
src/main/java/com/lycanitedelight/
  registry/   DeferredRegisters — items, effects, creative tab, loot-modifier serializers, elements
  content/    food model — tiers, effect families, elemental palate, harmonizer
  event/      Forge-bus handlers — attunement, butchery eat bonus
  loot/       ButcheryModifier global loot modifier
  config/     server + client ForgeConfigSpec
  client/     tooltip rendering
  data/       datagen providers (recipes, tags, loot modifiers, models, lang)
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

Still deferred (see `LycaniteDelight.md` §16 Phases 2–4 and the specs under `docs/`):

- Creature **feeding bridge** + pet/horse-feed tags (blocked by the alpha server crash)
- **Kitchen warmth**, crop/compost/Spriggan tuning
- Placeable **feast blocks**, dungeon pantry loot, advancements
- JEI/EMI/CraftTweaker dedicated integrations
- Lycanites-typed elemental-damage coverage for Attunement (currently vanilla damage types only)

## Credits & license

Lycanite Delight is an independent compatibility mod. It is not affiliated with or endorsed by
the authors of Lycanites Mobs or Farmer's Delight; both are required separately and are **not**
redistributed in this repository.

- **Lycanites Mobs** by Lycanite — creatures, meats, and the elemental/event systems this mod cooks with.
- **Farmer's Delight** by vectorwing — the cutting board, cooking pot, and culinary framework.

Original code and assets in this repository © 2026 otectus. All rights reserved unless a
`LICENSE` file states otherwise. Item textures are derived recolors/composites of the required
mods' assets for in-development placeholder use.
