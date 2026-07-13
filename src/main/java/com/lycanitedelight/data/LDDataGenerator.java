package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Data-generation entry point (spec §12.4). Runs on {@code runData}. Everything
 * data-expressible is generated here so the datapack-only edition is a byproduct.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LDDataGenerator {
    private LDDataGenerator() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        var lookup = event.getLookupProvider();
        var efh = event.getExistingFileHelper();
        boolean server = event.includeServer();
        boolean client = event.includeClient();

        // 1.20.1 addProvider takes a DataProvider.Factory<T> (PackOutput -> provider) and returns T.
        // Explicit Factory cast disambiguates from the deprecated addProvider(boolean, DataProvider).
        LDBlockTagProvider blockTags = gen.addProvider(server,
                (DataProvider.Factory<LDBlockTagProvider>) out -> new LDBlockTagProvider(out, lookup, efh));
        gen.addProvider(server,
                (DataProvider.Factory<LDDietBridgeProvider>) out ->
                        new LDDietBridgeProvider(out, lookup, blockTags.contentsGetter(), efh));
        gen.addProvider(server,
                (DataProvider.Factory<LDDamageTypeTagProvider>) out ->
                        new LDDamageTypeTagProvider(out, lookup, efh));
        gen.addProvider(server,
                (DataProvider.Factory<LDEntityTypeTagProvider>) out ->
                        new LDEntityTypeTagProvider(out, lookup, efh));
        gen.addProvider(server,
                (DataProvider.Factory<LDAdvancementProvider>) out ->
                        new LDAdvancementProvider(out, lookup, efh));
        gen.addProvider(server,
                (DataProvider.Factory<LDGlobalLootModifierProvider>) LDGlobalLootModifierProvider::new);
        gen.addProvider(server,
                (DataProvider.Factory<net.minecraft.data.loot.LootTableProvider>) LDBlockLootProvider::create);
        gen.addProvider(server,
                (DataProvider.Factory<LDRecipeProvider>) LDRecipeProvider::new);

        // Client assets.
        gen.addProvider(client,
                (DataProvider.Factory<LDItemModelProvider>) out -> new LDItemModelProvider(out, efh));
        gen.addProvider(client,
                (DataProvider.Factory<LDBlockStateProvider>) out -> new LDBlockStateProvider(out, efh));
        gen.addProvider(client,
                (DataProvider.Factory<LDLangProvider>) LDLangProvider::new);
    }
}
