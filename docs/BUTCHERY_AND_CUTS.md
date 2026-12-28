# Butchery & Cuts

Every edible meat from **Lycanites Mobs** can be processed into species-matched culinary cuts—either cleanly on a **Farmer's Delight Cutting Board** or directly in the field by landing the finishing melee blow with a **Knife**.

---

## Two Ways to Butcher

### 1. Cutting Board Butchery

Place any raw or cooked Lycanites meat (or hive Veswax, or an elemental charge) on a Farmer's Delight **Cutting Board** and right-click with any knife (`#forge:tools/knives` or any tool with the `farmersdelight:knife_dig` tool action).

![Open tavern kitchen counter arranged with Cutting Board, lit Stove, simmering Cooking Pot, and four feast trays](/screenshots/docs/lycanite-delight/monster-cuisine-kitchen-setup.webp "Turn exotic Lycanites cuts into multi-serving feasts and hearty Farmer's Delight meals.")

#### Raw Meats (12 Recipes)

| Input Item (`lycanitesmobs`) | Primary Output (`lycanitesdelight`) | Bonus Drop |
|---|---|---|
| `raw_maka_meat` | `2×` Raw Maka Ribs | 35% `farmersdelight:minced_beef` |
| `raw_yale_meat` | `2×` Raw Yale Shank | — |
| `raw_bobeko_meat` | `2×` Raw Bobeko Chop | — |
| `raw_arisaur_meat` | `2×` Raw Arisaur Steak | — |
| `raw_jouste_meat` | `2×` Raw Jouste Haunch | — |
| `raw_kathoga_meat` | `2×` Raw Kathoga Loin | — |
| `raw_silex_meat` | `2×` Raw Silex Fillet | — |
| `raw_ika_meat` | `2×` Raw Ika Tentacle | — |
| `raw_krake_meat` | `2×` Raw Krake Steak | — |
| `raw_concapede_meat` | `2×` Raw Concapede Segment | — |
| `raw_aspid_meat` | `2×` Raw Aspid Cutlet | 25% Venom Reduction |
| `raw_chupacabra_meat` | `2×` Raw Chupacabra Flank | — |

#### Cooked Meats (13 Recipes)

Fire-killed Lycanites drops and pre-cooked meats (including **Cephignis**, which only drops cooked meat) also cut cleanly into cooked cuts:

| Input Item (`lycanitesmobs`) | Primary Output (`lycanitesdelight`) | Bonus Drop |
|---|---|---|
| `cooked_maka_meat` | `2×` Cooked Maka Ribs | 35% `farmersdelight:beef_patty` |
| `cooked_yale_meat` | `2×` Cooked Yale Shank | — |
| `cooked_bobeko_meat` | `2×` Cooked Bobeko Chop | — |
| `cooked_arisaur_meat` | `2×` Cooked Arisaur Steak | — |
| `cooked_jouste_meat` | `2×` Cooked Jouste Haunch | — |
| `cooked_kathoga_meat` | `2×` Cooked Kathoga Loin | — |
| `cooked_silex_meat` | `2×` Cooked Silex Fillet | — |
| `cooked_ika_meat` | `2×` Cooked Ika Tentacle | — |
| `cooked_krake_meat` | `2×` Cooked Krake Steak | — |
| `cooked_concapede_meat` | `2×` Cooked Concapede Segment | — |
| `cooked_aspid_meat` | `2×` Cooked Aspid Cutlet | — |
| `cooked_chupacabra_meat` | `2×` Cooked Chupacabra Flank | — |
| `cooked_cephignis_meat` | `2×` Cooked Cephignis Fillet | — |

#### Non-Meat Cutting Recipes (2 Recipes)

| Input | Primary Output | Bonus Drop |
|---|---|---|
| `lycanitesmobs:veswax` | `2×` Veshoney Glaze | — |
| `#lycanitesdelight:ingredients/elemental_charges` | `1×` Elemental Spice | 50% `+1×` Elemental Spice |

---

### 2. Field Dressing (Direct Knife Kills)

When a real player (not a `FakePlayer`) finishes off a butcherable creature with a **direct melee hit** holding a knife in their main hand (`#forge:tools/knives` or `knife_dig`), field-dressing triggers if `enableButcheryLoot` is `true` and the `doMobLoot` game rule is `true`.

- **Direct melee only:** Arrow kills, magic, or pet kills while holding a knife do **not** trigger field-dressing.
- **Primary drop is guaranteed:** You always receive `1×` of the creature's primary drop.
- **Extra cut / byproduct chance:** Scaled by `knifeLootMultiplier` (default `1.0`) and Looting level:
  `chance = min(1.0, baseChance * knifeLootMultiplier + 0.05 * lootingLevel)`
  When an **extra cut** procs, it inherits the same quality grade as the primary cut.

| Creature ID (`lycanitesmobs:*`) | Guaranteed Primary Drop | Secondary Roll (Base Chance) |
|---|---|---|
| `maka`, `makaalpha` | Raw Maka Ribs (quality-graded) | — |
| `yale` | Raw Yale Shank (quality-graded) | — |
| `bobeko` | Raw Bobeko Chop (quality-graded) | — |
| `arisaur` | Raw Arisaur Steak (quality-graded) | — |
| `jouste`, `joustealpha` | Raw Jouste Haunch (quality-graded) | — |
| `kathoga` | Raw Kathoga Loin (quality-graded) | — |
| `silex` | Raw Silex Fillet (quality-graded) | 20% extra Raw Silex Fillet |
| `ika` | Raw Ika Tentacle (quality-graded) | 20% extra Raw Ika Tentacle |
| `krake` | Raw Krake Steak (quality-graded) | 15% extra Raw Krake Steak |
| `concapede`, `concapedesegment` | Raw Concapede Segment (quality-graded) | — |
| `aspid` | Raw Aspid Cutlet (quality-graded) | 25% Venom Reduction (inedible, ungraded) |
| `chupacabra` | Raw Chupacabra Flank (quality-graded) | — |
| `cephignis` | Cooked Cephignis Fillet (quality-graded) | 20% extra Cooked Cephignis Fillet |
| `vespid`, `vespidqueen` | Veshoney Glaze (inedible, ungraded) | 35% extra Veshoney Glaze |

