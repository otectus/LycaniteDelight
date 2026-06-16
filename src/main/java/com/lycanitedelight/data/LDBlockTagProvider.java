package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/** Empty for now — exists so the item tag provider can resolve block tag contents. */
public final class LDBlockTagProvider extends BlockTagsProvider {
    public LDBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                              @Nullable ExistingFileHelper efh) {
        super(output, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Block bridge tags land in Phase 4 (feasts, cutting boards).
    }
}
