package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Crop / compost / Spriggan tuning (spec §5.6, §9.4). Farmer's Delight Rich Soil should be
 * a calmer place to farm: when a Lycanites Spriggan (its {@code crop} spawner's nuisance mob)
 * finalizes a spawn on or just above Rich Soil, a share of those spawns are cancelled per
 * {@code richSoilSprigganChanceMultiplier}. Matched purely by entity/block {@link ResourceLocation}
 * — no Lycanites class imported. Server-side, config-gated.
 *
 * <p>EXPERIMENTAL: runtime-unverified (no client/dedicated server here) and dependent on the
 * alpha's spawner internals — compile + review only. The spec's "protective Spriggan after
 * composting" flourish is left to a later pass; this ships the core nuisance reduction.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDCropHandler {
    private LDCropHandler() {}

    private static final ResourceLocation SPRIGGAN = new ResourceLocation("lycanitesmobs", "spriggan");
    private static final ResourceLocation RICH_SOIL = new ResourceLocation("farmersdelight", "rich_soil");

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!LDConfig.SERVER.enableCropSpawnerCompatibility.get()) return;
        Mob mob = event.getEntity();
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null || !id.equals(SPRIGGAN)) return;

        ServerLevelAccessor level = event.getLevel();
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (!isRichSoilNear(level, pos)) return;

        // multiplier < 1 thins nuisance spawns; cancel with probability (1 - multiplier).
        double mult = LDConfig.SERVER.richSoilSprigganChanceMultiplier.get();
        if (mob.getRandom().nextDouble() >= mult) {
            event.setSpawnCancelled(true);
        }
    }

    private static boolean isRichSoilNear(ServerLevelAccessor level, BlockPos pos) {
        for (BlockPos p : new BlockPos[]{pos.below(), pos, pos.below().below()}) {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(level.getBlockState(p).getBlock());
            if (RICH_SOIL.equals(id)) return true;
        }
        return false;
    }
}
