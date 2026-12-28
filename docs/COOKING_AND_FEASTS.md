# Cooking, Marinades, Hero Dishes & Feasts

Once you have carved cuts from Lycanites creatures, the Farmer's Delight **Cooking Pot** turns them into base stocks, elemental marinades, Lycanites hero foods, creature treats, Event Platters, and placeable 3D Feasts.

---

## Base Culinary Ingredients

| Item | ID | Stack | Food Stats | How to Obtain |
|---|---|---|---|---|
| **Monster Stock** | `lycanitesdelight:monster_stock` | 16 | Nutrition `4`, Sat `0.4` (returns Bowl) | **Cooking Pot** (`200`t, `1.0 XP`, `misc` tab, container `minecraft:bowl`): `#prepared_monster_meat` + `minecraft:bone` + `farmersdelight:onion` → **`2×` Monster Stock**. Also found in Simple Dungeon chests (`50%` chance, `1–2×`). |
| **Elemental Spice** | `lycanitesdelight:elemental_spice` | 64 | Inedible | **Shapeless Crafting**: `#ingredients/fire_essences` + `#ingredients/frost_essences` + `minecraft:sugar` → **`4×` Elemental Spice**.<br>**Cutting Board**: `#ingredients/elemental_charges` → `1×` (+`50%` chance for `+1×`).<br>**Loot**: Ruined Portal chests (`40%`, `1–3×`). |
| **Venom Reduction** | `lycanitesdelight:venom_reduction` | 64 | Inedible | **Cutting Board** (`raw_aspid_meat`, `25%` chance) or **Knife Kill** on `aspid` (`25%` base chance). Must be cured in a Cooking Pot before eating. |
| **Veshoney Glaze** | `lycanitesdelight:veshoney_glaze` | 64 | Inedible | **Cutting Board**: `lycanitesmobs:veswax` → `2×` Veshoney Glaze.<br>**Knife Kill** on `vespid` or `vespidqueen`: `1×` guaranteed (+`35%` base extra chance). |

### Elemental Spice Crafting & Tag Ingredients

```text
+-------------------+-------------------+-------------------+
|  Fire Essence     |  Frost Essence    |  Sugar            |
|  (#fire_essences) | (#frost_essences) |  (minecraft:sugar)|  ==>  4x Elemental Spice
+-------------------+-------------------+-------------------+
  (Shapeless — works in any 2x2 or 3x3 crafting grid)
```

- **`#lycanitesdelight:ingredients/fire_essences`:** `minecraft:blaze_powder`, `minecraft:magma_cream`, `lycanitesmobs:embercharge`, `scorchfireballcharge`, `magmacharge`, `hellfireballcharge`, `primeembercharge`.
- **`#lycanitesdelight:ingredients/frost_essences`:** `minecraft:amethyst_shard`, `minecraft:packed_ice`, `minecraft:blue_ice`, `lycanitesmobs:frostyfur`, `icefireballcharge`, `frostboltcharge`, `blizzardcharge`, `tundracharge`, `frostwebcharge`.
- **`#lycanitesdelight:ingredients/elemental_charges` (Cutting Board):** All fire/frost charges listed above plus `aquapulsecharge`, `waterjetcharge`, `chaosorbcharge`, `spectralboltcharge`, `poisonraycharge`, `acidglobcharge`, `faeboltcharge`, `whirlwindcharge`, and `arcanelaserstormcharge`.

> **Container return:** Eating `Monster Stock` or using it inside any crafting or Cooking Pot recipe automatically returns its `minecraft:bowl`.

---

## Elemental Marinades

![Inventory overview of Monster Stock, Elemental Spice, Venom Reduction, Veshoney Glaze, and all five elemental marinades](/screenshots/docs/lycanite-delight/lycanite-marinades-ingredients-inv.webp "Base culinary reagents and the five elemental marinated cuts.")

Marinades are cooked in the **Cooking Pot** (`200` ticks / `10s`, `0.5 XP`, `misc` tab, no container). Every marinade is safe to eat (`Nutrition 6`, `Saturation 0.6`, meat), counts as `#lycanitesdelight:foods/prepared_monster_meat`, and builds attunement for its matching element.

