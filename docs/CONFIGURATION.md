# Configuration

Lycanite Delight exposes all behavior toggles and balance parameters in a **server config** and a **client config**.

> **Commands:** This mod adds **no commands**.

| Config Type | File Location | Authoritative Side | Reload Timing |
|---|---|---|---|
| **Server** | `<world>/serverconfig/lycanitesdelight-server.toml` | Server (synced by Forge to clients) | Takes effect automatically when edited on disk via Forge's config file watcher (re-syncing to clients), or on next world/server restart. (`/reload` reloads datapacks and CraftTweaker scripts, not Forge TOML configs.) |
| **Client** | `config/lycanitesdelight-client.toml` | Client only | Takes effect automatically via Forge's file watcher or on restart for tooltips and HUD presentation. |

> **Default configs for new worlds:** To apply the same server configuration to every newly created world or dedicated server instance, place a customized copy of `lycanitesdelight-server.toml` in your instance's `defaultconfigs/` folder.

---

## Server Config (`lycanitesdelight-server.toml`)

### `[butchery]`

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableButcheryLoot` | `true` | Boolean | Enables direct knife-kill field-dressing drops and quality grading on supported Lycanites creatures. (Existing items carrying `ld_quality` NBT still grant `Well Fed` when eaten.) |
| `knifeLootMultiplier` | `1.0` | Double (`0.0` – `16.0`) | Multiplies the secondary **byproduct** or **extra-cut** roll chance (`min(1.0, base × mult + 0.05 × looting)`). The primary cut remains guaranteed. |

### `[balance]`

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableEventPlatters` | `true` | Boolean | Whether Event Platters and Placeable Feast servings apply their counter-buffs. Nutrition and Elemental Attunement still apply when disabled. |
| `foodEffectStackingMode` | `MODERATE` | `STRICT`, `MODERATE`, `FREE` | Controls Effect Harmonizer stacking across platter/feast buff families (`ELEMENTAL`, `CLEANSE`, `DEFENSE`):<br>• `STRICT`: blocks any new platter/feast buff while a previous platter/feast buff effect is still active.<br>• `MODERATE`: allows refreshing or switching within the *same* `EffectFamily` once cooldown ends, while blocking a *different* family if its effect is still active.<br>• `FREE`: ignores active family locks (only `bossFoodCooldownSeconds` applies). |
| `bossFoodCooldownSeconds` | `180` | Int (`0` – `6000`) | Shared cooldown (in seconds) stored in `PlayerPersisted` NBT before another Event Platter or Feast counter-buff can be granted. |
| `enableFeastBlocks` | `true` | Boolean | Allows placing and eating servings from the 4 placeable Feast blocks (`dragonfire_banquet`, `abyssal_seafood_platter`, `shadow_supper`, `lushstone_garden_pie`). |

### `[attunement]`

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableElementalAttunement` | `true` | Boolean | Enables palate accrual, decay, HUD syncing, damage modulation, and Toxin/Verdant attunement payoffs. |
| `attunementVulnerability` | `true` | Boolean | Enables the `+25%` opposite-element damage penalty for the **Fire ⇄ Frost** pair when the opposing palate reaches Tier 2. |
| `attunementDecayPerSecond` | `0.1` | Double (`0.0` – `100.0`) | Palate points decayed per second across all 7 elements. At `0.1`/s, a full `120` palate fades over `1200` seconds (~20 minutes). |
| `attunementThresholdT1` | `30` | Int (`1` – `100000`) | Palate points needed to reach **Tier 1** for an element. |
| `attunementThresholdT2` | `80` | Int (`1` – `100000`) | Palate points needed to reach **Tier 2** for an element. (If misconfigured below `T1`, it is clamped up to `T1` with a log warning.) |
| `attunementGainPerNutrition` | `4.0` | Double (`0.0` – `1000.0`) | Palate points gained per point of food nutrition consumed from a matching `#lycanitesdelight:cuisine/*` dish. |
| `attunementMax` | `120` | Int (`1` – `100000`) | Maximum palate points stored per element. |

> **Upgrading from `0.1.x`:** Version `0.1.x` defaulted `attunementDecayPerSecond` to `1.0`. Because Forge keeps existing values in existing config files, delete or edit `attunementDecayPerSecond = 0.1` in upgraded worlds to adopt the 20-minute decay pacing.

### `[feeding]` *(EXPERIMENTAL)*

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enablePetFoodBridge` | `true` | Boolean | Enables feeding Farmer's Delight `dog_food` (to `#lycanitesdelight:dog_food_users`), diet/favorite foods to owned Lycanites pets/mounts (when hurt or agitated), farmable livestock healing/growth/container return, and Vespid honey soothing. |
| `enableHorseFeedBridge` | `true` | Boolean | Enables feeding Farmer's Delight `horse_feed` to owned mounts in `#lycanitesdelight:horse_feed_users` for healing and Speed II / Jump Boost. Never tames wild mounts. |

### `[ecology]` *(EXPERIMENTAL)*

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableKitchenWarmth` | `true` | Boolean | Grants `Well Fed I` (`30s`) and `+30s` to active Farmer's Delight `Nourishment` when finishing a meal (`nutrition >= 4`) or feast serving within range of a complete kitchen. |
| `enableCropSpawnerCompatibility` | `true` | Boolean | Enables Spriggan spawn thinning near `farmersdelight:rich_soil` and `farmersdelight:rich_soil_farmland`. |
| `richSoilSprigganChanceMultiplier` | `0.5` | Double (`0.0` – `4.0`) | Keeps this fraction of newly spawned Spriggans near Rich Soil (`0.5` cancels 50%; `0.0` cancels all near Rich Soil; `>= 1.0` cancels none). |
| `enableDungeonFoodLoot` | `true` | Boolean | Enables the nine `lycanitesdelight:pantry` Global Loot Modifiers on vanilla dungeon-family chests. |

### `[world]` *(Deprecated Migration Shim)*

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableEventPlatters` | `true` | Boolean | Deprecated `0.1.x` path retained for backward compatibility. Event platters only run if **both** `balance.enableEventPlatters` and `world.enableEventPlatters` are `true`. New packs should only use `[balance].enableEventPlatters`. |

---

## Client Config (`lycanitesdelight-client.toml`)

### `[tooltips]`

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `showFlavorTooltips` | `true` | Boolean | Shows dark-gray italic culinary lore tooltips on Lycanite Delight items and feast blocks. |
| `showDietTooltips` | `true` | Boolean | Shows `Creature diet: ...` lines (dark green) on diet-tagged foods across mods **and** `Builds <Name> palate...` lines (blue) on edible items/feasts in `#lycanitesdelight:cuisine/*`. |
| `showCreatureFoodHints` | `true` | Boolean | Shows `A favorite food of <Creature>` lines (green) on items in `#lycanitesdelight:favorites/*` across all mods. |
| `showEventFoodHints` | `true` | Boolean | Shows `Feast buff: ...` lines (aqua) on Event Platters and Feast blocks. |
| `showButcheryTooltips` | `true` | Boolean | Shows gold `Prime cut` / `Pristine cut` labels on items carrying `ld_quality > 0` NBT. |

### `[hud]`

| Key | Default | Type / Range | Effect |
|---|---|---|---|
| `enableAttunementHud` | `true` | Boolean | Displays the Elemental Attunement overlay whenever you have at least one element with rounded palate `>= 1`. |
| `attunementHudAnchor` | `TOP_LEFT` | `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT` | Selects which corner of the screen renders the Elemental Attunement overlay. |
