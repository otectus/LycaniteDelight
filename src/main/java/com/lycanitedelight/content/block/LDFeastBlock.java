package com.lycanitedelight.content.block;

import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.food.EffectFamily;
import com.lycanitedelight.content.food.PlatterBuffs;
import com.lycanitedelight.event.LDAttunementHandler;
import com.lycanitedelight.event.LDKitchenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Placeable feast block (spec §6.3). A composed vanilla {@link Block} — deliberately NOT a
 * subclass of Farmer's Delight's {@code FeastBlock}, honoring the architecture rule that no
 * FD/Lycanites class is imported outside {@code bridge/}. Servings live in a blockstate int
 * (like FD's own feast), so no block entity is needed. Each serving feeds the diner, routes
 * a themed counter-buff through {@link PlatterBuffs}, builds elemental attunement, and checks
 * kitchen warmth. A single bowl is returned when the last serving finishes; breaking a partly
 * eaten feast drops a bowl instead of restoring servings. Config-gated by {@code enableFeastBlocks}.
 */
public class LDFeastBlock extends Block {
    public static final int MAX_SERVINGS = 4;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MAX_SERVINGS);

    private final EffectFamily family;
    private final boolean cleanse;
    private final Supplier<MobEffectInstance> buff;
    private final int nutrition;
    private final float saturation;
    private final VoxelShape[] shapes = new VoxelShape[MAX_SERVINGS + 1];

    public LDFeastBlock(String name, Properties props, EffectFamily family, boolean cleanse,
                        Supplier<MobEffectInstance> buff, int nutrition, float saturation) {
        super(props);
        this.family = family;
        this.cleanse = cleanse;
        this.buff = buff;
        this.nutrition = nutrition;
        this.saturation = saturation;
        for (int servings = 1; servings <= MAX_SERVINGS; servings++) {
            VoxelShape shape = Shapes.empty();
            for (var box : FeastGeometry.create(name, servings)) {
                shape = Shapes.or(shape, Block.box(box.x1(), box.y1(), box.z1(),
                        box.x2(), box.y2(), box.z2()));
            }
            shapes[servings] = shape.optimize();
        }
        registerDefaultState(defaultBlockState().setValue(SERVINGS, MAX_SERVINGS));
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[state.getValue(SERVINGS)];
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                  LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (facing == Direction.DOWN && !state.canSurvive(level, currentPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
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
        if (!player.canEat(false)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        int servings = state.getValue(SERVINGS);
        if (player instanceof ServerPlayer sp) {
            PlatterBuffs.serve(sp, family, cleanse, buff);
            sp.getFoodData().eat(nutrition, saturation);
            LDAttunementHandler.applyFoodAttunement(sp, new ItemStack(this.asItem()), nutrition);
            LDKitchenHandler.applyIfInKitchen(sp, nutrition);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.0f);

        if (servings <= 1) {
            if (!player.getAbilities().instabuild) {
                ItemStack bowl = new ItemStack(Items.BOWL);
                if (!player.getInventory().add(bowl)) player.drop(bowl, false);
            }
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
        }
        return InteractionResult.CONSUME;
    }
}
