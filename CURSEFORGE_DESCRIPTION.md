# Lycanite Delight

### Monster ecology through cuisine.

**Lycanite Delight** bridges **Lycanites Mobs** and **Farmer's Delight** so the beasts you hunt
become the dinner you cook. Hunt a monster, butcher its meat on a cutting board, simmer it in a
cooking pot, and eat the result to survive what the world throws at you next — then do it all
again, better.

This is a **compatibility mod**: it requires both Lycanites Mobs and Farmer's Delight, and makes
them feel like one ecosystem instead of two mods sharing a world.

---

## ✦ Features

**🔪 Butchery**
Every Lycanites raw and cooked meat has a knife cutting recipe into its own species-accurate cut —
Maka Ribs, Krake Steak, Ika Tentacle, Aspid Cutlet, Chupacabra Flank, Kathoga Loin, Cooked
Cephignis Fillet, and more. Land a clean **knife kill** and you'll field-dress **quality-graded**
cuts (Prime / Pristine, better with a sharper knife and Looting) plus creature byproducts like
venom reductions and veshoney — delivered through `LivingDropsEvent` for Lycanites Butchery and
Immersive Tanning compatibility.

**🍲 Cooking**
A keystone **Monster Stock** and **Elemental Spice** anchor a web of cooking-pot recipes, including
proper Farmer's Delight routes for Lycanites' own legendary foods — Battle Burrito, Seashell Maki,
Caecilian Ramen, Blood Chili, Tropical Curry, Moss Pie, and Pale Soup — plus diet-themed treats.

**🥩 Cuts & Serving Dishes**
Twelve raw and cooked meat pairs plus Cooked Cephignis Fillet share coordinated 16×16 art, with
furnace, smoker, and campfire recipes for the cooked cuts. Four placeable 3D feasts have matching
hitboxes and visible portions that disappear as you eat, returning one bowl on the final serving.
All 42 food/feast textures follow the same 16×16 style.

**🔥❄ Elemental Marinades**
Turn a prepared cut into a **Fire**, **Frost**, **Brine**, **Shade**, or **Venom-Cured** cut.
Marinades make risky meats safe and unlock elemental cuisine.

**🧭 Elemental Attunement**
Eat from one elemental cuisine and your palate **attunes** — a standing payoff that builds over a
couple of meals and fades over ~20 minutes. All seven cuisines are active: Fire, Frost, Tide,
Shade, and Hive resist their damage (fire, freezing, drowning, wither, stings); Toxin resists
`acid`/`ooze` damage and shrugs off poison; Verdant mends your wounds. Lean too hard into fire and
the cold bites deeper. Your menu becomes a strategy you carry into a mob event.

**🛡 Event Platters**
Cook a feast ahead of an event and eat a serving for its counter-buff: **Emberguard Roast**
(Fire Resistance), **Stormwatch Chowder** (Water Breathing), **Nightwatch Custard** (Night Vision),
or **Plague Doctor's Broth** (cleanses poison and wither, then Regeneration). Buffs share a
cooldown so no single meal is a complete boss kit — and you get the bowl back.

**🌱 Diet & Ecology**
Farmer's Delight crops and meals become real food for all ten Lycanites diets through clean,
pack-overridable bridge tags — plus per-creature favorite foods, pet/mount feeding support,
Kitchen Warmth, Rich Soil Spriggan thinning, dungeon pantry loot, and six advancements to guide
the loop.

---

## ✦ Requirements

- **Minecraft 1.20.1** · **Forge 47.2.20+** (`[47,)`) · **Java 17**
- **Lycanites Mobs** `0.0.9-alpha`+ (`[0.0.9-alpha,)`) — *required*
- **Farmer's Delight 1.3.2** (`[1.2,)`) — *required*
- Optional: JEI, EMI, AppleSkin, CraftTweaker

Both required mods must be installed. Lycanite Delight adds the connective tissue between them.

---

## ✦ For modpack authors

- Every recipe, tag, diet assignment, and loot table is **datapack-editable**.
- Cross-mod entries use auditable `lycanitesdelight:*` **bridge tags** — retune diets and cuisines
  without touching the base mods' files.
- Every behavior is **config-gated** (server config), including elemental attunement strength,
  butchery loot multiplier, and effect-stacking strictness.
- Optional **CraftTweaker** integration (`mods.lycanitesdelight.Butchery`) lets scripts toggle
  per-creature direct knife-kill drops with reload-safe undo support.

---

## ✦ Release notice

This is **0.4.1**. Build, data generation, recipe/tag/entity/loot validation, asset validation,
and validator unit tests passed; no in-game playtesting was run for this release. An upstream
issue in Lycanites Mobs (`0.0.9-alpha` and `0.1.0-alpha`) prevents dedicated-server boot until a
future upstream Lycanites build resolves it. See the changelog and GitHub for details.

**Source & issues:** https://github.com/MythicModder/LycaniteDelight
