# Changelog

All notable changes to **Lycanite Delight** are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.4.1] - 2026-12-04

Compatibility, progression, and gameplay correctness release (including Lycanites Butchery support).
Build, data generation, recipe/tag/entity/loot validation, asset validation, and Python unit tests passed; no in-game playtesting was run.

### Added

- Dedicated cut pairs for **Chupacabra** (`chupacabra_flank` / `cooked_chupacabra_flank`) and **Kathoga** (`kathoga_loin` / `cooked_kathoga_loin`), plus **`cooked_cephignis_fillet`** for cooked-only Cephignis meat, with five new 16×16 RGBA textures and updated art previews (42 textures total).
- Thirteen cutting-board recipes for **all cooked Lycanites meats** (`cooked_*_meat` → `2× cooked_<cut>`, plus a 35% `beef_patty` byproduct on `cooked_maka_meat`).
- Survival sources for **`elemental_spice`**: shapeless crafting from `#ingredients/fire_essences` + `#ingredients/frost_essences` + sugar (yields 4), cutting `#ingredients/elemental_charges` on the cutting board, and ruined portal chest loot (`pantry_portal_spice`).
- Recipe-book unlock advancements for all **28 Cooking Pot** recipes and **`crafting/elemental_spice`**, plus `has_the_recipe` fallback criteria on all cut-cooking unlocks.
- Diet labels (`Creature diet: ...`) and localized HUD element labels in tooltips and the attunement overlay, plus missing `.flavor` and `.buff` tooltips for all four Feast blocks.

### Changed

- Knife-kill butchery loot is still decided and rolled on death, and is now handed over through `LivingDropsEvent` at `HIGH` priority so drop-handling mods (Lycanites Butchery, Immersive Tanning, loot collectors) see it normally; higher-priority cancelled events discard pending drops cleanly, `ServerStoppedEvent` clears pending state, and builds that never fire `LivingDropsEvent` (`0.0.9-alpha`) fall back to end-of-tick spawning.
- Butchery drops now cover `makaalpha`, `joustealpha`, `concapedesegment`, `chupacabra`, `kathoga`, `cephignis`, and `vespidqueen`, yield `veshoney_glaze` directly on vespids, accept `knife_dig` tool actions, and only stamp `ld_quality` onto edible items.
- Raw cuts now carry `.meat()` and mild food-safety hazards so cooking and elemental marinades retain their intended progression role.
- `LDFeedingHandler` now supports owned pets/mounts, farmable livestock (preserving native breeding while returning containers and applying favorite bonuses), and vespids without blocking Shift-click Pet GUIs or healthy mounts, and returns bowls on vanilla/Lycanites bowl meals.
- `dog_food_users` and `horse_feed_users` entity-type tags now contain verified tameable/mountable Lycanites creatures; `foods/*`, `diets/*`, `cuisine/*`, and `farmersdelight:meals` tags reflect true monster taxonomy.

### Fixed

- **Chupacabra / Kathoga cutting transmutation & hero-food recycle exploits:** `raw_chupacabra_meat` and `raw_kathoga_meat` no longer cut into `aspid_cutlet` and `arisaur_steak`, and all 7 hero-food cooking recipes require their canonical creature meats so Lycanites' 1-item uncrafting recipes cannot transmute meats.
- **Treat recipes:** Beast/Reptile/Aquatic/Insect treats accept prepared LD cuts alongside whole meats, while Dragon/Demon treats preserve their vanilla Emerald/Nether Wart costs.
- **Rich Soil Spriggan reduction (`LDCropHandler`):** switched from `FinalizeSpawn` (bypassed by `crop.json`) to `EntityJoinLevelEvent` and added `farmersdelight:rich_soil_farmland` detection.
- **Feast blocks:** fixed free bowl minting (returns 1 bowl only on the last serving, matching the new `minecraft:bowl` recipe container), prevented eating at full hunger, added `canSurvive`/`updateShape` support checks, stacked feast items to 1, enforced `enableFeastBlocks` on placement, and wired feasts into Elemental Attunement and Kitchen Warmth.
- **Platter harmonizer, kitchens & tooltips:** `PlatterBuffs` checks active effects so milk/death no longer leave phantom family locks; `LDKitchenHandler` detects FD cabinets, baskets, Forge chests/barrels, and heat sources and extends Nourishment; `LDTooltipHandler` shows Elemental Palate lines on cross-mod foods and suppresses `ld_quality <= 0`; `PalateClientState` no longer references client-only Forge events for dedicated-server safety; `LDAttunementOverlay` hides `0`-rounded decaying elements; `LDAttunementHandler` syncs only on change/login/respawn/dimension change.
- **Advancements & metadata:** `dungeon_pantry` uses a dedicated `lycanitesdelight:pantry_loot_found` trigger, `feast_before_fury` requires placing a feast block, `MythicModder` repository URLs are restored in `mods.toml`/docs/changelog, and `.gitattributes` standardizes LF/CRLF line endings.

