# Lycanite Delight

Comprehensive integration and compatibility strategy for **Lycanites Mobs** and **Farmer's Delight**.

Working title: **Lycanite Delight**  
Recommended mod id: `lycanitesdelight`  
Recommended namespace: `lycanitesdelight`

> **Implementation status (as of `0.4.1`).** This is the design ground-truth — it describes the
> *full envisioned* mod, most of which is still deferred. For what has actually shipped, see
> [`CHANGELOG.md`](CHANGELOG.md); the shipped mod targets Forge 1.20.1 (not the 1.16.5/1.21.1
> tracks discussed in §1) against Lycanites Mobs `0.0.9-alpha`+ and Farmer's Delight `1.3.2`.
> Roadmap status markers are in §16. Where this document and the CHANGELOG disagree on what is
> built, the CHANGELOG wins.

## 1. Source Context

This strategy is based on the local repositories:

- Lycanites Mobs: `/home/joshua/Documents/GitHub/LycanitesMobs/`
- Farmer's Delight: `/home/joshua/Documents/GitHub/FarmersDelight/`

The two checked-out repositories are not currently on the same Minecraft generation:

- Lycanites Mobs is Forge `1.16.5`, version `1.16.5-2.3.3.4`, Java 8, Forge `36.2.33`.
- Farmer's Delight is NeoForge `1.21.1`, version `1.3.2`, Java 21, NeoForge `21.1.219`.

That means the integration should be designed as a **compatibility layer with version tracks**, not as one source set that directly compiles against both current repositories.

Recommended tracks:

- `forge-1.16.5`: primary implementation track for the checked-out Lycanites Mobs repo. Use the corresponding legacy Farmer's Delight API/release for Minecraft 1.16.5.
- `neoforge-1.21.1`: future-facing track for the checked-out Farmer's Delight repo. This requires either a Lycanites Mobs port, a compatibility shim, or a separate spiritual successor data model.
- `shared-data`: recipes, tags, loot rules, item taxonomy, balance tables, translations, and documentation generated into each target version with version-aware serializers.

## 2. Product Vision

Lycanite's Delight should make Lycanites Mobs feel like it belongs in Farmer's Delight's cooking, farming, pantry, kitchen, and food-buff ecosystem, while making Farmer's Delight feel consequential in a world full of exotic mobs, creature diets, dungeon threats, mounts, pets, and elemental effects.

The best result is not just "Lycanites meats can be cooked in a pot." The integration should create a loop where:

- dangerous hunts produce meaningful ingredients;
- peaceful Lycanites livestock becomes a real farm branch;
- Farmer's Delight kitchens become survival infrastructure against Lycanites events;
- Lycanites diets, treats, taming, mounts, and pet management benefit from proper cooking;
- dungeons and mob events become sources of rare pantry ingredients;
- food effects complement Lycanites' elemental effects without trivializing combat.

Core design phrase: **monster ecology through cuisine**.

## 3. Goals

1. Make every Lycanites raw and cooked meat compatible with Farmer's Delight's cooking, cutting, tags, feasts, and food classification.
2. Give Farmer's Delight crops, meals, compost, knives, cooking pots, stoves, baskets, cabinets, and pet foods meaningful Lycanites interactions.
3. Preserve both mods' identities: Lycanites remains dangerous, elemental, and creature-driven; Farmer's Delight remains practical, cozy, and kitchen-centered.
4. Prefer datapack recipes and tags where possible. Use code only for behavior that data cannot express.
5. Provide strong JEI/EMI visibility and CraftTweaker hooks so modpack authors can tune recipes and loot.
6. Avoid hard crashes when optional integrations are absent. The actual compatibility jar can require both mods, but its internal integrations should degrade cleanly around JEI, EMI, AppleSkin, CraftTweaker, and other optional helpers.
7. Support server play: no client-only assumptions in recipe, loot, effect, entity, or config logic.

## 4. Non-Goals

- Do not rewrite either mod's core food system.
- Do not rebalance all Lycanites mob stats.
- Do not replace Lycanites treats, saddles, soulstones, or equipment progression; add culinary alternatives and supporting routes.
- Do not make rare Lycanites drops easily farmable through cooking.
- Do not make Farmer's Delight meals mandatory for ordinary Lycanites progression. They should be excellent, not required.
- Do not add a large number of decorative blocks in the first release unless they support a real loop.

## 5. Integration Pillars

### 5.1 Butchery and Preparation

Farmer's Delight's cutting board and knives are the natural bridge between hunted creatures and usable ingredients.

Implementation:

- Add cutting recipes for Lycanites raw meats.
- Add cutting recipes for selected cooked meats.
- Add knife-sensitive loot modifiers for extra cuts, hides, shells, scales, glands, or bones.
- Add optional higher-yield recipes when the player uses stronger knives or has Fortune.

Data surfaces:

- Farmer's Delight cutting recipes use `type: "farmersdelight:cutting"`.
- Cutting tools should accept both `farmersdelight:item_ability` with `knife_dig` and `c:tools/knife`.
- Output supports up to four chance results.

Example pattern:

```json
{
  "type": "farmersdelight:cutting",
  "ingredients": [{ "item": "lycanitesmobs:raw_maka_meat" }],
  "tool": [
    { "type": "farmersdelight:item_ability", "action": "knife_dig" },
    { "tag": "c:tools/knife" }
  ],
  "result": [
    { "item": { "id": "lycanitesdelight:maka_ribs", "count": 2 } },
    { "item": { "id": "farmersdelight:minced_beef", "count": 1 }, "chance": 0.35 }
  ]
}
```

Version note:

