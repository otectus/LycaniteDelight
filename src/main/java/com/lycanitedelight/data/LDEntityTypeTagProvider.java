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
 * Eligibility tags for Farmer's Delight's feed items (spec §9.2). Tameable Lycanites pets
 * and mountable Lycanites mounts live in our own namespace so only our ownership-aware
 * feeding handler applies dog food / horse feed to them. Every entry is {@code addOptional}
 * and verified against {@code lycanitesmobs-0.0.9-alpha.jar}; datapacks can retune lists.
 *
 * <p>{@code horse_feed_tempted} is deliberately NOT populated: tempting would risk colliding
 * with Lycanites' own taming flow (spec §9.2).
 */
public final class LDEntityTypeTagProvider extends TagsProvider<EntityType<?>> {
    public LDEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                   ExistingFileHelper efh) {
        super(output, Registries.ENTITY_TYPE, lookup, LycaniteDelight.MOD_ID, efh);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Loyal combat/companion pets (tameable: true) — eligible for Farmer's Delight dog food.
        add(feedTag("dog_food_users"),
                "warg", "barghest", "chupacabra", "feradon", "maug", "dawon", "balayang",
                "brucha", "epion", "gnekk", "shade", "serpix", "crusk", "shambler", "necrovore");
        // Rideable mounts (tameable: true, mountable: true) — eligible for FD horse feed.
        add(feedTag("horse_feed_users"),
                "barghest", "cockatrice", "epion", "erepede", "eyewig", "feradon", "grell",
                "ignibus", "ioray", "kathoga", "malwrath", "maug", "morock", "naxiris",
                "quetzodracl", "raiko", "roa", "roc", "salamander", "shade", "stryder",
                "thresher", "uvaraptor", "ventoraptor", "warg", "zoataur");
    }

    private void add(TagKey<EntityType<?>> tag, String... creatures) {
        var appender = tag(tag);
        for (String c : creatures) appender.addOptional(new ResourceLocation("lycanitesmobs", c));
    }

    private static TagKey<EntityType<?>> feedTag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(LycaniteDelight.MOD_ID, path));
    }
}