## [0.4.0] - 2026-09-08

Food art and feast refresh, cooked prepared cuts, and gameplay correctness fixes.
Build, data generation, recipe validation, and asset validation passed; no in-game playtesting was run.

### Added

- Ten cooked prepared cuts with furnace, smoker, and campfire recipes and recipe-book unlocks.
- Four detailed feast models with four visible serving states and matching collision/hit shapes.
- Asset validation, reproducible texture/model previews, and texture provenance and generation prompts.

### Changed

- Used all 20 supplied 16×16 textures unchanged for the ten raw and cooked cut pairs.
- Generated 17 coordinated replacements for the remaining food artwork: 13 item sprites and four
  feast atlases. All 37 food textures are 16×16.
- Prepared-meat and seafood recipes accept the corresponding cooked cuts; diet/cuisine tags include them.
- Pinned build plugins to fixed versions for reproducible dependency resolution.

### Fixed

- Breaking and replacing a partly eaten feast no longer restores all of its servings.
- Monster stock and bowl dishes return their bowls when eaten or used as ingredients; stock requires a bowl.
- Pet feeding checks Lycanites ownership, diets, eligibility, and independent feature toggles, returns
  containers, and uses local eligibility tags so Farmer's Delight cannot bypass these checks.
- Unlit stoves no longer count as kitchen heat; kitchen caches reset across dimensions and logout.
- Attunement HUD data clears on disconnect and respects the feature toggle.
- Knife butchery respects `doMobLoot`; CraftTweaker undo restores the previous toggle state.
- The declared Lycanites version range accepts the pinned alpha release.
- Recipe-ID validation checks item tags on Windows and string results in furnace-style recipes.
- Removed the extra bucket requirement when extracting venom-cured cuts from the cooking pot.
- Java compilation, resource filtering, and mod metadata consistently use UTF-8 on Windows.

## [0.3.0] - 2026-07-12

Roadmap build-out: the remaining deferred/planned systems land as a feature release. Item and
registry ids from earlier versions are unchanged, so existing worlds are safe. Several features hook
a moving Lycanites alpha and cannot be runtime-verified here (no client; the dedicated server is
blocked upstream), so they are compile- + datagen- + review-verified and flagged **EXPERIMENTAL** in
their config comments.

### Added

- **Placeable feast blocks** (§6.3): Dragonfire Banquet, Abyssal Seafood Platter, Shadow Supper, and
  Lushstone Garden Pie — 4-serving blocks cooked in the pot. Each serving feeds the diner and grants
  a themed counter-buff through the shared platter cooldown/harmonizer, returns a bowl, and the block
  joins `farmersdelight:feasts`. New "Feast Before Fury" advancement.
- **Diet-themed treats** (§5.5): cooking-pot routes that craft the existing Lycanites treat items
  (`treat_beast`/`_reptile`/`_aquatic`/`_insect`/`_plant`/`_dragon`/`_demon`) from Farmer's Delight
  ingredients, without lowering the vanilla treat cost.
- **Pet / mount feed bridge** (§9.2): loyal Lycanites pets join `farmersdelight:dog_food_users` and
  rideable mounts join `horse_feed_users`, so FD dog food / horse feed can heal them. Membership is a
  datapack-overridable best guess against the alpha.
- **Feeding bridge** (§9.1, EXPERIMENTAL): right-clicking a Lycanites creature with a diet-matching
  meal heals and soothes it — never tames or shortcuts breeding, and Lycanites' own taming treats are
  left untouched. Gated by `enablePetFoodBridge` / `enableHorseFeedBridge`.
- **Kitchen warmth** (§9.3, EXPERIMENTAL): a meal finished beside a full kitchen (FD cooking pot +
  heat source + cutting board + storage) grants a short extra helping of nourishment; the scan is
  cached per position. Gated by `enableKitchenWarmth`.
- **Crop / Spriggan tuning** (§9.4, EXPERIMENTAL): Lycanites Spriggan nuisance spawns on Farmer's
  Delight Rich Soil are thinned by `richSoilSprigganChanceMultiplier`. Gated by
  `enableCropSpawnerCompatibility`.
