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
 * Eligibility tags for Farmer's Delight's feed items (spec §9.2). Loyal Lycanites pets
 * and rideable mounts are listed in our own namespace, so only our ownership-aware
 * feeding handler applies dog food / horse feed to them. FD's native handlers check
 * ownership only for vanilla animal classes and must not receive these memberships.
 * Membership is a best guess against the alpha (which
 * exposes tame/mount status only in code, not data) and every entry is {@code addOptional},
 * so a renamed/absent creature never fails generation; datapacks retune the lists.
 *
 * <p>{@code horse_feed_tempted} is deliberately NOT populated: tempting would risk colliding
 * with Lycanites' own taming flow (spec §9.2 "only where it doesn't conflict with taming").
 */
public final class LDEntityTypeTagProvider extends TagsProvider<EntityType<?>> {
    public LDEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                   ExistingFileHelper efh) {
        super(output, Registries.ENTITY_TYPE, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Loyal combat pets tamed & fought alongside — eligible for dog food.
        add(feedTag("dog_food_users"), "maka", "aspid", "warg", "barghest", "kobold", "cinder", "gnekk");
        // Rideable mounts — eligible for horse feed (heal/soothe, never tame).
        add(feedTag("horse_feed_users"), "jouste", "yale", "serpix", "tremor", "ventoraptor", "uvaraptor", "zoataur");
    }

    private void add(TagKey<EntityType<?>> tag, String... creatures) {
        var appender = tag(tag);
        for (String c : creatures) appender.addOptional(new ResourceLocation("lycanitesmobs", c));
    }

    private static TagKey<EntityType<?>> feedTag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, path));
    }
}
