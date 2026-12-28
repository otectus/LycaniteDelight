package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.resources.ResourceLocation;

/** Custom advancement triggers owned by Lycanite Delight. */
public final class LDTriggers {
    private LDTriggers() {}

    public static final PlayerTrigger PANTRY_LOOT_FOUND =
            new PlayerTrigger(new ResourceLocation(LycaniteDelight.MOD_ID, "pantry_loot_found"));

    public static void register() {
        CriteriaTriggers.register(PANTRY_LOOT_FOUND);
    }
}
