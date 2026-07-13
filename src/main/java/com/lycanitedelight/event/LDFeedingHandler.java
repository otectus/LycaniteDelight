package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.util.LDTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Feeding bridge (spec §5.4, §9.1-9.2). Right-clicking a Lycanites creature with a
 * diet-matching Farmer's Delight meal heals and soothes it — never tames or breeds a
 * non-farmable creature. API-free: the target is recognised by its {@code lycanitesmobs}
 * entity id and the food by our own diet/favorite bridge tags; healing/soothing use only
 * vanilla {@link LivingEntity} calls. Lycanites' own taming treats are left untouched so
 * this can't shortcut taming (spec §9.2). Server-side, config-gated.
 *
 * <p>EXPERIMENTAL: runtime-unverified — the dedicated server is blocked by the upstream
 * Lycanites alpha crash and no client runs in CI, so this is compile- and review-verified
 * only. Breeding readiness degrades to a heal where the creature isn't a vanilla {@link Animal}.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDFeedingHandler {
    private LDFeedingHandler() {}

    private static final String FED_KEY = LycaniteDelight.MOD_ID + ":fed_until";
    private static final int COOLDOWN_TICKS = 100; // 5s between feeds per creature

    @SubscribeEvent
    public static void onFeed(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!LDConfig.SERVER.enablePetFoodBridge.get() && !LDConfig.SERVER.enableHorseFeedBridge.get()) return;

        Entity target = event.getTarget();
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if (typeId == null || !"lycanitesmobs".equals(typeId.getNamespace())) return;
        if (!(target instanceof LivingEntity creature)) return;

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // Leave Lycanites' own taming treats to Lycanites' interaction (no taming shortcut, §9.2).
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId != null && "lycanitesmobs".equals(itemId.getNamespace()) && itemId.getPath().startsWith("treat")) return;
        if (!isFeedable(stack)) return;

        // Never feed someone else's owned pet.
        if (target instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null
                && !ownable.getOwnerUUID().equals(player.getUUID())) return;

        long now = creature.level().getGameTime();
        CompoundTag data = creature.getPersistentData();
        if (now < data.getLong(FED_KEY)) return;

        // Heal + soothe; never tame. Breeding only for genuinely farmable vanilla-style animals.
        creature.heal(2.0f);
        creature.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
        if (creature instanceof Mob mob) mob.setTarget(null); // calm any current aggression
        if (creature instanceof Animal animal && animal.getAge() == 0 && animal.canFallInLove()) {
            animal.setInLove(player);
        }

        data.putLong(FED_KEY, now + COOLDOWN_TICKS);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean isFeedable(ItemStack stack) {
        if (stack.isEdible()) return true;
        for (var tag : LDTags.Diets.ALL) if (stack.is(tag)) return true;
        for (var tag : LDTags.Favorites.ALL) if (stack.is(tag)) return true;
        return false;
    }
}
