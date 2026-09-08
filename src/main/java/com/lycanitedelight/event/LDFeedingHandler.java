package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.bridge.CreatureFeedingProxy;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Feeding bridge (spec §5.4, §9.1-9.2). Right-clicking a Lycanites creature with a
 * diet-matching meal heals and soothes an already-owned pet. Ownership and configured
 * diets are read through {@link CreatureFeedingProxy}; healing uses vanilla entity calls.
 * Lycanites' own taming treats are left untouched so
 * this can't shortcut taming (spec §9.2). Server-side, config-gated.
 *
 * <p>EXPERIMENTAL: runtime-unverified — the dedicated server is blocked by the upstream
 * Lycanites alpha crash and no client runs in CI, so this is compile- and review-verified
 * only. Native creature interactions retain responsibility for breeding and taming.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDFeedingHandler {
    private LDFeedingHandler() {}

    private static final String FED_KEY = LycaniteDelight.MOD_ID + ":fed_until";
    private static final int COOLDOWN_TICKS = 100; // 5s between feeds per creature
    private static final ResourceLocation DOG_FOOD = new ResourceLocation("farmersdelight", "dog_food");
    private static final ResourceLocation HORSE_FEED = new ResourceLocation("farmersdelight", "horse_feed");
    private static final TagKey<EntityType<?>> DOG_FOOD_USERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, "dog_food_users"));
    private static final TagKey<EntityType<?>> HORSE_FEED_USERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, "horse_feed_users"));

    @SubscribeEvent
    public static void onFeed(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!LDConfig.SERVER.enablePetFoodBridge.get() && !LDConfig.SERVER.enableHorseFeedBridge.get()) return;

        Entity target = event.getTarget();
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if (typeId == null || !"lycanitesmobs".equals(typeId.getNamespace())) return;
        if (!(target instanceof LivingEntity creature)) return;
        if (!creature.isAlive()) return;

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // Leave Lycanites' own taming treats to Lycanites' interaction (no taming shortcut, §9.2).
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId != null && "lycanitesmobs".equals(itemId.getNamespace()) && itemId.getPath().startsWith("treat")) return;
        if (!CreatureFeedingProxy.isOwnedBy(creature, player)) return;
        if (!isFeedable(creature, typeId, stack, itemId)) return;

        long now = creature.level().getGameTime();
        CompoundTag data = creature.getPersistentData();
        if (now < data.getLong(FED_KEY)) return;

        // Heal + soothe an owned pet; leave native taming/breeding interactions intact.
        creature.heal(2.0f);
        creature.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
        if (creature instanceof Mob mob) mob.setTarget(null); // calm any current aggression
        data.putLong(FED_KEY, now + COOLDOWN_TICKS);
        if (!player.getAbilities().instabuild) {
            ItemStack container = stack.getCraftingRemainingItem();
            stack.shrink(1);
            if (!container.isEmpty()) {
                if (stack.isEmpty()) player.setItemInHand(event.getHand(), container);
                else if (!player.getInventory().add(container)) player.drop(container, false);
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean isFeedable(LivingEntity creature, ResourceLocation creatureId,
                                      ItemStack stack, ResourceLocation itemId) {
        if (HORSE_FEED.equals(itemId)) {
            return LDConfig.SERVER.enableHorseFeedBridge.get() && creature.getType().is(HORSE_FEED_USERS);
        }
        if (!LDConfig.SERVER.enablePetFoodBridge.get()) return false;
        if (DOG_FOOD.equals(itemId)) return creature.getType().is(DOG_FOOD_USERS);
        TagKey<Item> favorite = TagKey.create(Registries.ITEM,
                new ResourceLocation(LycaniteDelight.MOD_ID, "favorites/" + creatureId.getPath()));
        return stack.is(favorite) || CreatureFeedingProxy.matchesDiet(creature, stack);
    }
}
