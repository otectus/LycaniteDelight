package com.lycanitedelight.content.food;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Set;
import java.util.function.Supplier;

/**
 * Event platter (spec §5.2, §14): a feast-tier bowl food whose themed counter-buff is the
 * burst layer of the food system. Nutrition always applies; the buff is gated by
 * {@code enableEventPlatters}, a shared re-buff cooldown ({@code bossFoodCooldownSeconds}),
 * and the {@link FoodEffectHarmonizer} so stacked platters can't become a boss kit.
 * Eating returns the bowl (honey-bottle pattern), matching Farmer's Delight stews.
 */
public class LDPlatterItem extends Item {
    private static final String COOLDOWN_KEY = LycaniteDelight.MOD_ID + ":platter_cooldown_until";
    private static final String FAMILIES_KEY = LycaniteDelight.MOD_ID + ":platter_families";

    private final EffectFamily family;
    private final boolean cleanse; // strip poison/wither before buffing (plague broth)
    private final Supplier<MobEffectInstance> buff;

    public LDPlatterItem(Properties props, EffectFamily family, boolean cleanse,
                         Supplier<MobEffectInstance> buff) {
        super(props);
        this.family = family;
        this.cleanse = cleanse;
        this.buff = buff;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack rest = super.finishUsingItem(stack, level, entity);
        if (entity instanceof ServerPlayer p) applyPlatterBuff(p);
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack bowl = new ItemStack(Items.BOWL);
            if (rest.isEmpty()) return bowl;
            if (!player.getInventory().add(bowl)) player.drop(bowl, false);
        }
        return rest;
    }

    private void applyPlatterBuff(ServerPlayer p) {
        if (!LDConfig.SERVER.eventPlattersEnabled()) return;
        long now = p.level().getGameTime();
        // Store on the PERSISTED_NBT_TAG sub-tag: Forge copies only that across a respawn clone,
        // so the cooldown and harmonizer budget survive death instead of resetting (exploit fix).
        CompoundTag root = p.getPersistentData();
        CompoundTag data = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, data); // attach if freshly created
        if (now < data.getLong(COOLDOWN_KEY)) return; // nutrition applied, buff on cooldown

        if (!FoodEffectHarmonizer.allows(activeFamilies(data, now), family)) return;

        if (cleanse) {
            p.removeEffect(MobEffects.POISON);
            p.removeEffect(MobEffects.WITHER);
        }
        MobEffectInstance instance = buff.get();
        p.addEffect(instance);

        data.putLong(COOLDOWN_KEY, now + LDConfig.SERVER.bossFoodCooldownSeconds.get() * 20L);
        CompoundTag families = data.getCompound(FAMILIES_KEY);
        families.putLong(family.name(), now + instance.getDuration());
        data.put(FAMILIES_KEY, families);
    }

    /** Families whose platter buffs are still running, tracked in NBT rather than by
     *  effect introspection (the NATURE attunement pulse also grants regeneration). */
    private static Set<EffectFamily> activeFamilies(CompoundTag data, long now) {
        Set<EffectFamily> active = FoodEffectHarmonizer.newBudget();
        CompoundTag families = data.getCompound(FAMILIES_KEY);
        for (EffectFamily f : EffectFamily.values()) {
            if (families.getLong(f.name()) > now) active.add(f);
        }
        return active;
    }
}
