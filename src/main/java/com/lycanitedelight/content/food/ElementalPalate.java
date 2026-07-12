package com.lycanitedelight.content.food;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Per-player elemental attunement, persisted in the player's NBT (spec §4). Server-side.
 * Stored under the {@code PlayerPersisted} sub-tag, which Forge copies across death and
 * end-portal clones — attunement is slow to build, so it survives respawn by design.
 */
public final class ElementalPalate {
    private ElementalPalate() {}
    private static final String ROOT = LycaniteDelight.MOD_ID + ":palate";

    private static CompoundTag tag(Player p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, persisted);
        if (!persisted.contains(ROOT)) {
            if (root.contains(ROOT)) {                 // migrate 0.1.x root-stored palate once
                persisted.put(ROOT, root.getCompound(ROOT).copy());
                root.remove(ROOT);
            } else {
                persisted.put(ROOT, new CompoundTag());
            }
        }
        return persisted.getCompound(ROOT);
    }

    public static float get(Player p, LDElements e) { return tag(p).getFloat(e.id); }

    public static void add(Player p, LDElements e, float amount) {
        float max = LDConfig.SERVER.attunementMax.get();
        tag(p).putFloat(e.id, Math.min(max, Math.max(0f, get(p, e) + amount)));
    }

    /** Decay every element toward 0; call on a server tick. */
    public static void decay(Player p, float perTick) {
        CompoundTag t = tag(p);
        for (LDElements e : LDElements.values()) {
            float v = t.getFloat(e.id);
            if (v > 0f) t.putFloat(e.id, Math.max(0f, v - perTick));
        }
    }

    /** 0 = none, 1 = T1 reached, 2 = T2 reached. */
    public static int tier(Player p, LDElements e) {
        float v = get(p, e);
        int t1 = LDConfig.SERVER.attunementThresholdT1.get();
        int t2 = LDConfig.SERVER.attunementThresholdT2.get();
        if (t2 < t1) { // nothing enforces T1 < T2 in the spec ranges; clamp misconfigs sanely
            if (!warnedThresholds) {
                warnedThresholds = true;
                LycaniteDelight.LOG.warn("[Lycanite Delight] attunementThresholdT2 ({}) < attunementThresholdT1 ({}); treating T2 as {}.", t2, t1, t1);
            }
            t2 = t1;
        }
        if (v >= t2) return 2;
        if (v >= t1) return 1;
        return 0;
    }

    private static boolean warnedThresholds = false;
}
