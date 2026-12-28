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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Field-dressing butchery (spec §6, §8.1). Lycanites rolls creature drops through its own
 * JSON drop system and never queries a vanilla loot table, so global loot modifiers can't
 * see those kills. Its {@code die()} does call {@code super.die()}, so
 * {@link LivingDeathEvent} is the reliable, API-free hook to decide and roll the drop.
 *
 * <p>On a direct player kill with a knife ({@code forge:tools/knives} or {@code knife_dig}
 * tool action, matching the cutting recipes), rolls a quality-graded prepared cut (when edible)
 * plus a chance of a creature byproduct. Quality rides on the item's {@code ld_quality} NBT
 * (MC 1.20.1 has no data components). Config-gated by {@code enableButcheryLoot}.
 * Server-side only.
 *
 * <p>Delivery: Lycanites 0.1.0-alpha fires {@code LivingDropsEvent} after the death event
 * (0.0.9-alpha never did), so rolled stacks are handed over there at {@link EventPriority#HIGH}.
 * Mods that handle drops at default priority or lower (Immersive Tanning, Lycanites Butchery)
 * receive them in {@code event.getDrops()}; if a higher-priority handler cancels the event
 * (e.g., an arena or drop-suppression rule), pending drops are discarded cleanly rather than
 * bypassed. Builds that never fire {@code LivingDropsEvent} (0.0.9-alpha) leave them pending,
 * and they spawn at the creature's location at the end of the server tick.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDButcheryDropHandler {
    private LDButcheryDropHandler() {}

    private static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "tools/knives"));
    private static final ToolAction KNIFE_DIG = ToolAction.get("knife_dig");

    /** Drops rolled at death, waiting for the creature's drops event (server thread only). */
    private static final Map<LivingEntity, List<ItemStack>> PENDING = new IdentityHashMap<>();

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
            entry("maka",             LDItems.MAKA_RIBS),
            entry("makaalpha",        LDItems.MAKA_RIBS),
            entry("yale",             LDItems.YALE_SHANK),
            entry("bobeko",           LDItems.BOBEKO_CHOP),
            entry("arisaur",          LDItems.ARISAUR_STEAK),
            entry("jouste",           LDItems.JOUSTE_HAUNCH),
            entry("joustealpha",      LDItems.JOUSTE_HAUNCH),
            entry("kathoga",          LDItems.KATHOGA_LOIN),
            entryExtraCut("silex",    LDItems.SILEX_FILLET,            0.20f),
            entryExtraCut("ika",      LDItems.IKA_TENTACLE,            0.20f),
            entryExtraCut("krake",    LDItems.KRAKE_STEAK,             0.15f),
            entry("concapede",        LDItems.CONCAPEDE_SEGMENT),
            entry("concapedesegment", LDItems.CONCAPEDE_SEGMENT),
            entry("aspid",            LDItems.ASPID_CUTLET,            LDItems.VENOM_REDUCTION, 0.25f),
            entry("chupacabra",       LDItems.CHUPACABRA_FLANK),
            entryExtraCut("cephignis", LDItems.COOKED_CEPHIGNIS_FILLET, 0.20f),
            // Vespids yield Veshoney Glaze directly rather than mislabeled insect meat.
            entryExtraCut("vespid",      LDItems.VESHONEY_GLAZE, 0.35f),
            entryExtraCut("vespidqueen", LDItems.VESHONEY_GLAZE, 0.35f));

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
        if (!knife.is(KNIVES) && !knife.canPerformAction(KNIFE_DIG)) return;
        ResourceLocation creatureId = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (SCRIPT_DISABLED.contains(creatureId)) return; // CraftTweaker per-creature override
        ButcheryEntry e = ENTRIES.get(creatureId);
        if (e == null) return;

        RandomSource random = mob.getRandom();
        int looting = ForgeHooks.getLootingLevel(mob, event.getSource(),
                EnchantmentHelper.getMobLooting(player));

        List<ItemStack> drops = new ArrayList<>(3);
        ItemStack cut = new ItemStack(e.cut().get());
        int quality = 0;
        if (cut.isEdible()) {
            quality = qualityFromKnife(knife, looting, random);
            if (quality > 0) cut.getOrCreateTag().putInt("ld_quality", quality);
        }
        drops.add(cut);

        // knifeLootMultiplier scales the byproduct/extra-cut chances; the primary cut is guaranteed.
        double mult = LDConfig.SERVER.knifeLootMultiplier.get();
        if (e.byproduct() != null) {
            float chance = (float) Math.min(1.0, e.byproductChance() * mult + 0.05 * looting);
            if (random.nextFloat() < chance) drops.add(new ItemStack(e.byproduct().get()));
        }
        if (e.extraCutChance() > 0f) {
            float chance = (float) Math.min(1.0, e.extraCutChance() * mult + 0.05 * looting);
            if (random.nextFloat() < chance) {
                ItemStack extra = new ItemStack(e.cut().get());
                if (quality > 0) extra.getOrCreateTag().putInt("ld_quality", quality);
                drops.add(extra);
            }
        }
        PENDING.put(mob, drops);
    }

    /**
     * Hands the rolled stacks over as drops of the creature. HIGH with receiveCanceled=true so
     * a higher-priority cancel discards pending drops instead of bypassing drop-suppression,
     * while default-and-lower handlers (Immersive Tanning, Lycanites Butchery) see them.
     */
    @SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        List<ItemStack> drops = PENDING.remove(mob);
        if (drops == null || event.isCanceled()) return;
        for (ItemStack stack : drops) {
            ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), stack);
            item.setDefaultPickUpDelay();
            event.getDrops().add(item);
        }
    }

    /** Fallback for kills whose drops event never came: spawn where the creature died. */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        for (Map.Entry<LivingEntity, List<ItemStack>> entry : PENDING.entrySet()) {
            for (ItemStack stack : entry.getValue()) entry.getKey().spawnAtLocation(stack);
        }
        PENDING.clear();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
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
