package com.lycanitedelight.event;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Field-dressing butchery (spec §6, §8.1). Lycanites 0.0.9-alpha rolls creature drops
 * through its own JSON drop system — it never queries a vanilla loot table and never
 * reaches {@code ForgeHooks.onLivingDrops} — so global loot modifiers and
 * {@code LivingDropsEvent} can't see those kills. Its {@code die()} does call
 * {@code super.die()}, so {@link LivingDeathEvent} is the one reliable, API-free hook.
 *
 * <p>On a direct player kill with a knife ({@code forge:tools/knives}, the same gate the
 * cutting recipes use), spawns a quality-graded prepared cut plus a chance of a creature
 * byproduct. Quality rides on the item's {@code ld_quality} NBT (MC 1.20.1 has no data
 * components). Config-gated by {@code enableButcheryLoot}. Server-side only.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDButcheryDropHandler {
    private LDButcheryDropHandler() {}

    private static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "tools/knives"));

    /** Per-creature butchery table. Byproducts reuse existing items to avoid item sprawl. */
    private record ButcheryEntry(Supplier<Item> cut, Supplier<Item> byproduct, float byproductChance) {}

    // RegistryObject is a lazy Supplier, so building this at classload is registry-safe.
    private static final Map<ResourceLocation, ButcheryEntry> ENTRIES = Map.ofEntries(
            entry("maka",      LDItems.MAKA_RIBS,         LDItems.MAKA_RIBS,         0.00f),
            entry("aspid",     LDItems.ASPID_CUTLET,      LDItems.VENOM_REDUCTION,   0.25f),
            entry("silex",     LDItems.SILEX_FILLET,      LDItems.SILEX_FILLET,      0.20f),
            entry("ika",       LDItems.IKA_TENTACLE,      LDItems.IKA_TENTACLE,      0.20f),
            entry("krake",     LDItems.KRAKE_STEAK,       LDItems.KRAKE_STEAK,       0.15f),
            entry("yale",      LDItems.YALE_SHANK,        LDItems.YALE_SHANK,        0.00f),
            entry("jouste",    LDItems.JOUSTE_HAUNCH,     LDItems.JOUSTE_HAUNCH,     0.00f),
            entry("arisaur",   LDItems.ARISAUR_STEAK,     LDItems.ARISAUR_STEAK,     0.00f),
            entry("bobeko",    LDItems.BOBEKO_CHOP,       LDItems.BOBEKO_CHOP,       0.00f),
            entry("concapede", LDItems.CONCAPEDE_SEGMENT, LDItems.CONCAPEDE_SEGMENT, 0.00f),
            // Insect-family cut; the glaze byproduct is vespid's survival source (spec §6.2).
            entry("vespid",    LDItems.CONCAPEDE_SEGMENT, LDItems.VESHONEY_GLAZE,    0.35f));

    private static Map.Entry<ResourceLocation, ButcheryEntry> entry(
            String creature, Supplier<Item> cut, Supplier<Item> byproduct, float chance) {
        return Map.entry(new ResourceLocation("lycanitesmobs", creature),
                new ButcheryEntry(cut, byproduct, chance));
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!LDConfig.SERVER.enableButcheryLoot.get()) return;
        LivingEntity mob = event.getEntity();
        if (mob.level().isClientSide) return;
        // Direct melee credit only — an arrow or pet kill while holding a knife is not butchery.
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || player instanceof FakePlayer) return;
        ItemStack knife = player.getMainHandItem();
        if (!knife.is(KNIVES)) return;
        ButcheryEntry e = ENTRIES.get(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()));
        if (e == null) return;

        RandomSource random = mob.getRandom();
        int looting = ForgeHooks.getLootingLevel(mob, event.getSource(),
                EnchantmentHelper.getMobLooting(player));

        ItemStack cut = new ItemStack(e.cut().get());
        int quality = qualityFromKnife(knife, looting, random);
        if (quality > 0) cut.getOrCreateTag().putInt("ld_quality", quality);
        mob.spawnAtLocation(cut);

        // knifeLootMultiplier scales byproduct chance only; the cut itself is guaranteed.
        double mult = LDConfig.SERVER.knifeLootMultiplier.get();
        float chance = (float) Math.min(1.0, e.byproductChance() * mult + 0.05 * looting);
        if (e.byproductChance() > 0f && random.nextFloat() < chance) {
            mob.spawnAtLocation(new ItemStack(e.byproduct().get()));
        }
    }

    private static int qualityFromKnife(ItemStack knife, int looting, RandomSource random) {
        int q = 0;
        if (knife.getItem() instanceof TieredItem ti) {
            // TierSortingRegistry replaces the deprecated harvest-level int and also
            // slots registered modded tiers correctly between the vanilla ones.
            Tier t = ti.getTier();
            if (!TierSortingRegistry.getTiersLowerThan(Tiers.DIAMOND).contains(t)) q = 2; // pristine
            else if (!TierSortingRegistry.getTiersLowerThan(Tiers.IRON).contains(t)) q = 1; // prime
        }
        if (q < 2 && random.nextFloat() < 0.15f + 0.10f * looting) q++; // looting-fed jitter
        return q;
    }
}
