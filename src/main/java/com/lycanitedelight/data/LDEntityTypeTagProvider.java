package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Entity-type bridge tags for Farmer's Delight's feed items (spec §9.2). Adds loyal
 * Lycanites combat pets to {@code farmersdelight:dog_food_users} and rideable Lycanites
 * mounts to {@code farmersdelight:horse_feed_users}, so FD dog food / horse feed can heal
 * and soothe already-owned creatures. Membership is a best guess against the alpha (which
 * exposes tame/mount status only in code, not data) and every entry is {@code addOptional},
 * so a renamed/absent creature never fails generation; datapacks retune the lists.
 *
 * <p>{@code horse_feed_tempted} is deliberately NOT populated: tempting would risk colliding
 * with Lycanites' own taming flow (spec §9.2 "only where it doesn't conflict with taming").
 */
public final class LDEntityTypeTagProvider extends TagsProvider<EntityType<?>> {
    private static final String FD = "farmersdelight";

    public LDEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                   ExistingFileHelper efh) {
        super(output, Registries.ENTITY_TYPE, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Loyal combat pets tamed & fought alongside — eligible for dog food.
        add(fdTag("dog_food_users"), "maka", "aspid", "warg", "barghest", "kobold", "cinder", "gnekk");
        // Rideable mounts — eligible for horse feed (heal/soothe, never tame).
        add(fdTag("horse_feed_users"), "jouste", "yale", "serpix", "tremor", "ventoraptor", "uvaraptor", "zoataur");
    }

    private void add(TagKey<EntityType<?>> tag, String... creatures) {
        var appender = tag(tag);
        for (String c : creatures) appender.addOptional(new ResourceLocation("lycanitesmobs", c));
    }

    private static TagKey<EntityType<?>> fdTag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(FD, path));
    }
}
