package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/** Block bridge tags — feast blocks join {@code farmersdelight:feasts} so FD treats them as feasts. */
public final class LDBlockTagProvider extends BlockTagsProvider {
    public LDBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                              @Nullable ExistingFileHelper efh) {
        super(output, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagKey<Block> feasts = TagKey.create(Registries.BLOCK, new ResourceLocation("farmersdelight", "feasts"));
        var feastTag = tag(feasts);
        for (var block : LDBlocks.ALL.get()) {
            feastTag.add(block.get());
        }
    }
}
