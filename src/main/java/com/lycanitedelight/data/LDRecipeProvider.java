package com.lycanitedelight.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lycanitedelight.LycaniteDelight;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Emits Farmer's Delight cutting + cooking recipes as raw JSON (spec §5.1, §6.5, §20).
 * Raw JSON keeps the bridge decoupled from FD's builder API — important because the
 * datapack-only edition (spec §12.3) ships exactly these files, and because we target
 * a fast-moving alpha. Schemas verified against Farmer's Delight 1.20 source.
 */
public final class LDRecipeProvider implements DataProvider {
    private static final String FD = "farmersdelight";
    private static final String LM = "lycanitesmobs";
    private static final String LD = LycaniteDelight.MOD_ID;

    private final PackOutput.PathProvider recipes;
    private final PackOutput.PathProvider advancements;
    private final List<Entry> entries = new ArrayList<>();
    private final List<Entry> recipeUnlocks = new ArrayList<>();

    public LDRecipeProvider(PackOutput output) {
        this.recipes = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes");
        this.advancements = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancements");
        buildCutting();
        buildCookedCuts();
        buildCooking();
    }

    private record Entry(ResourceLocation id, JsonObject json) {}

    // ---------------------------------------------------------------- cutting
    private void buildCutting() {
        // Every raw Lycanites meat gets a knife cutting path (spec §19 Definition of Done).
        // 10 dedicated cuts; chupacabra/kathoga reuse a family cut (spec §6.1 broad equivalence).
        cut("raw_maka_meat",      result(ld("maka_ribs"), 2), chance(fd("minced_beef"), 1, 0.35));
        cut("raw_yale_meat",      result(ld("yale_shank"), 2));
        cut("raw_bobeko_meat",    result(ld("bobeko_chop"), 2));
        cut("raw_arisaur_meat",   result(ld("arisaur_steak"), 2));
        cut("raw_jouste_meat",    result(ld("jouste_haunch"), 2));
        cut("raw_kathoga_meat",   result(ld("arisaur_steak"), 2));          // reptile family cut
        cut("raw_silex_meat",     result(ld("silex_fillet"), 2));
        cut("raw_ika_meat",       result(ld("ika_tentacle"), 2));
        cut("raw_krake_meat",     result(ld("krake_steak"), 2));
        cut("raw_concapede_meat", result(ld("concapede_segment"), 2));
        cut("raw_aspid_meat",     result(ld("aspid_cutlet"), 2), chance(ld("venom_reduction"), 1, 0.25));
        cut("raw_chupacabra_meat", result(ld("aspid_cutlet"), 2));         // predator family cut

        // Veshoney glaze's craftable source (spec §5.10): rendered down from hive veswax.
        // Butchering vespids (LDButcheryDropHandler) is the other route.
        cutting("veswax", lm("veswax"), result(ld("veshoney_glaze"), 2));
    }

    private void cut(String rawMeat, JsonObject... results) {
        cutting(rawMeat, lm(rawMeat), results);
    }

    private void cutting(String name, String inputId, JsonObject... results) {
        JsonObject o = new JsonObject();
        o.addProperty("type", FD + ":cutting");
        JsonArray ingredients = new JsonArray();
        ingredients.add(item(inputId));
        o.add("ingredients", ingredients);
        o.add("tool", knifeTool());
        JsonArray res = new JsonArray();
        for (JsonObject r : results) res.add(r);
        o.add("result", res);
        entries.add(new Entry(new ResourceLocation(LD, "cutting/" + name), o));
    }

    private static JsonArray knifeTool() {
        // Same OR shape FD's own cutting recipes use (e.g. cutting/acacia_log.json):
        // any tool exposing the knife_dig action, or anything in forge:tools/knives.
        JsonObject action = new JsonObject();
        action.addProperty("type", FD + ":tool_action");
        action.addProperty("action", "knife_dig");
        JsonObject tag = new JsonObject();
        tag.addProperty("tag", "forge:tools/knives");
        JsonArray arr = new JsonArray();
        arr.add(action);
        arr.add(tag);
        return arr;
    }