- `1.21.1` Farmer's Delight uses `id` inside item stack JSON.
- `1.16.5` recipes will need legacy item stack shapes and legacy Forge conditions.

### 5.2 Cuisine and Food Effects

Lycanites Mobs already defines strong custom food items such as `battle_burrito`, `seashell_maki`, `caecilian_ramen`, `devil_lasagna`, `tropical_curry`, `blood_chili`, `bulwark_burger`, `moss_pie`, `pale_soup`, `paleo_salad`, `peaks_kebab`, `explorers_risotto`, and `lapis_fish_and_chips`.

Farmer's Delight should become the preferred crafting path for these foods:

- Keep legacy shapeless recipes as fallback only if Farmer's Delight is absent.
- When Farmer's Delight is loaded, replace or supplement with cooking pot, skillet, cutting board, and feast recipes.
- Make recipe complexity match food strength. Strong Lycanites foods already provide major buffs, so they should require real preparation.

Effect principle:

- Farmer's Delight meals often provide `nourishment`.
- Lycanites foods use effects such as strength, absorption, resistance, regeneration, rejuvenation, immunization, cleansed, leech, swiftswimming, and elemental protection.
- Do not stack all of these freely. Use effect families, cooldowns, or recipe tiering to prevent one meal from becoming a complete boss kit.

Recommended food tiers:

- Tier 0: raw/cooked cuts, no special preparation.
- Tier 1: simple handheld foods, light effects, short duration.
- Tier 2: cooking pot meals, `nourishment` plus one Lycanites-themed effect.
- Tier 3: plated meals and feasts, long preparation, group-serving utility, strong but narrow buffs.
- Tier 4: event/boss banquet foods, rare ingredients, cooldown, limited stack size, advancement-gated visibility.

### 5.3 Diet and Feeding

Lycanites creatures use diet tags such as:

- `lycanitesmobs:diet_carnivore`
- `lycanitesmobs:diet_piscivore`
- `lycanitesmobs:diet_herbivore`
- `lycanitesmobs:diet_fungivore`
- `lycanitesmobs:diet_frugivore`
- `lycanitesmobs:diet_insectivore`
- `lycanitesmobs:diet_geovore`
- `lycanitesmobs:diet_detritivore`
- `lycanitesmobs:diet_exudativore`
- `lycanitesmobs:diet_venevore`

Farmer's Delight foods should populate these tags carefully:

- `diet_carnivore`: bacon, cooked bacon, beef patty, chicken cuts, cooked chicken cuts, minced beef, ham, smoked ham, barbecue stick, hamburgers, bacon sandwiches, meat dumplings, meat stews.
- `diet_piscivore`: cod slices, salmon slices, cooked fish slices, fish stew, cod roll, salmon roll, grilled salmon, squid ink pasta, kelp rolls when paired with fish.
- `diet_herbivore`: cabbage, tomato, onion, rice, cabbage leaf, mixed salad, vegetable soup, ratatouille, vegetable noodles.
- `diet_fungivore`: mushroom rice, mushroom stew, mushroom colonies, brown/red mushrooms, Farmer's Delight mushroom colony items.
- `diet_frugivore`: fruit salad, apple pie slices, sweet berry cheesecake slices, glow berry custard.
- `diet_exudativore`: honey cookies, honey glazed ham, sugar, honey bottle, veshoney integrations.
- `diet_detritivore`: organic compost, rotten tomato, rotten flesh compost recipes, stale monster scraps.
- `diet_venevore`: poisoned monster cuts, venom gland preparations, suspicious stew variants.

Rules:

- Add complete meals to diets only if they make ecological sense. A carnivore should not eat vegetable noodles just because it is a prepared meal.
- Add high-tier meals sparingly to avoid making farmable Lycanites creatures too easy to heal or breed.
- Use custom `lycanitesdelight:*` tags as an intermediate layer so pack authors can override without editing base mod tags directly.

Example:

```json
{
  "replace": false,
  "values": [
    "#lycanitesdelight:foods/herbivore_meals",
    "farmersdelight:cabbage",
    "farmersdelight:tomato",
    "farmersdelight:onion",
    "farmersdelight:vegetable_soup"
  ]
}
```

### 5.4 Farming and Husbandry

Lycanites peaceful or farmable creatures should interact with Farmer's Delight systems as true livestock alternatives.

Initial targets from the Lycanites data:

- `maka`: farmable herbivore, plains/savanna livestock, drops leather and raw/cooked maka meat.
- `aspid`: farmable fungivore, swamp/mushroom livestock, poison-themed drops and meat.
- `silex`: aquatic food source, should connect to rice, kelp, and fish dishes.
- `ika`, `krake`: seafood branches.
- `yale`, `bobeko`, `arisaur`, `jouste`: biome-specific meat and ranching branches.

Farmer's Delight support:

- Crops become valid diet foods.
- Rich Soil increases the value of supporting these creatures but should not automatically bypass Lycanites spawn or breed limits.
- Baskets can collect dropped farm outputs but should not vacuum rare equipment parts.
- Cabinets should have optional visual/thematic recipe families for storing treats, saddles, pantry items, and creature-specific foods.

Code feature: **feeding memory**

- When a farmable Lycanites creature is fed a high-quality Farmer's Delight meal matching its diet, apply a short non-stacking `well_fed` capability.
- `well_fed` effects:
  - small healing pulse;
  - reduced panic duration;
  - improved breeding readiness if the creature is already farmable;
  - no direct rare drop boost.
- The state should save to NBT with a short duration and clear on world reload if expired.

### 5.5 Treats, Taming, and Mount Support

Lycanites creature types generate treat items, and Farmer's Delight has dog food, horse feed, and entity tags for feeding support in current versions.