| Result Item | ID | Ingredients | Cuisine Attuned |
|---|---|---|---|
| **Fire-Marinated Cut** | `fire_marinated_cut` | `#prepared_monster_meat` + `minecraft:blaze_powder` + `elemental_spice` | **Fire** |
| **Frost-Marinated Cut** | `frost_marinated_cut` | `#prepared_monster_meat` + `minecraft:snowball` + `elemental_spice` | **Frost** |
| **Brine-Marinated Cut** | `water_marinated_cut` | `#prepared_monster_meat` + `minecraft:kelp` + `monster_stock` | **Tide** (`water`) |
| **Shade-Marinated Cut** | `shadow_marinated_cut` | `#prepared_monster_meat` + `minecraft:glow_berries` + `monster_stock` | **Shade** (`shadow`) |
| **Venom-Cured Cut** | `venom_cured_cut` | `venom_reduction` + `minecraft:milk_bucket` + `monster_stock` | **Toxin** (`poison`) |

> `Venom-Cured Cut` requires no container item in the Cooking Pot container slot; its ingredients (`minecraft:milk_bucket` and `lycanitesdelight:monster_stock`) carry `minecraft:bucket` and `minecraft:bowl` crafting remainders.

---

## Lycanites Hero Dishes (Cooking Pot Routes)

