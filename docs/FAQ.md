# FAQ & Troubleshooting

## Butchery & Cuts

**Why didn't killing a monster with my knife drop a cut?**
Field-dressing drops require all of the following:
- You must land the killing blow with a **direct melee hit** (bow/crossbow kills, projectiles, or pet kills while holding a knife do not count).
- Your main hand item must be in `#forge:tools/knives` or expose the `farmersdelight:knife_dig` tool action.
- The creature must be one of the 18 supported entities (`maka`, `makaalpha`, `yale`, `bobeko`, `arisaur`, `jouste`, `joustealpha`, `kathoga`, `silex`, `ika`, `krake`, `concapede`, `concapedesegment`, `aspid`, `chupacabra`, `cephignis`, `vespid`, `vespidqueen`).
- `enableButcheryLoot` must be `true`, `doMobLoot` gamerule must be `true`, and no CraftTweaker script may have disabled that creature via `mods.lycanitesdelight.Butchery.disable(...)`.

**Why did my Flint Knife only give ungraded cuts while my Iron Knife gave Prime cuts?**
Base quality scales with knife harvest level: Iron-tier (`level >= 2`) starts at **Prime**, Diamond-tier (`level >= 3`) starts at **Pristine**, and lower tiers (Wood, Stone, Gold, Flint) start at Standard (`0`), with a `15% + 10% × Looting` chance to roll one tier higher.

**Why doesn't Veshoney Glaze from Vespids have a Prime or Pristine grade?**
Only **edible** items are stamped with `ld_quality` NBT. `veshoney_glaze` and `venom_reduction` are inedible crafting ingredients, so they never receive a quality grade.

**Why didn't cutting a cooked meat unlock the Field Dressing advancement?**
**Field Dressing** checks for any of the 12 **raw** prepared cuts (`maka_ribs` through `kathoga_loin`) or `Cooked Cephignis Fillet`. Slicing cooked meats from other creatures (such as `cooked_maka_meat` → `cooked_maka_ribs`) works normally on the Cutting Board, but does not trigger **Field Dressing**—obtain any raw cut or `Cooked Cephignis Fillet` to unlock the root advancement.

**Why did a Cutting Board recipe fail with my modded knife?**
Check that the modded knife belongs to the `#forge:tools/knives` item tag or supports Farmer's Delight's `knife_dig` tool action.

---

## Cooking, Platters & Feasts

**Why won't Monster Stock, Caecilian Ramen, Blood Chili, Tropical Curry, Pale Soup, Event Platters, or Feasts cook in my Cooking Pot?**
All of these recipes require **`minecraft:bowl`** in the **Container slot** (the small slot beneath the output arrow in the Cooking Pot GUI), plus an active lit heat source beneath the Cooking Pot.

**Can I substitute any monster meat into Battle Burrito, Moss Pie, or other Hero Dishes?**
No. Each of the 7 Lycanites Hero Dishes requires its **canonical species meat** (either the raw/cooked Lycanite Delight cut or the raw/cooked Lycanites whole meat for that species). This prevents transmuting cheap meats into rare creature meats via Lycanites' uncrafting recipes.

**Why didn't eating an Event Platter or Feast serving grant its buff?**
Check three conditions:
1. **Cooldown:** Event Platters and Feast blocks share a single `bossFoodCooldownSeconds` timer (default `180` seconds). Dying does **not** reset this cooldown.
2. **Effect Harmonizer (`foodEffectStackingMode`):** Under default `MODERATE`, if you already have a platter/feast buff from a *different* `EffectFamily` active (for example, `Absorption` from `Lushstone Garden Pie` while trying to eat `Emberguard Roast`), the new buff is blocked until the previous buff expires or is cleared (e.g., via Milk). Under `STRICT`, *any* active platter/feast buff blocks another.
3. **Config toggles:** Check that both `balance.enableEventPlatters` and legacy `world.enableEventPlatters` are `true` in `lycanitesdelight-server.toml`.