Integration strategy:

- Keep Lycanites treats as the canonical taming item.
- Add cooking pot recipes that craft Lycanites treats from Farmer's Delight ingredients.
- Add optional "hearty treat" variants where one cooked recipe produces the normal treat plus a temporary feeding buff.
- In modern tracks, tag compatible Lycanites tameable entities into Farmer's Delight feeding tags where applicable:
  - `farmersdelight:dog_food_users` for combat pets that behave like loyal companions.
  - `farmersdelight:horse_feed_users` for mountable creatures.
  - `farmersdelight:horse_feed_tempted` for mountable creatures that should follow horse feed.

Do not let generic dog food tame Lycanites creatures. It can heal and buff already-owned pets if tagged.

Treat recipe examples:

- Beast Treat: cooked meat, cabbage leaf, bone meal, wheat dough.
- Reptile Treat: egg, cooked jouste/arisaur meat, tomato, slime ball.
- Aquatic Treat: rice, kelp, cooked silex/ika meat, fish slice.
- Insect Treat: honey, mushroom, cooked concapede meat, sugar.
- Plant Treat: compost, cabbage, onion, spriggan root if available.
- Dragon Treat: blaze powder, cooked exotic meat, tomato sauce, magma cream.
- Demon Treat: nether salad, blood chili component, cooked demon-themed meat.

### 5.6 Kitchens as Survival Infrastructure

Farmer's Delight blocks should matter tactically in Lycanites-heavy worlds.

Potential interactions:

- Lit stoves and campfire heat sources count as "kitchen warmth" for short-range comfort effects.
- Meals eaten within a kitchen area grant slightly longer Farmer's Delight nourishment, but not stronger Lycanites boss buffs.
- Grue and darkness pressure should be mitigated by proper kitchen lighting but not fully disabled.
- Cinder/fire spawns around large uncontrolled fires should not punish normal stoves at full Lycanites rates. Add a config gate for whether stove heat can contribute to fire spawner logic.
- Crop harvesting can still trigger Spriggans, but mature Farmer's Delight crops on Rich Soil should have a lower nuisance rate and a higher rare "protective Spriggan" chance if the player has recently composted or replanted.

Kitchen detection should be conservative:

- Count a cooking pot, stove/campfire, cutting board, and storage block within a small radius.
- Avoid ticking expensive scans. Cache per chunk or use interaction-triggered checks.
- Never run client-only block checks for server behavior.

### 5.7 Dungeon and Loot Integration

Lycanites dungeons should contain food stories:

- ruined kitchens in dungeon rooms;
- monster larders;
- abandoned field rations;
- rare feast rooms;
- pantry chests with Farmer's Delight ingredients;
- cursed banquet tables in demonic/aberrant/shadow themes.

Implementation:

- Add loot table injections into Lycanites dungeon chest pools where stable.
- Add Farmer's Delight ingredients to relevant Lycanites dungeon themes:
  - Lush: cabbage, onion, rice, wild crops, moss pie ingredients.
  - Desert: tomato, onion, jouste meat, cactus-related recipes.
  - Ashen/Demonic: nether salad, blood chili, cooked demon-themed ingredients.
  - Shadow/Aberrant: pale soup, suspicious stews, cleansing ingredients.
  - Vespid Hive: honey, veshoney, wax, insect proteins.

Balance rules:

- Dungeons can give prepared meals, but rare boss foods should appear as ingredients or one serving, not stacks.
- Food loot should reduce attrition, not remove danger.
- Pantry loot should be themed and predictable enough for players to learn.

### 5.8 Mob Event Integration

Lycanites mob events are one of the strongest places to make Farmer's Delight relevant.

Event response foods:

- `Roasting`: fire resistance meals, searing tacos, smoked meats.
- `Tsunami` and aquatic events: swiftswimming, water breathing, seafood meals.
- `Subzero` and `Winter's Grasp`: warm stews, hot cocoa, frost resistance foods.
- `Root Riot`: vegetable meals, plant treats, compost interactions.
- `The Swarm`: insect bait, honey smoke, vespid repellents.
- `Shadow Games`: glow berry custard, cleansing soups, night vision tradeoffs.
- `Black Plague`: immunizer recipes, broth, cleansing meals.

Optional feature: **Event Platters**

- A platter is a feast-like block prepared before an event.
- It gives a short local aura or lets players take servings.
- It is expensive and stationary, so it helps defended bases without trivializing exploration.

Example platters:

- Stormwatch Chowder: water/frost response.
- Emberguard Roast: fire response.
- Nightwatch Custard: shadow response.
- Plague Doctor Broth: poison/plague response.

### 5.9 Elemental Cuisine

Lycanites elements should influence food design.

Element-to-cuisine map:

- Fire/Lava/Nether: chili, tacos, smoked dishes, heat resistance.
- Frost: chilled desserts, bobeko/wendigo routes, anti-freeze meals.
- Water: maki, ramen, seafood stew, swimming effects.
- Poison/Acid: risky antidote foods, venom cooking, immunization.
- Earth/Quake: hearty stews, root vegetables, knockback resistance.
- Shadow/Void: pale soups, glow foods, fear resistance.
- Light/Order: cleansing foods, regeneration, stability.
- Chaos/Arcane: unpredictable but controlled "wild magic" meals with cooldowns.
- Fae/Arbour: plant meals, compost, regeneration, crop interactions.

Use narrow effects:

- One elemental resistance or utility per dish.
- Avoid multi-effect immunity bundles.
- For risky ingredients, include a chance of nausea, hunger, poison, instability, or aphagia unless properly cooked.

