package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kitchen warmth (spec §5.6, §9.3). A meal finished within a small radius of a full
 * kitchen — a Farmer's Delight cooking pot, a lit heat source, a cutting board, and storage
 * (cabinets, chests, barrels, or FD baskets) — grants a short Well Fed pulse and extends active
 * Farmer's Delight Nourishment. Blocks are matched by {@link ResourceLocation} / {@link TagKey}
 * so no FD class is imported. The scan runs only on eat/feast events (never per tick) and its
 * result is cached briefly per position. Server-side, config-gated.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDKitchenHandler {
    private LDKitchenHandler() {}

    private static final int RADIUS = 4;
    private static final int CACHE_TTL = 40; // ticks (~2s)
    private static final int WARMTH_TICKS = 600;
    private static final TagKey<Block> FD_CABINETS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("farmersdelight", "cabinets"));
    private static final TagKey<Block> FD_HEAT_SOURCES =
            TagKey.create(Registries.BLOCK, new ResourceLocation("farmersdelight", "heat_sources"));
    private static final TagKey<Block> FORGE_CHESTS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("forge", "chests"));
    private static final TagKey<Block> FORGE_BARRELS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("forge", "barrels"));
    private static final ResourceLocation NOURISHMENT_ID =
            new ResourceLocation("farmersdelight", "nourishment");

    private record CacheEntry(ResourceKey<Level> dimension, long pos, long expiry, boolean kitchen) {}
    private static final Map<UUID, CacheEntry> CACHE = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        FoodProperties food = event.getItem().getFoodProperties(p);
        if (food == null) return;
        applyIfInKitchen(p, food.getNutrition());
    }

    /** Applies kitchen warmth if enabled, nutrition qualifies as a meal (>= 4), and a full kitchen is nearby. */
    public static void applyIfInKitchen(Player p, int nutrition) {
        if (!LDConfig.SERVER.enableKitchenWarmth.get()) return;
        if (p.level().isClientSide || nutrition < 4) return;
        if (!hasKitchen(p)) return;

        p.addEffect(new MobEffectInstance(LDEffects.WELL_FED.get(), WARMTH_TICKS, 0, true, false, true));
        MobEffect nourishment = ForgeRegistries.MOB_EFFECTS.getValue(NOURISHMENT_ID);
        if (nourishment != null) {
            MobEffectInstance current = p.getEffect(nourishment);
            if (current != null) {
                p.addEffect(new MobEffectInstance(nourishment, current.getDuration() + WARMTH_TICKS,
                        current.getAmplifier(), current.isAmbient(), current.isVisible(), current.showIcon()));
            }
        }
    }

    private static boolean hasKitchen(Player p) {
        BlockPos center = p.blockPosition();
        CacheEntry cached = CACHE.get(p.getUUID());
        long now = p.level().getGameTime();
        if (cached != null && cached.dimension.equals(p.level().dimension())
                && cached.pos == center.asLong() && now < cached.expiry) return cached.kitchen;

        boolean result = scan(p.level(), center);
        CACHE.put(p.getUUID(), new CacheEntry(p.level().dimension(), center.asLong(), now + CACHE_TTL, result));
        return result;
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CACHE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        CACHE.clear();
    }

    private static boolean scan(Level level, BlockPos center) {
        boolean pot = false, heat = false, board = false, storage = false;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.isLoaded(m)) continue;
                    BlockState state = level.getBlockState(m);
                    if (state.isAir()) continue;
                    ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
                    String key = id != null ? id.toString() : "";

                    if ("farmersdelight:cooking_pot".equals(key)) {
                        pot = true;
                    } else if ("farmersdelight:cutting_board".equals(key)) {
                        board = true;
                    }
                    if (!heat && isLitHeatSource(state, key)) {
                        heat = true;
                    }
                    if (!storage && isStorage(state, key)) {
                        storage = true;
                    }
                    if (pot && heat && board && storage) return true;
                }
            }
        }
        return false;
    }

    private static boolean isLitHeatSource(BlockState state, String id) {
        boolean heatBlock = state.is(FD_HEAT_SOURCES)
                || "farmersdelight:stove".equals(id)
                || "minecraft:campfire".equals(id)
                || "minecraft:soul_campfire".equals(id);
        return heatBlock && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT));
    }

    private static boolean isStorage(BlockState state, String id) {
        return state.is(FD_CABINETS)
                || state.is(FORGE_CHESTS)
                || state.is(FORGE_BARRELS)
                || "farmersdelight:basket".equals(id)
                || "minecraft:chest".equals(id)
                || "minecraft:trapped_chest".equals(id)
                || "minecraft:barrel".equals(id);
    }
}
