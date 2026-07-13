package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.data.PackOutput;

/**
 * Feast-block models (spec §6.3). Placeholder art: each feast reuses an existing prepared-food
 * item texture as its block texture (the mod ships placeholder food art), so datagen stays green
 * without new PNGs. Every serving state maps to the same model.
 */
public final class LDBlockStateProvider extends BlockStateProvider {
    public LDBlockStateProvider(PackOutput output, ExistingFileHelper efh) {
        super(output, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void registerStatesAndModels() {
        feast(LDBlocks.DRAGONFIRE_BANQUET, "emberguard_roast");
        feast(LDBlocks.ABYSSAL_SEAFOOD_PLATTER, "stormwatch_chowder");
        feast(LDBlocks.SHADOW_SUPPER, "nightwatch_custard");
        feast(LDBlocks.LUSHSTONE_GARDEN_PIE, "monster_stock");
    }

    private void feast(RegistryObject<Block> block, String textureItem) {
        String name = block.getId().getPath();
        ModelFile model = models().cubeAll(name,
                new ResourceLocation(LycaniteDelight.MOD_ID, "item/" + textureItem));
        getVariantBuilder(block.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(model).build());
        simpleBlockItem(block.get(), model);
    }
}
