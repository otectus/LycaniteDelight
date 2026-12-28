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

        @SuppressWarnings("unchecked")
        public static final TagKey<Item>[] ALL = new TagKey[]{
                CARNIVORE_FD, PISCIVORE_FD, HERBIVORE_FD, FUNGIVORE_FD,
                FRUGIVORE_FD, EXUDATIVORE_FD, DETRITIVORE_FD, VENEVORE_FD,
                GEOVORE_FD, INSECTIVORE_FD
        };
    }

    public static final class Foods {
        /** Conservative meat categories — avoids polluting forge:foods/raw_beef (spec §7.1). */
        public static final TagKey<Item> RAW_RED_MEAT = item("foods/raw_red_meat");
        public static final TagKey<Item> RAW_REPTILE_MEAT = item("foods/raw_reptile_meat");
        public static final TagKey<Item> RAW_SEAFOOD = item("foods/raw_seafood");
        public static final TagKey<Item> RAW_INSECT_MEAT = item("foods/raw_insect_meat");
        public static final TagKey<Item> RAW_PREDATOR_MEAT = item("foods/raw_predator_meat");
        public static final TagKey<Item> PREPARED_MONSTER_MEAT = item("foods/prepared_monster_meat");

        /** Taxonomic meat families (whole raw/cooked LM meats + LD raw/cooked cuts) for treats. */
        public static final TagKey<Item> BEAST_MEATS = item("foods/beast_meats");
        public static final TagKey<Item> REPTILE_MEATS = item("foods/reptile_meats");
        public static final TagKey<Item> AQUATIC_MEATS = item("foods/aquatic_meats");
        public static final TagKey<Item> INSECT_MEATS = item("foods/insect_meats");

        @SuppressWarnings("unchecked")
        public static final TagKey<Item>[] ALL = new TagKey[]{
                RAW_RED_MEAT, RAW_REPTILE_MEAT, RAW_SEAFOOD, RAW_INSECT_MEAT,
                RAW_PREDATOR_MEAT, PREPARED_MONSTER_MEAT,
                BEAST_MEATS, REPTILE_MEATS, AQUATIC_MEATS, INSECT_MEATS
        };
    }

    public static final class Ingredients {
        public static final TagKey<Item> FIRE_ESSENCES = item("ingredients/fire_essences");
        public static final TagKey<Item> FROST_ESSENCES = item("ingredients/frost_essences");
        public static final TagKey<Item> ELEMENTAL_CHARGES = item("ingredients/elemental_charges");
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

        @SuppressWarnings("unchecked")
        public static final TagKey<Item>[] ALL = new TagKey[]{
                MAKA, ASPID, SILEX, IKA, BOBEKO, JOUSTE, VESPID
        };
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),
                new ResourceLocation(LycaniteDelight.MOD_ID, path));
    }
}