### 5.10 Fluids and Exotic Ingredients

Lycanites includes exotic fluids and materials such as `veshoney`, `vesspoison`, `sharacid`, `rabbitooze`, `ooze`, `moglava`, and elemental fires/clouds.

Integration ideas:

- Veshoney becomes a honey-family ingredient for sweets and exudivore diets.
- Vesspoison becomes a risky venom ingredient that must be neutralized in a cooking pot with milk, broth, or cleansing crystal.
- Sharacid can be used for pickling only through protected containers; direct eating is harmful.
- Rabbitooze can create strange gelatin desserts or bouncy pet treats.
- Moglava can act as a high-risk heat source in special recipes, not as a normal Farmer's Delight stove input without safeguards.

Implementation caution:

- Do not make harmful fluids usable in ordinary cooking recipes unless the result clearly communicates risk.
- Bucket/container returns must be explicit.
- Fluids should be gated by tags and configs because fluid APIs differ significantly across Minecraft versions.

## 6. Item and Recipe Plan

### 6.1 New Ingredients

Minimal first-release ingredient set:

- `maka_ribs`
- `aspid_cutlet`
- `silex_fillet`
- `ika_tentacle`
- `krake_steak`
- `concapede_segment`
- `jouste_haunch`
- `arisaur_steak`
- `bobeko_chop`
- `yale_shank`
- `monster_stock`
- `venom_reduction`
- `veshoney_glaze`
- `elemental_spice`

Avoid adding a unique sliced item for every meat if it does not support a recipe family. Use tags for broad equivalence.

### 6.2 New Meals

Core meals:

- Maka Rib Plate: hearty livestock meal, absorption, nourishment.
- Aspid Cutlet with Mushrooms: poison-themed but safe when cooked, brief immunization.
- Silex Rice Bowl: aquatic staple, water breathing or swiftswimming.
- Ika Ink Noodles: extension of squid ink pasta, short night vision or swiftswimming.
- Krake Chowder: strong seafood stew, long nourishment.
- Concapede Skewers: insectivore/carnivore crossover, speed or haste.
- Jouste Chili: desert field food, heat resistance.
- Arisaur Tomato Stew: reptile ranching meal, regeneration.
- Bobeko Frost Pot Pie: cold-biome meal, freeze resistance.
- Yale Shepherd's Pie: farm feast, absorption.
- Vespid Honey Ham: feast, exudivore tie-in.
- Monster Stock: base ingredient for soups, broths, and treat recipes.

Upgrade existing Lycanites foods into Farmer's Delight routes:

- `battle_burrito`: cooking pot or crafting with prepared cuts, tomato, onion, dough, and spice.
- `seashell_maki`: rice, kelp, cooked ika/silex, optional veshoney glaze.
- `caecilian_ramen`: noodles, monster stock, aquatic meat, egg.
- `devil_lasagna`: pasta, tomato sauce, demon/hell ingredient, cheese-compatible tag if present.
- `blood_chili`: tomato sauce, onion, monster stock, spicy meat, optional vampire/leech component.
- `bulwark_burger`: bun/dough, heavy meat, cabbage, tomato.
- `tropical_curry`: rice, tropical fruit, cooked meat, spice.
- `moss_pie`: pie crust, mushrooms, plant ingredients.
- `pale_soup`: cleansing broth, bone, mushroom, shadow ingredient.
- `paleo_salad`: cabbage, ancient meat, egg, tomato.
- `peaks_kebab`: skewered highland meats and vegetables.
- `explorers_risotto`: rice, mushroom, stock, dungeon herb.
- `lapis_fish_and_chips`: fish slices, potato, lapis/blue garnish as a novelty gate.

### 6.3 Feasts

Feasts should be placeable blocks only after the base integration proves stable.

Candidate feasts:

- Vespid Honey Glazed Roast
- Dragonfire Banquet
- Abyssal Seafood Platter
- Lushstone Garden Pie
- Battle Burrito Tray
- Shadow Supper

Feast rules:

- 4 to 8 servings.
- Bowl or plate return where appropriate.
- Cannot stack high-tier effects from multiple servings within a short period.
- Should have loot-table support like Farmer's Delight plated foods.

### 6.4 Cutting Board Recipes

Initial recipe groups:

- Raw meat to prepared cuts.
- Cooked meat to sliced portions.
- Lycanites equipment parts to salvage fragments only where already allowed by Lycanites recipes.
- Vespid wax/propolis to Farmer's Delight-compatible wax/honey derivatives.
- Mushrooms and plant drops to Farmer's Delight crop ingredients.

Do not let cutting board recipes bypass equipment-part progression. If an equipment part is currently broken down by a Lycanites recipe, mirror that recipe as a cutting-board or workstation recipe only with equivalent or lower output.

### 6.5 Cooking Pot Recipes

Cooking pot recipes should be the primary route for:

- soups;
- stews;
- stock;
- ramen;
- chili;
- curries;
- antidotes;
- pet meals;
- event response platters.

Recipe shape:

```json
{
  "type": "farmersdelight:cooking",
  "experience": 1.0,
  "cookingtime": 200,
  "recipe_book_tab": "meals",
  "ingredients": [
    { "tag": "lycanitesdelight:foods/prepared_monster_meat" },
    { "item": "farmersdelight:tomato_sauce" },
    { "tag": "c:crops/onion" },
    { "item": "minecraft:bowl" }
  ],
  "result": {
    "id": "lycanitesdelight:monster_stew",
    "count": 1
  }
}
```

### 6.6 Skillet and Stove Recipes

Use skillets/stoves for:

