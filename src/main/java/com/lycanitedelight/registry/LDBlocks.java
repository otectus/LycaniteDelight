package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.block.LDFeastBlock;
import com.lycanitedelight.content.food.EffectFamily;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Placeable feast blocks (spec §6.3). Each block is a composed {@link LDFeastBlock} (no FD
 * subclass — architecture rule) with a matching {@link BlockItem} so it is craftable, placeable,
 * and appears in the creative tab. Buffs route through the shared platter cooldown/harmonizer.
 */
public final class LDBlocks {
    private LDBlocks() {}

    public static final DeferredRegister<Block> REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCKS, LycaniteDelight.MOD_ID);

    private static final List<RegistryObject<Item>> ITEMS = new ArrayList<>();

    public static final RegistryObject<Block> DRAGONFIRE_BANQUET = feast("dragonfire_banquet",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 4800), 6, 0.6f);
    public static final RegistryObject<Block> ABYSSAL_SEAFOOD_PLATTER = feast("abyssal_seafood_platter",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.WATER_BREATHING, 4800), 6, 0.6f);
    public static final RegistryObject<Block> SHADOW_SUPPER = feast("shadow_supper",
            EffectFamily.ELEMENTAL, false, () -> new MobEffectInstance(MobEffects.NIGHT_VISION, 4800), 6, 0.6f);
    public static final RegistryObject<Block> LUSHSTONE_GARDEN_PIE = feast("lushstone_garden_pie",
            EffectFamily.DEFENSE, false, () -> new MobEffectInstance(MobEffects.ABSORPTION, 2400), 6, 0.6f);

    private static RegistryObject<Block> feast(String name, EffectFamily family, boolean cleanse,
                                               Supplier<MobEffectInstance> buff, int nutrition, float saturation) {
        RegistryObject<Block> block = REGISTRY.register(name, () -> new LDFeastBlock(
                name,
                BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN)
                        .strength(0.5f).sound(SoundType.WOOL).noOcclusion(),
                family, cleanse, buff, nutrition, saturation));
        ITEMS.add(LDItems.REGISTRY.register(name, () -> new BlockItem(block.get(), new Item.Properties().stacksTo(1)) {
            @Override
            public InteractionResult place(BlockPlaceContext context) {
                if (!LDConfig.SERVER.enableFeastBlocks.get()) return InteractionResult.FAIL;
                return super.place(context);
            }
        }));
        return block;
    }

    /** Feast BlockItems, for creative-tab inclusion (spec §6.3). */
    public static List<RegistryObject<Item>> items() {
        return ITEMS;
    }

    /** Every feast block, in registration order — drives blockstate/loot/lang datagen. */
    @SuppressWarnings("unchecked")
    public static final Supplier<RegistryObject<Block>[]> ALL = () -> new RegistryObject[]{
            DRAGONFIRE_BANQUET, ABYSSAL_SEAFOOD_PLATTER, SHADOW_SUPPER, LUSHSTONE_GARDEN_PIE
    };
}
