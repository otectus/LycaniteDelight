package com.lycanitedelight.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Configuration (spec §10). Every behavior feature must be disable-able (spec §19).
 * Server config is authoritative; client config is tooltip presentation only.
 */
public final class LDConfig {
    private LDConfig() {}

    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Server SERVER;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        var s = new ForgeConfigSpec.Builder().<Server>configure(Server::new);
        SERVER = s.getLeft();
        SERVER_SPEC = s.getRight();
        var c = new ForgeConfigSpec.Builder().<Client>configure(Client::new);
        CLIENT = c.getLeft();
        CLIENT_SPEC = c.getRight();
    }

    public static void register() {
        var ctx = ModLoadingContext.get();
        ctx.registerConfig(ModConfig.Type.SERVER, SERVER_SPEC);
        ctx.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }

    /** Server-owned behavior gates (spec §10 server block). */
    public static final class Server {
        public final ForgeConfigSpec.BooleanValue enableButcheryLoot;
        public final ForgeConfigSpec.DoubleValue knifeLootMultiplier;
        public final ForgeConfigSpec.BooleanValue enableDietTagBridge;
        public final ForgeConfigSpec.BooleanValue enableTreatRecipes;
        public final ForgeConfigSpec.BooleanValue enablePetFoodBridge;
        public final ForgeConfigSpec.BooleanValue enableHorseFeedBridge;
        public final ForgeConfigSpec.BooleanValue enableKitchenWarmth;
        public final ForgeConfigSpec.BooleanValue enableCropSpawnerCompatibility;
        public final ForgeConfigSpec.DoubleValue richSoilSprigganChanceMultiplier;
        public final ForgeConfigSpec.BooleanValue stovesTriggerFireSpawners;
        public final ForgeConfigSpec.BooleanValue enableDungeonFoodLoot;
        public final ForgeConfigSpec.BooleanValue enableEventPlatters;
        public final ForgeConfigSpec.EnumValue<StackingMode> foodEffectStackingMode;
        public final ForgeConfigSpec.IntValue bossFoodCooldownSeconds;
        public final ForgeConfigSpec.BooleanValue enableElementalAttunement;
        public final ForgeConfigSpec.BooleanValue attunementVulnerability;
        public final ForgeConfigSpec.DoubleValue attunementDecayPerSecond;
        public final ForgeConfigSpec.IntValue attunementThresholdT1;
        public final ForgeConfigSpec.IntValue attunementThresholdT2;
        public final ForgeConfigSpec.DoubleValue attunementGainPerNutrition;
        public final ForgeConfigSpec.IntValue attunementMax;

        Server(ForgeConfigSpec.Builder b) {
            b.push("butchery");
            enableButcheryLoot = b.define("enableButcheryLoot", true);
            knifeLootMultiplier = b.defineInRange("knifeLootMultiplier", 1.0, 0.0, 16.0);
            b.pop();

            b.push("diet_and_feeding");
            enableDietTagBridge = b.define("enableDietTagBridge", true);
            enableTreatRecipes = b.define("enableTreatRecipes", true);
            enablePetFoodBridge = b.define("enablePetFoodBridge", true);
            enableHorseFeedBridge = b.define("enableHorseFeedBridge", true);
            b.pop();

            b.push("world");
            enableKitchenWarmth = b.define("enableKitchenWarmth", true);
            enableCropSpawnerCompatibility = b.define("enableCropSpawnerCompatibility", true);
            richSoilSprigganChanceMultiplier = b.defineInRange("richSoilSprigganChanceMultiplier", 0.5, 0.0, 1.0);
            stovesTriggerFireSpawners = b.define("stovesTriggerFireSpawners", false);
            enableDungeonFoodLoot = b.define("enableDungeonFoodLoot", true);
            enableEventPlatters = b.define("enableEventPlatters", true);
            b.pop();

            b.push("balance");
            foodEffectStackingMode = b.defineEnum("foodEffectStackingMode", StackingMode.MODERATE);
            bossFoodCooldownSeconds = b.defineInRange("bossFoodCooldownSeconds", 180, 0, 6000);
            b.pop();

            b.push("attunement");
            enableElementalAttunement = b.define("enableElementalAttunement", true);
            attunementVulnerability = b.comment("Fire/Frost opposite-element vulnerability at T2.")
                    .define("attunementVulnerability", true);
            attunementDecayPerSecond = b.comment("Default 0.1 fades a full palate (120) over ~20 minutes (spec §4.1).")
                    .defineInRange("attunementDecayPerSecond", 0.1, 0.0, 100.0);
            attunementThresholdT1 = b.defineInRange("attunementThresholdT1", 30, 1, 100000);
            attunementThresholdT2 = b.defineInRange("attunementThresholdT2", 80, 1, 100000);
            attunementGainPerNutrition = b.comment("Palate gained per point of nutrition eaten — richer meals attune faster (spec §4.3).")
                    .defineInRange("attunementGainPerNutrition", 4.0, 0.0, 1000.0);
            attunementMax = b.defineInRange("attunementMax", 120, 1, 100000);
            b.pop();
        }
    }

    /** Client tooltip toggles (spec §10 client block). */
    public static final class Client {
        public final ForgeConfigSpec.BooleanValue showFlavorTooltips;
        public final ForgeConfigSpec.BooleanValue showDietTooltips;
        public final ForgeConfigSpec.BooleanValue showCreatureFoodHints;
        public final ForgeConfigSpec.BooleanValue showEventFoodHints;
        public final ForgeConfigSpec.BooleanValue showButcheryTooltips;

        Client(ForgeConfigSpec.Builder b) {
            b.push("tooltips");
            showFlavorTooltips = b.define("showFlavorTooltips", true);
            showDietTooltips = b.define("showDietTooltips", true);
            showCreatureFoodHints = b.define("showCreatureFoodHints", true);
            showEventFoodHints = b.define("showEventFoodHints", true);
            showButcheryTooltips = b.define("showButcheryTooltips", true);
            b.pop();
        }
    }

    /** Effect-stacking strictness (spec §10, §9.5). */
    public enum StackingMode { STRICT, MODERATE, FREE }
}
