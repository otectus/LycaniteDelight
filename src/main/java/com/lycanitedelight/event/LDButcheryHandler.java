package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Quality-graded cuts give a small eat bonus (spec §6.1). The grade rides on the
 * {@code ld_quality} NBT written by {@link LDButcheryDropHandler}.
 * Server-side only.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDButcheryHandler {
    private LDButcheryHandler() {}

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        var tag = event.getItem().getTag();
        if (tag == null || !tag.contains("ld_quality")) return;
        int q = tag.getInt("ld_quality");
        if (q <= 0) return;
        // Feeding memory (§5.4): a visible Well Fed trickle scaled by grade
        // (prime -> 30s, pristine -> 60s II) instead of an invisible saturation blip.
        p.addEffect(new MobEffectInstance(LDEffects.WELL_FED.get(), q >= 2 ? 1200 : 600, q - 1));
    }
}