**Why can't I eat from a placed Feast block?**
Feast blocks require `player.canEat(false)`—you cannot take servings while your hunger bar is completely full. Also verify `balance.enableFeastBlocks` is `true`.

**I broke a partially eaten Feast and only got a Bowl back!**
This is intentional. Only an **untouched 4-serving Feast** drops the Feast block item; breaking a feast with 1–3 servings remaining drops a single `minecraft:bowl` so placing and breaking cannot refill eaten portions.

---

## Elemental Attunement & HUD

**Why did my Elemental Attunement disappear from the HUD?**
The HUD hides any element whose rounded palate value is `0`. Palate points decay every second (`attunementDecayPerSecond`, default `0.1`/s, taking ~20 minutes to decay from `120` to `0`). If you upgraded a world from `0.1.x`, check `lycanitesdelight-server.toml`: old configs retained `attunementDecayPerSecond = 1.0`, which decays 10× faster. Also check `enableAttunementHud = true` in `config/lycanitesdelight-client.toml` and `enableElementalAttunement = true` on the server.

**Why am I taking extra fire or frost damage after eating lots of one cuisine?**
Reaching **Tier 2** (`>= 80`) in **Fire** grants `-40%` fire damage taken *and* `+25%` freezing damage taken (and vice versa for **Frost** Tier 2). Server owners can disable the downside by setting `attunementVulnerability = false`.

---

## Feeding, Pets & Spriggans

**My mount/pet won't eat my food when I right-click it!**
- **Owned pets/mounts:** Diet and favorite foods only heal/soothe owned creatures that are **hurt** or **agitated** (targeting an enemy). Healthy, calm mounts let your click pass through so you can mount normally.
- **`Shift + Right-Click`:** Always opens the Lycanites Pet GUI rather than feeding.
- **Taming:** Farmer's Delight `dog_food` and `horse_feed` only heal/buff **already owned** creatures listed in `#lycanitesdelight:dog_food_users` or `#lycanitesdelight:horse_feed_users`. Use Lycanites Treats to tame wild creatures.

**My farm on Rich Soil still spawns Spriggans occasionally.**
Default `richSoilSprigganChanceMultiplier` is `0.5`, meaning Rich Soil reduces Spriggan crop-spawner spawns by **50%** rather than eliminating them completely. Set `richSoilSprigganChanceMultiplier = 0.0` in `lycanitesdelight-server.toml` to block all newly spawned Spriggans within 1 block horizontally and 0–2 blocks above Rich Soil or Rich Soil Farmland.

---

## Dedicated Servers, Config Reloads & Reporting Bugs

**Why didn't `/reload` pick up my edits to `lycanitesdelight-server.toml`?**
`/reload` reloads datapacks and CraftTweaker scripts, not Forge TOML configs. Forge's file watcher automatically applies saved edits to `<world>/serverconfig/lycanitesdelight-server.toml` while the world is running (and re-syncs them to clients), or you can restart the world/server after editing offline.

**Why does my dedicated server crash during startup with Lycanites Mobs `0.0.9-alpha` or `0.1.0-alpha`?**
Both Lycanites Mobs `0.0.9-alpha` and `0.1.0-alpha` exhibit the upstream dedicated-server crash where a client-only class loads during server startup before mod data loads. A future upstream Lycanites build is needed to resolve dedicated-server compatibility.

**How should I report a bug?**
Open an issue at the [Lycanite Delight Issue Tracker](https://github.com/MythicModder/LycaniteDelight/issues) and include:
1. Versions of **Minecraft** (`1.20.1`), **Forge**, **Lycanite Delight**, **Lycanites Mobs**, and **Farmer's Delight**.
2. Your full `logs/latest.log` (or crash report).
3. Your `<world>/serverconfig/lycanitesdelight-server.toml` and `config/lycanitesdelight-client.toml` if you changed defaults.
4. Any custom datapacks or CraftTweaker scripts affecting recipes, tags, or butchery drops.
