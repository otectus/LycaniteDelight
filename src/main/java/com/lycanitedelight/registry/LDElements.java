package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * Element families for cuisine + attunement (spec §4.2). Single source of truth.
 * Damage resistance is tag-driven: vanilla tags where they exist, our own datagen'd
 * damage-type tags (is_shadow, is_swarm, is_toxin) otherwise — datapacks can retarget all.
 * POISON additionally shrugs off the poison <em>effect</em> and NATURE grants a regen
 * pulse through the attunement handler; is_toxin gives POISON typed coverage of Lycanites'
 * own acid/ooze damage. NATURE has no damage type and stays handler-only.
 */
public enum LDElements {
    FIRE  ("fire",   DamageTypeTags.IS_FIRE,     "frost"),
    FROST ("frost",  DamageTypeTags.IS_FREEZING, "fire"),
    WATER ("water",  DamageTypeTags.IS_DROWNING, null),
    SHADOW("shadow", damageTag("is_shadow"),     null),
    POISON("poison", damageTag("is_toxin"),      null),
    NATURE("nature", null,                       null),
    SWARM ("swarm",  damageTag("is_swarm"),      null);

    public final String id;
    @Nullable public final TagKey<DamageType> resistsDamage; // null -> handled in LDAttunementHandler
    @Nullable public final String oppositeId;                // Fire⇄Frost only (§4.2)

    LDElements(String id, @Nullable TagKey<DamageType> resistsDamage, @Nullable String oppositeId) {
        this.id = id; this.resistsDamage = resistsDamage; this.oppositeId = oppositeId;
    }

    private static TagKey<DamageType> damageTag(String path) {
        return TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, path));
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
