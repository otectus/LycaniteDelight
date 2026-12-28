# Pack Author Guide

Nearly every progression rule, diet assignment, elemental cuisine mapping, creature favorite, and loot drop in **Lycanite Delight** is driven by datapack JSON files. All defaults ship inside the mod JAR (`mod:lycanitesdelight`) and can be overridden cleanly via a datapack (`<world>/datapacks/<pack>`) or global datapack loader.

- **Minecraft `1.20.1` pack formats:** Standalone data packs use **`pack_format: 15`** (Minecraft `1.20.1` data pack and resource pack format).
- **Reload timing:** Recipes, tags, advancements, and Forge Global Loot Modifiers apply immediately on **`/reload`** (or world load). Client translations/textures apply on **`F3 + T`**.

---

## Datapack Surface Overview

| Content Type | Path Pattern | Behavior on Override |
|---|---|---|
| **Cutting & Cooking Recipes** | `data/lycanitesdelight/recipes/<subdir>/<name>.json` | Same path replaces; use `"conditions": [{ "type": "forge:false" }]` to disable a shipped recipe. |
| **Bridge Item Tags** | `data/lycanitesdelight/tags/items/<group>/<name>.json` | Merges by default; set `"replace": true` to clear shipped entries. |
| **Lycanites Diet Hook Tags** | `data/lycanitesmobs/tags/items/diet_<diet>.json` | Shipped files only include `#lycanitesdelight:diets/<diet>_fd`; edit the `lycanitesdelight` bridge tags instead. |
| **Farmer's Delight Feast/Meal Tags** | `data/farmersdelight/tags/blocks/feasts.json`<br>`data/farmersdelight/tags/items/meals.json` | Merges with FD's tags. |
| **Damage-Type Tags** | `data/lycanitesdelight/tags/damage_type/is_shadow.json`<br>`data/lycanitesdelight/tags/damage_type/is_swarm.json`<br>`data/lycanitesdelight/tags/damage_type/is_toxin.json` | Controls which damage types Shadow, Swarm, and Poison attunement reduce. |
| **Entity-Type Feed Tags** | `data/lycanitesdelight/tags/entity_types/dog_food_users.json`<br>`data/lycanitesdelight/tags/entity_types/horse_feed_users.json` | Controls which creatures accept Farmer's Delight Dog Food and Horse Feed. |
| **Dungeon Pantry Loot** | `data/forge/loot_modifiers/global_loot_modifiers.json`<br>`data/lycanitesdelight/loot_modifiers/<name>.json` | Controls `lycanitesdelight:pantry` chest injections. |
| **Feast Block Loot Tables** | `data/lycanitesdelight/loot_tables/blocks/<feast>.json` | Controls block drops when full (`servings=4`) vs partially eaten (`1–3`). |
| **Advancements** | `data/lycanitesdelight/advancements/main/*.json`<br>`data/lycanitesdelight/advancements/recipes/**/*.json` | Replaces by path on `/reload`. |
| **Translations (Resource Pack)** | `assets/lycanitesdelight/lang/en_us.json` | Replaces/overrides display names, flavor text, HUD labels, diet names, and buff tooltips. |

---

## Complete Bridge Tag Reference

### Item Tags (`data/lycanitesdelight/tags/items/...`)

- **Diet bridges** (automatically included into `lycanitesmobs:diet_*`):
  - `diets/carnivore_fd`, `diets/piscivore_fd`, `diets/herbivore_fd`, `diets/fungivore_fd`, `diets/frugivore_fd`, `diets/exudativore_fd`, `diets/detritivore_fd`, `diets/venevore_fd`, `diets/geovore_fd`, `diets/insectivore_fd`
- **Elemental Attunement cuisines**:
  - `cuisine/fire`, `cuisine/frost`, `cuisine/water`, `cuisine/shadow`, `cuisine/poison`, `cuisine/nature`, `cuisine/swarm`
- **Creature favorites**:
  - `favorites/maka`, `favorites/aspid`, `favorites/silex`, `favorites/ika`, `favorites/bobeko`, `favorites/jouste`, `favorites/vespid`
  - *Dynamic feeding lookup:* `LDFeedingHandler` resolves `lycanitesdelight:favorites/<entity_path>` dynamically from the right-clicked Lycanites creature's entity ID, so pack authors can define custom favorite tags for any `lycanitesmobs:<entity_path>` creature (e.g., `favorites/makaalpha` or `favorites/chupacabra`) to grant favorite-food healing and growth bonuses. *(Green item-tooltip hints only render for the 7 built-in favorite tags above.)*
- **Food & Meat categories**:
  - `foods/prepared_monster_meat`
  - `foods/raw_red_meat`, `foods/raw_reptile_meat`, `foods/raw_seafood`, `foods/raw_insect_meat`, `foods/raw_predator_meat`
  - `foods/beast_meats`, `foods/reptile_meats`, `foods/aquatic_meats`, `foods/insect_meats`
- **Elemental Spice ingredient pools**:
  - `ingredients/fire_essences`, `ingredients/frost_essences`, `ingredients/elemental_charges`
- **Quality**:
  - `quality/prime` (empty by default; runtime quality rides on `ld_quality` NBT, provided as a hook for pack authors)

### Entity-Type & Damage-Type Tags

- **Entity types (`data/lycanitesdelight/tags/entity_types/...`):** `dog_food_users`, `horse_feed_users` *(note: `farmersdelight:horse_feed_tempted` is intentionally left unmodified so Lycanites taming is not disrupted).*
- **Damage types (`data/lycanitesdelight/tags/damage_type/...`):** `is_shadow` (`minecraft:wither`, `minecraft:wither_skull`), `is_swarm` (`minecraft:sting`), `is_toxin` (`lycanitesmobs:acid`, `lycanitesmobs:ooze`).

