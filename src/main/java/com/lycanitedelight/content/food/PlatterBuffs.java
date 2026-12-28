package com.lycanitedelight.content.food;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.function.Supplier;

/**
 * Shared application of a themed counter-buff, used by both event-platter items and placeable
 * feast blocks (spec §5.2, §6.3). The buff is gated by {@code enableEventPlatters}, a shared
 * re-buff cooldown ({@code bossFoodCooldownSeconds}), and the {@link FoodEffectHarmonizer} so
 * neither eating platters nor grazing a feast can be stacked into a boss kit. Cooldown and
 * per-family budget live on the player's {@code PlayerPersisted} sub-tag so they survive death.
 */
public final class PlatterBuffs {
    private PlatterBuffs() {}

    private static final String COOLDOWN_KEY = LycaniteDelight.MOD_ID + ":platter_cooldown_until";
    private static final String FAMILIES_KEY = LycaniteDelight.MOD_ID + ":platter_families";
    private static final String EFFECT_SUFFIX = "_effect";

    /** @return true if the buff was applied; false if disabled, on cooldown, or harmonizer-blocked. */
    public static boolean serve(ServerPlayer p, EffectFamily family, boolean cleanse,
                                Supplier<MobEffectInstance> buff) {
        if (!LDConfig.SERVER.eventPlattersEnabled()) return false;
        long now = p.level().getGameTime();
        CompoundTag root = p.getPersistentData();
        CompoundTag data = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, data); // attach if freshly created; survives death/clone
        if (now < data.getLong(COOLDOWN_KEY)) return false;
        if (!FoodEffectHarmonizer.allows(activeFamilies(p, data, now), family)) return false;

        if (cleanse) {
            p.removeEffect(MobEffects.POISON);
            p.removeEffect(MobEffects.WITHER);
        }
        MobEffectInstance instance = buff.get();
        p.addEffect(instance);

        data.putLong(COOLDOWN_KEY, now + LDConfig.SERVER.bossFoodCooldownSeconds.get() * 20L);
        CompoundTag families = data.getCompound(FAMILIES_KEY);
        families.putLong(family.name(), now + instance.getDuration());
        ResourceLocation effKey = ForgeRegistries.MOB_EFFECTS.getKey(instance.getEffect());
        if (effKey != null) {
            families.putString(family.name() + EFFECT_SUFFIX, effKey.toString());
        }
        data.put(FAMILIES_KEY, families);
        return true;
    }

    private static Set<EffectFamily> activeFamilies(ServerPlayer p, CompoundTag data, long now) {
        Set<EffectFamily> active = FoodEffectHarmonizer.newBudget();
        CompoundTag families = data.getCompound(FAMILIES_KEY);
        for (EffectFamily f : EffectFamily.values()) {
            if (families.getLong(f.name()) <= now) continue;
            String effId = families.getString(f.name() + EFFECT_SUFFIX);
            if (!effId.isEmpty()) {
                ResourceLocation rl = ResourceLocation.tryParse(effId);
                MobEffect eff = rl != null ? ForgeRegistries.MOB_EFFECTS.getValue(rl) : null;
                if (eff != null && !p.hasEffect(eff)) continue; // cleansed via milk or lost on death
            }
            active.add(f);
        }
        return active;
    }
}
