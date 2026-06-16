package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/** Element families for cuisine + attunement (spec §4.2). Single source of truth. */
public enum LDElements {
    FIRE  ("fire",   DamageTypeTags.IS_FIRE,     "frost"),
    FROST ("frost",  DamageTypeTags.IS_FREEZING, "fire"),
    WATER ("water",  null,                       null),
    SHADOW("shadow", null,                       null),
    POISON("poison", null,                       null),
    NATURE("nature", null,                       null),
    SWARM ("swarm",  null,                       null);

    public final String id;
    @Nullable public final TagKey<DamageType> resistsDamage; // vanilla coverage only (§4.4)
    @Nullable public final String oppositeId;                // Fire⇄Frost only (§4.2)

    LDElements(String id, @Nullable TagKey<DamageType> resistsDamage, @Nullable String oppositeId) {
        this.id = id; this.resistsDamage = resistsDamage; this.oppositeId = oppositeId;
    }

    public TagKey<Item> cuisineTag() {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),
                new ResourceLocation(LycaniteDelight.MOD_ID, "cuisine/" + id));
    }

    @Nullable public LDElements opposite() {
        if (oppositeId == null) return null;
        for (LDElements e : values()) if (e.id.equals(oppositeId)) return e;
        return null;
    }
}
