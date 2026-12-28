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
 * Emits Farmer's Delight cutting + cooking recipes, vanilla smelting/smoking/campfire +
 * crafting recipes, and recipe-book unlock advancements as raw JSON (spec §5.1, §6.5, §20).
 * Raw JSON keeps the bridge decoupled from FD's builder API — important because the
 * datapack-only edition (spec §12.3) ships exactly these files.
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
        buildCrafting();
        buildCookedCuts();
        buildCooking();
    }

    private record Entry(ResourceLocation id, JsonObject json) {}

    // ---------------------------------------------------------------- cutting
    private void buildCutting() {
        // Every raw Lycanites meat cuts into its own species-accurate prepared cut (spec §19).
        cut("raw_maka_meat",       result(ld("maka_ribs"), 2), chance(fd("minced_beef"), 1, 0.35));
        cut("raw_yale_meat",       result(ld("yale_shank"), 2));
        cut("raw_bobeko_meat",     result(ld("bobeko_chop"), 2));
        cut("raw_arisaur_meat",    result(ld("arisaur_steak"), 2));
        cut("raw_jouste_meat",     result(ld("jouste_haunch"), 2));
        cut("raw_kathoga_meat",    result(ld("kathoga_loin"), 2));
        cut("raw_silex_meat",      result(ld("silex_fillet"), 2));
        cut("raw_ika_meat",        result(ld("ika_tentacle"), 2));
        cut("raw_krake_meat",      result(ld("krake_steak"), 2));
        cut("raw_concapede_meat",  result(ld("concapede_segment"), 2));
        cut("raw_aspid_meat",      result(ld("aspid_cutlet"), 2), chance(ld("venom_reduction"), 1, 0.25));
        cut("raw_chupacabra_meat", result(ld("chupacabra_flank"), 2));

        // Cooked Lycanites meats (including fire-killed drops & cooked-only Cephignis) cut into cooked cuts.
        cut("cooked_maka_meat",       result(ld("cooked_maka_ribs"), 2), chance(fd("beef_patty"), 1, 0.35));
        cut("cooked_yale_meat",       result(ld("cooked_yale_shank"), 2));
        cut("cooked_bobeko_meat",     result(ld("cooked_bobeko_chop"), 2));
        cut("cooked_arisaur_meat",    result(ld("cooked_arisaur_steak"), 2));
        cut("cooked_jouste_meat",     result(ld("cooked_jouste_haunch"), 2));
        cut("cooked_kathoga_meat",    result(ld("cooked_kathoga_loin"), 2));
        cut("cooked_silex_meat",      result(ld("cooked_silex_fillet"), 2));
        cut("cooked_ika_meat",        result(ld("cooked_ika_tentacle"), 2));
        cut("cooked_krake_meat",      result(ld("cooked_krake_steak"), 2));
        cut("cooked_concapede_meat",  result(ld("cooked_concapede_segment"), 2));
        cut("cooked_aspid_meat",      result(ld("cooked_aspid_cutlet"), 2));
        cut("cooked_chupacabra_meat", result(ld("cooked_chupacabra_flank"), 2));
        cut("cooked_cephignis_meat",  result(ld("cooked_cephignis_fillet"), 2));

        // Veshoney glaze's craftable source (spec §5.10): rendered down from hive veswax.
        cutting("veswax", lm("veswax"), result(ld("veshoney_glaze"), 2));

        // Alternate Elemental Spice source: crushing Lycanites elemental charges with a knife.
        cuttingTag("elemental_charges", LD + ":ingredients/elemental_charges",
                result(ld("elemental_spice"), 1), chance(ld("elemental_spice"), 1, 0.50));
    }

    private void cut(String meatId, JsonObject... results) {
        cutting(meatId, lm(meatId), results);
    }

    private void cutting(String name, String inputId, JsonObject... results) {
        cuttingRecipe(name, item(inputId), results);
    }

    private void cuttingTag(String name, String tagId, JsonObject... results) {
        cuttingRecipe(name, tag(tagId), results);
    }

    private void cuttingRecipe(String name, JsonObject ingredient, JsonObject... results) {
        JsonObject o = new JsonObject();
        o.addProperty("type", FD + ":cutting");
        JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient);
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

    // ---------------------------------------------------------------- crafting
    private void buildCrafting() {
        // Elemental Spice (spec §5.9): opposing fire + frost essences ground with sugar.
        JsonObject spice = new JsonObject();
        spice.addProperty("type", "minecraft:crafting_shapeless");
        spice.addProperty("category", "misc");
        JsonArray ing = new JsonArray();
        ing.add(tag(LD + ":ingredients/fire_essences"));
        ing.add(tag(LD + ":ingredients/frost_essences"));
        ing.add(item("minecraft:sugar"));
        spice.add("ingredients", ing);
        spice.add("result", result(ld("elemental_spice"), 4));
        entries.add(new Entry(new ResourceLocation(LD, "crafting/elemental_spice"), spice));

        unlockRecipe("recipes/misc/elemental_spice", "has_fire_essence",
                tag(LD + ":ingredients/fire_essences"), List.of(ld("crafting/elemental_spice")));
    }

    // ---------------------------------------------------------------- cooking (furnace/smoker/campfire)
    private void buildCookedCuts() {
        for (String cut : List.of("maka_ribs", "yale_shank", "bobeko_chop", "arisaur_steak", "jouste_haunch",
                "silex_fillet", "ika_tentacle", "krake_steak", "concapede_segment", "aspid_cutlet",
                "chupacabra_flank", "kathoga_loin")) {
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

    /** Picking up a raw cut (or unlocking the smelting recipe) teaches all three cooking methods. */
    private void unlockCookedCut(String cut) {
        unlockRecipe("recipes/food/cooked_" + cut, "has_raw_cut", item(ld(cut)),
                List.of(ld("smelting/cooked_" + cut), ld("smoking/cooked_" + cut), ld("campfire_cooking/cooked_" + cut)));
    }

    // ---------------------------------------------------------------- cooking pot
    private void buildCooking() {
        // Keystone stock (spec §17.1) — base for soups, ramen, treats, platters.
        cooking("monster_stock", 200, 1.0f, "misc", "minecraft:bowl", ld("monster_stock"), 2,
                tag(LD + ":foods/prepared_monster_meat"), item("minecraft:bone"), item(FD + ":onion"));

        // Seven hero foods: each uses its canonical creature meat so Lycanites' 1-item recycle recipes cannot transmute meats.
        cooking("battle_burrito", 200, 1.0f, "meals", null, lm("battle_burrito"), 1,
                speciesMeat("kathoga", "kathoga_loin"), tag(LD + ":foods/prepared_monster_meat"),
                item(FD + ":tomato"), item(FD + ":onion"), item(FD + ":wheat_dough"), item(LD + ":elemental_spice"));

        cooking("seashell_maki", 200, 1.0f, "meals", null, lm("seashell_maki"), 1,
                item(FD + ":rice"), item("minecraft:kelp"), speciesMeat("ika", "ika_tentacle"), item(LD + ":veshoney_glaze"));

        cooking("caecilian_ramen", 200, 1.0f, "meals", "minecraft:bowl", lm("caecilian_ramen"), 1,
                item(FD + ":raw_pasta"), item(LD + ":monster_stock"), speciesMeat("krake", "krake_steak"), item("minecraft:egg"));

        cooking("blood_chili", 200, 1.0f, "meals", "minecraft:bowl", lm("blood_chili"), 1,
                item(FD + ":tomato_sauce"), item(FD + ":onion"), item(LD + ":monster_stock"),
                speciesMeat("chupacabra", "chupacabra_flank"));

        cooking("tropical_curry", 200, 1.0f, "meals", "minecraft:bowl", lm("tropical_curry"), 1,
                item(FD + ":rice"), item("minecraft:sweet_berries"), speciesMeat("concapede", "concapede_segment"),
                item(LD + ":elemental_spice"));

        cooking("moss_pie", 200, 1.0f, "meals", null, lm("moss_pie"), 1,
                item(FD + ":pie_crust"), speciesMeat("aspid", "aspid_cutlet"),
                item("minecraft:brown_mushroom"), item("minecraft:red_mushroom"));

        cooking("pale_soup", 200, 1.0f, "meals", "minecraft:bowl", lm("pale_soup"), 1,
                item(LD + ":monster_stock"), speciesMeat("bobeko", "bobeko_chop"),
                anyOf(item("minecraft:milk_bucket"), item(FD + ":milk_bottle")), item(FD + ":onion"));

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

        // Diet-themed treats (spec §5.5, §17.2) — accept both whole LM meats and LD cuts without undercutting rare treat costs.
        cooking("treat_beast",   200, 0.5f, "misc", null, lm("treat_beast"), 2,
                item(LD + ":monster_stock"), tag(LD + ":foods/beast_meats"), item("minecraft:bone"));
        cooking("treat_reptile", 200, 0.5f, "misc", null, lm("treat_reptile"), 2,
                item(LD + ":monster_stock"), tag(LD + ":foods/reptile_meats"), item("minecraft:egg"));
        cooking("treat_aquatic", 200, 0.5f, "misc", null, lm("treat_aquatic"), 2,
                item(LD + ":monster_stock"), tag(LD + ":foods/aquatic_meats"), item("minecraft:kelp"));
        cooking("treat_insect",  200, 0.5f, "misc", null, lm("treat_insect"), 2,
                item(LD + ":monster_stock"), tag(LD + ":foods/insect_meats"), item("minecraft:honey_bottle"));
        cooking("treat_plant",   200, 0.5f, "misc", null, lm("treat_plant"), 2,
                item(LD + ":monster_stock"), item(FD + ":cabbage"), item(FD + ":onion"), item("minecraft:sugar_cane"));
        cooking("treat_dragon",  200, 0.5f, "misc", null, lm("treat_dragon"), 2,
                item(LD + ":monster_stock"), item(LD + ":elemental_spice"), item("minecraft:blaze_powder"),
                item("minecraft:emerald"), item("minecraft:emerald"), item("minecraft:emerald"));
        cooking("treat_demon",   200, 0.5f, "misc", null, lm("treat_demon"), 2,
                item(LD + ":monster_stock"), item("minecraft:blaze_powder"),
                item("minecraft:nether_wart"), item("minecraft:nether_wart"), item("minecraft:nether_wart"));

        // Placeable feasts (spec §6.3) — served from a single bowl container returned on the last serving.
        cooking("dragonfire_banquet", 600, 3.0f, "meals", "minecraft:bowl", ld("dragonfire_banquet"), 1,
                item(LD + ":emberguard_roast"), item(LD + ":fire_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:blaze_powder"));
        cooking("abyssal_seafood_platter", 600, 3.0f, "meals", "minecraft:bowl", ld("abyssal_seafood_platter"), 1,
                item(LD + ":stormwatch_chowder"),
                speciesMeat("ika", "ika_tentacle"),
                anyOf(item(ld("silex_fillet")), item(ld("cooked_silex_fillet")), item(ld("cooked_cephignis_fillet")),
                        item(lm("raw_silex_meat")), item(lm("cooked_silex_meat")), item(lm("cooked_cephignis_meat"))),
                item("minecraft:kelp"));
        cooking("shadow_supper", 600, 3.0f, "meals", "minecraft:bowl", ld("shadow_supper"), 1,
                item(LD + ":nightwatch_custard"), item(LD + ":shadow_marinated_cut"), item(LD + ":monster_stock"), item("minecraft:glow_berries"));
        cooking("lushstone_garden_pie", 600, 3.0f, "meals", "minecraft:bowl", ld("lushstone_garden_pie"), 1,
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
        unlockRecipe("recipes/cooking/" + name, "has_key_ingredient", ingredients[0], List.of(ld("cooking/" + name)));
    }

    private void unlockRecipe(String advancementPath, String criterionName, JsonElement keyIngredient, List<String> unlocked) {
        JsonObject o = new JsonObject();
        o.addProperty("parent", "minecraft:recipes/root");

        JsonArray items = new JsonArray();
        items.add(toItemPredicate(keyIngredient));
        JsonObject conditions = new JsonObject();
        conditions.add("items", items);
        JsonObject invTrigger = new JsonObject();
        invTrigger.addProperty("trigger", "minecraft:inventory_changed");
        invTrigger.add("conditions", conditions);

        JsonObject recipeCond = new JsonObject();
        recipeCond.addProperty("recipe", unlocked.get(0));
        JsonObject recipeTrigger = new JsonObject();
        recipeTrigger.addProperty("trigger", "minecraft:recipe_unlocked");
        recipeTrigger.add("conditions", recipeCond);

        JsonObject criteria = new JsonObject();
        criteria.add(criterionName, invTrigger);
        criteria.add("has_the_recipe", recipeTrigger);
        o.add("criteria", criteria);

        JsonArray requirement = new JsonArray();
        requirement.add(criterionName);
        requirement.add("has_the_recipe");
        JsonArray requirements = new JsonArray();
        requirements.add(requirement);
        o.add("requirements", requirements);

        JsonArray unlockedRecipes = new JsonArray();
        for (String r : unlocked) unlockedRecipes.add(r);
        JsonObject rewards = new JsonObject();
        rewards.add("recipes", unlockedRecipes);
        o.add("rewards", rewards);

        recipeUnlocks.add(new Entry(new ResourceLocation(LD, advancementPath), o));
    }

    private static JsonObject toItemPredicate(JsonElement ingredient) {
        JsonObject predicate = new JsonObject();
        if (ingredient instanceof JsonObject obj) {
            if (obj.has("tag")) {
                predicate.addProperty("tag", obj.get("tag").getAsString());
            } else if (obj.has("item")) {
                JsonArray itemIds = new JsonArray();
                itemIds.add(obj.get("item").getAsString());
                predicate.add("items", itemIds);
            }
        } else if (ingredient instanceof JsonArray arr) {
            JsonArray itemIds = new JsonArray();
            for (JsonElement el : arr) {
                if (el instanceof JsonObject obj && obj.has("item")) {
                    itemIds.add(obj.get("item").getAsString());
                }
            }
            predicate.add("items", itemIds);
        }
        return predicate;
    }

    // ---------------------------------------------------------------- json helpers
    private static String ld(String p) { return LD + ":" + p; }
    private static String lm(String p) { return LM + ":" + p; }
    private static String fd(String p) { return FD + ":" + p; }

    /** One ingredient slot accepting any raw/cooked cut or whole Lycanites meat of the same creature. */
    private static JsonArray speciesMeat(String lmSpecies, String ldCut) {
        return anyOf(
                item(ld(ldCut)),
                item(ld("cooked_" + ldCut)),
                item(lm("raw_" + lmSpecies + "_meat")),
                item(lm("cooked_" + lmSpecies + "_meat")));
    }

    private static JsonArray anyOf(JsonElement... options) {
        JsonArray alternatives = new JsonArray();
        for (JsonElement o : options) alternatives.add(o);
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
