package com.lycanitedelight.content.food;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * Event platter (spec §5.2, §14): a feast-tier bowl food whose themed counter-buff is the
 * burst layer of the food system. Nutrition always applies; the buff is applied through
 * {@link PlatterBuffs} (shared with placeable feast blocks), gated by {@code enableEventPlatters},
 * a shared re-buff cooldown, and the {@link FoodEffectHarmonizer} so stacked platters can't become
 * a boss kit. Eating returns the bowl (honey-bottle pattern), matching Farmer's Delight stews.
 */
public class LDPlatterItem extends Item {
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
        if (entity instanceof ServerPlayer p) PlatterBuffs.serve(p, family, cleanse, buff);
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack bowl = new ItemStack(Items.BOWL);
            if (rest.isEmpty()) return bowl;
            if (!player.getInventory().add(bowl)) player.drop(bowl, false);
        }
        return rest;
    }
}
