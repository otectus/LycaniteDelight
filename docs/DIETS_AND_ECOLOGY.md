# Diets, Feeding & Ecology

Lycanite Delight weaves Farmer's Delight crops, dishes, kitchens, and Rich Soil directly into Lycanites Mobs' creature ecology.

---

## Creature Diet Bridge (All 10 Lycanites Diets)

Instead of overwriting Lycanites Mobs' own tag files directly, Lycanite Delight populates ten intermediate bridge tags (`lycanitesdelight:diets/*_fd`) and includes each one into the matching `lycanitesmobs:diet_*` tag. Items in these tags display a `Creature diet: ...` tooltip when `showDietTooltips` is enabled.

| Lycanites Diet (`lycanitesmobs:*`) | Bridge Tag (`lycanitesdelight:*`) | Included Items |
|---|---|---|
| `diet_carnivore` | `diets/carnivore_fd` | **FD:** `bacon`, `cooked_bacon`, `minced_beef`, `bacon_sandwich`, `pasta_with_meatballs`<br>**LD:** raw & cooked `maka_ribs`, `yale_shank`, `bobeko_chop`, `arisaur_steak`, `jouste_haunch`, `krake_steak`, `chupacabra_flank`, `kathoga_loin` |
| `diet_piscivore` | `diets/piscivore_fd` | **FD:** `fish_stew`, `kelp_roll`, `kelp_roll_slice`, `cod_slice`, `cooked_cod_slice`, `salmon_slice`, `cooked_salmon_slice`, `grilled_salmon`<br>**LD:** raw & cooked `silex_fillet` and `ika_tentacle`, plus `cooked_cephignis_fillet` |
| `diet_herbivore` | `diets/herbivore_fd` | **FD:** `cabbage`, `tomato`, `onion`, `rice`, `cabbage_leaf`, `mixed_salad`, `cabbage_rolls` |
| `diet_fungivore` | `diets/fungivore_fd` | **FD:** `mushroom_rice` · **Vanilla:** `brown_mushroom`, `red_mushroom`, `mushroom_stew` |
| `diet_frugivore` | `diets/frugivore_fd` | **FD:** `fruit_salad` · **Vanilla:** `sweet_berries`, `apple` |
| `diet_exudativore` | `diets/exudativore_fd` | **FD:** `honey_cookie`, `honey_glazed_ham` · **Vanilla:** `honey_bottle`, `sugar` · **LD:** `veshoney_glaze` |
| `diet_detritivore` | `diets/detritivore_fd` | **FD:** `rotten_tomato`, `organic_compost` · **Vanilla:** `rotten_flesh` |
| `diet_venevore` | `diets/venevore_fd` | **LD:** `aspid_cutlet`, `cooked_aspid_cutlet`, `venom_reduction`, `venom_cured_cut` |
| `diet_geovore` | `diets/geovore_fd` | **Vanilla:** `amethyst_shard`, `quartz` |
| `diet_insectivore` | `diets/insectivore_fd` | **LD:** raw & cooked `concapede_segment`, `jouste_haunch` |

---

## Creature Favorite Foods

Seven favorite-food tags give extra healing/soothing bonuses when fed to matching creatures and display `A favorite food of <Creature>` tooltips (controlled by `showCreatureFoodHints`):

| Favorite Tag (`lycanitesdelight:*`) | Creature | Favorite Foods |
|---|---|---|
| `favorites/maka` | Maka | `farmersdelight:cabbage`, `farmersdelight:vegetable_soup`, `farmersdelight:mixed_salad` |
| `favorites/aspid` | Aspid | `farmersdelight:mushroom_rice`, `minecraft:brown_mushroom`, `lycanitesdelight:venom_cured_cut` |
| `favorites/silex` | Silex | `farmersdelight:rice`, `minecraft:kelp`, `farmersdelight:fish_stew` |
| `favorites/ika` | Ika | `farmersdelight:rice`, `minecraft:kelp`, `farmersdelight:kelp_roll` |
| `favorites/bobeko` | Bobeko | `farmersdelight:cabbage`, `lycanitesdelight:frost_marinated_cut` |
| `favorites/jouste` | Jouste | `farmersdelight:tomato`, `lycanitesdelight:jouste_haunch`, `lycanitesdelight:cooked_jouste_haunch`, `lycanitesmobs:blood_chili` |
| `favorites/vespid` | Vespid / Vespid Queen | `lycanitesdelight:veshoney_glaze`, `minecraft:honey_bottle`, `farmersdelight:honey_cookie` |

