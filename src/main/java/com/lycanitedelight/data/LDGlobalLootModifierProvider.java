package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.loot.LDPantryModifier;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

/**
 * Dungeon pantry loot modifiers (spec §5.7, §8.2). Themed food injected into chests matched
 * by vanilla loot-table id — data-only, so no structure class is imported. Lycanites
 * 0.0.9-alpha defines no dungeon/chest loot tables, so the shipped targets are the vanilla
 * dungeon family (datapacks retarget onto Lycanites tables once they exist). Prepared meals
 * are common; rare boss-tier platters appear as a single serving, never stacked (spec §14).
 */
public final class LDGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public LDGlobalLootModifierProvider(PackOutput output) {
        super(output, LycaniteDelight.MOD_ID);
    }

    @Override
    protected void start() {
        // Lush / field-ration chests.
        pantry("pantry_dungeon_stock", "chests/simple_dungeon",      LDItems.MONSTER_STOCK.get(),        0.50f, 1);
        pantry("pantry_mineshaft_ribs", "chests/abandoned_mineshaft", LDItems.MAKA_RIBS.get(),           0.40f, 1);
        // Desert / jungle larders.
        pantry("pantry_desert_haunch", "chests/desert_pyramid",      LDItems.JOUSTE_HAUNCH.get(),        0.40f, 0);
        pantry("pantry_jungle_steak",  "chests/jungle_temple",       LDItems.ARISAUR_STEAK.get(),        0.40f, 0);
        // Ruined portals / elemental caches.
        pantry("pantry_portal_spice",  "chests/ruined_portal",       LDItems.ELEMENTAL_SPICE.get(),      0.40f, 2);
        // Shadow / aberrant strongholds.
        pantry("pantry_stronghold_shadow", "chests/stronghold_corridor", LDItems.SHADOW_MARINATED_CUT.get(), 0.35f, 0);
        pantry("pantry_stronghold_custard", "chests/stronghold_crossing", LDItems.NIGHTWATCH_CUSTARD.get(),   0.15f, 0);
        // Ashen / demonic larders.
        pantry("pantry_nether_venom",  "chests/nether_bridge",       LDItems.VENOM_CURED_CUT.get(),      0.35f, 0);
        pantry("pantry_bastion_roast", "chests/bastion_other",       LDItems.EMBERGUARD_ROAST.get(),     0.15f, 0);
    }

    private void pantry(String name, String tablePath, Item food, float chance, int maxExtra) {
        add(name, new LDPantryModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(new ResourceLocation("minecraft", tablePath)).build()
        }, food, chance, maxExtra));
    }
}
