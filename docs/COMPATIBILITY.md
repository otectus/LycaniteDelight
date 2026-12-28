# Compatibility

Lycanite Delight is built for **Minecraft `1.20.1`** on **Minecraft Forge `47.2.20`+** (`[47,)`) with **Java 17**, and requires both **Lycanites Mobs** (`[0.0.9-alpha,)`) and **Farmer's Delight** (`[1.2,)`, tested on `1.3.2`).

---

## Required & Optional Mods

| Mod | Role | Client / Server | Integration Details |
|---|---|---|---|
| **Lycanites Mobs** | Required (`[0.0.9-alpha,)`) | Both | Supplies creatures, meats, treats, charges, `veswax`, `frostyfur`, `acid`/`ooze` damage types, and native diet/breeding mechanics. |
| **Farmer's Delight** | Required (`[1.2,)`) | Both | Supplies Cutting Boards, Cooking Pots, Knives, crops, Rich Soil, Kitchen blocks, Dog Food, Horse Feed, and `Nourishment`. |
| **JEI** | Optional (`*`) | Client | All 92 recipes (`27` `farmersdelight:cutting`, `28` `farmersdelight:cooking`, `12` `smelting`, `12` `smoking`, `12` `campfire_cooking`, `1` `crafting_shapeless`) appear automatically via standard recipe types. No dedicated custom JEI plugin category is registered. |
| **EMI** | Optional (`*`) | Client | Standard recipe types and tags display automatically. |
| **AppleSkin** | Optional (`*`) | Both | Standard Minecraft `FoodProperties` and item tooltips integrate naturally with AppleSkin overlays. |
| **CraftTweaker** | Optional (`*`, compiled against `14.0.60`) | Both | Exposes `mods.lycanitesdelight.Butchery` ZenCode methods for toggling per-creature knife-kill drops; recipes and bridge tags use CraftTweaker's standard managers. |

---

## CraftTweaker Integration

When **CraftTweaker** is installed, Lycanite Delight registers the `mods.lycanitesdelight.Butchery` ZenCode class (`@ZenRegister`), allowing scripts to toggle direct knife-kill drops per Lycanites creature ID with clean undo support on `/reload`:

| Method | Signature | Description |
|---|---|---|
| `disable` | `mods.lycanitesdelight.Butchery.disable(String creatureId)` | Disables direct knife-kill butchery drops for the specified creature (e.g. `"lycanitesmobs:maka"`). |
| `enable` | `mods.lycanitesdelight.Butchery.enable(String creatureId)` | Re-enables knife-kill butchery drops for the specified creature. |
| `isDisabled` | `mods.lycanitesdelight.Butchery.isDisabled(String creatureId)` | Returns `boolean` indicating whether knife-kill drops are currently suppressed for that creature. |

Example ZenScript (`scripts/lycanite_delight.zs`):

```zenscript
// Disable field-dressing cuts when killing Makas or Aspids with a knife
mods.lycanitesdelight.Butchery.disable("lycanitesmobs:maka");
mods.lycanitesdelight.Butchery.disable("lycanitesmobs:aspid");
```

Cutting Board recipes, Cooking Pot recipes, and `lycanitesdelight:*` bridge tags can be modified with CraftTweaker's standard Farmer's Delight / vanilla recipe and tag managers.

---

## Drop-Handling Mod Compatibility

Drop-handling mods such as **Lycanites Butchery**, **Immersive Tanning**, and loot collectors interact cleanly with knife-kill field dressing:

1. At `EventPriority.LOWEST` on `LivingDeathEvent`, Lycanite Delight rolls its quality-graded cut and byproduct into a pending server-thread map (`PENDING`).
2. When `LivingDropsEvent` fires (`EventPriority.HIGH`, `receiveCanceled = true`), if the event was **not** canceled by a higher-priority handler (such as an arena/drop-suppression rule), Lycanite Delight adds the rolled `ItemEntity` stacks to `event.getDrops()`, making them visible to default- and lower-priority drop handlers.
3. If `LivingDropsEvent` was canceled before `HIGH` priority, the pending drops are discarded cleanly.
4. **Fallback for `0.0.9-alpha`:** Because Lycanites `0.0.9-alpha` may not fire `LivingDropsEvent`, any pending drops remaining at the end of the server tick (`ServerTickEvent` END) spawn directly at the creature's location. Pending state is cleared on `ServerStoppedEvent`.

---

## Client & Server Synchronization

- **Mod side:** Required on **both** client and server (registers items, blocks, mob effects, triggers, and network packets).
- **Network channel:** `lycanitesdelight:main` (`PROTOCOL = "1"`, strict version equality).
- **Packets:** One server-to-client packet (`PalateSyncPacket`) sends the 7-element float array of your current Elemental Palate whenever values change (`>= 0.05` or crossing `0`), on login, on respawn, and on dimension change. There is no client-to-server traffic—all attunement logic, butchery drops, feeding, kitchen warmth, and platter cooldowns are strictly server-authoritative.
- **Config sync:** `lycanitesdelight-server.toml` is a Forge `SERVER` config synced automatically by Forge, so the client attunement HUD uses the server's `attunementThresholdT1` and `attunementThresholdT2` values.

---

## Known Upstream Limitations

- **Lycanites Mobs Dedicated Server Crash (`0.0.9-alpha` & `0.1.0-alpha`):** Both Lycanites Mobs `0.0.9-alpha` and `0.1.0-alpha` exhibit the upstream dedicated-server crash where a client-only class loads during mod construction/startup before mod data loads. Lycanite Delight itself keeps all client classes isolated (`Dist.CLIENT`, `DistExecutor`, and pure-Java `PalateClientState`) for dedicated-server safety.
- **Unpopulated Upstream Dungeon Loot Tables:** Lycanites `0.0.9-alpha` ships no structure/dungeon chest loot tables, so Lycanite Delight's default `pantry` loot modifiers target vanilla dungeon-family chests (`simple_dungeon`, `abandoned_mineshaft`, `desert_pyramid`, `jungle_temple`, `ruined_portal`, `stronghold_corridor`, `stronghold_crossing`, `nether_bridge`, `bastion_other`). Pack authors can add or retarget `lycanitesdelight:pantry` modifiers via datapack.
- **Architecture & Tag Safety:** Cross-mod entries in item tags, entity-type tags (`dog_food_users`, `horse_feed_users`), and damage-type tags (`is_toxin`) use `"required": false` (`addOptional`) so missing or renamed upstream IDs never crash data loading.
