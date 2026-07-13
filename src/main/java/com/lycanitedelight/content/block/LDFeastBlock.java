package com.lycanitedelight.content.block;

import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.food.EffectFamily;
import com.lycanitedelight.content.food.PlatterBuffs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * Placeable feast block (spec §6.3). A composed vanilla {@link Block} — deliberately NOT a
 * subclass of Farmer's Delight's {@code FeastBlock}, honoring the architecture rule that no
 * FD/Lycanites class is imported outside {@code bridge/}. Servings live in a blockstate int
 * (like FD's own feast), so no block entity is needed. Each serving feeds the diner and routes
 * a themed counter-buff through {@link PlatterBuffs} — the same cooldown/harmonizer gate as
 * event platters — so grazing a feast can't be stacked into a boss kit. A bowl is returned per
 * serving; the block is consumed when the last serving is taken. Config-gated by
 * {@code enableFeastBlocks}.
 *
 * <p>EXPERIMENTAL: runtime-unverified (no client here) — compile + review only.
 */
public class LDFeastBlock extends Block {
    public static final int MAX_SERVINGS = 4;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MAX_SERVINGS);

    private final EffectFamily family;
    private final boolean cleanse;
    private final Supplier<MobEffectInstance> buff;
    private final int nutrition;
    private final float saturation;

    public LDFeastBlock(Properties props, EffectFamily family, boolean cleanse,
                        Supplier<MobEffectInstance> buff, int nutrition, float saturation) {
        super(props);
        this.family = family;
        this.cleanse = cleanse;
        this.buff = buff;
        this.nutrition = nutrition;
        this.saturation = saturation;
        registerDefaultState(defaultBlockState().setValue(SERVINGS, MAX_SERVINGS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SERVINGS);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!LDConfig.SERVER.enableFeastBlocks.get()) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        int servings = state.getValue(SERVINGS);
        if (player instanceof ServerPlayer sp) {
            PlatterBuffs.serve(sp, family, cleanse, buff);
            player.getFoodData().eat(nutrition, saturation);
        }
        if (!player.getAbilities().instabuild) {
            ItemStack bowl = new ItemStack(Items.BOWL);
            if (!player.getInventory().add(bowl)) player.drop(bowl, false);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.0f);

        if (servings <= 1) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
        }
        return InteractionResult.CONSUME;
    }
}
