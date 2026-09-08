package com.lycanitedelight.bridge;

import com.lycanitesmobs.core.entity.base.BaseCreatureEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The pinned Lycanites ownership/diet API, isolated from the feeding event handler. */
public final class CreatureFeedingProxy {
    private CreatureFeedingProxy() {}

    public static boolean isOwnedBy(LivingEntity creature, Player player) {
        return creature instanceof BaseCreatureEntity lycanite && lycanite.isTamed()
                && player.getUUID().equals(lycanite.getOwnerId());
    }

    public static boolean matchesDiet(LivingEntity creature, ItemStack food) {
        return creature instanceof BaseCreatureEntity lycanite && lycanite.getCreatureInfo().canEat(food);
    }
}