![Farmer's Delight Cooking Pot GUI brewing a Lycanite Delight monster cuisine dish with bowl container](/screenshots/docs/lycanite-delight/lycanite-cooking-pot-gui.webp "Cooking Pot setup showing ingredients and the bottom bowl container slot.")

Lycanite Delight provides dedicated **Cooking Pot** recipes (`200` ticks, `1.0 XP`, `meals` tab) for Lycanites Mobs' signature dishes. Every dish requires meat from its **canonical creature** (accepting either the Lycanite Delight raw/cooked cut or the Lycanites Mobs raw/cooked whole meat) so Lycanites' 1-item uncrafting recipes cannot transmute one creature's meat into another.

All 7 hero dishes are included in `#farmersdelight:meals`.

| Hero Dish (`lycanitesmobs:*`) | Container | Ingredients | Native Lycanites Effects / Identity |
|---|---|---|---|
| **Battle Burrito** (`battle_burrito`) | — | Kathoga meat/loin + `#prepared_monster_meat` + `farmersdelight:tomato` + `farmersdelight:onion` + `farmersdelight:wheat_dough` + `elemental_spice` | Fusion meal granting Strength, Resistance, Absorption, Health Boost, and healing. |
| **Seashell Maki** (`seashell_maki`) | — | `farmersdelight:rice` + `minecraft:kelp` + Ika meat/tentacle + `veshoney_glaze` | Seafood roll that boosts swimming speed. |
| **Caecilian Ramen** (`caecilian_ramen`) | `minecraft:bowl` | `farmersdelight:raw_pasta` + `monster_stock` + Krake meat/steak + `minecraft:egg` | Savory vibrating ramen bowl. |
| **Blood Chili** (`blood_chili`) | `minecraft:bowl` | `farmersdelight:tomato_sauce` + `farmersdelight:onion` + `monster_stock` + Chupacabra meat/flank | Grants leeching (lifesteal on melee attacks). |
| **Tropical Curry** (`tropical_curry`) | `minecraft:bowl` | `farmersdelight:rice` + `minecraft:sweet_berries` + Concapede meat/segment + `elemental_spice` | Exotic spiced curry with bouncy effects. |
| **Moss Pie** (`moss_pie`) | — | `farmersdelight:pie_crust` + Aspid meat/cutlet + `minecraft:brown_mushroom` + `minecraft:red_mushroom` | Rich meaty pie granting Regeneration. |
| **Pale Soup** (`pale_soup`) | `minecraft:bowl` | `monster_stock` + Bobeko meat/chop + (`minecraft:milk_bucket` or `farmersdelight:milk_bottle`) + `farmersdelight:onion` | Milky soup that bolsters Resistance. |

---

## Diet-Themed Creature Treats

Seven Cooking Pot recipes (`200` ticks, `0.5 XP`, `misc` tab, yields **`2×` treats**) let you brew standard Lycanites Mobs taming treats using `Monster Stock`, Farmer's Delight crops, and taxonomic meat tags (which accept both whole Lycanites meats and prepared Lycanite Delight cuts, raw or cooked). Dragon and Demon Treats preserve their high vanilla Emerald and Nether Wart costs.

| Output (`lycanitesmobs:*`, `×2`) | Cooking Pot Ingredients |
|---|---|
| `treat_beast` | `monster_stock` + `#lycanitesdelight:foods/beast_meats` + `minecraft:bone` |
| `treat_reptile` | `monster_stock` + `#lycanitesdelight:foods/reptile_meats` + `minecraft:egg` |
| `treat_aquatic` | `monster_stock` + `#lycanitesdelight:foods/aquatic_meats` + `minecraft:kelp` |
| `treat_insect` | `monster_stock` + `#lycanitesdelight:foods/insect_meats` + `minecraft:honey_bottle` |
| `treat_plant` | `monster_stock` + `farmersdelight:cabbage` + `farmersdelight:onion` + `minecraft:sugar_cane` |
| `treat_dragon` | `monster_stock` + `elemental_spice` + `minecraft:blaze_powder` + `3× minecraft:emerald` |
| `treat_demon` | `monster_stock` + `minecraft:blaze_powder` + `3× minecraft:nether_wart` |

Taxonomic meat tag pools (each accepts raw or cooked whole Lycanites meats and matching raw or cooked Lycanite Delight cuts):
- **`#lycanitesdelight:foods/beast_meats`:** Maka, Yale, Bobeko, Chupacabra.
- **`#lycanitesdelight:foods/reptile_meats`:** Arisaur, Aspid.
- **`#lycanitesdelight:foods/aquatic_meats`:** Silex, Ika, Cephignis (cooked-only).
- **`#lycanitesdelight:foods/insect_meats`:** Concapede, Jouste.

---

## Event Platters (Bowl Meals)

![Dining table lined with Emberguard Roast, Stormwatch Chowder, Nightwatch Custard, and Plague Doctor's Broth bowl platters](/screenshots/docs/lycanite-delight/lycanite-event-platters-table-scene.webp "All four bowl-served Event Platters plated ahead of a mob event.")

Event Platters are feast-tier bowl foods cooked ahead of Lycanites mob events (`400` ticks / `20s`, `2.0 XP`, `meals` tab, container `minecraft:bowl`, yields **`2×`** per craft). All four stack to `16`, restore **8 hunger** (`0.8` saturation), return a **Bowl** when eaten (in Survival/Adventure mode), and belong to `#farmersdelight:meals`.

| Dish | Ingredients | Counter-Buff | Effect Family | Cuisine Attuned |
|---|---|---|---|---|
| **Emberguard Roast** (`emberguard_roast`) | `fire_marinated_cut` + `monster_stock` + `farmersdelight:tomato_sauce` + `minecraft:blaze_powder` | **Fire Resistance** (`4:00` / `4800`t) | `ELEMENTAL` | Fire |
| **Stormwatch Chowder** (`stormwatch_chowder`) | `water_marinated_cut` + `monster_stock` + `minecraft:kelp` + `farmersdelight:cooked_rice` | **Water Breathing** (`4:00` / `4800`t) | `ELEMENTAL` | Tide (`water`) |
| **Nightwatch Custard** (`nightwatch_custard`) | `shadow_marinated_cut` + `minecraft:glow_berries` + `minecraft:egg` + `minecraft:sugar` | **Night Vision** (`4:00` / `4800`t) | `ELEMENTAL` | Shade (`shadow`) |
| **Plague Doctor's Broth** (`plague_doctor_broth`) | `venom_cured_cut` + `monster_stock` + `minecraft:milk_bucket` + `minecraft:brown_mushroom` | **Cleanses Poison & Wither**, then **Regeneration I** (`0:15` / `300`t) | `CLEANSE` | Toxin (`poison`) |

---

## Placeable Feast Blocks

Placeable Feasts are full-table 3D blocks (`600` ticks / `30s`, `3.0 XP`, `meals` tab, container `minecraft:bowl`, yields `1×`). Each item stacks to `1`.

![Close-up of Lushstone Garden Pie, Shadow Supper, Abyssal Seafood Platter, and Dragonfire Banquet ready to carve](/screenshots/docs/lycanite-delight/lycanite-feast-platters-table.webp "Serve four-portion feast platters side by side with boiling Cooking Pot stews.")

### How Feasts Work

![Partially eaten Lycanite Delight feast blocks showing visible serving depletion across four portions](/screenshots/docs/lycanite-delight/lycanite-partial-servings-feast-scene.webp "Placeable feast blocks visibly deplete quadrant by quadrant as servings are eaten.")

- **Placing & Breaking:** Must sit on a solid block below (if the supporting block is removed, the feast breaks).
  - Breaking a full **4-serving** feast drops the feast block item.
  - Breaking a **partially eaten** feast (1–3 servings left) drops a single `minecraft:bowl` instead—preventing break-and-replace food refills.
- **Eating Servings:** Right-click with empty or any hand when your hunger bar is not full (`player.canEat(false)`).
  - Each feast holds **4 visible servings** (`servings=4` down to `1`), with matching block geometry and hitboxes per state.
  - Each serving restores **6 hunger** (`0.6` saturation), grants its themed counter-buff (subject to the platter cooldown & harmonizer), adds **Elemental Attunement**, and triggers **Kitchen Warmth** if eaten near a full kitchen.
  - Eating the **4th (final) serving** removes the block and returns `1× minecraft:bowl` to your inventory (or drops it at your feet if full; skipped in Creative mode).
- All four feast blocks belong to `#farmersdelight:feasts`. Placing any feast unlocks the **Feast Before Fury** advancement.

| Feast Block | Ingredients | Serving Counter-Buff | Effect Family | Cuisine Attuned |
|---|---|---|---|---|
| **Dragonfire Banquet** (`dragonfire_banquet`) | `emberguard_roast` + `fire_marinated_cut` + `monster_stock` + `minecraft:blaze_powder` | **Fire Resistance** (`4:00` / `4800`t) | `ELEMENTAL` | Fire |
| **Abyssal Seafood Platter** (`abyssal_seafood_platter`) | `stormwatch_chowder` + Ika meat/tentacle + (Silex raw/cooked/fillet or Cephignis cooked meat/fillet) + `minecraft:kelp` | **Water Breathing** (`4:00` / `4800`t) | `ELEMENTAL` | Tide (`water`) |
| **Shadow Supper** (`shadow_supper`) | `nightwatch_custard` + `shadow_marinated_cut` + `monster_stock` + `minecraft:glow_berries` | **Night Vision** (`4:00` / `4800`t) | `ELEMENTAL` | Shade (`shadow`) |
| **Lushstone Garden Pie** (`lushstone_garden_pie`) | `farmersdelight:pie_crust` + `farmersdelight:cabbage` + `monster_stock` + `minecraft:brown_mushroom` | **Absorption I** (`2:00` / `2400`t) | `DEFENSE` | Verdant (`nature`) |

---

## Effect Harmonizer & Shared Platter Cooldown

Both **Event Platter items** and **Placeable Feast blocks** share one buff gate (`PlatterBuffs` + `FoodEffectHarmonizer`) so a player cannot trivialize fights by grazing multiple feasts at once:

1. **Feature gate:** If `balance.enableEventPlatters` (or the legacy `world.enableEventPlatters` setting) is `false`, platter/feast counter-buffs are skipped. (`enableFeastBlocks=false` prevents placing or eating feast blocks altogether.) Nutrition and Elemental Attunement still apply when eating platter items.
2. **Shared cooldown:** Receiving any platter or feast counter-buff starts a `bossFoodCooldownSeconds` cooldown (default `180` seconds / `3` minutes). Eating another platter or feast serving while on cooldown still feeds you and builds Elemental Attunement, but grants no counter-buff.
3. **Effect family stacking (`foodEffectStackingMode`):**
   - `MODERATE` *(default)*: Allows another platter/feast buff once the cooldown finishes **if** no buff from a *different* `EffectFamily` is still active on the player (the enum defines `OFFENSE`, `DEFENSE`, `MOVEMENT`, `CLEANSE`, and `ELEMENTAL`, of which shipped platters and feasts use `ELEMENTAL`, `CLEANSE`, and `DEFENSE`). Refreshing or switching within the same family (e.g., `ELEMENTAL` → `ELEMENTAL`) is permitted after the cooldown.
   - `STRICT`: Blocks *any* new platter/feast buff while a previous platter/feast buff effect is still active (even from the same family).
   - `FREE`: Ignores active `EffectFamily` tracking (only `bossFoodCooldownSeconds` applies).
4. **Death & Milk behavior:** Both the shared cooldown timer and active-family tracker live in `PlayerPersisted` NBT, so dying does **not** reset your cooldown. However, before blocking a new buff, the harmonizer checks whether the tracked `MobEffect` is still present on you—if **Milk** or **death** cleared the buff effect, that family slot opens up as soon as the cooldown ends.
