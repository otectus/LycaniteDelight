package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Damage-type tags backing the elements that have no vanilla tag (spec §4.4).
 * Keeping these as tags (rather than hardcoded damage-type keys) lets datapacks
 * widen or retarget what counts as shadow/swarm damage — e.g. onto Lycanites'
 * own damage types once the alpha stabilises them.
 */
public final class LDDamageTypeTagProvider extends TagsProvider<DamageType> {
    public LDDamageTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                   ExistingFileHelper efh) {
        super(output, Registries.DAMAGE_TYPE, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(LDElements.SHADOW.resistsDamage)
                .add(DamageTypes.WITHER)
                .add(DamageTypes.WITHER_SKULL);
        tag(LDElements.SWARM.resistsDamage)
                .add(DamageTypes.STING);
        // Toxin coverage extends onto Lycanites' own damage types (the only two the alpha
        // defines). addOptional keeps generation non-fatal if the alpha renames/removes them.
        tag(LDElements.POISON.resistsDamage)
                .addOptional(new ResourceLocation("lycanitesmobs", "acid"))
                .addOptional(new ResourceLocation("lycanitesmobs", "ooze"));
    }
}
