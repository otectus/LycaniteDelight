package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.food.ElementalPalate;
import com.lycanitedelight.net.LDNetwork;
import com.lycanitedelight.net.PalateSyncPacket;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Elemental Attunement (spec §4). Server-side, API-free: reads our own cuisine item tags
 * and damage-type tags only. Sustaining a cuisine builds standing resistance; the
 * Fire⇄Frost pair also grants opposite-element vulnerability at T2. POISON attunement
 * shrugs off the poison effect and NATURE grants a slow regen pulse — neither maps onto
 * a damage type, so they hook effect application and the tick instead.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDAttunementHandler {
    private LDAttunementHandler() {}

    private static final Map<UUID, float[]> LAST_SYNCED = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        ItemStack stack = event.getItem();
        var food = stack.getFoodProperties(p);
        if (food == null) return;
        applyFoodAttunement(p, stack, food.getNutrition());
    }

    /** Applies elemental palate gain for a consumed food or feast serving, then syncs the HUD. */
    public static void applyFoodAttunement(Player p, ItemStack stack, int nutrition) {
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        if (p.level().isClientSide) return;
        // Richer meals attune faster: gain scales with the food's nutrition (spec §4.3).
        float gain = (float) (nutrition * LDConfig.SERVER.attunementGainPerNutrition.get());
        if (gain <= 0f) return;
        boolean updated = false;
        for (LDElements e : LDElements.values()) {
            if (stack.is(e.cuisineTag())) {
                ElementalPalate.add(p, e, gain);
                updated = true;
            }
        }
        if (updated && p instanceof ServerPlayer sp) {
            syncIfChanged(sp, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.level().isClientSide) return;
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        Player p = event.player;
        if (p.tickCount % 20 != 0) return; // once per second
        ElementalPalate.decay(p, LDConfig.SERVER.attunementDecayPerSecond.get().floatValue());

        // Push the palate snapshot to the owning client only when values meaningfully change.
        if (p instanceof ServerPlayer sp) {
            syncIfChanged(sp, false);
        }

        // NATURE payoff: a slow mending pulse while hurt (T1 every 15s, T2 every 10s).
        int nature = ElementalPalate.tier(p, LDElements.NATURE);
        if (nature >= 1 && p.getHealth() < p.getMaxHealth()
                && p.tickCount % (nature >= 2 ? 200 : 300) == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) syncIfChanged(sp, true);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) syncIfChanged(sp, true);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) syncIfChanged(sp, true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SYNCED.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST_SYNCED.clear();
    }

    private static void syncIfChanged(ServerPlayer sp, boolean force) {
        LDElements[] elements = LDElements.values();
        float[] snapshot = new float[elements.length];
        for (int i = 0; i < elements.length; i++) {
            snapshot[i] = ElementalPalate.get(sp, elements[i]);
        }
        UUID id = sp.getUUID();
        float[] prev = LAST_SYNCED.get(id);
        if (!force && prev != null && !changedEnough(prev, snapshot)) return;
        LAST_SYNCED.put(id, snapshot);
        LDNetwork.toPlayer(sp, new PalateSyncPacket(snapshot));
    }

    private static boolean changedEnough(float[] prev, float[] next) {
        if (prev.length != next.length) return true;
        for (int i = 0; i < prev.length; i++) {
            if ((prev[i] == 0f) != (next[i] == 0f)) return true;
            if (Math.abs(prev[i] - next[i]) >= 0.05f) return true;
        }
        return false;
    }

    /** POISON payoff: T2 shrugs off incoming poison entirely, T1 half the time. */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() != MobEffects.POISON) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;
        int t = ElementalPalate.tier(p, LDElements.POISON);
        if (t >= 2 || (t == 1 && p.getRandom().nextFloat() < 0.5f)) {
            event.setResult(Event.Result.DENY);
        }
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
