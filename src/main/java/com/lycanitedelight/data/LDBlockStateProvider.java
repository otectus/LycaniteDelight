package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.content.block.FeastGeometry;
import com.lycanitedelight.content.block.LDFeastBlock;
import com.lycanitedelight.registry.LDBlocks;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.data.PackOutput;

/** Low platter models with a separate, visibly depleted model for each serving count. */
public final class LDBlockStateProvider extends BlockStateProvider {
    public LDBlockStateProvider(PackOutput output, ExistingFileHelper efh) {
        super(output, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void registerStatesAndModels() {
        for (var block : LDBlocks.ALL.get()) feast(block);
    }

    private void feast(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        ModelFile[] states = new ModelFile[LDFeastBlock.MAX_SERVINGS + 1];
        for (int servings = 1; servings <= LDFeastBlock.MAX_SERVINGS; servings++) {
            BlockModelBuilder model = models().withExistingParent(FeastGeometry.modelName(name, servings),
                            mcLoc("block/block"))
                    .texture("all", new ResourceLocation(LycaniteDelight.MOD_ID, "block/" + name))
                    .texture("particle", "#all");
            for (var box : FeastGeometry.create(name, servings)) {
                var element = model.element().from(box.x1(), box.y1(), box.z1())
                        .to(box.x2(), box.y2(), box.z2());
                for (Direction direction : Direction.values()) {
                    var uv = FeastGeometry.uv(box, direction.getName());
                    element.face(direction).texture("#all")
                            .uvs(uv.u1(), uv.v1(), uv.u2(), uv.v2()).end();
                }
                element.end();
            }
            states[servings] = model;
        }
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(states[state.getValue(LDFeastBlock.SERVINGS)]).build());
        simpleBlockItem(block.get(), states[LDFeastBlock.MAX_SERVINGS]);
    }
}
