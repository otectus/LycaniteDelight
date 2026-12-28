# Elemental Attunement

Eating dishes from an elemental cuisine builds your **Elemental Palate**—a slow-building, long-lasting standing affinity that rewards matching your daily diet to the threats around you.

---

## How Attunement Works

1. **Gaining Palate Points:** Whenever you finish eating any edible item or Feast serving tagged in `#lycanitesdelight:cuisine/<element>`, your palate for that element increases by:
   `gain = foodNutrition × attunementGainPerNutrition` *(default `4.0` per nutrition point)*
   For example, a **Fire-Marinated Cut** (`6` nutrition) grants `24` Fire palate points, and an **Emberguard Roast** (`8` nutrition) grants `32` Fire palate points. Each element is capped at `attunementMax` (default `120`). If a custom datapack places an item in multiple cuisine tags, it adds `gain` to every matching element.
2. **Reaching Tiers:**
   - **Tier 1 (T1):** Reached at `attunementThresholdT1` (default `30` points).
   - **Tier 2 (T2):** Reached at `attunementThresholdT2` (default `80` points).
3. **Decay Over Time:** Every second on the server, all elements decay by `attunementDecayPerSecond` (default `0.1`/s). At default settings, a maxed-out palate (`120`) fades completely over **20 minutes** (`1200` seconds) if you stop eating that cuisine.
4. **Persisted Across Death:** Your palate is stored in `PlayerPersisted` NBT, so dying or traveling through End portals does not wipe your attunement.

---

## All Seven Cuisines & Payoffs

Every cuisine family is active in Lycanite Delight. Tooltip lines (`Builds <Name> palate — ...`) appear on tagged edible items and feast items when `showDietTooltips` is enabled.

| Element (`id`) | HUD Name | Tag (`lycanitesdelight:*`) | Tier 1 Payoff (`>= 30`) | Tier 2 Payoff (`>= 80`) | Opposite Vulnerability (`T2`) |
|---|---|---|---|---|---|
| **Fire** (`fire`) | Fire | `cuisine/fire` | `-20%` `#minecraft:is_fire` damage | `-40%` `#minecraft:is_fire` damage | `+25%` Fire damage if **Frost** is T2 |
| **Frost** (`frost`) | Frost | `cuisine/frost` | `-20%` `#minecraft:is_freezing` damage | `-40%` `#minecraft:is_freezing` damage | `+25%` Freezing damage if **Fire** is T2 |
| **Water** (`water`) | Tide | `cuisine/water` | `-20%` `#minecraft:is_drowning` damage | `-40%` `#minecraft:is_drowning` damage | None |
| **Shadow** (`shadow`) | Shade | `cuisine/shadow` | `-20%` `#lycanitesdelight:is_shadow` damage (`wither`, `wither_skull`) | `-40%` `#lycanitesdelight:is_shadow` damage | None |
| **Poison** (`poison`) | Toxin | `cuisine/poison` | `-20%` `#lycanitesdelight:is_toxin` (`lycanitesmobs:acid`, `ooze`); `50%` chance to resist Poison effect | `-40%` `#lycanitesdelight:is_toxin` damage; `100%` immunity to Poison effect application | None |
| **Nature** (`nature`) | Verdant | `cuisine/nature` | While injured (`health < maxHealth`), grants **Regeneration I** (`2s`) every `15s` | While injured (`health < maxHealth`), grants **Regeneration I** (`2s`) every `10s` | None |
| **Swarm** (`swarm`) | Hive | `cuisine/swarm` | `-20%` `#lycanitesdelight:is_swarm` damage (`sting`) | `-40%` `#lycanitesdelight:is_swarm` damage | None |

