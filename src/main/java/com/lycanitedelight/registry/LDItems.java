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
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Ingredient and food items (spec §6.1). Dedicated cut pairs cover the 12 raw Lycanites
 * meats plus a pre-cooked Cephignis fillet for cooked-only lava fish, with raw cuts
 * carrying mild food-safety hazards so cooking and marinades stay meaningful.
 */
public final class LDItems {
    private LDItems() {}

    public static final DeferredRegister<Item> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ITEMS, LycaniteDelight.MOD_ID);

    // ---- Raw prepared cuts (Tier 0, simple cuts; §14) ----
    public static final RegistryObject<Item> MAKA_RIBS         = rawCut("maka_ribs", 2, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> YALE_SHANK        = rawCut("yale_shank", 2, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> BOBEKO_CHOP       = rawCut("bobeko_chop", 2, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> ARISAUR_STEAK     = rawCut("arisaur_steak", 3, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> JOUSTE_HAUNCH     = rawCut("jouste_haunch", 2, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> SILEX_FILLET      = rawCut("silex_fillet", 2, 0.3f, null, 0f);
    public static final RegistryObject<Item> IKA_TENTACLE      = rawCut("ika_tentacle", 2, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> KRAKE_STEAK       = rawCut("krake_steak", 3, 0.3f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> CONCAPEDE_SEGMENT = rawCut("concapede_segment", 2, 0.2f, () -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.30f);
    public static final RegistryObject<Item> ASPID_CUTLET      = rawCut("aspid_cutlet", 2, 0.3f, () -> new MobEffectInstance(MobEffects.POISON, 100, 0), 0.50f);
    public static final RegistryObject<Item> CHUPACABRA_FLANK  = rawCut("chupacabra_flank", 2, 0.3f, () -> new MobEffectInstance(MobEffects.DARKNESS, 100, 0), 0.50f);
    public static final RegistryObject<Item> KATHOGA_LOIN      = rawCut("kathoga_loin", 2, 0.3f, () -> new MobEffectInstance(MobEffects.WITHER, 100, 0), 0.50f);

    // Simple cooked cuts: vanilla-scale meals, also usable in prepared-meat recipes.
    public static final RegistryObject<Item> COOKED_MAKA_RIBS         = cookedCut("cooked_maka_ribs", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_YALE_SHANK        = cookedCut("cooked_yale_shank", 6, 0.8f);
    public static final RegistryObject<Item> COOKED_BOBEKO_CHOP       = cookedCut("cooked_bobeko_chop", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_ARISAUR_STEAK     = cookedCut("cooked_arisaur_steak", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_JOUSTE_HAUNCH     = cookedCut("cooked_jouste_haunch", 6, 0.6f);
    public static final RegistryObject<Item> COOKED_SILEX_FILLET      = cookedCut("cooked_silex_fillet", 6, 0.8f);
    public static final RegistryObject<Item> COOKED_IKA_TENTACLE      = cookedCut("cooked_ika_tentacle", 6, 0.6f);
    public static final RegistryObject<Item> COOKED_KRAKE_STEAK       = cookedCut("cooked_krake_steak", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_CONCAPEDE_SEGMENT = cookedCut("cooked_concapede_segment", 5, 0.6f);
    public static final RegistryObject<Item> COOKED_ASPID_CUTLET      = cookedCut("cooked_aspid_cutlet", 6, 0.6f);
    public static final RegistryObject<Item> COOKED_CHUPACABRA_FLANK  = cookedCut("cooked_chupacabra_flank", 7, 0.8f);
    public static final RegistryObject<Item> COOKED_KATHOGA_LOIN      = cookedCut("cooked_kathoga_loin", 8, 0.8f);
    public static final RegistryObject<Item> COOKED_CEPHIGNIS_FILLET  = cookedCut("cooked_cephignis_fillet", 7, 0.8f);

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
                new FoodProperties.Builder().nutrition(6).saturationMod(0.6f).meat().build())));
    }

    private static RegistryObject<Item> platter(String name, EffectFamily family, boolean cleanse,
                                                Supplier<MobEffectInstance> buff) {
        return REGISTRY.register(name, () -> new LDPlatterItem(new Item.Properties().stacksTo(16).food(
                new FoodProperties.Builder().nutrition(8).saturationMod(0.8f).build()), family, cleanse, buff));
    }

    private static RegistryObject<Item> rawCut(String name, int nutrition, float sat,
                                               @Nullable Supplier<MobEffectInstance> hazard, float hazardChance) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationMod(sat).meat();
        if (hazard != null && hazardChance > 0f) {
            food.effect(hazard, hazardChance);
        }
        return REGISTRY.register(name, () -> new Item(new Item.Properties().food(food.build())));
    }

    private static RegistryObject<Item> cookedCut(String name, int nutrition, float sat) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationMod(sat).meat().build())));
    }

    private static RegistryObject<Item> ingredient(String name) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties()));
    }

    /** Every item, in registration order — used to drive creative tab + datagen. */
    @SuppressWarnings("unchecked")
    public static final Supplier<RegistryObject<Item>[]> ALL = () -> new RegistryObject[]{
            MAKA_RIBS, YALE_SHANK, BOBEKO_CHOP, ARISAUR_STEAK, JOUSTE_HAUNCH,
            SILEX_FILLET, IKA_TENTACLE, KRAKE_STEAK, CONCAPEDE_SEGMENT, ASPID_CUTLET,
            CHUPACABRA_FLANK, KATHOGA_LOIN,
            COOKED_MAKA_RIBS, COOKED_YALE_SHANK, COOKED_BOBEKO_CHOP, COOKED_ARISAUR_STEAK, COOKED_JOUSTE_HAUNCH,
            COOKED_SILEX_FILLET, COOKED_IKA_TENTACLE, COOKED_KRAKE_STEAK, COOKED_CONCAPEDE_SEGMENT, COOKED_ASPID_CUTLET,
            COOKED_CHUPACABRA_FLANK, COOKED_KATHOGA_LOIN, COOKED_CEPHIGNIS_FILLET,
            MONSTER_STOCK, VENOM_REDUCTION, VESHONEY_GLAZE, ELEMENTAL_SPICE,
            FIRE_MARINATED_CUT, FROST_MARINATED_CUT, WATER_MARINATED_CUT, SHADOW_MARINATED_CUT, VENOM_CURED_CUT,
            EMBERGUARD_ROAST, STORMWATCH_CHOWDER, NIGHTWATCH_CUSTARD, PLAGUE_DOCTOR_BROTH
    };
}
