package com.lycanitedelight.content.food;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Per-player elemental attunement, persisted in the player's NBT (spec §4). Server-side. */
public final class ElementalPalate {
    private ElementalPalate() {}
    private static final String ROOT = LycaniteDelight.MOD_ID + ":palate";

    private static CompoundTag tag(Player p) {
        CompoundTag data = p.getPersistentData();
        if (!data.contains(ROOT)) data.put(ROOT, new CompoundTag());
        return data.getCompound(ROOT);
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
        if (v >= LDConfig.SERVER.attunementThresholdT2.get()) return 2;
        if (v >= LDConfig.SERVER.attunementThresholdT1.get()) return 1;
        return 0;
    }
}
