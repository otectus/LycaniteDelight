package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.food.ElementalPalate;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Elemental Attunement (spec §4). Server-side, API-free: reads our own cuisine item tags
 * and vanilla damage-type tags only. Sustaining a cuisine builds standing resistance;
 * the Fire⇄Frost pair also grants opposite-element vulnerability at T2.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDAttunementHandler {
    private LDAttunementHandler() {}

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        ItemStack stack = event.getItem();
        var food = stack.getFoodProperties(p);
        if (food == null) return;
        // Richer meals attune faster: gain scales with the food's nutrition (spec §4.3).
        float gain = (float) (food.getNutrition() * LDConfig.SERVER.attunementGainPerNutrition.get());
        if (gain <= 0f) return;
        for (LDElements e : LDElements.values()) {
            if (stack.is(e.cuisineTag())) ElementalPalate.add(p, e, gain);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.level().isClientSide) return;
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (event.player.tickCount % 20 != 0) return; // once per second
        ElementalPalate.decay(event.player, LDConfig.SERVER.attunementDecayPerSecond.get().floatValue());
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        for (LDElements e : LDElements.values()) {
            if (e.resistsDamage == null || !event.getSource().is(e.resistsDamage)) continue;

            int t = ElementalPalate.tier(p, e);
            if (t >= 1) event.setAmount(event.getAmount() * (t == 2 ? 0.6f : 0.8f)); // -40% / -20%

            // Opposite-element vulnerability (Fire⇄Frost only, spec §4.2/§4.5).
            LDElements opp = e.opposite();
            if (opp != null && LDConfig.SERVER.attunementVulnerability.get()
                    && ElementalPalate.tier(p, opp) >= 2) {
                event.setAmount(event.getAmount() * 1.25f);
            }
        }
    }
}
