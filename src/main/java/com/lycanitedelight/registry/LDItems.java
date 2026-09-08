package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.content.food.EffectFamily;
import com.lycanitedelight.content.food.LDBowlFoodItem;
import com.lycanitedelight.content.food.LDPlatterItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Ingredient and food items (spec §6.1). First-release set. Broad equivalence is
 * carried by tags (LDTags), with one prepared cut per meat family in raw and cooked
 * form rather than a unique slice for every meat (§6.1).
 */
public final class LDItems {
    private LDItems() {}

    public static final DeferredRegister<Item> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ITEMS, LycaniteDelight.MOD_ID);

    // ---- Prepared cuts (Tier 0, simple cuts: nutrition 2-6, low saturation; §14) ----
    public static final RegistryObject<Item> MAKA_RIBS         = cut("maka_ribs", 4, 0.3f);
    public static final RegistryObject<Item> YALE_SHANK        = cut("yale_shank", 4, 0.3f);
    public static final RegistryObject<Item> BOBEKO_CHOP       = cut("bobeko_chop", 4, 0.3f);
    public static final RegistryObject<Item> ARISAUR_STEAK     = cut("arisaur_steak", 5, 0.3f);
    public static final RegistryObject<Item> JOUSTE_HAUNCH     = cut("jouste_haunch", 4, 0.3f);
    public static final RegistryObject<Item> SILEX_FILLET      = cut("silex_fillet", 4, 0.3f);
    public static final RegistryObject<Item> IKA_TENTACLE      = cut("ika_tentacle", 3, 0.3f);
    public static final RegistryObject<Item> KRAKE_STEAK       = cut("krake_steak", 5, 0.3f);
    public static final RegistryObject<Item> CONCAPEDE_SEGMENT = cut("concapede_segment", 3, 0.2f);
    public static final RegistryObject<Item> ASPID_CUTLET      = cut("aspid_cutlet", 4, 0.3f);

    // Simple cooked cuts: vanilla-scale meals, also usable in prepared-meat recipes.
    public static final RegistryObject<Item> COOKED_MAKA_RIBS         = cut("cooked_maka_ribs", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_YALE_SHANK        = cut("cooked_yale_shank", 6, 0.8f);
    public static final RegistryObject<Item> COOKED_BOBEKO_CHOP       = cut("cooked_bobeko_chop", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_ARISAUR_STEAK     = cut("cooked_arisaur_steak", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_JOUSTE_HAUNCH     = cut("cooked_jouste_haunch", 6, 0.6f);
    public static final RegistryObject<Item> COOKED_SILEX_FILLET      = cut("cooked_silex_fillet", 6, 0.8f);
    public static final RegistryObject<Item> COOKED_IKA_TENTACLE      = cut("cooked_ika_tentacle", 6, 0.6f);
    public static final RegistryObject<Item> COOKED_KRAKE_STEAK       = cut("cooked_krake_steak", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_CONCAPEDE_SEGMENT = cut("cooked_concapede_segment", 5, 0.6f);
    public static final RegistryObject<Item> COOKED_ASPID_CUTLET      = cut("cooked_aspid_cutlet", 6, 0.6f);

    // ---- Base culinary ingredients ----
    /** Keystone ingredient (§6.1, §17.1): base for soups, ramen, treats, platters, antidotes. */
    public static final RegistryObject<Item> MONSTER_STOCK = REGISTRY.register("monster_stock",
            () -> new LDBowlFoodItem(new Item.Properties().stacksTo(16).food(
                    new FoodProperties.Builder().nutrition(4).saturationMod(0.4f).build())));

    /** Risky venom concentrate — must be neutralised before eating (§5.10, §17.3). Not food. */
    public static final RegistryObject<Item> VENOM_REDUCTION = ingredient("venom_reduction");
    /** Sweet glaze derived from veshoney (§5.10). Not food on its own. */
    public static final RegistryObject<Item> VESHONEY_GLAZE  = ingredient("veshoney_glaze");
    /** Elemental seasoning that themes a dish toward one element (§5.9). Not food. */
    public static final RegistryObject<Item> ELEMENTAL_SPICE = ingredient("elemental_spice");

    // ---- Elemental marinated cuts (Tier 1; safe-ified + element-gateway, §5.1/§17.3) ----
    public static final RegistryObject<Item> FIRE_MARINATED_CUT   = marinade("fire_marinated_cut");
    public static final RegistryObject<Item> FROST_MARINATED_CUT  = marinade("frost_marinated_cut");
    public static final RegistryObject<Item> WATER_MARINATED_CUT  = marinade("water_marinated_cut");
    public static final RegistryObject<Item> SHADOW_MARINATED_CUT = marinade("shadow_marinated_cut");
    public static final RegistryObject<Item> VENOM_CURED_CUT      = marinade("venom_cured_cut");

    // ---- Event platters (feast-tier food items; placeable block deferred, spec §5.2) ----
    // Each grants one themed counter-buff via LDPlatterItem (cooldown + harmonizer gated).
    public static final RegistryObject<Item> EMBERGUARD_ROAST    = platter("emberguard_roast",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 4800));
    public static final RegistryObject<Item> STORMWATCH_CHOWDER  = platter("stormwatch_chowder",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.WATER_BREATHING, 4800));
    public static final RegistryObject<Item> NIGHTWATCH_CUSTARD  = platter("nightwatch_custard",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.NIGHT_VISION, 4800));
    public static final RegistryObject<Item> PLAGUE_DOCTOR_BROTH = platter("plague_doctor_broth",
            EffectFamily.CLEANSE, true, () -> new MobEffectInstance(MobEffects.REGENERATION, 300));

    private static RegistryObject<Item> marinade(String name) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().food(
                new FoodProperties.Builder().nutrition(6).saturationMod(0.6f).build())));
    }

    private static RegistryObject<Item> platter(String name, EffectFamily family, boolean cleanse,
                                                Supplier<MobEffectInstance> buff) {
        return REGISTRY.register(name, () -> new LDPlatterItem(new Item.Properties().stacksTo(16).food(
                new FoodProperties.Builder().nutrition(8).saturationMod(0.8f).build()), family, cleanse, buff));
    }

    private static RegistryObject<Item> cut(String name, int nutrition, float sat) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationMod(sat).build())));
    }

    private static RegistryObject<Item> ingredient(String name) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties()));
    }

    /** Every item, in registration order — used to drive creative tab + datagen. */
    public static final Supplier<RegistryObject<Item>[]> ALL = () -> new RegistryObject[]{
            MAKA_RIBS, YALE_SHANK, BOBEKO_CHOP, ARISAUR_STEAK, JOUSTE_HAUNCH,
            SILEX_FILLET, IKA_TENTACLE, KRAKE_STEAK, CONCAPEDE_SEGMENT, ASPID_CUTLET,
            COOKED_MAKA_RIBS, COOKED_YALE_SHANK, COOKED_BOBEKO_CHOP, COOKED_ARISAUR_STEAK, COOKED_JOUSTE_HAUNCH,
            COOKED_SILEX_FILLET, COOKED_IKA_TENTACLE, COOKED_KRAKE_STEAK, COOKED_CONCAPEDE_SEGMENT, COOKED_ASPID_CUTLET,
            MONSTER_STOCK, VENOM_REDUCTION, VESHONEY_GLAZE, ELEMENTAL_SPICE,
            FIRE_MARINATED_CUT, FROST_MARINATED_CUT, WATER_MARINATED_CUT, SHADOW_MARINATED_CUT, VENOM_CURED_CUT,
            EMBERGUARD_ROAST, STORMWATCH_CHOWDER, NIGHTWATCH_CUSTARD, PLAGUE_DOCTOR_BROTH
    };
}