- searing cutlets;
- roasting kebabs;
- quick field meals;
- smoked versions of Lycanites meat;
- emergency anti-event foods that are weaker than pot meals.

Do not require a cooking pot for all recipes. Some Lycanites exploration loops need fast food.

## 7. Tag Strategy

### 7.1 Common Food Tags

Add Lycanites meat to `c:` tags where semantically correct.

Suggested mapping:

- `raw_maka_meat`, `raw_yale_meat`, `raw_bobeko_meat`: `c:foods/raw_beef` or a new `c:foods/raw_red_meat`.
- `raw_arisaur_meat`, `raw_jouste_meat`, `raw_kathoga_meat`: `c:foods/raw_poultry` only if introduced; otherwise `lycanitesdelight:foods/raw_reptile_meat`.
- `raw_silex_meat`, `raw_ika_meat`, `raw_krake_meat`: `c:foods/safe_raw_fish` only for safe raw fish-like foods; otherwise `lycanitesdelight:foods/raw_seafood`.
- `raw_concapede_meat`: `lycanitesdelight:foods/raw_insect_meat`.
- `raw_chupacabra_meat`, `raw_aspid_meat`: `lycanitesdelight:foods/raw_predator_meat` or `raw_venomous_meat`.

Avoid forcing every monster meat into vanilla beef/chicken tags. Over-broad tags will create weird recipes in other mods.

### 7.2 Farmer's Delight Tags

Populate:

- `farmersdelight:meals`
- `farmersdelight:snacks`
- `farmersdelight:feasts`
- `farmersdelight:pies`
- `farmersdelight:sweets`
- `farmersdelight:drinks`
- `farmersdelight:serving_containers`
- `farmersdelight:flat_on_cutting_board`
- `farmersdelight:tools/knives` only for actual knife items if any are added.

### 7.3 Lycanites Diet Tags

Use bridge tags:

- `lycanitesdelight:diets/carnivore_fd`
- `lycanitesdelight:diets/piscivore_fd`
- `lycanitesdelight:diets/herbivore_fd`
- `lycanitesdelight:diets/fungivore_fd`
- `lycanitesdelight:diets/frugivore_fd`
- `lycanitesdelight:diets/exudativore_fd`
- `lycanitesdelight:diets/detritivore_fd`
- `lycanitesdelight:diets/venevore_fd`

Then include these bridge tags from Lycanites diet tags. This keeps the compatibility layer easy to audit.

## 8. Loot Strategy

### 8.1 Creature Drops

Use loot modifiers or entity drop events to add cooking-specific extras when:

- the attacker uses a knife;
- the creature is not a boss unless explicitly configured;
- the player has not already received an equivalent drop through Lycanites default drops;
- the drop is culinary, not a rare equipment part.

Examples:

- Knife on Maka: chance for extra ribs.
- Knife on Aspid: chance for venom gland or aspid cutlet.
- Knife on Silex/Ika/Krake: fillets/tentacles.
- Fire-killed meat: cooked versions should still work with Farmer's Delight recipes.

### 8.2 Dungeon Loot

Add themed food loot to:

- Lycanites dungeon chests;
- structure larders;
- boss preparation rooms;
- ruined campsite rooms;
- event reward pools.

Use low counts and themed pools rather than generic random food.

### 8.3 Kitchen Loot

Farmer's Delight village compost piles and kitchens can occasionally contain:

- local creature diet hints;
- basic treat ingredients;
- field guide pages;
- region-specific prepared foods.

This creates discovery without requiring documentation.

## 9. Behavior Features Requiring Code

### 9.1 Advanced Feeding Bridge

Add an event handler for entity interaction:

- Detect compatible Lycanites creature.
- Detect Farmer's Delight food item.
- Resolve item diet tags.
- If the creature accepts the diet, apply feed/heal/breed behavior through Lycanites APIs or safe event equivalents.
- Respect owner checks for tamed pets.
- Respect cooldowns and configs.

Risk:

- Lycanites `1.16.5` internals use custom entity classes and JSON-loaded diets. Do not assume modern entity tags exist.

### 9.2 Pet Food Bridge

In modern versions, Farmer's Delight dog food and horse feed are tag-driven through entity type tags.

Add:

- Lycanites owned combat pets to dog food users if safe.
- Lycanites mounts to horse feed users.
- Lycanites mount candidates to horse feed tempted only if it does not conflict with Lycanites taming behavior.

For `1.16.5`, implement equivalent logic through Forge interaction events.

### 9.3 Kitchen Warmth and Event Prep

Add a server-side kitchen detector:

- Trigger on eating a meal, using a cooking block, or placing/removing a kitchen block.
- Search small radius for cooking pot, heat source, cutting board, and storage.
- Cache result per position for a short time.
- Apply only modest bonuses.

### 9.4 Crop and Compost Interactions

Lycanites has a `crop` spawner with a low chance to spawn Spriggans on crop interaction.

Recommended compatibility:

- Farmer's Delight crops count as crop-spawner sources.
- Rich Soil reduces nuisance spawns by default.
- Organic Compost increases rare beneficial plant interaction chances.
- Root Riot event can temporarily override reductions.

### 9.5 Effect Harmonization

Add a food effect manager:

- Prevent redundant Lycanites and Farmer's Delight effects from stacking into absurd duration.
- Keep `nourishment` as the baseline meal identity.
- Put Lycanites effects into categories: offense, defense, movement, cleanse, elemental.
- Allow one major category from food at a time unless config says otherwise.

## 10. Configuration