---

## Creature Feeding Bridge

> **Experimental note:** Pet, mount, and livestock feeding hooks are marked `EXPERIMENTAL` in server config (`enablePetFoodBridge`, `enableHorseFeedBridge`) while Lycanites `1.20.1` remains in alpha.

Right-clicking a Lycanites creature with food triggers `LDFeedingHandler` while respecting native interactions:
- **Preserved controls:** `Shift + Right-Click` (`isSecondaryUseActive`) always passes through so you can open owned Pet GUIs. Leads, Name Tags, Dyes, and special Lycanites items (Treats, Charges, Saddles, Soulstones) are never intercepted.
- **Container return:** Bowl and bottle containers (including Farmer's Delight `BowlFoodItem` meals, `LDBowlFoodItem`, and Lycanites bowl dishes `blood_chili`, `caecilian_ramen`, `tropical_curry`, `pale_soup`) are automatically returned to you.

### Owned Pets & Mounts

- **Farmer's Delight Horse Feed** (`enableHorseFeedBridge`, `#lycanitesdelight:horse_feed_users`):
  - **26 eligible mounts:** `barghest`, `cockatrice`, `epion`, `erepede`, `eyewig`, `feradon`, `grell`, `ignibus`, `ioray`, `kathoga`, `malwrath`, `maug`, `morock`, `naxiris`, `quetzodracl`, `raiko`, `roa`, `roc`, `salamander`, `shade`, `stryder`, `thresher`, `uvaraptor`, `ventoraptor`, `warg`, `zoataur`.
  - **Effect:** Heals `10.0` HP (5 hearts), grants **Speed II** (`5:00` / `6000` ticks) and **Jump Boost I** (`5:00`), clears current aggro target, `5s` (`100`t) cooldown per creature. Can be fed even at full health to refresh buffs; never tames wild mounts.
- **Farmer's Delight Dog Food** (`enablePetFoodBridge`, `#lycanitesdelight:dog_food_users`):
  - **15 eligible tameable pets:** `warg`, `barghest`, `chupacabra`, `feradon`, `maug`, `dawon`, `balayang`, `brucha`, `epion`, `gnekk`, `shade`, `serpix`, `crusk`, `shambler`, `necrovore`.
  - **Effect:** Heals `4.0` HP (2 hearts), grants **Speed I**, **Strength I**, and **Resistance I** (`5:00` each), clears aggro target, `5s` cooldown. Can be fed even at full health to refresh buffs; never tames wild pets.
- **Diet-Matching or Favorite Food** (`enablePetFoodBridge`):
  - Only fires when an owned creature is **injured** or **agitated** (has a combat target)—calm, full-HP mounts can still be right-clicked to mount normally.
  - **Effect:** Heals `max(2.0, nutrition)` (or `4.0` for non-food diet items) multiplied by `1.5×` if it is a favorite food, grants **Regeneration I** (`5s` if favorite, `3s` otherwise), clears aggro target, `5s` cooldown.

### Farmable Livestock & Vespids

- **Farmable livestock (`enablePetFoodBridge`):**
  - If the creature can natively breed with the item (`canBreed && !isInLove && isBreedingItem`), Lycanites' native breeding runs unhindered while Lycanite Delight returns any bowl/bottle container and adds `+4.0` HP + **Regeneration I** (`5s`) if the item is a favorite food.
  - Otherwise, if the livestock is **injured** or a **baby**, feeding a diet-matching or favorite item heals `4.0` HP (favorite) or `2.0` HP (diet), grants **Regeneration I** (`5s` favorite / `3s` diet), and accelerates baby growth (`+60s` favorite / `+30s` diet) on a `5s` cooldown.
- **Vespids (`vespid`, `vespidqueen`):**
  - Right-clicking an angry or injured unowned Vespid or Vespid Queen with any item in `#lycanitesdelight:favorites/vespid` heals `4.0` HP and clears its aggro target (`10s` / `200`t cooldown).

---

## Kitchen Warmth

![Complete Farmer's Delight kitchen setup with Cutting Board, lit Stove, Cooking Pot, storage, and Lycanite Delight feast trays](/screenshots/docs/lycanite-delight/monster-cuisine-kitchen-setup.webp "A complete kitchen satisfying all four Kitchen Warmth requirements.")

When `enableKitchenWarmth` is `true`, eating any food or Feast serving with **nutrition `>= 4`** within a small radius (`±4` blocks horizontally, `±2` blocks vertically) of a **complete kitchen** grants a cozy comfort bonus:

- **Well Fed I** for `30` seconds (`600` ticks).
- **+30 seconds (`600` ticks)** added to any currently active Farmer's Delight **Nourishment** effect (including Nourishment just applied by the meal you finished eating).

A **complete kitchen** requires at least one of each of the following four components within range:
1. **Cooking Pot:** `farmersdelight:cooking_pot`
2. **Lit Heat Source:** Any `#farmersdelight:heat_sources`, `farmersdelight:stove`, `minecraft:campfire`, or `minecraft:soul_campfire` (blocks with a `LIT` state must be lit).
3. **Cutting Board:** `farmersdelight:cutting_board`
4. **Storage:** Any `#farmersdelight:cabinets`, `#forge:chests`, `#forge:barrels`, `farmersdelight:basket`, `minecraft:chest`, `minecraft:trapped_chest`, or `minecraft:barrel`.

*(The kitchen check runs only on finish-eating/feast events, caches per player position and dimension for 2 seconds, and clears on logout or server stop.)*

---

## Rich Soil & Spriggan Thinning

When `enableCropSpawnerCompatibility` is `true`, Lycanite Delight listens for newly spawned `lycanitesmobs:spriggan` entities (excluding entities loaded from saved chunks). If a Spriggan spawns on or within `1` block horizontally and `0–2` blocks above `farmersdelight:rich_soil` or `farmersdelight:rich_soil_farmland`, the spawn is cancelled with probability `1 - richSoilSprigganChanceMultiplier` (default multiplier `0.5`, cutting Rich Soil Spriggan nuisance spawns in half).

---

## Dungeon Pantry Loot

When `enableDungeonFoodLoot` is `true`, nine Global Loot Modifiers (`lycanitesdelight:pantry`) inject small, themed rations into vanilla dungeon-family loot chests (retargetable by datapacks onto Lycanites dungeon chests when available). Opening a chest where any pantry modifier fires awards the **Dungeon Pantry** advancement.

| Loot Modifier ID | Target Chest Loot Table (`minecraft:*`) | Added Item | Chance | Quantity |
|---|---|---|---|---|
| `pantry_dungeon_stock` | `chests/simple_dungeon` | Monster Stock | `50%` | `1–2` |
| `pantry_mineshaft_ribs` | `chests/abandoned_mineshaft` | Raw Maka Ribs | `40%` | `1–2` |
| `pantry_desert_haunch` | `chests/desert_pyramid` | Raw Jouste Haunch | `40%` | `1` |
| `pantry_jungle_steak` | `chests/jungle_temple` | Raw Arisaur Steak | `40%` | `1` |
| `pantry_portal_spice` | `chests/ruined_portal` | Elemental Spice | `40%` | `1–3` |
| `pantry_stronghold_shadow` | `chests/stronghold_corridor` | Shade-Marinated Cut | `35%` | `1` |
| `pantry_stronghold_custard` | `chests/stronghold_crossing` | Nightwatch Custard | `15%` | `1` |
| `pantry_nether_venom` | `chests/nether_bridge` | Venom-Cured Cut | `35%` | `1` |
| `pantry_bastion_roast` | `chests/bastion_other` | Emberguard Roast | `15%` | `1` |