    // ---------------------------------------------------------------- cooking
    private void buildCookedCuts() {
        for (String cut : List.of("maka_ribs", "yale_shank", "bobeko_chop", "arisaur_steak", "jouste_haunch",
                "silex_fillet", "ika_tentacle", "krake_steak", "concapede_segment", "aspid_cutlet")) {
            heatCut("smelting", cut, 200);
            heatCut("smoking", cut, 100);
            heatCut("campfire_cooking", cut, 600);
            unlockCookedCut(cut);
        }
    }

    private void heatCut(String type, String cut, int time) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:" + type);
        o.addProperty("category", "food");
        o.addProperty("cookingtime", time);
        o.addProperty("experience", 0.35f);
        o.add("ingredient", item(ld(cut)));
        o.addProperty("result", ld("cooked_" + cut));
        entries.add(new Entry(new ResourceLocation(LD, type + "/cooked_" + cut), o));
    }

    /** Picking up a raw cut teaches all three cooking methods in the recipe book. */
    private void unlockCookedCut(String cut) {
        JsonObject o = new JsonObject();
        o.addProperty("parent", "minecraft:recipes/root");
        JsonArray itemIds = new JsonArray();
        itemIds.add(ld(cut));
        JsonObject predicate = new JsonObject();
        predicate.add("items", itemIds);
        JsonArray items = new JsonArray();
        items.add(predicate);
        JsonObject conditions = new JsonObject();
        conditions.add("items", items);
        JsonObject trigger = new JsonObject();
        trigger.addProperty("trigger", "minecraft:inventory_changed");
        trigger.add("conditions", conditions);
        JsonObject criteria = new JsonObject();
        criteria.add("has_raw_cut", trigger);
        o.add("criteria", criteria);
        JsonArray requirement = new JsonArray();
        requirement.add("has_raw_cut");
        JsonArray requirements = new JsonArray();
        requirements.add(requirement);
        o.add("requirements", requirements);
        JsonArray unlockedRecipes = new JsonArray();
        for (String type : List.of("smelting", "smoking", "campfire_cooking")) {
            unlockedRecipes.add(ld(type + "/cooked_" + cut));
        }
        JsonObject rewards = new JsonObject();
        rewards.add("recipes", unlockedRecipes);
        o.add("rewards", rewards);
        recipeUnlocks.add(new Entry(new ResourceLocation(LD, "recipes/food/cooked_" + cut), o));
    }

    private void buildCooking() {
        // Keystone stock (spec §17.1) — base for soups, ramen, treats, platters.
        cooking("monster_stock", 200, 1.0f, "misc", "minecraft:bowl", ld("monster_stock"), 2,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:bone"), item(FD + ":onion"));

        // The seven hero foods become FD cooking-pot routes (spec §20 item 3). Outputs are the
        // existing Lycanites food items — we add the preparation path, not new foods.
        cooking("battle_burrito", 200, 1.0f, "meals", null, lm("battle_burrito"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item(FD + ":tomato"), item(FD + ":onion"),
                item(FD + ":wheat_dough"), item(LD + ":elemental_spice"));

        cooking("seashell_maki", 200, 1.0f, "meals", null, lm("seashell_maki"), 1,
                item(FD + ":rice"), item("minecraft:kelp"), preparedCut("ika_tentacle"), item(LD + ":veshoney_glaze"));

        cooking("caecilian_ramen", 200, 1.0f, "meals", "minecraft:bowl", lm("caecilian_ramen"), 1,
                item(FD + ":raw_pasta"), item(LD + ":monster_stock"), preparedCut("silex_fillet"), item("minecraft:egg"));

        cooking("blood_chili", 200, 1.0f, "meals", "minecraft:bowl", lm("blood_chili"), 1,
                item(FD + ":tomato_sauce"), item(FD + ":onion"), item(LD + ":monster_stock"),
                tag(LD + ":foods/prepared_monster_meat"));

        cooking("tropical_curry", 200, 1.0f, "meals", "minecraft:bowl", lm("tropical_curry"), 1,
                item(FD + ":rice"), item("minecraft:sweet_berries"), tag(LD + ":foods/prepared_monster_meat"),
                item(LD + ":elemental_spice"));

        cooking("moss_pie", 200, 1.0f, "meals", null, lm("moss_pie"), 1,
                item(FD + ":pie_crust"), item("minecraft:brown_mushroom"), item("minecraft:red_mushroom"));

        cooking("pale_soup", 200, 1.0f, "meals", "minecraft:bowl", lm("pale_soup"), 1,
                item(LD + ":monster_stock"), item("minecraft:bone"), item("minecraft:brown_mushroom"), item(FD + ":onion"));

        // Elemental marinades (spec §17.3) — convert a prepared cut into an element-attuned cut.
        cooking("fire_marinated_cut", 200, 0.5f, "misc", null, ld("fire_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:blaze_powder"), item(LD + ":elemental_spice"));
        cooking("frost_marinated_cut", 200, 0.5f, "misc", null, ld("frost_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:snowball"), item(LD + ":elemental_spice"));
        cooking("water_marinated_cut", 200, 0.5f, "misc", null, ld("water_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:kelp"), item(LD + ":monster_stock"));
        cooking("shadow_marinated_cut", 200, 0.5f, "misc", null, ld("shadow_marinated_cut"), 1,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:glow_berries"), item(LD + ":monster_stock"));
        cooking("venom_cured_cut", 200, 0.5f, "misc", null, ld("venom_cured_cut"), 1,
                item(LD + ":venom_reduction"), item("minecraft:milk_bucket"), item(LD + ":monster_stock"));

        // Event platters (spec §5.8) — cooked ahead of an event, eaten for the counter buff.
        cooking("emberguard_roast", 400, 2.0f, "meals", "minecraft:bowl", ld("emberguard_roast"), 2,
                item(LD + ":fire_marinated_cut"), item(LD + ":monster_stock"), item(FD + ":tomato_sauce"), item("minecraft:blaze_powder"));
        cooking("stormwatch_chowder", 400, 2.0f, "meals", "minecraft:bowl", ld("stormwatch_chowder"), 2,
                item(LD + ":water_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:kelp"), item(FD + ":cooked_rice"));
        cooking("nightwatch_custard", 400, 2.0f, "meals", "minecraft:bowl", ld("nightwatch_custard"), 2,
                item(LD + ":shadow_marinated_cut"), item("minecraft:glow_berries"), item("minecraft:egg"), item("minecraft:sugar"));
        cooking("plague_doctor_broth", 400, 2.0f, "meals", "minecraft:bowl", ld("plague_doctor_broth"), 2,
                item(LD + ":venom_cured_cut"), item(LD + ":monster_stock"), item("minecraft:milk_bucket"), item("minecraft:brown_mushroom"));

        // Diet-themed treats (spec §5.5, §17.2). Outputs are the existing Lycanites treat items —
        // we add a Farmer's Delight preparation route (monster_stock + a diet-matching ingredient),
        // never lowering the vanilla treat cost or granting a taming shortcut. Feeding a treat/food
        // to an owned creature is handled at runtime by LDFeedingHandler, gated by config.
        cooking("treat_beast",   200, 0.5f, "misc", null, lm("treat_beast"), 1,
                item(LD + ":monster_stock"), tag(LD + ":foods/raw_red_meat"), item("minecraft:bone"));
        cooking("treat_reptile", 200, 0.5f, "misc", null, lm("treat_reptile"), 1,
                item(LD + ":monster_stock"), tag(LD + ":foods/raw_reptile_meat"), item("minecraft:egg"));
        cooking("treat_aquatic", 200, 0.5f, "misc", null, lm("treat_aquatic"), 1,
                item(LD + ":monster_stock"), tag(LD + ":foods/raw_seafood"), item("minecraft:kelp"));
        cooking("treat_insect",  200, 0.5f, "misc", null, lm("treat_insect"), 1,
                item(LD + ":monster_stock"), tag(LD + ":foods/raw_insect_meat"), item("minecraft:honey_bottle"));
        cooking("treat_plant",   200, 0.5f, "misc", null, lm("treat_plant"), 1,
                item(LD + ":monster_stock"), item(FD + ":cabbage"), item(FD + ":onion"));
        cooking("treat_dragon",  200, 0.5f, "misc", null, lm("treat_dragon"), 1,
                item(LD + ":monster_stock"), item(LD + ":elemental_spice"), item("minecraft:blaze_powder"));
        cooking("treat_demon",   200, 0.5f, "misc", null, lm("treat_demon"), 1,
                item(LD + ":monster_stock"), item("minecraft:blaze_powder"), item("minecraft:rotten_flesh"));

        // Placeable feasts (spec §6.3) — cooked from platter-tier ingredients into a servable block.
        cooking("dragonfire_banquet", 600, 3.0f, "meals", null, ld("dragonfire_banquet"), 1,
                item(LD + ":emberguard_roast"), item(LD + ":fire_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:blaze_powder"));
        cooking("abyssal_seafood_platter", 600, 3.0f, "meals", null, ld("abyssal_seafood_platter"), 1,
                item(LD + ":stormwatch_chowder"), preparedCut("ika_tentacle"), preparedCut("krake_steak"), item("minecraft:kelp"));
        cooking("shadow_supper", 600, 3.0f, "meals", null, ld("shadow_supper"), 1,
                item(LD + ":nightwatch_custard"), item(LD + ":shadow_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:glow_berries"));
        cooking("lushstone_garden_pie", 600, 3.0f, "meals", null, ld("lushstone_garden_pie"), 1,
                item(FD + ":pie_crust"), item(FD + ":cabbage"), item(LD + ":monster_stock"), item("minecraft:brown_mushroom"));
    }

    private void cooking(String name, int time, float xp, String tab, String container,
                         String resultId, int resultCount, JsonElement... ingredients) {
        JsonObject o = new JsonObject();
        o.addProperty("type", FD + ":cooking");
        o.addProperty("cookingtime", time);
        o.addProperty("experience", xp);
        JsonArray ing = new JsonArray();
        for (JsonElement i : ingredients) ing.add(i);
        o.add("ingredients", ing);
        o.addProperty("recipe_book_tab", tab);
        JsonObject result = new JsonObject();
        result.addProperty("item", resultId);
        if (resultCount != 1) result.addProperty("count", resultCount);
        o.add("result", result);
        if (container != null) {
            JsonObject c = new JsonObject();
            c.addProperty("item", container);
            o.add("container", c);
        }
        entries.add(new Entry(new ResourceLocation(LD, "cooking/" + name), o));
    }

    // ---------------------------------------------------------------- json helpers
    private static String ld(String p) { return LD + ":" + p; }
    private static String lm(String p) { return LM + ":" + p; }
    private static String fd(String p) { return FD + ":" + p; }

    /** One ingredient slot accepts either preparation of the same meat family. */
    private static JsonArray preparedCut(String cut) {
        JsonArray alternatives = new JsonArray();
        alternatives.add(item(ld(cut)));
        alternatives.add(item(ld("cooked_" + cut)));
        return alternatives;
    }

    private static JsonObject item(String id) {
        JsonObject o = new JsonObject();
        o.addProperty("item", id);
        return o;
    }

    private static JsonObject tag(String id) {
        JsonObject o = new JsonObject();
        o.addProperty("tag", id);
        return o;
    }

    private static JsonObject result(String id, int count) {
        JsonObject o = new JsonObject();
        o.addProperty("item", id);
        if (count != 1) o.addProperty("count", count);
        return o;
    }

    private static JsonObject chance(String id, int count, double chance) {
        JsonObject o = result(id, count);
        o.addProperty("chance", chance);
        return o;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        entries.forEach(e -> futures.add(DataProvider.saveStable(output, e.json(), recipes.json(e.id()))));
        recipeUnlocks.forEach(e -> futures.add(DataProvider.saveStable(output, e.json(), advancements.json(e.id()))));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Lycanite Delight Recipes";
    }
}