> **`0.2.0` note:** the list below is the *envisioned* config surface. Options for unshipped
> features (pet/horse feeding, treats, kitchen warmth, crop/spawner, dungeon loot) were **not**
> shipped as no-ops — they return with their features. The diet-tag bridge is static tag data,
> retuned via datapack rather than a runtime toggle. See `CHANGELOG.md` (Removed) and the
> generated `lycanitesdelight-server.toml` for the actual shipped keys.

Server config:

- `enableButcheryLoot`: default `true`.
- `knifeLootMultiplier`: default `1.0`.
- `enableDietTagBridge`: default `true`.
- `enableTreatRecipes`: default `true`.
- `enablePetFoodBridge`: default `true`.
- `enableHorseFeedBridge`: default `true`.
- `enableKitchenWarmth`: default `true`.
- `enableCropSpawnerCompatibility`: default `true`.
- `richSoilSprigganChanceMultiplier`: default `0.5`.
- `stovesTriggerFireSpawners`: default `false`.
- `enableDungeonFoodLoot`: default `true`.
- `balance.enableEventPlatters`: default `true`. (A deprecated `world.enableEventPlatters` shim is
  still honored, so a `false` set under 0.1.x keeps platters disabled after upgrade.)
- `foodEffectStackingMode`: `strict`, `moderate`, `free`; default `moderate`.
- `bossFoodCooldownSeconds`: default `180`.

Client config:

- `showFlavorTooltips`: default `true`.
- `showDietTooltips`: default `true`.
- `showCreatureFoodHints`: default `true`.
- `showEventFoodHints`: default `true`.
- `showButcheryTooltips`: default `true`.

Pack config/data:

- All diet assignments should be datapack-editable.
- All recipes should be datapack-editable.
- Loot modifiers should be conditionally loadable.
- JEI/EMI categories should reflect disabled recipes.

## 11. Compatibility With Optional Mods

### 11.1 JEI and EMI

Farmer's Delight already has JEI and EMI integrations. Lycanite's Delight should add:

- Butchery info pages.
- Diet tag displays.
- Event-response food uses.
- Treat cooking recipes.
- Feast serving recipes.
- Warning markers for risky foods.

### 11.2 CraftTweaker

Expose managers or documented recipe IDs for:

- adding/removing Lycanite's Delight cooking recipes;
- editing diet bridge tags;
- editing event platter recipes;
- disabling knife loot per creature;
- changing cooldowns.

### 11.3 AppleSkin

If AppleSkin is present:

- show exact nutrition/saturation;
- show effect categories;
- mark cooldown-limited foods;
- show "best fed to" hints only if configured.

### 11.4 Create and Immersive Engineering

Farmer's Delight already has integration recipes for Create and Immersive Engineering.

Later optional expansions:

- Create mixing for monster stock and sauces.
- Create cutting for prepared monster cuts.
- Create filling for veshoney and venom reductions.
- Immersive Engineering crusher/squeezer support for shells, glands, seeds, and wax.

Do not include these in the first release unless the core bridge is stable.

## 12. Technical Architecture

### 12.1 Recommended Repository Layout

```text
LycanitesDelight/
  common-data/
    recipes/
    tags/
    loot/
    lang/
    balance/
  forge-1.16.5/
    src/main/java/
    src/main/resources/
  neoforge-1.21.1/
    src/main/java/
    src/main/resources/
  tools/
    generate_data.py
    validate_recipe_ids.py
  docs/
    design/
    balance/
```

The generator should output version-specific JSON because recipe item stack formats and condition syntax changed between Minecraft generations.

### 12.2 Dependencies

Forge `1.16.5` track:

- Required: Minecraft `1.16.5`, Forge `36.2.x`, Lycanites Mobs `2.3.3.x`, Farmer's Delight compatible with `1.16.5`.
- Java: 8.
- Use Forge events and legacy tags.

NeoForge `1.21.1` track:

- Required: Minecraft `1.21.1`, NeoForge `21.1.219+`, Farmer's Delight `1.3.2+`.
- Lycanites support requires a port/shim.
- Java: 21.
- Use modern data components, codecs, entity type tags, loot modifier codecs, and data generation.

### 12.3 Hard vs Optional Dependencies

Recommended packaging:

- The main compatibility jar should require both Lycanites Mobs and Farmer's Delight.
- Optional integrations with JEI, EMI, CraftTweaker, AppleSkin, Create, and Immersive Engineering should be optional.
- A separate datapack-only edition can support recipe/tag compatibility for pack authors who do not want code behavior.

### 12.4 Data Generation

Generate:

- item tags;
- block tags;
- entity type tags in modern track;
- cooking recipes;
- cutting recipes;
- crafting fallbacks;
- smelting/smoking/campfire recipes;
- loot modifiers;
- advancements;
- language entries;
- JEI/EMI descriptions where appropriate.

Validation:

- No generated recipe should reference a missing item.
- All bridge tags should exist even if empty.
- All recipes requiring optional items should be conditionally loaded.
- No circular ingredient dependencies.

## 13. Advancement and Discovery Plan

Advancement categories:

- Butcher's First Cut: use a knife on Lycanites meat.
- Monster Stock: cook stock from monster bones/meat.
- Rancher's Nerve: feed a farmable Lycanites creature a matching Farmer's Delight crop.
- Proper Treats: craft a Lycanites treat in a cooking pot.
- Feast Before Fury: place an event platter.
- Dungeon Pantry: find a themed food item in a Lycanites dungeon.
- Elemental Cuisine: eat one meal from each elemental family.
- Battle Banquet: prepare the upgraded Battle Burrito route.

Discovery should be mostly through JEI/EMI, advancements, and tooltips, not in-game tutorial text walls.

## 14. Balance Rules

Food strength budget:

- Simple cuts: nutrition 2-6, low saturation, no major effect.
- Cooked monster cuts: nutrition 6-10, saturation 0.6-0.9, one small effect if the source meat already had it.
- Pot meals: nutrition 10-14, high saturation, nourishment plus one thematic effect.
- Feasts: equivalent to strong Farmer's Delight feasts, but with cooldown on rare effects.
- Boss/event foods: strong, narrow, expensive, cooldown-limited.

Loot budget:

- Knife bonus drops should be common for food cuts but rare for special glands.
- Culinary drops should not replace Lycanites equipment part drops.
- Dungeon food should be useful immediately but not a major exploit source.

Mob behavior budget:

- Feeding should heal or calm but not pacify hostile mobs unless that is a creature-specific feature.
- Treat recipes can make taming more flavorful but should not lower Lycanites progression requirements.
- Kitchen bonuses should be local and temporary.

## 15. Testing Matrix

### 15.1 Data Tests

- Every generated recipe loads.
- Every generated tag loads.
- No missing item, block, entity, or effect references.
- Farmer's Delight recipe book categories are valid.
- Lycanites diet tags include Farmer's Delight foods only through bridge tags.

### 15.2 Gameplay Tests

- Cutting board processes each Lycanites raw meat.
- Cooking pot processes all integrated meals.
- Smoker/campfire/furnace compatibility remains intact.
- Knife loot fires only when intended.
- Creature feeding respects ownership, diet, cooldown, and farmable/tameable status.
- Dog food and horse feed bridge only affects intended entities.
- Rich Soil and Farmer's Delight crops do not create excessive Spriggan spawns.
- Dungeons generate without missing loot pools.
- Mob event platters work on dedicated server.

### 15.3 Multiplayer Tests

- Feeding syncs health/effects to clients.
- Cutting/cooking outputs are server-authoritative.
- Cooldowns cannot be bypassed by relogging.
- Config changes sync or are server-owned.
- No client-only class loads on dedicated server.

### 15.4 Compatibility Tests

- JEI present.
- EMI present.
- Neither JEI nor EMI present.
- AppleSkin present.
- CraftTweaker present.
- Only required mods present.
- Datapack reload after recipes/tags are edited.

### 15.5 Performance Tests

- Kitchen detection under many bases.
- Crop harvesting in large fields.
- Mob event with event platter nearby.
- Loot modifier overhead during mob farms.
- Tag lookups during repeated feeding.

## 16. Implementation Roadmap

> **Status (`0.2.0`):** Phase 0 **done** · Phase 1 **done** · Phase 2 **partial** ·
> Phase 3 **partial** · Phase 4 **partial**. Details per phase below.

### Phase 0: Audit and Shared Data Model — **done**

Deliverables:

- Full item taxonomy of Lycanites meats, meals, treats, fluids, and creature drops.
- Full Farmer's Delight tag/recipe mapping.
- Shared data generator.
- Balance spreadsheet.
- Datapack-only prototype.

Exit criteria:

- All bridge tags generated.
- No missing references.
- Existing recipes remain valid.

### Phase 1: Core Recipe and Tag Compatibility — **done**

Deliverables:

- Cooking pot recipes for major Lycanites foods.
- Cutting board recipes for all raw/cooked Lycanites meats.
- Farmer's Delight crop entries in Lycanites diet tags.
- Lycanites meat entries in common food tags where safe.
- JEI/EMI visibility through existing recipe systems.

Exit criteria:

- Players can hunt, butcher, cook, and eat Lycanites foods using Farmer's Delight workstations.
- No code behavior required beyond normal recipe loading.

### Phase 2: Loot, Feeding, and Pet Bridges — **partial**

Deliverables:

- Knife-sensitive creature loot. — **done** (via a `LivingDeathEvent` handler, not global loot
  modifiers: Lycanites bypasses the vanilla loot pipeline, so GLMs never fire).
- Feeding event bridge. — **done** (0.3.0, EXPERIMENTAL / runtime-unverified): heal + soothe on
  feeding a diet-matching meal, never taming.
- Dog food and horse feed compatibility. — **done** (0.3.0): pets/mounts join FD's
  `dog_food_users` / `horse_feed_users` entity-type tags; diet-themed treat recipes added.
- Config for all behavior. — **done** for shipped features.
- Tooltips for diets and butchery. — **done**.

Exit criteria:

- Food affects Lycanites creatures in controlled, testable ways.
- Dedicated server passes. — **blocked upstream**: Lycanites `0.0.9-alpha` loads a client-only
  class on the server dist and crashes before this mod's data loads.

### Phase 3: Dungeons and Mob Events — **done**

Deliverables:

- Dungeon pantry loot. — **done** (0.3.0, EXPERIMENTAL): themed food injected into vanilla
  dungeon-family chests via a global loot modifier (Lycanites ships no dungeon loot tables yet;
  datapack-retargetable).
- Event response foods. — **done** (marinades + platters).
- Event platters. — **done** (themed counter-buffs, cooldown, harmonizer, bowl return).
- Advancements. — **done** (6: Field Dressing, Stockmaker, Elemental Palate, Set the Table,
  Dungeon Pantry, Feast Before Fury).
- Themed loot/recipe documentation. — **done** (README/CHANGELOG).

Exit criteria:

- Lycanites events and dungeons interact with food loops without becoming easier by default.

### Phase 4: Advanced Ecology — **partial**

Deliverables:

- Kitchen warmth. — **done** (0.3.0, EXPERIMENTAL): a full-kitchen scan on eating grants a short
  nourishment extension.
- Crop/compost/Spriggan tuning. — **done** (0.3.0, EXPERIMENTAL): Rich Soil thins Spriggan nuisance
  spawns via `richSoilSprigganChanceMultiplier`.
