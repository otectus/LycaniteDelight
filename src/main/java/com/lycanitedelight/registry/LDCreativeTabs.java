package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class LDCreativeTabs {
    private LDCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LycaniteDelight.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = REGISTRY.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + LycaniteDelight.MOD_ID))
                    .icon(() -> new ItemStack(LDItems.MONSTER_STOCK.get()))
                    .displayItems((params, output) -> {
                        for (var item : LDItems.ALL.get()) {
                            output.accept(item.get());
                        }
                        for (var item : LDBlocks.items()) {
                            output.accept(item.get());
                        }
                    })
                    .build());
}
