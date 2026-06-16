package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/** Generates item/generated models for every LD item (spec §12.4). */
public final class LDItemModelProvider extends ItemModelProvider {
    public LDItemModelProvider(PackOutput output, ExistingFileHelper efh) {
        super(output, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void registerModels() {
        for (var item : LDItems.ALL.get()) {
            String name = item.getId().getPath();
            withExistingParent(name, "item/generated")
                    .texture("layer0", "lycanitesdelight:item/" + name);
        }
    }
}