- **Dungeon pantry loot** (§8.2, EXPERIMENTAL): themed food injected into vanilla
  dungeon-family chests (Lycanites ships no dungeon loot tables yet — datapacks can retarget onto its
  tables once they exist). New "Dungeon Pantry" advancement. Gated by `enableDungeonFoodLoot`.
- **Attunement HUD** (§4): an optional overlay lists palate and tier per element, driven by a new
  server → client palate-sync packet. Client config `enableAttunementHud` / `attunementHudAnchor`.
- **CraftTweaker integration** (§11.2): `mods.lycanitesdelight.Butchery.disable/enable/isDisabled`
  toggles knife-butchery loot per creature (soft dependency; recipe and tag edits use CraftTweaker's
  own native managers).

### Changed

- Toxin (poison) attunement now also resists Lycanites' own `acid`/`ooze` damage via a new
  `is_toxin` damage tag, in addition to shrugging off the poison effect — the "Lycanites-typed
  elemental-damage coverage" seam. Coverage stays fully datapack-retargetable.
- Event-platter buff application is refactored into a shared `PlatterBuffs` helper reused by feast
  blocks, so items and feasts share one cooldown/harmonizer gate.

Deferred / planned (see `LycaniteDelight.md` §16):

- JEI / EMI dedicated plugin surfaces (recipes already show via standard recipe types).
- Create / Immersive Engineering processing integration (deferred behind a stable core, §11.4).
- The dedicated-server pass, still blocked upstream by the Lycanites `0.0.9-alpha` client-class crash.

## [0.2.1] - 2026-07-12

Post-0.2.0 correctness pass: fixes surfaced by a high-effort code review of the 0.2.0 diff, plus
backward-compatible migration for worlds upgraded from 0.1.x. Item and registry ids are unchanged,
so existing worlds are safe.

### Fixed

- Event-platter buff cooldown and the effect-harmonizer budget now persist across death. They were
  written to the root persistent-data tag, which Forge does not copy across a respawn clone, so a
  player could die and immediately re-eat a platter to bypass the shared cooldown. They now live on
  the `PlayerPersisted` sub-tag that survives cloning.
- Butchery quality grading no longer mis-grades knives whose tier is not registered in
  `TierSortingRegistry` (e.g. Farmer's Delight's flint knife), which were graded as diamond-tier
  "pristine". Grading now falls back to the tool's harvest level for unregistered tiers, restoring
  the intended progression.
- Pre-0.2.0 elemental attunement is preserved on upgrade. Palate NBT moved to the `PlayerPersisted`
  sub-tag in 0.2.0, orphaning any palate stored by 0.1.x; the accessor now migrates a root-stored
  palate to the new location once, on first read.
- `enableEventPlatters` moved from the `world` config section to `balance` in 0.2.0; the old path is
  now still honored, so `world.enableEventPlatters=false` set under 0.1.x keeps platters disabled
  after upgrade instead of silently re-enabling. `balance.enableEventPlatters` remains canonical.

### Changed

- Attunement decay default is `0.1`/s (down from `1.0` in 0.1.x). **Worlds upgraded from 0.1.x keep
  the stored `1.0`** — Forge preserves existing config values — which decays a palate ~10× too fast;
  regenerate `lycanitesdelight-server.toml` or set `attunementDecayPerSecond=0.1` to adopt the new
  pacing.
- The single `showButcheryTooltips` master toggle no longer hides all LD tooltip lines; tooltip
  visibility is now per-line (`showFlavorTooltips`, `showDietTooltips`, `showCreatureFoodHints`,
  `showEventFoodHints`, `showButcheryTooltips`). Disable the individual toggles to silence each.

Deferred / planned (see `LycaniteDelight.md` §16 and `docs/superpowers/`):

- Creature feeding bridge and pet/horse-feed entity tags (blocked by the upstream Lycanites alpha
  dedicated-server crash).
- Kitchen warmth, crop/compost/Spriggan tuning.
- Placeable feast blocks, dungeon pantry loot.
- JEI/EMI/CraftTweaker dedicated integrations.
- Lycanites-typed elemental-damage coverage for Elemental Attunement (currently vanilla damage
  types only; the `lycanitesdelight:is_shadow` / `is_swarm` damage-type tags are the seam).
- Attunement HUD / client sync (attunement is currently server-side with tooltip discoverability).

## [0.2.0] - 2026-07-07

