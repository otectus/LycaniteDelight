# Loop-Closing Integration Mechanics — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the ship-now wave from `docs/superpowers/specs/2026-06-16-loop-integration-mechanics-design.md` — Elemental Marinades, Elemental Attunement, Butchery Depth, food-item Event Platters, Husbandry data, and effect-harmonization scaffolding — forging the hunt→butcher→cook→survive line into a loop.

**Architecture:** Pure-additive on the existing Forge 1.20.1 datagen-first codebase. New content registers through the existing `DeferredRegister`s; new data emits through the existing `GatherDataEvent` providers; new runtime behavior is **server-side, API-free** (reads our own item tags + vanilla damage-type tags; never imports Lycanites/FD classes outside a `bridge/` seam). Attunement state lives in the player's persistent NBT (no capability boilerplate, survives death/relog). Quality rides on item NBT (MC 1.20.1 predates data components — the spec's "data component" is realised as NBT, per spec §12 open question).

**Tech Stack:** Java 17, Forge 47.2.20, MC 1.20.1, Parchment mappings, ForgeGradle datagen, Forge Global Loot Modifiers (codec-based), ForgeConfigSpec.

**Verification harness (this environment):** `./gradlew build` (compile), `./gradlew runData` (regenerate + schema-check data), `python3 tools/validate_recipe_ids.py` (no missing item refs). **In-game runtime behaviour (damage reduction firing, loot modifier drops, eating buffs) is NOT verifiable here** — the client can't be launched and the dedicated server is blocked by the upstream Lycanites alpha crash. Tasks that add runtime behaviour are verified by *compile + datagen + code review*, and that limit is stated explicitly per task.