- Elemental cuisine system. — **done** (all seven elements carry a payoff; marinades + attunement;
  0.3.0 adds Toxin coverage of Lycanites `acid`/`ooze` damage and an optional attunement HUD).
- Optional Create/IE integrations. — **deferred** (behind a stable core, §11.4).
- Feast blocks. — **done** (0.3.0): four placeable, servable feast blocks (Dragonfire Banquet,
  Abyssal Seafood Platter, Shadow Supper, Lushstone Garden Pie).

Exit criteria:

- The integration feels like a combined ecosystem rather than recipe glue.

## 17. Specific High-Value Feature Concepts

### 17.1 The Monster Stock System

Monster Stock is the base ingredient that turns random mob drops into cuisine.

Inputs:

- bones or bone meal;
- one prepared monster meat tag;
- onion or mushroom;
- water container;
- optional cleansing crystal for safe variants.

Outputs:

- `monster_stock`;
- `cleansed_stock`;
- `venomous_stock`;
- `fiery_stock`;
- `frost_stock`;

Use:

- soups;
- ramen;
- treat recipes;
- event platters;
- antidote foods.

### 17.2 Properly Cooked Treats

Instead of crafting treats as simple shapeless recipes, let players cook them.

Benefits:

- Farmer's Delight becomes relevant to Lycanites taming.
- Treat recipes can reflect diets.
- Modpack authors get clean recipe hooks.

Rules:

- Output is the existing Lycanites treat item.
- The recipe does not reduce the number of rare ingredients required.
- Optional high-quality variants apply a feeding buff, not a taming shortcut.

### 17.3 Elemental Marinades

Marinades convert risky monster meats into themed prepared ingredients.

Examples:

- Frost Marinade: bobeko/wendigo/frost ingredients, grants cold response.
- Fire Marinade: afrit/cinder/chili ingredients, grants fire response.
- Venom Cure Marinade: aspid/poison ingredient plus milk/cleansing, creates safe venom food.
- Shadow Brine: shadow ingredient plus glow berry, creates night response but mild nausea risk.

### 17.4 Farmstead Defense Meals

Meals that help a base survive mob events:

- They are cooked ahead of time.
- They provide local aura or takeable servings.
- They are expensive enough that players reserve them for events.
- They do not prevent spawns; they help players respond.

### 17.5 Creature-Specific Favorite Foods

A light preference layer on top of diets:

- Maka: cabbage, wheat, vegetable soup, yale shepherd-style meals.
- Aspid: mushrooms, mushroom rice, venom-neutralized cutlets.
- Silex: rice, kelp, fish stew.
- Ika: rice, kelp, squid ink pasta family.
- Bobeko: root vegetables, frost pot pie.
- Jouste: cactus-compatible desert meals, chili, tomato.
- Vespid: honey sweets and exudivore foods.

Favorite foods should improve healing or following, not bypass taming.

## 18. Risk Register

Version mismatch:

- Current repositories target different Minecraft eras.
- Mitigation: separate version tracks and shared data generation.

Overpowered meals:

- Lycanites foods already carry strong effects.
- Mitigation: effect categories, cooldowns, expensive recipes, config.

Tag pollution:

- Putting monster meat into common vanilla-like tags may create bad cross-mod recipes.
- Mitigation: use `lycanitesdelight` bridge tags and conservative `c:` mappings.

Spawn side effects:

- Farmer's Delight crops and stoves could unintentionally increase Lycanites spawns.
- Mitigation: config gates, multipliers, and explicit block allowlists.

Dedicated server crashes:

- Client render/tooltips or JEI classes loaded on server.
- Mitigation: physical-side separation and optional integration guards.

Datapack reload issues:

- Dynamic tags and recipes may reload while cached feeding data exists.
- Mitigation: invalidate caches on tag/recipe reload.

Loot exploits:

- Knife drops could be farmed too easily.
- Mitigation: creature allowlist, boss blacklist, chance caps, no rare equipment duplication.

## 19. Definition of Done

The first stable release is done when:

- All Lycanites meats have Farmer's Delight cooking/cutting paths.
- Major Lycanites prepared foods have cooking pot or equivalent Farmer's Delight recipes.
- Farmer's Delight crops and meals are included in Lycanites diet tags through auditable bridge tags.
- Knife butchery works for selected creatures without duplicating rare drops.
- Treat recipes integrate with Farmer's Delight without bypassing taming progression.
- JEI or EMI shows all recipes correctly.
- Dedicated server launches and runs gameplay tests.
- Config can disable every behavior feature.
- Modpack authors can override recipes, tags, and loot via datapacks.

The excellent release is done when:

- Dungeons contain themed pantry loot.
- Mob events have practical event foods or platters.
- Feeding and pet food bridges feel natural.
- Kitchen infrastructure matters during survival.
- Elemental cuisine creates interesting choices without becoming mandatory.

## 20. Recommended First Milestone

Build the first milestone as a **data-first compatibility pack**:

1. Generate bridge tags.
2. Add cutting recipes for every Lycanites raw meat.
3. Add cooking pot recipes for `battle_burrito`, `seashell_maki`, `caecilian_ramen`, `blood_chili`, `tropical_curry`, `moss_pie`, and `pale_soup`.
4. Add Farmer's Delight crops and meals to Lycanites diets through bridge tags.
5. Add conservative common food tags for Lycanites meats.
6. Add JEI/EMI-visible recipes using existing Farmer's Delight recipe types.
7. Test datapack reload and dedicated server startup.

After that is stable, add code behavior in the second milestone.
