package com.lycanitedelight.bridge;

import com.lycanitesmobs.core.entity.base.AgeableCreatureEntity;
import com.lycanitesmobs.core.entity.base.BaseCreatureEntity;
import com.lycanitesmobs.core.item.consumable.entity.ChargeItem;
import com.lycanitesmobs.core.item.consumable.entity.CreatureTreatItem;
import com.lycanitesmobs.core.item.consumable.utility.ItemSoulstone;
import com.lycanitesmobs.core.item.equipment.CreatureSaddleItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The pinned Lycanites ownership/diet/breeding API, isolated from the feeding event handler. */
public final class CreatureFeedingProxy {
    private CreatureFeedingProxy() {}

    public static boolean isOwnedBy(LivingEntity creature, Player player) {
        return creature instanceof BaseCreatureEntity lycanite && lycanite.isTamed()
                && player.getUUID().equals(lycanite.getOwnerId());
    }

    public static boolean matchesDiet(LivingEntity creature, ItemStack food) {
        return creature instanceof BaseCreatureEntity lycanite && lycanite.getCreatureInfo().canEat(food);
    }

    public static boolean isFarmable(LivingEntity creature) {
        return creature instanceof BaseCreatureEntity lycanite && lycanite.isFarmableCreature();
    }

    public static boolean isSpecialLycanitesItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof CreatureTreatItem
                || item instanceof ChargeItem
                || item instanceof CreatureSaddleItem
                || item instanceof ItemSoulstone;
    }

    public static boolean willNativeBreedHandle(LivingEntity creature, ItemStack stack) {
        return creature instanceof AgeableCreatureEntity ageable
                && ageable.canBreed()
                && !ageable.isInLove()
                && ageable.isBreedingItem(stack);
    }

    public static boolean isBabyAgeable(LivingEntity creature) {
        return creature instanceof AgeableCreatureEntity ageable && ageable.isBaby();
    }

    public static void growBaby(LivingEntity creature, int seconds) {
        if (creature instanceof AgeableCreatureEntity ageable && ageable.isBaby()) {
            ageable.addGrowth(seconds);
        }
    }
}
