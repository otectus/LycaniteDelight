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
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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

    /** Per-creature butchery-loot overrides set by CraftTweaker scripts (see compat/crafttweaker). */
    private static final Set<ResourceLocation> SCRIPT_DISABLED = ConcurrentHashMap.newKeySet();

    /** Enable/disable butchery loot for one creature id (CraftTweaker seam). */
    public static void setCreatureDisabled(ResourceLocation creatureId, boolean disabled) {
        if (disabled) SCRIPT_DISABLED.add(creatureId);
        else SCRIPT_DISABLED.remove(creatureId);
    }

    public static boolean isCreatureDisabled(ResourceLocation creatureId) {
        return SCRIPT_DISABLED.contains(creatureId);
    }

    /** Per-creature butchery table. A creature yields a guaranteed {@code cut}, and optionally
     *  either a distinct {@code byproduct} (its own chance) or a chance of an extra duplicate cut
     *  ({@code extraCutChance}) — kept independent so neither has to masquerade as the other. */
    private record ButcheryEntry(Supplier<Item> cut, @Nullable Supplier<Item> byproduct,
                                 float byproductChance, float extraCutChance) {}

    // RegistryObject is a lazy Supplier, so building this at classload is registry-safe.
    private static final Map<ResourceLocation, ButcheryEntry> ENTRIES = Map.ofEntries(
            entry("maka",          LDItems.MAKA_RIBS),
            entry("aspid",         LDItems.ASPID_CUTLET,      LDItems.VENOM_REDUCTION, 0.25f),
            entryExtraCut("silex", LDItems.SILEX_FILLET,      0.20f),
            entryExtraCut("ika",   LDItems.IKA_TENTACLE,      0.20f),
            entryExtraCut("krake", LDItems.KRAKE_STEAK,       0.15f),
            entry("yale",          LDItems.YALE_SHANK),
            entry("jouste",        LDItems.JOUSTE_HAUNCH),
            entry("arisaur",       LDItems.ARISAUR_STEAK),
            entry("bobeko",        LDItems.BOBEKO_CHOP),
            entry("concapede",     LDItems.CONCAPEDE_SEGMENT),
            // Insect-family cut; the glaze byproduct is vespid's survival source (spec §6.2).
            entry("vespid",        LDItems.CONCAPEDE_SEGMENT, LDItems.VESHONEY_GLAZE, 0.35f));

    /** Guaranteed cut only. */
    private static Map.Entry<ResourceLocation, ButcheryEntry> entry(String creature, Supplier<Item> cut) {
        return Map.entry(rl(creature), new ButcheryEntry(cut, null, 0f, 0f));
    }

    /** Cut plus a distinct byproduct at the given chance. */
    private static Map.Entry<ResourceLocation, ButcheryEntry> entry(
            String creature, Supplier<Item> cut, Supplier<Item> byproduct, float chance) {
        return Map.entry(rl(creature), new ButcheryEntry(cut, byproduct, chance, 0f));
    }

    /** Cut plus a chance of a second, duplicate cut. */
    private static Map.Entry<ResourceLocation, ButcheryEntry> entryExtraCut(
            String creature, Supplier<Item> cut, float extraCutChance) {
        return Map.entry(rl(creature), new ButcheryEntry(cut, null, 0f, extraCutChance));
    }

    private static ResourceLocation rl(String creature) {
        return new ResourceLocation("lycanitesmobs", creature);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!LDConfig.SERVER.enableButcheryLoot.get()) return;
        LivingEntity mob = event.getEntity();
        if (mob.level().isClientSide) return;
        if (!mob.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        // Direct melee credit only — an arrow or pet kill while holding a knife is not butchery.
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || player instanceof FakePlayer) return;
        ItemStack knife = player.getMainHandItem();
        if (!knife.is(KNIVES)) return;
        ResourceLocation creatureId = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (SCRIPT_DISABLED.contains(creatureId)) return; // CraftTweaker per-creature override
        ButcheryEntry e = ENTRIES.get(creatureId);
        if (e == null) return;

        RandomSource random = mob.getRandom();
        int looting = ForgeHooks.getLootingLevel(mob, event.getSource(),
                EnchantmentHelper.getMobLooting(player));

        ItemStack cut = new ItemStack(e.cut().get());
        int quality = qualityFromKnife(knife, looting, random);
        if (quality > 0) cut.getOrCreateTag().putInt("ld_quality", quality);
        mob.spawnAtLocation(cut);

        // knifeLootMultiplier scales the byproduct/extra-cut chances; the primary cut is guaranteed.
        double mult = LDConfig.SERVER.knifeLootMultiplier.get();
        if (e.byproduct() != null) {
            float chance = (float) Math.min(1.0, e.byproductChance() * mult + 0.05 * looting);
            if (random.nextFloat() < chance) mob.spawnAtLocation(new ItemStack(e.byproduct().get()));
        }
        if (e.extraCutChance() > 0f) {
            float chance = (float) Math.min(1.0, e.extraCutChance() * mult + 0.05 * looting);
            if (random.nextFloat() < chance) mob.spawnAtLocation(new ItemStack(e.cut().get()));
        }
    }

    // getTiersLowerThan rebuilds a List per call, and the tier graph is final after registration,
    // so memoize the two vanilla anchors we test membership against. Populated on first knife kill.
    private static Set<Tier> tiersBelowDiamond;
    private static Set<Tier> tiersBelowIron;

    private static int qualityFromKnife(ItemStack knife, int looting, RandomSource random) {
        int q = 0;
        if (knife.getItem() instanceof TieredItem ti) {
            Tier t = ti.getTier();
            // TierSortingRegistry slots registered modded tiers between the vanilla ones, but a
            // tier that was never registered is in NEITHER "lower-than" list — so fall back to its
            // harvest level, else an unregistered knife tier (e.g. FD flint) is misread as diamond.
            int level;
            if (TierSortingRegistry.isTierSorted(t)) {
                if (tiersBelowDiamond == null) {
                    tiersBelowDiamond = new HashSet<>(TierSortingRegistry.getTiersLowerThan(Tiers.DIAMOND));
                    tiersBelowIron = new HashSet<>(TierSortingRegistry.getTiersLowerThan(Tiers.IRON));
                }
                level = !tiersBelowDiamond.contains(t) ? 3 : !tiersBelowIron.contains(t) ? 2 : 0;
            } else {
                level = t.getLevel();
            }
            if (level >= 3) q = 2;      // diamond-or-above → pristine
            else if (level >= 2) q = 1; // iron-or-above → prime
        }
        if (q < 2 && random.nextFloat() < 0.15f + 0.10f * looting) q++; // looting-fed jitter
        return q;
    }
}
