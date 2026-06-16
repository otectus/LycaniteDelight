package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.loot.ButcheryModifier;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

/**
 * Per-creature butchery loot modifiers (spec §8.1). Entity matching is data-only via the
 * creature's loot-table id, so no Lycanites class is imported. Byproducts reuse existing
 * items to avoid item sprawl. Exact Lycanites loot-table paths are best-guess against the
 * alpha; a mismatch is non-fatal (the condition simply never matches).
 */
public final class LDGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public LDGlobalLootModifierProvider(PackOutput output) {
        super(output, LycaniteDelight.MOD_ID);
    }

    @Override
    protected void start() {
        entry("maka",      "maka",      LDItems.MAKA_RIBS.get(),         LDItems.MAKA_RIBS.get(),         0.0f);
        entry("aspid",     "aspid",     LDItems.ASPID_CUTLET.get(),      LDItems.VENOM_REDUCTION.get(),   0.25f);
        entry("silex",     "silex",     LDItems.SILEX_FILLET.get(),      LDItems.SILEX_FILLET.get(),      0.20f);
        entry("ika",       "ika",       LDItems.IKA_TENTACLE.get(),      LDItems.IKA_TENTACLE.get(),      0.20f);
        entry("krake",     "krake",     LDItems.KRAKE_STEAK.get(),       LDItems.KRAKE_STEAK.get(),       0.15f);
        entry("yale",      "yale",      LDItems.YALE_SHANK.get(),        LDItems.YALE_SHANK.get(),        0.0f);
        entry("jouste",    "jouste",    LDItems.JOUSTE_HAUNCH.get(),     LDItems.JOUSTE_HAUNCH.get(),     0.0f);
        entry("arisaur",   "arisaur",   LDItems.ARISAUR_STEAK.get(),     LDItems.ARISAUR_STEAK.get(),     0.0f);
        entry("bobeko",    "bobeko",    LDItems.BOBEKO_CHOP.get(),       LDItems.BOBEKO_CHOP.get(),       0.0f);
        entry("concapede", "concapede", LDItems.CONCAPEDE_SEGMENT.get(), LDItems.CONCAPEDE_SEGMENT.get(), 0.0f);
    }

    private void entry(String name, String entityPath, Item bonus, Item byproduct, float chance) {
        add("butchery_" + name, new ButcheryModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(new ResourceLocation("lycanitesmobs", "entities/" + entityPath)).build()
        }, bonus, byproduct, chance));
    }
}