**Out of scope (deferred per spec §9/§11):** all 🔴 feeding/favorite *behaviour* (blocked by alpha crash), Lycanites-typed elemental-damage coverage, the placeable Event-Platter *block* + radiating aura (architecture rule forbids subclassing FD's `FeastBlock` outside `bridge/`; shipped here as feast-tier food items instead), Luring Aromas.

**Baseline:** `gradlew build` exits 0 and the validator passes (42 files, 70 ids) before any change.

---

## File Structure

**New files**
- `registry/LDElements.java` — the 7 cuisine/element enum + helpers (single source of truth for element↔tag↔damage mapping).
- `food/ElementalPalate.java` *(package `com.lycanitedelight.content.food`)* — read/write/decay of per-player attunement in persistent NBT.
- `event/LDAttunementHandler.java` *(new package `com.lycanitedelight.event`)* — Forge-bus server handlers: food-eaten accrual, tick decay, `LivingHurtEvent` damage modulation.
- `event/LDButcheryHandler.java` — quality-NBT eat bonus + (with the GLM) butchery drops.
- `loot/ButcheryModifier.java` *(new package `com.lycanitedelight.loot`)* — `IGlobalLootModifier` codec adding a quality-graded cut + byproduct on a knife kill.
- `registry/LDLoot.java` — `DeferredRegister` for the GLM codec.
- `data/LDCuisineTagProvider.java` — emits `cuisine/*`, `quality/prime`, `favorites/*` item tags.
- `data/LDGlobalLootModifierProvider.java` — emits the per-creature GLM JSONs.
- Textures: `assets/lycanitesdelight/textures/item/{fire,frost,water,shadow}_marinated_cut.png`, `venom_cured_cut.png`, and the platter items.

**Modified files**
- `registry/LDItems.java` — register marinade cuts + platter foods; extend `ALL`.
- `util/LDTags.java` — add `Cuisine`, `Quality`, `Favorites` tag-key holders.
- `config/LDConfig.java` — add the `attunement` config block.
- `registry/LDEffects.java` — add the four event-counter effects.
- `data/LDRecipeProvider.java` — marinade + platter cooking recipes; add marinades/platters to existing cooking inputs where relevant.
- `data/LDDietBridgeProvider.java` — add marinades/platters to `PREPARED_MONSTER_MEAT`/diet tags.
- `data/LDLangProvider.java` — names + flavor + effect names + element tooltip keys.
- `data/LDDataGenerator.java` — register the two new providers.
- `client/tooltip/LDTooltipHandler.java` — element-palate line on cuisine foods; quality line on graded cuts.
- `LycaniteDelight.java` — register `LDLoot`.
- `README.md` — status update.

---

## WAVE A — Elemental Marinades + tags + content (🟢 data, fully verifiable)

### Task A1: Element model (single source of truth)

**Files:** Create `src/main/java/com/lycanitedelight/registry/LDElements.java`

- [ ] **Step 1: Write the enum.** It binds each element to its cuisine tag path, its display key, and (where applicable) the vanilla damage-type tag it resists and its opposite.

```java
package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/** Element families for cuisine + attunement (spec §4.2). Single source of truth. */
public enum LDElements {
    FIRE  ("fire",   DamageTypeTags.IS_FIRE,     "frost"),
    FROST ("frost",  DamageTypeTags.IS_FREEZING, "fire"),
    WATER ("water",  null,                       null),
    SHADOW("shadow", null,                       null),
    POISON("poison", null,                       null),
    NATURE("nature", null,                       null),
    SWARM ("swarm",  null,                       null);

    public final String id;
    @Nullable public final TagKey<DamageType> resistsDamage; // vanilla coverage only (§4.4)
    @Nullable public final String oppositeId;                // Fire⇄Frost only (§4.2)

    LDElements(String id, @Nullable TagKey<DamageType> resistsDamage, @Nullable String oppositeId) {
        this.id = id; this.resistsDamage = resistsDamage; this.oppositeId = oppositeId;
    }

    public TagKey<Item> cuisineTag() {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),
                new ResourceLocation(LycaniteDelight.MOD_ID, "cuisine/" + id));
    }

    @Nullable public LDElements opposite() {
        if (oppositeId == null) return null;
        for (LDElements e : values()) if (e.id.equals(oppositeId)) return e;
        return null;
    }
}
```

- [ ] **Step 2: Compile.** `JAVA_HOME=/usr/lib/jvm/java-17-openjdk ./gradlew compileJava -q` → BUILD SUCCESSFUL.
- [ ] **Step 3: Commit** (skip if not a git repo): `git add -A && git commit -m "feat: element family model for cuisine/attunement"`

### Task A2: Marinade tag-key holders

**Files:** Modify `src/main/java/com/lycanitedelight/util/LDTags.java`

- [ ] **Step 1:** Add three holders alongside `Diets`/`Foods`:

```java
    public static final class Cuisine {
        public static final TagKey<Item> FIRE   = item("cuisine/fire");
        public static final TagKey<Item> FROST  = item("cuisine/frost");
        public static final TagKey<Item> WATER  = item("cuisine/water");
        public static final TagKey<Item> SHADOW = item("cuisine/shadow");
        public static final TagKey<Item> POISON = item("cuisine/poison");
        public static final TagKey<Item> NATURE = item("cuisine/nature");
        public static final TagKey<Item> SWARM  = item("cuisine/swarm");
    }

    public static final class Quality {
        public static final TagKey<Item> PRIME = item("quality/prime");
    }

    public static final class Favorites {
        public static final TagKey<Item> MAKA   = item("favorites/maka");
        public static final TagKey<Item> ASPID  = item("favorites/aspid");
        public static final TagKey<Item> SILEX  = item("favorites/silex");
        public static final TagKey<Item> IKA    = item("favorites/ika");
        public static final TagKey<Item> BOBEKO = item("favorites/bobeko");
        public static final TagKey<Item> JOUSTE = item("favorites/jouste");
    }
```

- [ ] **Step 2: Compile** → SUCCESSFUL. **Step 3: Commit.**

### Task A3: Marinade + platter items

**Files:** Modify `src/main/java/com/lycanitedelight/registry/LDItems.java`

- [ ] **Step 1:** Add marinated cuts (edible, T1 per §14) and platter foods after the ingredients block, and a `marinade(...)` helper. Marinated cuts: nutrition 6, sat 0.6. Platters: nutrition 8, sat 0.8 (feast-tier handhelds; the block version is deferred).

```java
    // ---- Elemental marinated cuts (Tier 1; safe-ified + element-gateway, §5.1/§17.3) ----
    public static final RegistryObject<Item> FIRE_MARINATED_CUT   = marinade("fire_marinated_cut");
    public static final RegistryObject<Item> FROST_MARINATED_CUT  = marinade("frost_marinated_cut");
    public static final RegistryObject<Item> WATER_MARINATED_CUT  = marinade("water_marinated_cut");
    public static final RegistryObject<Item> SHADOW_MARINATED_CUT = marinade("shadow_marinated_cut");
    public static final RegistryObject<Item> VENOM_CURED_CUT      = marinade("venom_cured_cut");

    // ---- Event platters (feast-tier food items; block deferred, spec §5.2) ----
    public static final RegistryObject<Item> EMBERGUARD_ROAST   = platter("emberguard_roast");
    public static final RegistryObject<Item> STORMWATCH_CHOWDER = platter("stormwatch_chowder");
    public static final RegistryObject<Item> NIGHTWATCH_CUSTARD = platter("nightwatch_custard");
    public static final RegistryObject<Item> PLAGUE_DOCTOR_BROTH= platter("plague_doctor_broth");

    private static RegistryObject<Item> marinade(String name) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().food(
                new FoodProperties.Builder().nutrition(6).saturationMod(0.6f).build())));
    }
    private static RegistryObject<Item> platter(String name) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().stacksTo(16).food(
                new FoodProperties.Builder().nutrition(8).saturationMod(0.8f).build())));
    }
```

- [ ] **Step 2:** Extend the `ALL` array to include all nine new items (append after `ELEMENTAL_SPICE`):

```java
            MONSTER_STOCK, VENOM_REDUCTION, VESHONEY_GLAZE, ELEMENTAL_SPICE,
            FIRE_MARINATED_CUT, FROST_MARINATED_CUT, WATER_MARINATED_CUT, SHADOW_MARINATED_CUT, VENOM_CURED_CUT,
            EMBERGUARD_ROAST, STORMWATCH_CHOWDER, NIGHTWATCH_CUSTARD, PLAGUE_DOCTOR_BROTH
```

- [ ] **Step 3: Compile** → SUCCESSFUL (creative tab + model/lang providers iterate `ALL`, so they pick these up automatically). **Step 4: Commit.**

### Task A4: Textures for the nine new items

**Files:** Create 9 PNGs under `src/main/resources/assets/lycanitesdelight/textures/item/`

- [ ] **Step 1:** Generate by recoloring the FD `milk_bottle` vial (marinades) and FD bowls (platters), reusing the technique from the existing ingredient vials. Marinades recolor to their element hue (fire=red-orange, frost=cyan, water=blue, shadow=violet-black, venom_cured=pale-green). Platters reuse FD bowl dishes (`beef_stew`/`fish_stew`/`glow_berry_custard`/`bone_broth`) tinted to theme. Script pattern (PIL), run from a temp dir with the jars extracted:

```python
import colorsys
from PIL import Image
def recolor(src,out,hue,sat):
    im=Image.open(src).convert('RGBA'); px=im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=px[x,y]
            if a==0 or r>b: continue          # keep transparent + red-dominant cork
            _,l,_=colorsys.rgb_to_hls(r/255,g/255,b/255)
            nr,ng,nb=colorsys.hls_to_rgb(hue,l,sat)
            px[x,y]=(int(nr*255),int(ng*255),int(nb*255),a)
    im.save(out)
# marinades from milk_bottle: fire .02/.80, frost .50/.55, water .60/.70, shadow .78/.45, venom_cured .30/.45
```

Platters: copy FD bowl PNGs directly (emberguard←beef_stew, stormwatch←fish_stew, nightwatch←glow_berry_custard, plague_doctor←bone_broth) as a best-guess, matching the earlier texture pass.

- [ ] **Step 2: Verify** all 9 exist and are 16×16: `for f in fire_marinated_cut frost_marinated_cut water_marinated_cut shadow_marinated_cut venom_cured_cut emberguard_roast stormwatch_chowder nightwatch_custard plague_doctor_broth; do identify .../$f.png; done` → each `16x16`.
- [ ] **Step 3: Commit.**

### Task A5: Marinade + platter cooking recipes

**Files:** Modify `src/main/java/com/lycanitedelight/data/LDRecipeProvider.java`

- [ ] **Step 1:** In `buildCooking()`, append marinade recipes (FD cooking pot; cut + element ingredient → marinated cut). Every referenced id already exists (validator-safe):

```java
        // Elemental marinades (§17.3) — convert a prepared cut into an element-attuned cut.
        cooking("fire_marinated_cut", 200, 0.5f, "misc", null, ld("fire_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:blaze_powder"), item(LD + ":elemental_spice"));
        cooking("frost_marinated_cut", 200, 0.5f, "misc", null, ld("frost_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:snowball"), item(LD + ":elemental_spice"));
        cooking("water_marinated_cut", 200, 0.5f, "misc", null, ld("water_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:kelp"), item(LD + ":monster_stock"));
        cooking("shadow_marinated_cut", 200, 0.5f, "misc", null, ld("shadow_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:glow_berries"), item(LD + ":monster_stock"));
        cooking("venom_cured_cut", 200, 0.5f, "misc", "minecraft:bucket", ld("venom_cured_cut"), 1,
                item(LD + ":venom_reduction"), item("minecraft:milk_bucket"), item(LD + ":monster_stock"));
```

- [ ] **Step 2:** Append the four platter recipes (feast-tier; marinated cut + stock + theme ingredient → platter, bowl-returned):

```java
        // Event platters (§5.8) — cooked ahead of an event, eaten for the counter buff.
        cooking("emberguard_roast", 400, 2.0f, "meals", "minecraft:bowl", ld("emberguard_roast"), 2,
                item(LD + ":fire_marinated_cut"), item(LD + ":monster_stock"), item(FD + ":tomato_sauce"), item("minecraft:blaze_powder"));
        cooking("stormwatch_chowder", 400, 2.0f, "meals", "minecraft:bowl", ld("stormwatch_chowder"), 2,
                item(LD + ":water_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:kelp"), item(FD + ":cooked_rice"));
        cooking("nightwatch_custard", 400, 2.0f, "meals", "minecraft:bowl", ld("nightwatch_custard"), 2,
                item(LD + ":shadow_marinated_cut"), item("minecraft:glow_berries"), item("minecraft:egg"), item("minecraft:sugar"));
        cooking("plague_doctor_broth", 400, 2.0f, "meals", "minecraft:bowl", ld("plague_doctor_broth"), 2,
                item(LD + ":venom_cured_cut"), item(LD + ":monster_stock"), item("minecraft:milk_bucket"), item("minecraft:brown_mushroom"));
```

(Add `cooked_rice` to the validator vanilla/FD set if flagged — it is an FD item, already known.)

- [ ] **Step 3: Commit.** (Datagen is run/verified in Task F1.)

### Task A6: Cuisine + favorites + prepared-meat tag population

**Files:** Create `src/main/java/com/lycanitedelight/data/LDCuisineTagProvider.java`; modify `LDDietBridgeProvider.java`

- [ ] **Step 1:** Create the provider (mirrors `LDDietBridgeProvider`'s structure; `addOptional` for cross-mod ids):

```java
package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.util.LDTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.CompletableFuture;

/** Cuisine (attunement), quality, and favorite-food bridge tags (spec §4.2, §6.1, §17.5). */
public final class LDCuisineTagProvider extends ItemTagsProvider {
    public LDCuisineTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                                @Nullable ExistingFileHelper efh) {
        super(output, lookup, blockTags, LycaniteDelight.MOD_ID, efh);
    }

    @Override protected void addTags(HolderLookup.Provider p) {
        add(LDTags.Cuisine.FIRE,   ld("fire_marinated_cut"), ld("emberguard_roast"), lm("blood_chili"), lm("tropical_curry"));
        add(LDTags.Cuisine.FROST,  ld("frost_marinated_cut"), ld("bobeko_chop"));
        add(LDTags.Cuisine.WATER,  ld("water_marinated_cut"), ld("stormwatch_chowder"), lm("seashell_maki"), lm("caecilian_ramen"),
                                   ld("silex_fillet"), ld("ika_tentacle"), ld("krake_steak"));
        add(LDTags.Cuisine.SHADOW, ld("shadow_marinated_cut"), ld("nightwatch_custard"), lm("pale_soup"));
        add(LDTags.Cuisine.POISON, ld("venom_cured_cut"), ld("plague_doctor_broth"), ld("venom_reduction"), ld("aspid_cutlet"));
        add(LDTags.Cuisine.NATURE, lm("moss_pie"), fd("mixed_salad"), fd("vegetable_soup"), fd("cabbage_rolls"));
        add(LDTags.Cuisine.SWARM,  ld("veshoney_glaze"), fd("honey_cookie"), fd("honey_glazed_ham"));

        add(LDTags.Quality.PRIME); // populated at runtime via NBT, not by items; tag exists for pack authors (§6.1)

        add(LDTags.Favorites.MAKA,   fd("cabbage"), fd("vegetable_soup"), fd("mixed_salad"));
        add(LDTags.Favorites.ASPID,  fd("mushroom_rice"), item("minecraft:brown_mushroom"), ld("venom_cured_cut"));
        add(LDTags.Favorites.SILEX,  fd("rice"), item("minecraft:kelp"), fd("fish_stew"));
        add(LDTags.Favorites.IKA,    fd("rice"), item("minecraft:kelp"), fd("kelp_roll"));
        add(LDTags.Favorites.BOBEKO, fd("cabbage"), ld("frost_marinated_cut"));
        add(LDTags.Favorites.JOUSTE, fd("tomato"), ld("jouste_haunch"), lm("blood_chili"));
    }

    private void add(TagKey<Item> tag, String... ids) {
        var a = tag(tag);
        for (String id : ids) a.addOptional(new ResourceLocation(id));
    }
    private static String ld(String p){return LycaniteDelight.MOD_ID+":"+p;}
    private static String lm(String p){return "lycanitesmobs:"+p;}
    private static String fd(String p){return "farmersdelight:"+p;}
    private static String item(String f){return f;}
}
```

- [ ] **Step 2:** In `LDDietBridgeProvider.addTags`, add the five marinated cuts + venom_cured to `PREPARED_MONSTER_MEAT`, and `venom_cured_cut` to `VENEVORE_FD`:

```java
        food(LDTags.Foods.PREPARED_MONSTER_MEAT,
                ld("maka_ribs"), ld("yale_shank"), ld("bobeko_chop"), ld("arisaur_steak"),
                ld("jouste_haunch"), ld("silex_fillet"), ld("ika_tentacle"), ld("krake_steak"),
                ld("concapede_segment"), ld("aspid_cutlet"),
                ld("fire_marinated_cut"), ld("frost_marinated_cut"), ld("water_marinated_cut"),
                ld("shadow_marinated_cut"), ld("venom_cured_cut"));
```
and append `ld("venom_cured_cut")` to the `VENEVORE_FD` call.

- [ ] **Step 3:** Register the provider in `LDDataGenerator.gatherData` (server side, after the diet provider — it also needs `blockTags.contentsGetter()`):

```java
        gen.addProvider(server, (DataProvider.Factory<LDCuisineTagProvider>) out ->
                new LDCuisineTagProvider(out, lookup, blockTags.contentsGetter(), efh));
```

- [ ] **Step 4: Compile** → SUCCESSFUL. **Step 5: Commit.**

### Task A7: Lang for the nine items

**Files:** Modify `src/main/java/com/lycanitedelight/data/LDLangProvider.java`

- [ ] **Step 1:** Add display names + flavor lines (after the existing items):

```java
        add(LDItems.FIRE_MARINATED_CUT.get(), "Fire-Marinated Cut");
        add(LDItems.FROST_MARINATED_CUT.get(), "Frost-Marinated Cut");
        add(LDItems.WATER_MARINATED_CUT.get(), "Brine-Marinated Cut");
        add(LDItems.SHADOW_MARINATED_CUT.get(), "Shade-Marinated Cut");
        add(LDItems.VENOM_CURED_CUT.get(), "Venom-Cured Cut");
        add(LDItems.EMBERGUARD_ROAST.get(), "Emberguard Roast");
        add(LDItems.STORMWATCH_CHOWDER.get(), "Stormwatch Chowder");
        add(LDItems.NIGHTWATCH_CUSTARD.get(), "Nightwatch Custard");
        add(LDItems.PLAGUE_DOCTOR_BROTH.get(), "Plague Doctor's Broth");

        flavor("fire_marinated_cut", "Steeped in blaze and spice. The pot can barely hold its heat.");
        flavor("frost_marinated_cut", "Packed in rime. It numbs the tongue before it feeds the gut.");
        flavor("water_marinated_cut", "Brined deep and kelp-wrapped. It tastes of the cold below.");
        flavor("shadow_marinated_cut", "Cured in glow and gloom. Eat it before the dark games begin.");
        flavor("venom_cured_cut", "Milk-drawn and broth-washed. The toxin is gone. Probably.");
        flavor("emberguard_roast", "Set out before the Roasting. Courage you can carve.");
        flavor("stormwatch_chowder", "A bowl against the tide. The watch eats before the wave.");
        flavor("nightwatch_custard", "Glows faintly in the dark. So do the things it wards.");
        flavor("plague_doctor_broth", "Bitter, cleansing, certain. The broth that walks among the sick.");
```

- [ ] **Step 2:** Add element-tooltip + effect strings (used by Waves B/D):

```java
        add("tooltip.lycanitesdelight.palate.fire", "Builds Fire palate");
        add("tooltip.lycanitesdelight.palate.frost", "Builds Frost palate");
        add("tooltip.lycanitesdelight.palate.water", "Builds Tide palate");
        add("tooltip.lycanitesdelight.palate.shadow", "Builds Shade palate");
        add("tooltip.lycanitesdelight.palate.poison", "Builds Toxin palate");
        add("tooltip.lycanitesdelight.palate.nature", "Builds Verdant palate");
        add("tooltip.lycanitesdelight.palate.swarm", "Builds Hive palate");
        add("tooltip.lycanitesdelight.quality.prime", "Prime cut");
        add("tooltip.lycanitesdelight.quality.pristine", "Pristine cut");
```

- [ ] **Step 3: Compile. Step 4: Commit.**

---

## WAVE B — Elemental Attunement (🟡 server-side, API-free; runtime behaviour NOT verifiable here)

### Task B1: Attunement config block

**Files:** Modify `src/main/java/com/lycanitedelight/config/LDConfig.java`

- [ ] **Step 1:** Add fields to `Server` and an `attunement` push block:

```java
        public final ForgeConfigSpec.BooleanValue enableElementalAttunement;
        public final ForgeConfigSpec.BooleanValue attunementVulnerability;
        public final ForgeConfigSpec.DoubleValue attunementDecayPerSecond;
        public final ForgeConfigSpec.IntValue attunementThresholdT1;
        public final ForgeConfigSpec.IntValue attunementThresholdT2;
        public final ForgeConfigSpec.IntValue attunementPerMeal;
        public final ForgeConfigSpec.IntValue attunementMax;
```
```java
            b.push("attunement");
            enableElementalAttunement = b.define("enableElementalAttunement", true);
            attunementVulnerability = b.comment("Fire/Frost opposite-element vulnerability at T2.").define("attunementVulnerability", true);
            attunementDecayPerSecond = b.defineInRange("attunementDecayPerSecond", 1.0, 0.0, 100.0);
            attunementThresholdT1 = b.defineInRange("attunementThresholdT1", 30, 1, 100000);
            attunementThresholdT2 = b.defineInRange("attunementThresholdT2", 80, 1, 100000);
            attunementPerMeal = b.defineInRange("attunementPerMeal", 15, 1, 100000);
            attunementMax = b.defineInRange("attunementMax", 120, 1, 100000);
            b.pop();
```

- [ ] **Step 2: Compile. Step 3: Commit.**

### Task B2: ElementalPalate (persistent-NBT state)

**Files:** Create `src/main/java/com/lycanitedelight/content/food/ElementalPalate.java`

- [ ] **Step 1:** Store a float per element under the player's persistent NBT (survives death/relog, no capability registration).

```java
package com.lycanitedelight.content.food;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Per-player elemental attunement, persisted in the player's NBT (spec §4). Server-side. */
public final class ElementalPalate {
    private ElementalPalate() {}
    private static final String ROOT = LycaniteDelight.MOD_ID + ":palate";

    private static CompoundTag tag(Player p) {
        CompoundTag data = p.getPersistentData();
        CompoundTag root = data.getCompound(ROOT);
        if (!data.contains(ROOT)) data.put(ROOT, root);
        return root;
    }

    public static float get(Player p, LDElements e) { return tag(p).getFloat(e.id); }

    public static void add(Player p, LDElements e, float amount) {
        float max = LDConfig.SERVER.attunementMax.get();
        tag(p).putFloat(e.id, Math.min(max, Math.max(0f, get(p, e) + amount)));
    }

    /** Decay every element toward 0; call on a server tick. */
    public static void decay(Player p, float perTick) {
        CompoundTag t = tag(p);
        for (LDElements e : LDElements.values()) {
            float v = t.getFloat(e.id);
            if (v > 0f) t.putFloat(e.id, Math.max(0f, v - perTick));
        }
    }

    /** 0 = none, 1 = T1 reached, 2 = T2 reached. */
    public static int tier(Player p, LDElements e) {
        float v = get(p, e);
        if (v >= LDConfig.SERVER.attunementThresholdT2.get()) return 2;
        if (v >= LDConfig.SERVER.attunementThresholdT1.get()) return 1;
        return 0;
    }
}
```

- [ ] **Step 2: Compile. Step 3: Commit.**

### Task B3: Attunement handlers (accrual, decay, damage)

**Files:** Create `src/main/java/com/lycanitedelight/event/LDAttunementHandler.java`

- [ ] **Step 1:** Forge-bus, server-only handlers. Accrual on finishing a cuisine-tagged food; decay on a throttled player tick; resistance/vulnerability on `LivingHurtEvent`.

```java
package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.food.ElementalPalate;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDAttunementHandler {
    private LDAttunementHandler() {}

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        ItemStack stack = event.getItem();
        int perMeal = LDConfig.SERVER.attunementPerMeal.get();
        for (LDElements e : LDElements.values()) {
            if (stack.is(e.cuisineTag())) ElementalPalate.add(p, e, perMeal);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.level().isClientSide) return;
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (event.player.tickCount % 20 != 0) return; // once/sec
        ElementalPalate.decay(event.player, LDConfig.SERVER.attunementDecayPerSecond.get().floatValue());
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        for (LDElements e : LDElements.values()) {
            if (e.resistsDamage == null) continue;
            if (event.getSource().is(e.resistsDamage)) {
                int t = ElementalPalate.tier(p, e);
                if (t >= 1) event.setAmount(event.getAmount() * (t == 2 ? 0.6f : 0.8f)); // -40% / -20%
            }
            // opposite-element vulnerability (Fire⇄Frost, §4.2/§4.5)
            LDElements opp = e.opposite();
            if (opp != null && LDConfig.SERVER.attunementVulnerability.get()
                    && event.getSource().is(e.resistsDamage) && ElementalPalate.tier(p, opp) >= 2) {
                event.setAmount(event.getAmount() * 1.25f);
            }
        }
    }
}
```

- [ ] **Step 2: Compile** → SUCCESSFUL.
- [ ] **Step 3: Verification note.** Runtime firing (eating accrues, decay, damage cut) is NOT testable in this environment (no client/server). Verified by compile + review. Logic review checklist: server-side guard present; config-gated; once/sec decay; resist factors 0.8/0.6; vuln ×1.25 at T2 only.
- [ ] **Step 4: Commit.**

### Task B4: Element tooltip on cuisine foods

**Files:** Modify `src/main/java/com/lycanitedelight/client/tooltip/LDTooltipHandler.java`

- [ ] **Step 1:** After the flavor block, append a palate line if the stack is in any `cuisine/*` tag and `showDietTooltips` is on:

```java
        if (LDConfig.CLIENT.showDietTooltips.get()) {
            for (com.lycanitedelight.registry.LDElements e : com.lycanitedelight.registry.LDElements.values()) {
                if (event.getItemStack().is(e.cuisineTag())) {
                    event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.palate." + e.id)
                            .withStyle(ChatFormatting.BLUE));
                    break;
                }
            }
        }
```

- [ ] **Step 2: Compile. Step 3: Commit.**

---

## WAVE C — Butchery Depth (🟡 GLM + NBT; loot firing NOT verifiable here)

### Task C1: GLM codec registry

**Files:** Create `src/main/java/com/lycanitedelight/registry/LDLoot.java`; modify `LycaniteDelight.java`

- [ ] **Step 1:** Create the DeferredRegister:

```java
package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.loot.ButcheryModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class LDLoot {
    private LDLoot() {}
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, LycaniteDelight.MOD_ID);

    public static final RegistryObject<Codec<ButcheryModifier>> BUTCHERY =
            REGISTRY.register("butchery", () -> ButcheryModifier.CODEC);
}
```

- [ ] **Step 2:** In `LycaniteDelight` constructor, after the other registers: `LDLoot.REGISTRY.register(modBus);`
- [ ] **Step 3: Compile** (will fail until C2 defines `ButcheryModifier.CODEC` — expected; do C2 then compile).

### Task C2: ButcheryModifier

**Files:** Create `src/main/java/com/lycanitedelight/loot/ButcheryModifier.java`

- [ ] **Step 1:** Codec-based modifier. On a kill where the tool is a knife and config is on, add the configured `bonus` cut with a `quality` NBT (computed from tool — diamond/netherite → higher) and the configured `byproduct` at a chance. Entity matching is done by the GLM JSON's loot conditions (data), so no Lycanites import here.

```java
package com.lycanitedelight.loot;

import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.util.LDTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public class ButcheryModifier extends LootModifier {
    public static final Codec<ButcheryModifier> CODEC = RecordCodecBuilder.create(inst ->
            LootModifier.codecStart(inst).and(inst.group(
                    ForgeRegistries.ITEMS.getCodec().fieldOf("bonus").forGetter(m -> m.bonus),
                    ForgeRegistries.ITEMS.getCodec().fieldOf("byproduct").forGetter(m -> m.byproduct),
                    Codec.FLOAT.fieldOf("byproduct_chance").forGetter(m -> m.byproductChance)
            )).apply(inst, ButcheryModifier::new));

    private final Item bonus;
    private final Item byproduct;
    private final float byproductChance;

    public ButcheryModifier(LootItemCondition[] conditions, Item bonus, Item byproduct, float byproductChance) {
        super(conditions);
        this.bonus = bonus; this.byproduct = byproduct; this.byproductChance = byproductChance;
    }

    @NotNull @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!LDConfig.SERVER.enableButcheryLoot.get()) return loot;
        ItemStack tool = ctx.getParamOrNull(LootContextParams.TOOL);
        if (tool == null || !tool.is(net.minecraftforge.common.Tags.Items.TOOLS_KNIVES)) return loot;
        double mult = LDConfig.SERVER.knifeLootMultiplier.get();

        ItemStack cut = new ItemStack(bonus);
        int quality = qualityFromTool(tool, ctx);
        if (quality > 0) cut.getOrCreateTag().putInt("ld_quality", quality);
        loot.add(cut);

        if (ctx.getRandom().nextFloat() < byproductChance * mult) loot.add(new ItemStack(byproduct));
        return loot;
    }

    private static int qualityFromTool(ItemStack tool, LootContext ctx) {
        int q = 0;
        if (tool.getItem() instanceof TieredItem ti) {
            Tier t = ti.getTier();
            if (t.getLevel() >= 3) q = 2;        // diamond/netherite -> pristine
            else if (t.getLevel() >= 2) q = 1;   // iron -> prime
        }
        if (ctx.getRandom().nextFloat() < 0.15f && q < 2) q++; // fortune-ish jitter
        return q;
    }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
```

(Import `net.minecraft.util.random` not needed; `ObjectArrayList` is `it.unimi.dsi.fastutil.objects.ObjectArrayList` — add that import. Knife tag: Forge `Tags.Items.TOOLS_KNIVES` = `forge:tools/knives`, matching the recipe gate.)

- [ ] **Step 2: Compile** → SUCCESSFUL (with the two fastutil/Tags imports).
- [ ] **Step 3: Commit.**

### Task C3: Per-creature GLM JSON provider

**Files:** Create `src/main/java/com/lycanitedelight/data/LDGlobalLootModifierProvider.java`; register in `LDDataGenerator`

- [ ] **Step 1:** Use Forge's `GlobalLootModifierProvider`. Each entry adds an `EntityKilledByKnifeCondition`-style gate via `LootTableIdCondition` on the creature's loot table (data-only entity match — no import). Byproducts reuse existing items (aspid→venom_reduction, vespid→veshoney_glaze, others→extra fillet/cut).

```java
package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.loot.ButcheryModifier;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

public final class LDGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public LDGlobalLootModifierProvider(PackOutput output) { super(output, LycaniteDelight.MOD_ID); }

    @Override protected void start() {
        entry("maka",      "maka",      LDItems.MAKA_RIBS.get(),      LDItems.MAKA_RIBS.get(),  0.0f);
        entry("aspid",     "aspid",     LDItems.ASPID_CUTLET.get(),   LDItems.VENOM_REDUCTION.get(), 0.25f);
        entry("silex",     "silex",     LDItems.SILEX_FILLET.get(),   LDItems.SILEX_FILLET.get(), 0.20f);
        entry("ika",       "ika",       LDItems.IKA_TENTACLE.get(),   LDItems.IKA_TENTACLE.get(), 0.20f);
        entry("krake",     "krake",     LDItems.KRAKE_STEAK.get(),    LDItems.KRAKE_STEAK.get(),  0.15f);
        entry("yale",      "yale",      LDItems.YALE_SHANK.get(),     LDItems.YALE_SHANK.get(),   0.0f);
        entry("jouste",    "jouste",    LDItems.JOUSTE_HAUNCH.get(),  LDItems.JOUSTE_HAUNCH.get(),0.0f);
        entry("arisaur",   "arisaur",   LDItems.ARISAUR_STEAK.get(),  LDItems.ARISAUR_STEAK.get(),0.0f);
        entry("bobeko",    "bobeko",    LDItems.BOBEKO_CHOP.get(),    LDItems.BOBEKO_CHOP.get(),  0.0f);
        entry("concapede", "concapede", LDItems.CONCAPEDE_SEGMENT.get(), LDItems.CONCAPEDE_SEGMENT.get(), 0.0f);
    }

    private void entry(String name, String entityPath, net.minecraft.world.item.Item bonus,
                       net.minecraft.world.item.Item byproduct, float chance) {
        add("butchery_" + name, new ButcheryModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(new ResourceLocation("lycanitesmobs", "entities/" + entityPath)).build()
        }, bonus, byproduct, chance));
    }
}
```

(If a Lycanites loot-table id is not `entities/<name>`, the condition simply never matches — non-fatal; refine paths when the alpha stabilises. Note this in the verification step.)

- [ ] **Step 2:** Register in `LDDataGenerator`: `gen.addProvider(server, (DataProvider.Factory<LDGlobalLootModifierProvider>) LDGlobalLootModifierProvider::new);`
- [ ] **Step 3: Compile** → SUCCESSFUL.
- [ ] **Step 4: Verification note.** Loot firing is NOT verifiable here. The exact Lycanites loot-table paths are a best-guess and may need adjustment post-alpha-fix; mismatch is non-fatal (condition just won't match). Verified by compile + datagen emitting valid JSON.
- [ ] **Step 5: Commit.**

### Task C4: Quality NBT — tooltip + eat bonus

**Files:** Modify `client/tooltip/LDTooltipHandler.java`; create `event/LDButcheryHandler.java`

- [ ] **Step 1 (tooltip):** In `LDTooltipHandler.onTooltip`, after the flavor line, if the stack has `ld_quality` NBT show Prime/Pristine:

```java
        var t = event.getItemStack().getTag();
        if (t != null && t.contains("ld_quality") && LDConfig.CLIENT.showButcheryTooltips.get()) {
            int q = t.getInt("ld_quality");
            String key = q >= 2 ? "tooltip.lycanitesdelight.quality.pristine" : "tooltip.lycanitesdelight.quality.prime";
            event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
        }
```

- [ ] **Step 2 (eat bonus):** Create the handler — eating a graded cut adds a brief saturation top-up scaled by quality:

```java
package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDButcheryHandler {
    private LDButcheryHandler() {}

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        var tag = event.getItem().getTag();
        if (tag == null || !tag.contains("ld_quality")) return;
        int q = tag.getInt("ld_quality");
        if (q <= 0) return;
        p.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, q - 1)); // 1 tick, amplifier by grade
    }
}
```

- [ ] **Step 3: Compile** → SUCCESSFUL. **Step 4: Commit.**

---

## WAVE D — Effect harmonization scaffolding (🟡)

### Task D1: Wire EffectFamily/StackingMode into the eat path

**Files:** Create `src/main/java/com/lycanitedelight/content/food/FoodEffectHarmonizer.java`

- [ ] **Step 1:** A pure helper the (future) meal-effect application calls: given the player's already-applied LD effect families this tick and the config mode, decide whether a new family may apply. Today only attunement + quality saturation exist, so this is scaffolding with a unit-style self-check.

```java
package com.lycanitedelight.content.food;

import com.lycanitedelight.config.LDConfig;
import java.util.EnumSet;
import java.util.Set;

/** Gatekeeps stacking of major effect families per meal (spec §9.5). */
public final class FoodEffectHarmonizer {
    private FoodEffectHarmonizer() {}

    /** @return true if {@code candidate} may apply given families already granted this meal. */
    public static boolean allows(Set<EffectFamily> already, EffectFamily candidate) {
        return switch (LDConfig.SERVER.foodEffectStackingMode.get()) {
            case FREE -> true;
            case MODERATE -> already.isEmpty() || already.contains(candidate);
            case STRICT -> already.isEmpty();
        };
    }

    public static Set<EffectFamily> newBudget() { return EnumSet.noneOf(EffectFamily.class); }
}
```

- [ ] **Step 2: Compile** → SUCCESSFUL.
- [ ] **Step 3: Self-check (logic review):** FREE always true; MODERATE allows same-family re-grant + first family; STRICT only first. Matches §9.5. (No live effects route through it yet; it is the documented seam for Wave-staged meals.)
- [ ] **Step 4: Commit.**

---

## WAVE F — Full verification

### Task F1: Regenerate data + validate + build

- [ ] **Step 1: Datagen.** `JAVA_HOME=/usr/lib/jvm/java-17-openjdk ./gradlew runData --console=plain -q` → BUILD SUCCESSFUL; new files appear under `src/generated/resources` (cuisine/favorites/quality tags, marinade + platter recipes, GLM JSONs, item models, lang).
- [ ] **Step 2: Validate refs.** `python3 tools/validate_recipe_ids.py` → `PASS — no missing item references` (count rises from 70). If a new id is missing, fix the reference (typo) or add the FD/vanilla id to the validator allowlist.
- [ ] **Step 3: Full build.** `./gradlew build --console=plain -q` → BUILD SUCCESSFUL; jar in `build/libs/`.
- [ ] **Step 4: Commit** the regenerated `src/generated/resources`.

### Task F2: Status + memory

- [ ] **Step 1:** Update `README.md` "Status" — move the relevant items from "Not yet built" to a new "Second Milestone (in progress)" list reflecting what shipped (marinades, attunement, butchery GLM, platter foods, cuisine/favorites tags, harmonizer seam), and note runtime behaviour is unverified pending the alpha server fix.
- [ ] **Step 2:** Append a memory pointer if a durable, non-obvious fact emerged (e.g., "MC 1.20.1 has no data components — quality rides on item NBT").
- [ ] **Step 3: Commit.**

---

## Self-Review

**Spec coverage:** §4 Attunement → Wave B (B1–B4). §5.1 Marinades → A3/A5/A6. §5.2 Platters (food-item MVP) → A3/A5/A6/A7; block deferred (stated). §6 Butchery quality+byproducts → Wave C. §7 Husbandry *data* (favorites + prepared tags) → A6; behaviour deferred (🔴, stated). §8 Harmonization → Wave D. §9 sequencing (element ahead of feeding) → honoured by building B/C now, leaving 🔴 out. Out-of-scope items enumerated in the header match spec §11.

**Placeholder scan:** No "TBD/TODO"; every code step shows real code; repeated registration lines are spelled out, not "similar to". Verification steps that can't run in-env say so explicitly rather than faking a pass.

**Type consistency:** `ElementalPalate.tier/get/add/decay`, `LDElements.cuisineTag/resistsDamage/opposite/id`, `ButcheryModifier(LootItemCondition[],Item,Item,float)` + `CODEC`, `LDLoot.BUTCHERY`, config getters (`enableElementalAttunement`, `attunementPerMeal`, …) are used identically across tasks. NBT key `ld_quality` is consistent between C2 (write), C4 tooltip (read), C4 eat (read). Tag holders (`LDTags.Cuisine.*`, `Quality.PRIME`, `Favorites.*`) consistent between A2, A6, B4.

**Known soft spots (flagged, non-fatal):** exact Lycanites loot-table paths in C3 are best-guess; `LivingEntityUseItemEvent.Finish` fires for normal eating (correct for foods). Both noted in their tasks.