> **Opposite-element trade-off:** Only **Fire ⇄ Frost** is an opposed pair. Reaching **Tier 2** in Fire increases incoming Freezing damage by `25%` (× `1.25`), and reaching **Tier 2** in Frost increases incoming Fire damage by `25%`, unless `attunementVulnerability` is set to `false` in the server config. If both Fire and Frost reach Tier 2 simultaneously, both multipliers apply (`× 0.6 × 1.25 = × 0.75`, a net `-25%` damage reduction).

---

## Foods by Cuisine Tag

These are the shipped foods in each `#lycanitesdelight:cuisine/<element>` tag (all datapack-editable):

| Cuisine | Lycanite Delight Foods | Lycanites Mobs Foods | Farmer's Delight Foods |
|---|---|---|---|
| **Fire** (`cuisine/fire`) | `fire_marinated_cut`, `emberguard_roast`, `dragonfire_banquet`, `cooked_cephignis_fillet`, `kathoga_loin`, `cooked_kathoga_loin` | `cooked_cephignis_meat`, `searing_taco`, `blood_chili`, `devil_lasagna` | — |
| **Frost** (`cuisine/frost`) | `frost_marinated_cut`, `bobeko_chop`, `cooked_bobeko_chop` | `pale_soup` | — |
| **Tide** (`cuisine/water`) | `water_marinated_cut`, `stormwatch_chowder`, `abyssal_seafood_platter`, `silex_fillet`, `cooked_silex_fillet`, `ika_tentacle`, `cooked_ika_tentacle` | `seashell_maki`, `lapis_fish_and_chips` | — |
| **Shade** (`cuisine/shadow`) | `shadow_marinated_cut`, `nightwatch_custard`, `shadow_supper`, `chupacabra_flank`, `cooked_chupacabra_flank`, `krake_steak`, `cooked_krake_steak` | `caecilian_ramen` | — |
| **Toxin** (`cuisine/poison`) | `venom_cured_cut`, `plague_doctor_broth`, `aspid_cutlet`, `cooked_aspid_cutlet` | — | — |
| **Verdant** (`cuisine/nature`) | `lushstone_garden_pie`, `arisaur_steak`, `cooked_arisaur_steak` | `moss_pie`, `paleo_salad`, `tropical_curry` | `mixed_salad`, `vegetable_soup`, `cabbage_rolls` |
| **Hive** (`cuisine/swarm`) | `concapede_segment`, `cooked_concapede_segment`, `jouste_haunch`, `cooked_jouste_haunch` | `amber_cake` | `honey_cookie`, `honey_glazed_ham` |

> **Note:** Inedible ingredients (`venom_reduction`, `veshoney_glaze`, `elemental_spice`) are deliberately excluded from cuisine tags so items you cannot eat never claim to build palate.

---

## Attunement HUD Overlay

![In-game HUD showing active Elemental Attunement palate tiers and platter counter-buffs](/screenshots/docs/lycanite-delight/lycanite-platter-buff-hud.webp "Elemental Attunement overlay and active status buffs on the player HUD.")

When `enableAttunementHud` (`true` by default) and `enableElementalAttunement` are active (and the Minecraft HUD is not hidden via `F1`), a compact overlay displays every element whose rounded palate value is `>= 1`:

- **Format:** `<ElementName> <value>` (plus ` (T1)` or ` (T2)` once a threshold is reached).
- **Colors:**
  - **Gray (`#AAAAAA`)** — below Tier 1
  - **Yellow (`#FFFF55`)** — Tier 1 reached
  - **Gold (`#FFD700`)** — Tier 2 reached
- **Corner Anchors:** Configure `attunementHudAnchor` in `config/lycanitesdelight-client.toml` to `TOP_LEFT` *(default)*, `TOP_RIGHT`, `BOTTOM_LEFT`, or `BOTTOM_RIGHT`.
- **Network sync:** The server sends a `PalateSyncPacket` to your client whenever palate values change meaningfully (`>= 0.05` or crossing `0`), as well as on login, respawn, and dimension change. Cached client palate data clears automatically when you disconnect.
