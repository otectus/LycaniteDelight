package com.lycanitedelight.content.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Bowl food that returns its container when eaten, crafted with, or fed to a pet. */
public class LDBowlFoodItem extends Item {
    public LDBowlFoodItem(Properties properties) {
        super(properties.craftRemainder(Items.BOWL));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack remaining = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && player.getAbilities().instabuild) return remaining;
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (remaining.isEmpty()) return bowl;
        if (!level.isClientSide && entity instanceof Player player && !player.getInventory().add(bowl)) {
            player.drop(bowl, false);
        }
        return remaining;
    }
}
