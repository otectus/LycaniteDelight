package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDBlocks;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Progression breadcrumbs for the cooking loop (spec §13): butcher a cut, render the
 * keystone stock, master an element, set out a platter. Criteria reference only LD
 * items so no foreign symbols leak in.
 */
public final class LDAdvancementProvider extends ForgeAdvancementProvider {
    public LDAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                 ExistingFileHelper efh) {
        super(output, lookup, efh, List.of(LDAdvancementProvider::generate));
    }

    private static void generate(HolderLookup.Provider registries, Consumer<Advancement> saver,
                                 ExistingFileHelper efh) {
        Advancement root = Advancement.Builder.advancement()
                .display(LDItems.MAKA_RIBS.get(),
                        title("field_dressing"), description("field_dressing"),
                        new ResourceLocation("minecraft", "textures/gui/advancements/backgrounds/husbandry.png"),
                        FrameType.TASK, true, true, false)
                .addCriterion("has_any_cut", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(
                                LDItems.MAKA_RIBS.get(), LDItems.YALE_SHANK.get(), LDItems.BOBEKO_CHOP.get(),
                                LDItems.ARISAUR_STEAK.get(), LDItems.JOUSTE_HAUNCH.get(), LDItems.SILEX_FILLET.get(),
                                LDItems.IKA_TENTACLE.get(), LDItems.KRAKE_STEAK.get(), LDItems.CONCAPEDE_SEGMENT.get(),
                                LDItems.ASPID_CUTLET.get()).build()))
                .save(saver, id("main/field_dressing"), efh);

        Advancement stock = Advancement.Builder.advancement()
                .parent(root)
                .display(LDItems.MONSTER_STOCK.get(),
                        title("stockmaker"), description("stockmaker"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("has_monster_stock", InventoryChangeTrigger.TriggerInstance.hasItems(
                        LDItems.MONSTER_STOCK.get()))
                .save(saver, id("main/stockmaker"), efh);

        Advancement.Builder.advancement()
                .parent(root)
                .display(LDItems.FIRE_MARINATED_CUT.get(),
                        title("elemental_palate"), description("elemental_palate"),
                        null, FrameType.GOAL, true, true, false)
                .addCriterion("ate_marinated_cut", ConsumeItemTrigger.TriggerInstance.usedItem(
                        ItemPredicate.Builder.item().of(
                                LDItems.FIRE_MARINATED_CUT.get(), LDItems.FROST_MARINATED_CUT.get(),
                                LDItems.WATER_MARINATED_CUT.get(), LDItems.SHADOW_MARINATED_CUT.get(),
                                LDItems.VENOM_CURED_CUT.get()).build()))
                .save(saver, id("main/elemental_palate"), efh);

        Advancement.Builder.advancement()
                .parent(stock)
                .display(LDItems.EMBERGUARD_ROAST.get(),
                        title("set_the_table"), description("set_the_table"),
                        null, FrameType.GOAL, true, true, false)
                .requirements(RequirementsStrategy.OR)
                .addCriterion("has_platter", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(
                                LDItems.EMBERGUARD_ROAST.get(), LDItems.STORMWATCH_CHOWDER.get(),
                                LDItems.NIGHTWATCH_CUSTARD.get(), LDItems.PLAGUE_DOCTOR_BROTH.get()).build()))
                .save(saver, id("main/set_the_table"), efh);

        // Dungeon pantry loot (spec §13) — obtaining a themed portion left in a chest.
        Advancement.Builder.advancement()
                .parent(root)
                .display(LDItems.NIGHTWATCH_CUSTARD.get(),
                        title("dungeon_pantry"), description("dungeon_pantry"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("has_pantry_food", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(
                                LDItems.MONSTER_STOCK.get(), LDItems.JOUSTE_HAUNCH.get(),
                                LDItems.SHADOW_MARINATED_CUT.get(), LDItems.NIGHTWATCH_CUSTARD.get(),
                                LDItems.VENOM_CURED_CUT.get(), LDItems.EMBERGUARD_ROAST.get()).build()))
                .save(saver, id("main/dungeon_pantry"), efh);

        // Placeable feast (spec §13) — obtaining a feast to set out before a fight.
        Advancement.Builder.advancement()
                .parent(root)
                .display(LDBlocks.DRAGONFIRE_BANQUET.get(),
                        title("feast_before_fury"), description("feast_before_fury"),
                        null, FrameType.GOAL, true, true, false)
                .addCriterion("has_feast", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(
                                LDBlocks.DRAGONFIRE_BANQUET.get(), LDBlocks.ABYSSAL_SEAFOOD_PLATTER.get(),
                                LDBlocks.SHADOW_SUPPER.get(), LDBlocks.LUSHSTONE_GARDEN_PIE.get()).build()))
                .save(saver, id("main/feast_before_fury"), efh);
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(LycaniteDelight.MOD_ID, path);
    }

    private static Component title(String name) {
        return Component.translatable("advancements.lycanitesdelight." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements.lycanitesdelight." + name + ".description");
    }
}