> **Compatibility with drop handlers:** Rolled drops are injected into `LivingDropsEvent` at `HIGH` priority so other drop-modifying mods (such as Lycanites Butchery or Immersive Tanning) can interact with them normally, and cancelled events suppress them cleanly. On Lycanites `0.0.9-alpha` builds that do not fire `LivingDropsEvent`, drops fall back to spawning at the creature's death position at the end of the server tick.

---

## Quality Grading (`ld_quality`) & Well Fed

Edible cuts dropped by **direct knife kills** can carry an `ld_quality` NBT grade (non-edible drops like `Veshoney Glaze` are never stamped):

| Quality Tier | Tooltip Label | Base Requirement | Eat Bonus (`Well Fed`) |
|---|---|---|---|
| **Standard** (`0`) | *(none)* | Wood, Stone, Gold, Flint, or non-tiered knives (harvest level `< 2`) without a bonus upgrade roll | None |
| **Prime** (`1`) | `Prime cut` (Gold) | Iron-tier knife (harvest level `2`) or bonus upgrade roll from Standard | **Well Fed I** for `30s` (`600` ticks) |
| **Pristine** (`2`) | `Pristine cut` (Gold) | Diamond-tier or higher knife (harvest level `>= 3`), or bonus upgrade roll from Prime | **Well Fed II** for `60s` (`1200` ticks) |

- **Bonus quality upgrade roll:** If a knife roll starts below Pristine, there is a `15% + 10% × Looting` chance (`15%` even with Looting `0`, respecting both the Looting enchantment and Forge looting modifiers) to upgrade the cut by one grade (up to Pristine).
- **Modded knife tiers:** Uses Forge's `TierSortingRegistry` to check tier rank relative to Iron and Diamond, falling back to `tier.getLevel()` for unregistered tiers (such as Farmer's Delight's Flint Knife).
- **What `Well Fed` does:** Every `5` seconds (`100` ticks), **Well Fed** restores `1` hunger point (half shank) with a `0.1 × (amplifier + 1)` saturation modifier (`0.2` actual saturation points at level I, `0.4` at level II).

> **Note:** Quality grades are only stamped by field-dressing kills, not Cutting Board recipes. Cooking a quality-graded raw cut in a furnace/smoker/campfire produces a fresh ungraded cooked cut, so save field-dressed `Cooked Cephignis Fillet` or eat graded cuts directly for the `Well Fed` bonus (or cook raw cuts to remove food-safety hazards).

---

## Prepared Cut Reference & Cooking Times

![Countertop showcase of seared Lycanite Delight cooked cuts ready to serve or simmer](/screenshots/docs/lycanite-delight/lycanite-cooked-cuts-counter-scene.webp "All cooked Lycanites cuts arranged on a kitchen counter after searing.")

All 12 raw cuts can be cooked into their matching `Cooked` variants in a **Furnace** (`200` ticks / `10s`), **Smoker** (`100` ticks / `5s`), or **Campfire** (`600` ticks / `30s`), awarding `0.35 XP`.

| Raw Cut ID | Raw Nutrition / Sat | Raw Hazard | Cooked Cut ID | Cooked Nutrition / Sat |
|---|---|---|---|---|
| `maka_ribs` | 2 / `0.3` | 30% Hunger I (`10s`) | `cooked_maka_ribs` | 8 / `0.8` |
| `yale_shank` | 2 / `0.3` | 30% Hunger I (`10s`) | `cooked_yale_shank` | 6 / `0.8` |
| `bobeko_chop` | 2 / `0.3` | 30% Hunger I (`10s`) | `cooked_bobeko_chop` | 8 / `0.8` |
| `arisaur_steak` | 3 / `0.3` | 30% Hunger I (`10s`) | `cooked_arisaur_steak` | 8 / `0.8` |
| `jouste_haunch` | 2 / `0.3` | 30% Hunger I (`10s`) | `cooked_jouste_haunch` | 6 / `0.6` |
| `silex_fillet` | 2 / `0.3` | None (safe raw) | `cooked_silex_fillet` | 6 / `0.8` |
| `ika_tentacle` | 2 / `0.3` | 30% Hunger I (`10s`) | `cooked_ika_tentacle` | 6 / `0.6` |
| `krake_steak` | 3 / `0.3` | 30% Hunger I (`10s`) | `cooked_krake_steak` | 8 / `0.8` |
| `concapede_segment` | 2 / `0.2` | 30% Hunger I (`10s`) | `cooked_concapede_segment` | 5 / `0.6` |
| `aspid_cutlet` | 2 / `0.3` | 50% Poison I (`5s`) | `cooked_aspid_cutlet` | 6 / `0.6` |
| `chupacabra_flank` | 2 / `0.3` | 50% Darkness I (`5s`) | `cooked_chupacabra_flank` | 7 / `0.8` |
| `kathoga_loin` | 2 / `0.3` | 50% Wither I (`5s`) | `cooked_kathoga_loin` | 8 / `0.8` |
| *(cooked-only)* | — | — | `cooked_cephignis_fillet` | 7 / `0.8` |

Every raw cut, cooked cut, and marinated cut counts as `#lycanitesdelight:foods/prepared_monster_meat` for Cooking Pot recipes and carries `.meat()` properties.
