package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Crop / compost / Spriggan tuning (spec §5.6, §9.4). Farmer's Delight Rich Soil and Rich
 * Soil Farmland should be calmer places to farm: when a newly spawned Lycanites Spriggan
 * (from its {@code crop} spawner, which bypasses Forge's {@code FinalizeSpawn} hook via
 * {@code ignoreForgeCanSpawnEvent: true}) joins the world on or adjacent to Rich Soil or
 * Rich Soil Farmland, a share of spawns are cancelled per {@code richSoilSprigganChanceMultiplier}.
 * Matched purely by entity/block {@link ResourceLocation} — no Lycanites class imported.
 * Server-side, config-gated.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDCropHandler {
    private LDCropHandler() {}

    private static final ResourceLocation SPRIGGAN = new ResourceLocation("lycanitesmobs", "spriggan");
    private static final ResourceLocation RICH_SOIL = new ResourceLocation("farmersdelight", "rich_soil");
    private static final ResourceLocation RICH_SOIL_FARMLAND = new ResourceLocation("farmersdelight", "rich_soil_farmland");

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!LDConfig.SERVER.enableCropSpawnerCompatibility.get()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (!SPRIGGAN.equals(id)) return;

        LevelAccessor level = event.getLevel();
        BlockPos pos = mob.blockPosition();
        if (!isRichSoilNear(level, pos)) return;

        // multiplier < 1 thins nuisance spawns; cancel with probability (1 - multiplier).
        double mult = LDConfig.SERVER.richSoilSprigganChanceMultiplier.get();
        if (mob.getRandom().nextDouble() >= mult) {
            event.setCanceled(true);
        }
    }

    private static boolean isRichSoilNear(LevelAccessor level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy >= -2; dy--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    ResourceLocation id = ForgeRegistries.BLOCKS.getKey(level.getBlockState(cursor).getBlock());
                    if (RICH_SOIL.equals(id) || RICH_SOIL_FARMLAND.equals(id)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
