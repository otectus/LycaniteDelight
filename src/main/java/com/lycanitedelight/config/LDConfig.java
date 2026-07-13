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
        public final ForgeConfigSpec.BooleanValue enableEventPlatters;
        public final ForgeConfigSpec.BooleanValue enableEventPlattersLegacy;
        public final ForgeConfigSpec.EnumValue<StackingMode> foodEffectStackingMode;
        public final ForgeConfigSpec.IntValue bossFoodCooldownSeconds;
        public final ForgeConfigSpec.BooleanValue enableElementalAttunement;
        public final ForgeConfigSpec.BooleanValue attunementVulnerability;
        public final ForgeConfigSpec.DoubleValue attunementDecayPerSecond;
        public final ForgeConfigSpec.IntValue attunementThresholdT1;
        public final ForgeConfigSpec.IntValue attunementThresholdT2;
        public final ForgeConfigSpec.DoubleValue attunementGainPerNutrition;
        public final ForgeConfigSpec.IntValue attunementMax;
        public final ForgeConfigSpec.BooleanValue enableFeastBlocks;
        public final ForgeConfigSpec.BooleanValue enablePetFoodBridge;
        public final ForgeConfigSpec.BooleanValue enableHorseFeedBridge;
        public final ForgeConfigSpec.BooleanValue enableKitchenWarmth;
        public final ForgeConfigSpec.BooleanValue enableCropSpawnerCompatibility;
        public final ForgeConfigSpec.DoubleValue richSoilSprigganChanceMultiplier;
        public final ForgeConfigSpec.BooleanValue enableDungeonFoodLoot;

        // The diet-tag bridge is static tag data and can only be retuned via datapack, not config.
        // Feeding/kitchen/crop/dungeon toggles below gate runtime behaviors that hook a moving
        // Lycanites alpha; they default true but are flagged experimental in the config comments.

        Server(ForgeConfigSpec.Builder b) {
            b.push("butchery");
            enableButcheryLoot = b.define("enableButcheryLoot", true);
            knifeLootMultiplier = b.comment("Scales butchery byproduct chance only; the bonus cut is guaranteed.")
                    .defineInRange("knifeLootMultiplier", 1.0, 0.0, 16.0);
            b.pop();

            b.push("balance");
            enableEventPlatters = b.comment("Whether event platters grant their counter-buff on eating (nutrition always applies).")
                    .define("enableEventPlatters", true);
            foodEffectStackingMode = b.defineEnum("foodEffectStackingMode", StackingMode.MODERATE);
            bossFoodCooldownSeconds = b.comment("Shared cooldown before another platter buff can be gained.")
                    .defineInRange("bossFoodCooldownSeconds", 180, 0, 6000);
            enableFeastBlocks = b.comment("Whether placeable feast blocks can be placed and served (nutrition/buff via the platter path).")
                    .define("enableFeastBlocks", true);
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

            b.push("feeding");
            enablePetFoodBridge = b.comment("EXPERIMENTAL (runtime-unverified): feeding a diet-matching meal to an owned Lycanites pet heals/soothes it (spec §9.1).")
                    .define("enablePetFoodBridge", true);
            enableHorseFeedBridge = b.comment("EXPERIMENTAL (runtime-unverified): horse feed heals/soothes owned Lycanites mounts without taming (spec §9.2).")
                    .define("enableHorseFeedBridge", true);
            b.pop();

            b.push("ecology");
            enableKitchenWarmth = b.comment("EXPERIMENTAL (runtime-unverified): meals eaten near a full kitchen (pot + heat + board + storage) gain slightly longer nourishment (spec §9.3).")
                    .define("enableKitchenWarmth", true);
            enableCropSpawnerCompatibility = b.comment("EXPERIMENTAL (runtime-unverified): tunes Lycanites crop-spawner (Spriggan) interaction with Farmer's Delight crops (spec §9.4).")
                    .define("enableCropSpawnerCompatibility", true);
            richSoilSprigganChanceMultiplier = b.comment("Multiplier applied to Spriggan nuisance-spawn odds on Rich Soil (spec §9.4).")
                    .defineInRange("richSoilSprigganChanceMultiplier", 0.5, 0.0, 4.0);
            enableDungeonFoodLoot = b.comment("EXPERIMENTAL (runtime-unverified): injects themed food into Lycanites dungeon chest loot where the loot tables resolve (spec §5.7, §8.2).")
                    .define("enableDungeonFoodLoot", true);
            b.pop();

            // Deprecated 0.1.x location for enableEventPlatters (relocated to `balance`). Read-only
            // migration shim: default true, honored only via AND in eventPlattersEnabled() so an
            // upgraded world's `world.enableEventPlatters=false` still disables platters. Remove in
            // a future release once 0.1.x upgrades are unlikely.
            b.push("world");
            enableEventPlattersLegacy = b.comment("Deprecated — use balance.enableEventPlatters. Kept only so a 0.1.x setting of false still disables event platters.")
                    .define("enableEventPlatters", true);
            b.pop();
        }

        /** Event platters run only if enabled at the canonical `balance` path AND not disabled at
         *  the deprecated `world` path (0.1.x migration shim, see constructor). */
        public boolean eventPlattersEnabled() {
            return enableEventPlatters.get() && enableEventPlattersLegacy.get();
        }
    }

    /** Client tooltip + HUD toggles (spec §10 client block). */
    public static final class Client {
        public final ForgeConfigSpec.BooleanValue showFlavorTooltips;
        public final ForgeConfigSpec.BooleanValue showDietTooltips;
        public final ForgeConfigSpec.BooleanValue showCreatureFoodHints;
        public final ForgeConfigSpec.BooleanValue showEventFoodHints;
        public final ForgeConfigSpec.BooleanValue showButcheryTooltips;
        public final ForgeConfigSpec.BooleanValue enableAttunementHud;
        public final ForgeConfigSpec.EnumValue<HudAnchor> attunementHudAnchor;

        Client(ForgeConfigSpec.Builder b) {
            b.push("tooltips");
            showFlavorTooltips = b.define("showFlavorTooltips", true);
            showDietTooltips = b.define("showDietTooltips", true);
            showCreatureFoodHints = b.define("showCreatureFoodHints", true);
            showEventFoodHints = b.define("showEventFoodHints", true);
            showButcheryTooltips = b.define("showButcheryTooltips", true);
            b.pop();

            b.push("hud");
            enableAttunementHud = b.comment("Show a small elemental-attunement overlay listing palate/tier per element (server pushes state).")
                    .define("enableAttunementHud", true);
            attunementHudAnchor = b.comment("Screen corner for the attunement HUD.")
                    .defineEnum("attunementHudAnchor", HudAnchor.TOP_LEFT);
            b.pop();
        }
    }

    /** Effect-stacking strictness (spec §10, §9.5). */
    public enum StackingMode { STRICT, MODERATE, FREE }

    /** Screen corner for the attunement HUD overlay. */
    public enum HudAnchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
}
