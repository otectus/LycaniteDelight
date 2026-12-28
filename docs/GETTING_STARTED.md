# Getting Started with Lycanite Delight

**Lycanite Delight** bridges **Lycanites Mobs** and **Farmer's Delight** so hunting dimensional creatures and cooking meals become a single connected survival loop:

1. **Hunt & Field-Dress** — Slay Lycanites creatures with a knife for quality-graded cuts and byproducts, or carve whole Lycanites meats on a Cutting Board.
2. **Cook & Marinate** — Simmer Monster Stock, combine elemental ingredients into marinades, craft Farmer's Delight recipes for Lycanites' legendary hero dishes and treats, or bake four-serving Feast blocks.
3. **Attune & Counter Events** — Build lasting Elemental Attunement through your diet and serve Event Platters ahead of mob events.
4. **Ranch & Soothe** — Feed Farmer's Delight crops, meals, Dog Food, and Horse Feed to Lycanites livestock, pets, and mounts, while Rich Soil calms Spriggan crop spawns.

---

## Requirements

Lycanite Delight is a compatibility layer—**both** Lycanites Mobs and Farmer's Delight must be installed alongside it.

| Requirement | Version | Side | Required? | Notes |
|---|---|---|---|---|
| Minecraft | `1.20.1` | Client & Server | Yes | Built for Forge `1.20.1`. |
| Minecraft Forge | `47.2.20`+ (`[47,)`) | Client & Server | Yes | Requires Java 17. |
| **Lycanites Mobs** | `0.0.9-alpha`+ (`[0.0.9-alpha,)`) | Client & Server | Yes | Note: `0.0.9-alpha` and `0.1.0-alpha` exhibit an upstream crash on dedicated servers; see [Compatibility](COMPATIBILITY.md#known-upstream-limitations). |
| **Farmer's Delight** | `1.3.2` (`[1.2,)`) | Client & Server | Yes | Provides Cutting Boards, Cooking Pots, Knives, and crops. |
| JEI / EMI | Any `1.20.1` Forge build | Client (optional on server) | Optional | Displays all standard cutting, cooking, smelting, smoking, and crafting recipes. |
| AppleSkin | Any `1.20.1` Forge build | Client & Server | Optional | Shows hunger, saturation, and food info in tooltips. |
| CraftTweaker | Any `1.20.1` Forge build | Client & Server | Optional | Adds ZenCode script control over per-creature knife butchery drops (`mods.lycanitesdelight.Butchery`). |

> **Multiplayer:** Lycanite Delight registers items, blocks, effects, and a network sync channel (`lycanitesdelight:main`), so it must be installed on **both client and server**.

---

## Installation

1. Install **Minecraft Forge 47.2.20+** for **Minecraft 1.20.1** (Java 17).
2. Place **Lycanites Mobs** (`0.0.9-alpha` or newer) and **Farmer's Delight** (`1.3.2` or compatible `[1.2,)`) into your `mods/` folder.
3. Place `lycanitesdelight-1.20.1-0.4.1.jar` into `mods/`.
4. Launch the game. No datapack or manual setup is required.

---

## Controls & Commands

- **Keybinds:** Lycanite Delight adds **no custom keybinds**. All mechanics use standard Minecraft and Farmer's Delight controls (right-click Cutting Boards/Cooking Pots/Feasts, left-click melee kills with a knife, right-click to feed creatures, `Shift + Right-Click` to keep opening owned Lycanites Pet GUIs).
- **Commands:** Lycanite Delight adds **no custom commands**.

---

## Your First 10 Minutes

![Display wall and dining table of Lycanite Delight raw cuts, cooked steaks, skewers, soups, and feast platters](/screenshots/docs/lycanite-delight/feast-platters-and-cuts-showcase.webp "Dozens of Farmer's Delight meals, skewers, stews, and shared feast platters crafted from Lycanites meats.")

1. **Craft a Farmer's Delight kitchen basics:** Make a **Knife** (Flint, Iron, or better) and a **Cutting Board**, plus a **Cooking Pot** over a lit **Stove** or Campfire.
2. **Hunt or ranch a Lycanites creature:** Find peaceful or common creatures like **Maka**, **Yale**, **Silex**, **Arisaur**, or **Aspid**.
   - Killing one directly in melee with a **Knife** guarantees a freshly butchered cut (graded **Prime** with Iron+ knives or **Pristine** with Diamond+ knives) plus a chance at bonus cuts or byproducts.
   - Alternatively, loot whole raw or cooked Lycanites meats and slice them with a knife on a **Cutting Board** (`2×` cuts per whole meat). Obtaining any of the 12 raw prepared cuts or `Cooked Cephignis Fillet` (via field dressing or the Cutting Board) unlocks the **Field Dressing** advancement.
3. **Cook raw cuts before eating:** Raw monster cuts carry food-safety risks (**Raw Silex Fillet** is safe raw; most other raw cuts have a 30% chance of Hunger, while Aspid Cutlets can inflict Poison, Chupacabra Flanks Darkness, and Kathoga Loins Wither). Cook them in a **Furnace**, **Smoker**, or **Campfire** for clean, filling meals.
4. **Simmer Monster Stock:** Put any prepared monster meat (`#lycanitesdelight:foods/prepared_monster_meat`), a **Bone**, and an **Onion** into a heated **Cooking Pot** with a **Bowl** in the container slot to brew `2×` **Monster Stock** (**Stockmaker** advancement).
5. **Season with Elemental Spice:** Grind any fire essence (such as Blaze Powder, Magma Cream, or Ember Charge) with a frost essence (Amethyst Shard, Packed Ice, Frosty Fur, or frost charges) and **Sugar** in a crafting grid for `4×` **Elemental Spice**—or slice any Lycanites elemental charge on a Cutting Board.
6. **Marinate and attune:** Cook a prepared cut with **Elemental Spice** and Blaze Powder or Snowballs (or Kelp/Glow Berries with Monster Stock) in the Cooking Pot to make an **Elemental Marinated Cut**. Eating it begins building your **Elemental Palate** on the HUD (**Elemental Palate** advancement) and grants damage resistances once attuned.
7. **Prepare for mob events:** Combine marinated cuts and Monster Stock into **Event Platters** (**Set the Table**) or four-serving **Placeable Feasts** (**Feast Before Fury**), and feed Farmer's Delight crops or meals to nearby Lycanites livestock, pets, and mounts.

---

## Advancements

Lycanite Delight adds six advancements under the **Field Dressing** root tab (plus 41 recipe-book unlock advancements—covering all 28 Cooking Pot recipes, 12 cut-cooking groups, and `Elemental Spice` crafting—as you pick up key ingredients):

| Advancement | Parent | How to Unlock |
|---|---|---|
| **Field Dressing** | *(Root)* | Obtain any of the 12 raw prepared cuts or `Cooked Cephignis Fillet`. |
| **Stockmaker** | Field Dressing | Obtain `Monster Stock`. |
| **Elemental Palate** | Field Dressing | Eat any of the 5 elemental marinated/cured cuts. |
| **Set the Table** | Stockmaker | Obtain any of the 4 Event Platter bowl dishes. |
| **Dungeon Pantry** | Field Dressing | Open a dungeon-family chest populated by Lycanite Delight's pantry loot modifier. |
| **Feast Before Fury** | Field Dressing | Place any of the 4 Feast blocks (`Dragonfire Banquet`, `Abyssal Seafood Platter`, `Shadow Supper`, `Lushstone Garden Pie`). |

---

## Next Steps

- [Butchery & Cuts](BUTCHERY_AND_CUTS.md) — Every cutting board recipe, knife-kill drop, quality tier, and cut stat.
- [Cooking & Feasts](COOKING_AND_FEASTS.md) — Monster Stock, Elemental Spice, Marinades, Hero Dishes, Treats, Event Platters, Feasts, and Effect Harmonization.
- [Elemental Attunement](ELEMENTAL_ATTUNEMENT.md) — All seven cuisines, palate thresholds, HUD, and elemental payoffs.
- [Diets, Feeding & Ecology](DIETS_AND_ECOLOGY.md) — Creature diets, favorite foods, pet/mount feeding, Kitchen Warmth, Spriggans, and dungeon loot.
