package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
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
 * kitchen — a Farmer's Delight cooking pot, a heat source, a cutting board, and storage —
 * grants a short extra helping of nourishment (a brief Well Fed pulse). Blocks are matched
 * by {@link ResourceLocation} so no FD class is imported. The scan runs only on the eat
 * event (never per tick) and its result is cached per position for a couple of seconds so
 * repeat meals in one base don't rescan (spec §9.3). Server-side, config-gated.
 *
 * <p>EXPERIMENTAL: runtime-unverified (no client/dedicated server here) — compile + review only.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDKitchenHandler {
    private LDKitchenHandler() {}

    private static final int RADIUS = 4;
    private static final int CACHE_TTL = 40; // ticks (~2s)

    private record CacheEntry(ResourceKey<Level> dimension, long pos, long expiry, boolean kitchen) {}
    private static final Map<UUID, CacheEntry> CACHE = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!LDConfig.SERVER.enableKitchenWarmth.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        if (event.getItem().getFoodProperties(p) == null) return; // meals only
        if (!hasKitchen(p)) return;
        // A slightly longer helping of nourishment — never a boss-tier buff (spec §5.6).
        p.addEffect(new MobEffectInstance(LDEffects.WELL_FED.get(), 600, 0, true, false, true));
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
                    if (id == null) continue;
                    switch (id.toString()) {
                        case "farmersdelight:cooking_pot" -> pot = true;
                        case "farmersdelight:cutting_board" -> board = true;
                        case "farmersdelight:stove", "minecraft:campfire", "minecraft:soul_campfire" -> {
                            if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT)) heat = true;
                        }
                        case "minecraft:chest", "minecraft:trapped_chest", "minecraft:barrel" -> storage = true;
                        default -> { }
                    }
                    if (pot && heat && board && storage) return true;
                }
            }
        }
        return false;
    }
}
