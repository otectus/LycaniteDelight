package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.bridge.CreatureFeedingProxy;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.util.LDTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Feeding bridge (spec §5.4, §9.1-9.2, §17.5). Handles:
 * <ul>
 *   <li>Owned pets/mounts: Farmer's Delight Dog Food and Horse Feed (when eligible), plus
 *       diet-matching or favorite foods when hurt or agitated (preserving shift-click GUI access,
 *       healthy riding, and Lycanites' treats/charges/saddles/soulstones).</li>
 *   <li>Farmable livestock: lets Lycanites' native breeding run while returning bowls and
 *       applying favorite-food bonuses; heals injured livestock and accelerates baby growth.</li>
 *   <li>Vespids: veshoney/honey favorites calm or heal agitated vespids briefly.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDFeedingHandler {
    private LDFeedingHandler() {}

    private static final String FED_KEY = LycaniteDelight.MOD_ID + ":fed_until";
    private static final int COOLDOWN_TICKS = 100; // 5s between feeds per creature
    private static final int VESPID_COOLDOWN_TICKS = 200; // 10s calm/heal cooldown
    private static final ResourceLocation DOG_FOOD = new ResourceLocation("farmersdelight", "dog_food");
    private static final ResourceLocation HORSE_FEED = new ResourceLocation("farmersdelight", "horse_feed");
    private static final TagKey<EntityType<?>> DOG_FOOD_USERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, "dog_food_users"));
    private static final TagKey<EntityType<?>> HORSE_FEED_USERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, "horse_feed_users"));
    private static final Set<String> LM_BOWL_FOODS = Set.of(
            "lycanitesmobs:blood_chili",
            "lycanitesmobs:caecilian_ramen",
            "lycanitesmobs:tropical_curry",
            "lycanitesmobs:pale_soup"
    );

    @SubscribeEvent
    public static void onFeed(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!LDConfig.SERVER.enablePetFoodBridge.get() && !LDConfig.SERVER.enableHorseFeedBridge.get()) return;

        Entity target = event.getTarget();
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if (typeId == null || !"lycanitesmobs".equals(typeId.getNamespace())) return;
        if (!(target instanceof LivingEntity creature) || !creature.isAlive()) return;

        Player player = event.getEntity();
        if (player.isSecondaryUseActive()) return; // preserve Shift-right-click Pet GUI access

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        Item item = stack.getItem();
        if (item == Items.LEAD || item == Items.NAME_TAG || item instanceof DyeItem) return;
        if (CreatureFeedingProxy.isSpecialLycanitesItem(stack)) return;

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        TagKey<Item> favorite = TagKey.create(Registries.ITEM,
                new ResourceLocation(LycaniteDelight.MOD_ID, "favorites/" + typeId.getPath()));
        boolean isFav = stack.is(favorite);
        boolean matchesDiet = CreatureFeedingProxy.matchesDiet(creature, stack);

        // Branch 1: Owned pets and mounts
        if (CreatureFeedingProxy.isOwnedBy(creature, player)) {
            handleOwnedCreature(event, creature, player, stack, itemId, isFav, matchesDiet);
            return;
        }

        if (!LDConfig.SERVER.enablePetFoodBridge.get()) return;

        // Branch 2: Farmable livestock (diet + favorite healing, growth, and native breeding support)
        if (CreatureFeedingProxy.isFarmable(creature) && (isFav || matchesDiet)) {
            if (CreatureFeedingProxy.willNativeBreedHandle(creature, stack)) {
                // Let Lycanites' native Breed command run, but preserve bowl/bottle containers and favorite bonus.
                giveContainer(player, event.getHand(), stack, itemId);
                if (isFav) {
                    creature.heal(4.0f);
                    creature.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                }
                return;
            }
            boolean injured = creature.getHealth() < creature.getMaxHealth();
            boolean baby = CreatureFeedingProxy.isBabyAgeable(creature);
            if (!injured && !baby) return;
            if (!checkAndSetCooldown(creature, COOLDOWN_TICKS)) return;

            creature.heal(isFav ? 4.0f : 2.0f);
            creature.addEffect(new MobEffectInstance(MobEffects.REGENERATION, isFav ? 100 : 60, 0));
            CreatureFeedingProxy.growBaby(creature, isFav ? 60 : 30);
            consumeWithContainer(player, event.getHand(), stack, itemId);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        // Branch 3: Vespid honey soothing
        String path = typeId.getPath();
        if (("vespid".equals(path) || "vespidqueen".equals(path)) && stack.is(LDTags.Favorites.VESPID)) {
            boolean agitated = creature instanceof Mob mob && mob.getTarget() != null;
            boolean injured = creature.getHealth() < creature.getMaxHealth();
            if (!agitated && !injured) return;
            if (!checkAndSetCooldown(creature, VESPID_COOLDOWN_TICKS)) return;

            creature.heal(4.0f);
            if (creature instanceof Mob mob) mob.setTarget(null);
            consumeWithContainer(player, event.getHand(), stack, itemId);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void handleOwnedCreature(PlayerInteractEvent.EntityInteract event, LivingEntity creature,
                                            Player player, ItemStack stack, @Nullable ResourceLocation itemId,
                                            boolean isFav, boolean matchesDiet) {
        if (HORSE_FEED.equals(itemId)) {
            if (!LDConfig.SERVER.enableHorseFeedBridge.get() || !creature.getType().is(HORSE_FEED_USERS)) return;
            if (!checkAndSetCooldown(creature, COOLDOWN_TICKS)) return;

            creature.heal(10.0f);
            creature.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6000, 1));
            creature.addEffect(new MobEffectInstance(MobEffects.JUMP, 6000, 0));
            if (creature instanceof Mob mob) mob.setTarget(null);
            consumeWithContainer(player, event.getHand(), stack, itemId);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (!LDConfig.SERVER.enablePetFoodBridge.get()) return;

        if (DOG_FOOD.equals(itemId)) {
            if (!creature.getType().is(DOG_FOOD_USERS)) return;
            if (!checkAndSetCooldown(creature, COOLDOWN_TICKS)) return;

            creature.heal(4.0f);
            creature.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6000, 0));
            creature.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, 0));
            creature.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 0));
            if (creature instanceof Mob mob) mob.setTarget(null);
            consumeWithContainer(player, event.getHand(), stack, itemId);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (!isFav && !matchesDiet) return;
        boolean hurt = creature.getHealth() < creature.getMaxHealth();
        boolean agitated = creature instanceof Mob mob && mob.getTarget() != null;
        if (!hurt && !agitated) return; // allow mounting or normal clicks when calm and at full HP
        if (!checkAndSetCooldown(creature, COOLDOWN_TICKS)) return;

        FoodProperties food = stack.getFoodProperties(creature);
        float baseHeal = food != null ? Math.max(2.0f, food.getNutrition()) : 4.0f;
        creature.heal(baseHeal * (isFav ? 1.5f : 1.0f));
        creature.addEffect(new MobEffectInstance(MobEffects.REGENERATION, isFav ? 100 : 60, 0));
        if (creature instanceof Mob mob) mob.setTarget(null);
        consumeWithContainer(player, event.getHand(), stack, itemId);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean checkAndSetCooldown(LivingEntity creature, int cooldownTicks) {
        long now = creature.level().getGameTime();
        CompoundTag data = creature.getPersistentData();
        if (now < data.getLong(FED_KEY)) return false;
        data.putLong(FED_KEY, now + cooldownTicks);
        return true;
    }

    private static void consumeWithContainer(Player player, InteractionHand hand, ItemStack stack,
                                             @Nullable ResourceLocation itemId) {
        if (player.getAbilities().instabuild) return;
        ItemStack container = containerFor(stack, itemId);
        stack.shrink(1);
        if (!container.isEmpty()) {
            if (stack.isEmpty()) player.setItemInHand(hand, container);
            else if (!player.getInventory().add(container)) player.drop(container, false);
        }
    }

    private static void giveContainer(Player player, InteractionHand hand, ItemStack stack,
                                      @Nullable ResourceLocation itemId) {
        if (player.getAbilities().instabuild) return;
        ItemStack container = containerFor(stack, itemId);
        if (container.isEmpty()) return;
        if (stack.getCount() == 1) {
            // Native consumePlayersItem will shrink the single item after EntityInteract returns.
            if (!player.getInventory().add(container)) player.drop(container, false);
        } else if (!player.getInventory().add(container)) {
            player.drop(container, false);
        }
    }

    private static ItemStack containerFor(ItemStack stack, @Nullable ResourceLocation itemId) {
        ItemStack rem = stack.getCraftingRemainingItem();
        if (!rem.isEmpty()) return rem.copy();
        if (stack.getItem() instanceof BowlFoodItem
                || (itemId != null && LM_BOWL_FOODS.contains(itemId.toString()))) {
            return new ItemStack(Items.BOWL);
        }
        return ItemStack.EMPTY;
    }
}
