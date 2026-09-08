package com.lycanitedelight.data;

import com.lycanitedelight.registry.LDBlocks;
import com.lycanitedelight.content.block.LDFeastBlock;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Only untouched feasts drop a placeable feast; partially eaten feasts leave a bowl. */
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
                var full = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                .hasProperty(LDFeastBlock.SERVINGS, LDFeastBlock.MAX_SERVINGS));
                add(block.get(), LootTable.lootTable().withPool(applyExplosionCondition(block.get(),
                        LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                                .add(LootItem.lootTableItem(block.get()).when(full)
                                        .otherwise(LootItem.lootTableItem(Items.BOWL))))));
            }
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return Arrays.stream(LDBlocks.ALL.get()).map(r -> (Block) r.get()).collect(Collectors.toList());
        }
    }
}