Correctness and loop-closing release: every mechanic the mod advertises now actually runs.
Targets unchanged (MC 1.20.1 / Forge 47.2.20 / Java 17, Lycanites Mobs `0.0.9-alpha`,
Farmer's Delight `1.3.2`). All item and registry ids are unchanged — existing worlds are safe.

### Fixed

- **Butchery never fired.** Lycanites `0.0.9-alpha` rolls creature drops through its own JSON
  drop system and never queries vanilla loot tables, so the global-loot-modifier approach could
  never trigger. Butchery is reimplemented on `LivingDeathEvent` (which Lycanites does fire):
  a direct player kill with a knife (`forge:tools/knives`) drops a quality-graded cut
  (same `ld_quality` NBT) plus the per-species byproduct.
- **`lycanitesmobs` dependency range rejected the pinned version** — `[0.0.9,)` excludes
  `0.0.9-alpha` under maven pre-release ordering; now `[0.0.9-alpha,)`.
- **Veshoney Glaze was unobtainable in survival**, which made the Seashell Maki recipe
  uncraftable. It can now be cut from Veswax (2 per block) or butchered from Vespids (35%).
- **Elemental palate reset on death** — it now lives under the `PlayerPersisted` NBT sub-tag
  and survives respawn and end-portal travel.
- **Disabling `showButcheryTooltips` hid every tooltip** (flavor and palate lines included).
  Each tooltip block now has its own toggle; flavor lines get a new `showFlavorTooltips`.
- Butchery byproduct chance is clamped at 100% (`knifeLootMultiplier` could previously push it
  past guaranteed); the multiplier documentedly affects byproducts only.
- Inedible ingredients (Veshoney Glaze, Venom Reduction) no longer sit in cuisine tags
  advertising palate they can never build.
- `attunementThresholdT2` below `T1` no longer produces inconsistent tiers (clamped, warned).
- `tools/validate_recipe_ids.py` knew zero cross-mod ids without the `.ld-depbuild` source
  checkouts; it now falls back to reading item models from the pinned `localdeps/` jars.

### Added

- **All seven elements now have an attunement payoff** (previously only Fire/Frost):
  Water resists drowning; Shadow resists withering (`lycanitesdelight:is_shadow` damage-type
  tag: wither + wither skull); Swarm resists stings (`is_swarm`: sting); Toxin shrugs off the
  poison effect (T2 always, T1 half the time); Verdant pulses slow regeneration while hurt.
  Both new damage-type tags are datapack-overridable. Palate tooltips now name each payoff.
- **Event platters grant their counter-buffs**: Emberguard Roast → Fire Resistance 4:00,
  Stormwatch Chowder → Water Breathing 4:00, Nightwatch Custard → Night Vision 4:00,
  Plague Doctor's Broth → cleanses poison/wither + Regeneration 0:15. Buffs honor
  `enableEventPlatters`, a shared `bossFoodCooldownSeconds` re-buff cooldown, and the
  `foodEffectStackingMode` harmonizer; nutrition always applies. Eating returns the bowl.
- **`well_fed` does something**: a gentle hunger trickle (1 point / 5s, scaling with level).
  Eating a Prime cut grants 30s, a Pristine cut 60s at level II (replaces the old invisible
  1-tick Saturation blip).
- **Four advancements**: Field Dressing, Stockmaker, Elemental Palate, Set the Table.
- **Diet bridge covers all ten Lycanites diets** — adds `geovore_fd` (amethyst, quartz) and
  `insectivore_fd` (concapede segment) — plus the spec'd `favorites/vespid` tag.
- Vespid butchery entry (insect-family cut + Veshoney Glaze byproduct).
- Tooltip hints for platter buffs (`showEventFoodHints`) and creature favorite foods on any
  mod's items (`showCreatureFoodHints`) — both options previously did nothing.
- Butchery quality jitter now scales with Looting (15% + 10% per level).

### Changed

- Attunement pacing matches the design spec: decay defaults to `0.1`/s (a full palate fades
  over ~20 minutes instead of 2), and gain scales with the meal's nutrition —
  `attunementGainPerNutrition` (default 4.0) replaces the flat `attunementPerMeal`.
- Cutting recipes accept knives by `farmersdelight:tool_action` (knife_dig) **or** the
  `forge:tools/knives` tag — the same OR shape Farmer's Delight's own recipes use, so
  tool-action-only modded knives now work.
- Butchery knife-tier grading uses `TierSortingRegistry` (correctly slots modded knife tiers)
  instead of the deprecated harvest-level int.
- `enableEventPlatters` moved from the `world` config group into `balance`.

### Removed

- The ten `butchery_*` global loot modifiers and their serializer (never functional — see
  Fixed; superseded by the kill-event handler). Removal is world-safe.
- Nine server config options that were read by no code and silently did nothing
  (`enableDietTagBridge`, `enableTreatRecipes`, `enablePetFoodBridge`, `enableHorseFeedBridge`,
  `enableKitchenWarmth`, `enableCropSpawnerCompatibility`, `richSoilSprigganChanceMultiplier`,
  `stovesTriggerFireSpawners`, `enableDungeonFoodLoot`). They return with their features.
  Note the diet-tag bridge is static tag data — retune it via datapack, not config.
- The unused `FoodTier` enum.

## [0.1.0] - 2026-06-16

First release. Targets Minecraft 1.20.1 / Forge 47.2.20 / Java 17, against Lycanites Mobs
`0.0.9-alpha` (1.20.1 branch) and Farmer's Delight `1.3.2`.

### Added — data-first compatibility pack

- **Items (14):** 10 prepared cuts (`maka_ribs`, `yale_shank`, `bobeko_chop`, `arisaur_steak`,
  `jouste_haunch`, `silex_fillet`, `ika_tentacle`, `krake_steak`, `concapede_segment`,
  `aspid_cutlet`) plus base ingredients `monster_stock`, `venom_reduction`, `veshoney_glaze`,
  `elemental_spice`.
- **`well_fed` mob effect**, creative tab, and full server + client configuration.
- **12 cutting-board recipes** — every Lycanites raw meat → prepared cut, knife-gated.
- **8 cooking-pot recipes** — `monster_stock` and Farmer's Delight routes for the seven Lycanites
  hero foods (Battle Burrito, Seashell Maki, Caecilian Ramen, Blood Chili, Tropical Curry, Moss
  Pie, Pale Soup).
- **Bridge tags** — 8 diet + 6 food-category tags populated with Farmer's Delight foods and
  Lycanites meats, wired into `lycanitesmobs:diet_*` non-invasively so Farmer's Delight foods
  count as real creature food.
- Client tooltip handler rendering dark-culinary flavor lore (config-gated).
- Per-item textures, mixing and matching Lycanites Mobs and Farmer's Delight source art.

### Added — loop-closing mechanics

- **Elemental Marinades** — 5 marinated cuts (`fire`, `frost`, `water`, `shadow`, `venom_cured`)
  via cooking pot; each safe-ifies risky meat and is the gateway into a cuisine family.
- **Elemental Attunement** — server-side per-player "palate" stored in NBT; eating a cuisine
  family builds a standing resistance to that element, with Fire⇄Frost opposite-element
  vulnerability at the higher tier. Fully config-gated (`attunement` block: thresholds, decay,
  per-meal gain, vulnerability toggle).
- **Butchery Depth** — codec-based `ButcheryModifier` global loot modifier (one per creature),
  knife-gated, dropping a **quality-graded** cut (`ld_quality` NBT) plus creature byproducts;
  quality tooltip and a saturation eat-bonus by grade.
- **Event Platters** — 4 feast-tier dishes (Emberguard Roast, Stormwatch Chowder, Nightwatch
  Custard, Plague Doctor's Broth) with cooking-pot recipes.
- **Cuisine / favorites / quality bridge tags** for attunement, per-creature preferences, and
  pack-author quality gating.
- **Effect-harmonizer seam** honoring the `foodEffectStackingMode` config so meals can't stack
  into a complete boss kit.
- 9 additional item textures (5 marinades + 4 platters).

### Known issues

- **Dedicated-server boot is blocked upstream:** Lycanites Mobs `0.0.9-alpha` loads a client-only
  class during mod construction on the server dist and crashes before this mod's data loads.
  Runtime behaviors (attunement damage reduction, butchery loot drops, eat buffs) are therefore
  not yet server-playtested. Recipe/tag/loot data is schema-validated and unaffected.
- Lycanites loot-table paths used by the butchery loot modifiers are a best guess against the
  alpha; a mismatch is non-fatal (the modifier simply does not fire for that creature).

[0.4.1]: https://github.com/MythicModder/LycaniteDelight/compare/v0.4.0...main
[0.4.0]: https://github.com/MythicModder/LycaniteDelight/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/MythicModder/LycaniteDelight/compare/v0.2.1...v0.3.0
[0.2.1]: https://github.com/MythicModder/LycaniteDelight/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/MythicModder/LycaniteDelight/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/MythicModder/LycaniteDelight/releases/tag/v0.1.0
