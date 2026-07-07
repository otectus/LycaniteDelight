package com.lycanitedelight.util;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Bridge tag keys (spec §7.3, §5.3). These intermediate {@code lycanitesdelight:*}
 * tags are the ONLY seam pack authors edit — base Lycanites/FD tags are never touched.
 * Lycanites diet tags then <em>include</em> the matching {@code diets/*_fd} bridge tag.
 */
public final class LDTags {
    private LDTags() {}

    public static final class Diets {
        public static final TagKey<Item> CARNIVORE_FD = item("diets/carnivore_fd");
        public static final TagKey<Item> PISCIVORE_FD = item("diets/piscivore_fd");
        public static final TagKey<Item> HERBIVORE_FD = item("diets/herbivore_fd");
        public static final TagKey<Item> FUNGIVORE_FD = item("diets/fungivore_fd");
        public static final TagKey<Item> FRUGIVORE_FD = item("diets/frugivore_fd");
        public static final TagKey<Item> EXUDATIVORE_FD = item("diets/exudativore_fd");
        public static final TagKey<Item> DETRITIVORE_FD = item("diets/detritivore_fd");
        public static final TagKey<Item> VENEVORE_FD = item("diets/venevore_fd");
        public static final TagKey<Item> GEOVORE_FD = item("diets/geovore_fd");
        public static final TagKey<Item> INSECTIVORE_FD = item("diets/insectivore_fd");

        public static final TagKey<Item>[] ALL = new TagKey[]{
                CARNIVORE_FD, PISCIVORE_FD, HERBIVORE_FD, FUNGIVORE_FD,
                FRUGIVORE_FD, EXUDATIVORE_FD, DETRITIVORE_FD, VENEVORE_FD,
                GEOVORE_FD, INSECTIVORE_FD
        };
    }

    public static final class Foods {
        /** Conservative new meat categories — avoids polluting forge:foods/raw_beef (spec §7.1). */
        public static final TagKey<Item> RAW_RED_MEAT = item("foods/raw_red_meat");
        public static final TagKey<Item> RAW_REPTILE_MEAT = item("foods/raw_reptile_meat");
        public static final TagKey<Item> RAW_SEAFOOD = item("foods/raw_seafood");
        public static final TagKey<Item> RAW_INSECT_MEAT = item("foods/raw_insect_meat");
        public static final TagKey<Item> RAW_PREDATOR_MEAT = item("foods/raw_predator_meat");
        public static final TagKey<Item> PREPARED_MONSTER_MEAT = item("foods/prepared_monster_meat");

        public static final TagKey<Item>[] ALL = new TagKey[]{
                RAW_RED_MEAT, RAW_REPTILE_MEAT, RAW_SEAFOOD, RAW_INSECT_MEAT,
                RAW_PREDATOR_MEAT, PREPARED_MONSTER_MEAT
        };
    }

    public static final class Cuisine {
        public static final TagKey<Item> FIRE   = item("cuisine/fire");
        public static final TagKey<Item> FROST  = item("cuisine/frost");
        public static final TagKey<Item> WATER  = item("cuisine/water");
        public static final TagKey<Item> SHADOW = item("cuisine/shadow");
        public static final TagKey<Item> POISON = item("cuisine/poison");
        public static final TagKey<Item> NATURE = item("cuisine/nature");
        public static final TagKey<Item> SWARM  = item("cuisine/swarm");
    }

    public static final class Quality {
        public static final TagKey<Item> PRIME = item("quality/prime");
    }

    public static final class Favorites {
        public static final TagKey<Item> MAKA   = item("favorites/maka");
        public static final TagKey<Item> ASPID  = item("favorites/aspid");
        public static final TagKey<Item> SILEX  = item("favorites/silex");
        public static final TagKey<Item> IKA    = item("favorites/ika");
        public static final TagKey<Item> BOBEKO = item("favorites/bobeko");
        public static final TagKey<Item> JOUSTE = item("favorites/jouste");
        public static final TagKey<Item> VESPID = item("favorites/vespid");

        public static final TagKey<Item>[] ALL = new TagKey[]{
                MAKA, ASPID, SILEX, IKA, BOBEKO, JOUSTE, VESPID
        };
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),
                new ResourceLocation(LycaniteDelight.MOD_ID, path));
    }
}