---

## Copy-Pasteable Datapack Examples

### 1. Custom Cutting Board Recipe (`farmersdelight:cutting`)

Save to `data/<your_pack>/recipes/cutting/custom_cut.json` (or overwrite `data/lycanitesdelight/recipes/cutting/raw_maka_meat.json`):

```json
{
  "type": "farmersdelight:cutting",
  "ingredients": [
    {
      "item": "lycanitesmobs:raw_maka_meat"
    }
  ],
  "result": [
    {
      "count": 2,
      "item": "lycanitesdelight:maka_ribs"
    },
    {
      "chance": 0.35,
      "item": "farmersdelight:minced_beef"
    }
  ],
  "tool": [
    {
      "type": "farmersdelight:tool_action",
      "action": "knife_dig"
    },
    {
      "tag": "forge:tools/knives"
    }
  ]
}
```

### 2. Custom Cooking Pot Recipe (`farmersdelight:cooking`)

Save to `data/<your_pack>/recipes/cooking/custom_stew.json`:

```json
{
  "type": "farmersdelight:cooking",
  "container": {
    "item": "minecraft:bowl"
  },
  "cookingtime": 200,
  "experience": 1.0,
  "ingredients": [
    {
      "tag": "lycanitesdelight:foods/prepared_monster_meat"
    },
    {
      "item": "lycanitesdelight:monster_stock"
    },
    {
      "item": "farmersdelight:onion"
    },
    [
      {
        "item": "minecraft:milk_bucket"
      },
      {
        "item": "farmersdelight:milk_bottle"
      }
    ]
  ],
  "recipe_book_tab": "meals",
  "result": {
    "item": "lycanitesmobs:pale_soup",
    "count": 1
  }
}
```

### 3. Extending Diet & Cuisine Bridge Tags

Add modded foods to Carnivore diets (`data/lycanitesdelight/tags/items/diets/carnivore_fd.json`) or Fire Attunement (`data/lycanitesdelight/tags/items/cuisine/fire.json`) without replacing existing entries:

```json
{
  "replace": false,
  "values": [
    {
      "id": "farmersdelight:beef_stew",
      "required": false
    }
  ]
}
```

### 4. Extending Damage-Type & Entity-Feed Tags

Add a custom fiery/dark damage type to Shade attunement resistance (`data/lycanitesdelight/tags/damage_type/is_shadow.json`):

```json
{
  "replace": false,
  "values": [
    {
      "id": "lycanitesmobs:shadowfire",
      "required": false
    }
  ]
}
```

Add an entity to Horse Feed compatibility (`data/lycanitesdelight/tags/entity_types/horse_feed_users.json`):

```json
{
  "replace": false,
  "values": [
    {
      "id": "lycanitesmobs:pinky",
      "required": false
    }
  ]
}
```

### 5. Adding or Retargeting Dungeon Pantry Loot (`lycanitesdelight:pantry`)

Create your modifier JSON at `data/<your_pack>/loot_modifiers/lycanites_dungeon_custard.json`:

```json
{
  "type": "lycanitesdelight:pantry",
  "chance": 0.25,
  "conditions": [
    {
      "condition": "forge:loot_table_id",
      "loot_table_id": "lycanitesmobs:chests/ashen_dungeon"
    }
  ],
  "food": "lycanitesdelight:nightwatch_custard",
  "max_extra": 0
}
```

*(Note: `max_extra: 0` spawns exactly `1` item when triggered; `max_extra: 2` spawns `1–3`. Every time a `lycanitesdelight:pantry` modifier succeeds for a player, it triggers `lycanitesdelight:pantry_loot_found` for the Dungeon Pantry advancement.)*

Then register your modifier in `data/forge/loot_modifiers/global_loot_modifiers.json`:

```json
{
  "replace": false,
  "entries": [
    "<your_pack>:lycanites_dungeon_custard"
  ]
}
```

### 6. Pack `pack.mcmeta` Template

Place at `<your_pack>/pack.mcmeta`:

```json
{
  "pack": {
    "pack_format": 15,
    "description": "Custom Lycanite Delight datapack overrides"
  }
}
```

*(Use `"pack_format": 15` for standalone Minecraft `1.20.1` data packs and resource packs. The mod JAR's internal `pack.mcmeta` additionally carries Forge's `forge:resource_pack_format: 15` and `forge:data_pack_format: 18` metadata.)*

---

## World Upgrades & Mod Removal

- **Upgrading from `0.1.x` – `0.4.0` to `0.4.1`:** All existing item, block, and mob-effect registry IDs are unchanged, making in-place upgrades world-safe. Any `0.1.x` Elemental Palate stored on root persistent player NBT is automatically migrated to `PlayerPersisted` on first read. Remember to check `attunementDecayPerSecond` in existing `serverconfig/lycanitesdelight-server.toml` files if upgrading from `0.1.x` (`1.0` → `0.1`).
- **Removing the mod:** Removing Lycanite Delight from an existing world deletes its 42 items (38 foods/ingredients + 4 Feast block items), 4 placed Feast blocks (turning placed Feasts into air), and active `lycanitesdelight:well_fed` effect instances. Dormant NBT keys inside `PlayerPersisted` (`lycanitesdelight:palate`, `lycanitesdelight:platter_cooldown_until`, `lycanitesdelight:platter_families`) and creature `lycanitesdelight:fed_until` tags remain harmlessly ignored if the mod is absent. Always back up worlds before removing content mods.
