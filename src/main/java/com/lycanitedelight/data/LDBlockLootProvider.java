package com.lycanitedelight.data;

import com.lycanitedelight.registry.LDBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Block loot for feast blocks — each drops its own item when broken (spec §6.3). */
public final class LDBlockLootProvider {
    private LDBlockLootProvider() {}

    public static LootTableProvider create(PackOutput output) {
        return new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(FeastLoot::new, LootContextParamSets.BLOCK)));
    }

    private static final class FeastLoot extends BlockLootSubProvider {
        private FeastLoot() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }

        @Override
        protected void generate() {
            for (var block : LDBlocks.ALL.get()) {
                dropSelf(block.get());
            }
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return Arrays.stream(LDBlocks.ALL.get()).map(r -> (Block) r.get()).collect(Collectors.toList());
        }
    }
}
