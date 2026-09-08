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

/**
 * Bridge tags (spec §7.3, §5.3, §7.1). These intermediate {@code lycanitesdelight:*}
 * tags are the only seam pack authors edit. Cross-mod entries use addOptional so a
 * missing item (mod absent / renamed in the alpha) never hard-fails generation (§12.4).
 * Lycanites diet tags then <em>include</em> the matching {@code diets/*_fd} bridge tag.
 */
public final class LDDietBridgeProvider extends ItemTagsProvider {
    public LDDietBridgeProvider(PackOutput output,
                               CompletableFuture<HolderLookup.Provider> lookup,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                               @Nullable ExistingFileHelper efh) {
        super(output, lookup, blockTags, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // ---- Food category bridges: Lycanites raw meats (spec §7.1) ----
        // Conservative new categories; deliberately NOT forge:foods/raw_beef (§7.1 tag pollution).
        food(LDTags.Foods.RAW_RED_MEAT,      lm("raw_maka_meat"), lm("raw_yale_meat"), lm("raw_bobeko_meat"));
        food(LDTags.Foods.RAW_REPTILE_MEAT,  lm("raw_arisaur_meat"), lm("raw_jouste_meat"), lm("raw_kathoga_meat"));
        food(LDTags.Foods.RAW_SEAFOOD,       lm("raw_silex_meat"), lm("raw_ika_meat"), lm("raw_krake_meat"));
        food(LDTags.Foods.RAW_INSECT_MEAT,   lm("raw_concapede_meat"));
        food(LDTags.Foods.RAW_PREDATOR_MEAT, lm("raw_chupacabra_meat"), lm("raw_aspid_meat"));

        // Prepared cuts produced on the cutting board — consumed by cooking-pot recipes (§6.5).
        food(LDTags.Foods.PREPARED_MONSTER_MEAT,
                ld("maka_ribs"), ld("yale_shank"), ld("bobeko_chop"), ld("arisaur_steak"),
                ld("jouste_haunch"), ld("silex_fillet"), ld("ika_tentacle"), ld("krake_steak"),
                ld("concapede_segment"), ld("aspid_cutlet"),
                ld("cooked_maka_ribs"), ld("cooked_yale_shank"), ld("cooked_bobeko_chop"), ld("cooked_arisaur_steak"),
                ld("cooked_jouste_haunch"), ld("cooked_silex_fillet"), ld("cooked_ika_tentacle"), ld("cooked_krake_steak"),
                ld("cooked_concapede_segment"), ld("cooked_aspid_cutlet"),
                ld("fire_marinated_cut"), ld("frost_marinated_cut"), ld("water_marinated_cut"),
                ld("shadow_marinated_cut"), ld("venom_cured_cut"));

        // ---- Diet bridges: Farmer's Delight foods mapped by ecology (spec §5.3) ----
        food(LDTags.Diets.CARNIVORE_FD,
                fd("bacon"), fd("cooked_bacon"), fd("minced_beef"), fd("bacon_sandwich"), fd("pasta_with_meatballs"),
                ld("maka_ribs"), ld("yale_shank"), ld("bobeko_chop"),
                ld("cooked_maka_ribs"), ld("cooked_yale_shank"), ld("cooked_bobeko_chop"));
        food(LDTags.Diets.PISCIVORE_FD,
                fd("fish_stew"), fd("kelp_roll"), fd("kelp_roll_slice"),
                ld("silex_fillet"), ld("ika_tentacle"), ld("krake_steak"),
                ld("cooked_silex_fillet"), ld("cooked_ika_tentacle"), ld("cooked_krake_steak"));
        food(LDTags.Diets.HERBIVORE_FD,
                fd("cabbage"), fd("tomato"), fd("onion"), fd("rice"), fd("cabbage_leaf"),
                fd("mixed_salad"), fd("cabbage_rolls"));
        food(LDTags.Diets.FUNGIVORE_FD,
                fd("mushroom_rice"), item("minecraft:brown_mushroom"), item("minecraft:red_mushroom"),
                item("minecraft:mushroom_stew"));
        food(LDTags.Diets.FRUGIVORE_FD,
                fd("fruit_salad"), item("minecraft:sweet_berries"), item("minecraft:apple"));
        food(LDTags.Diets.EXUDATIVORE_FD,
                fd("honey_cookie"), fd("honey_glazed_ham"), item("minecraft:honey_bottle"),
                item("minecraft:sugar"), ld("veshoney_glaze"));
        food(LDTags.Diets.DETRITIVORE_FD,
                fd("rotten_tomato"), fd("organic_compost"), item("minecraft:rotten_flesh"));
        food(LDTags.Diets.VENEVORE_FD,
                ld("aspid_cutlet"), ld("cooked_aspid_cutlet"), ld("venom_reduction"), ld("venom_cured_cut"));
        food(LDTags.Diets.GEOVORE_FD,
                item("minecraft:amethyst_shard"), item("minecraft:quartz"));
        food(LDTags.Diets.INSECTIVORE_FD,
                ld("concapede_segment"), ld("cooked_concapede_segment"));

        // ---- Connect the bridge into Lycanites' real diet system (spec §5.3, §7.3) ----
        // Each lycanitesmobs:diet_* tag *includes* our bridge tag. Tag files merge across
        // datapacks, so this augments Lycanites' diet without editing its files. This is the
        // single seam that makes FD foods count as creature food, and pack authors edit the
        // bridge tag (not this) to retune. All ten Lycanites diet tags are bridged.
        includeIntoDiet("diet_carnivore",   LDTags.Diets.CARNIVORE_FD);
        includeIntoDiet("diet_piscivore",   LDTags.Diets.PISCIVORE_FD);
        includeIntoDiet("diet_herbivore",   LDTags.Diets.HERBIVORE_FD);
        includeIntoDiet("diet_fungivore",   LDTags.Diets.FUNGIVORE_FD);
        includeIntoDiet("diet_frugivore",   LDTags.Diets.FRUGIVORE_FD);
        includeIntoDiet("diet_exudativore", LDTags.Diets.EXUDATIVORE_FD);
        includeIntoDiet("diet_detritivore", LDTags.Diets.DETRITIVORE_FD);
        includeIntoDiet("diet_venevore",    LDTags.Diets.VENEVORE_FD);
        includeIntoDiet("diet_geovore",     LDTags.Diets.GEOVORE_FD);
        includeIntoDiet("diet_insectivore", LDTags.Diets.INSECTIVORE_FD);

        // ---- Cuisine families drive Elemental Attunement (spec §4.2) ----
        food(LDTags.Cuisine.FIRE,   ld("fire_marinated_cut"), ld("emberguard_roast"), lm("blood_chili"), lm("tropical_curry"));
        food(LDTags.Cuisine.FROST,  ld("frost_marinated_cut"), ld("bobeko_chop"), ld("cooked_bobeko_chop"));
        food(LDTags.Cuisine.WATER,  ld("water_marinated_cut"), ld("stormwatch_chowder"), lm("seashell_maki"), lm("caecilian_ramen"),
                                    ld("silex_fillet"), ld("ika_tentacle"), ld("krake_steak"),
                                    ld("cooked_silex_fillet"), ld("cooked_ika_tentacle"), ld("cooked_krake_steak"));
        food(LDTags.Cuisine.SHADOW, ld("shadow_marinated_cut"), ld("nightwatch_custard"), lm("pale_soup"));
        // Only edible members: inedible ingredients (venom_reduction, veshoney_glaze) can't
        // be eaten, so they can't build palate and would only mislead in tooltips.
        food(LDTags.Cuisine.POISON, ld("venom_cured_cut"), ld("plague_doctor_broth"), ld("aspid_cutlet"), ld("cooked_aspid_cutlet"));
        food(LDTags.Cuisine.NATURE, lm("moss_pie"), fd("mixed_salad"), fd("vegetable_soup"), fd("cabbage_rolls"));
        food(LDTags.Cuisine.SWARM,  fd("honey_cookie"), fd("honey_glazed_ham"));

        // Quality tag exists for pack authors; populated at runtime via NBT, not by items (spec §6.1).
        food(LDTags.Quality.PRIME);

        // ---- Favorite foods: light per-creature preference layer (spec §17.5) ----
        food(LDTags.Favorites.MAKA,   fd("cabbage"), fd("vegetable_soup"), fd("mixed_salad"));
        food(LDTags.Favorites.ASPID,  fd("mushroom_rice"), item("minecraft:brown_mushroom"), ld("venom_cured_cut"));
        food(LDTags.Favorites.SILEX,  fd("rice"), item("minecraft:kelp"), fd("fish_stew"));
        food(LDTags.Favorites.IKA,    fd("rice"), item("minecraft:kelp"), fd("kelp_roll"));
        food(LDTags.Favorites.BOBEKO, fd("cabbage"), ld("frost_marinated_cut"));
        food(LDTags.Favorites.JOUSTE, fd("tomato"), ld("jouste_haunch"), ld("cooked_jouste_haunch"), lm("blood_chili"));
        food(LDTags.Favorites.VESPID, ld("veshoney_glaze"), item("minecraft:honey_bottle"), fd("honey_cookie"));
    }

    /** Merge our bridge tag into a Lycanites diet item-tag (non-invasive; files merge at load). */
    private void includeIntoDiet(String lycanitesDietPath, TagKey<Item> bridge) {
        TagKey<Item> lycanitesDiet = TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                new ResourceLocation("lycanitesmobs", lycanitesDietPath));
        tag(lycanitesDiet).addTag(bridge);
    }

    /** Add cross-mod items by id with addOptional so absence never fails generation. */
    private void food(TagKey<Item> tag, String... itemIds) {
        var appender = tag(tag);
        for (String id : itemIds) appender.addOptional(new ResourceLocation(id));
    }

    private static String ld(String p) { return LycaniteDelight.MOD_ID + ":" + p; }
    private static String lm(String p) { return "lycanitesmobs:" + p; }
    private static String fd(String p) { return "farmersdelight:" + p; }
    private static String item(String full) { return full; }
}
