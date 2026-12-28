package com.lycanitedelight.data;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.registry.LDBlocks;
import com.lycanitedelight.registry.LDEffects;
import com.lycanitedelight.registry.LDItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

/**
 * en_us strings (spec §12.4). Also emits the dark-culinary flavor lines (§3), buff lines,
 * diet labels, HUD labels, and advancements.
 */
public final class LDLangProvider extends LanguageProvider {
    public LDLangProvider(PackOutput output) {
        super(output, LycaniteDelight.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.lycanitesdelight", "Lycanite Delight");
        addEffect(LDEffects.WELL_FED, "Well Fed");

        // Item display names.
        add(LDItems.MAKA_RIBS.get(), "Raw Maka Ribs");
        add(LDItems.YALE_SHANK.get(), "Raw Yale Shank");
        add(LDItems.BOBEKO_CHOP.get(), "Raw Bobeko Chop");
        add(LDItems.ARISAUR_STEAK.get(), "Raw Arisaur Steak");
        add(LDItems.JOUSTE_HAUNCH.get(), "Raw Jouste Haunch");
        add(LDItems.SILEX_FILLET.get(), "Raw Silex Fillet");
        add(LDItems.IKA_TENTACLE.get(), "Raw Ika Tentacle");
        add(LDItems.KRAKE_STEAK.get(), "Raw Krake Steak");
        add(LDItems.CONCAPEDE_SEGMENT.get(), "Raw Concapede Segment");
        add(LDItems.ASPID_CUTLET.get(), "Raw Aspid Cutlet");
        add(LDItems.CHUPACABRA_FLANK.get(), "Raw Chupacabra Flank");
        add(LDItems.KATHOGA_LOIN.get(), "Raw Kathoga Loin");
        add(LDItems.COOKED_MAKA_RIBS.get(), "Cooked Maka Ribs");
        add(LDItems.COOKED_YALE_SHANK.get(), "Cooked Yale Shank");
        add(LDItems.COOKED_BOBEKO_CHOP.get(), "Cooked Bobeko Chop");
        add(LDItems.COOKED_ARISAUR_STEAK.get(), "Cooked Arisaur Steak");
        add(LDItems.COOKED_JOUSTE_HAUNCH.get(), "Cooked Jouste Haunch");
        add(LDItems.COOKED_SILEX_FILLET.get(), "Cooked Silex Fillet");
        add(LDItems.COOKED_IKA_TENTACLE.get(), "Cooked Ika Tentacle");
        add(LDItems.COOKED_KRAKE_STEAK.get(), "Cooked Krake Steak");
        add(LDItems.COOKED_CONCAPEDE_SEGMENT.get(), "Cooked Concapede Segment");
        add(LDItems.COOKED_ASPID_CUTLET.get(), "Cooked Aspid Cutlet");
        add(LDItems.COOKED_CHUPACABRA_FLANK.get(), "Cooked Chupacabra Flank");
        add(LDItems.COOKED_KATHOGA_LOIN.get(), "Cooked Kathoga Loin");
        add(LDItems.COOKED_CEPHIGNIS_FILLET.get(), "Cooked Cephignis Fillet");
        add(LDItems.MONSTER_STOCK.get(), "Monster Stock");
        add(LDItems.VENOM_REDUCTION.get(), "Venom Reduction");
        add(LDItems.VESHONEY_GLAZE.get(), "Veshoney Glaze");
        add(LDItems.ELEMENTAL_SPICE.get(), "Elemental Spice");

        // Dark-culinary flavor lines (§3) — rendered by LDTooltipHandler.
        flavor("maka_ribs", "Stripped clean from a grazing beast. Honest meat for an honest hunger.");
        flavor("yale_shank", "Highland muscle, gamey and tough. It rewards a long, slow pot.");
        flavor("bobeko_chop", "Cold to the touch even off the bone. Best seared before the frost wakes.");
        flavor("arisaur_steak", "Ancient reptile, ancient flavor. The tomatoes barely tame it.");
        flavor("jouste_haunch", "Desert-lean and stringy. Travelers swear by it over a low fire.");
        flavor("silex_fillet", "Glassy flesh that weeps brine. The river gives nothing freely.");
        flavor("ika_tentacle", "It still curls when the knife touches it. Cook it and do not look back.");
        flavor("krake_steak", "A slab from something the deep should have kept. Hearty, if you dare.");
        flavor("concapede_segment", "Chitin and meat in one. Crack it, skewer it, try not to think.");
        flavor("aspid_cutlet", "Venom pools in the marbling. Neutralize it, or it neutralizes you.");
        flavor("chupacabra_flank", "Dark, iron-rich meat torn from a cave-stalker. Sear it well before the shadows stir.");
        flavor("kathoga_loin", "Heavy demonic pork humming with wither. Only steady fire keeps the rot at bay.");
        flavor("cooked_maka_ribs", "Seared edges and a tender center. Nothing left to fear but the last bite.");
        flavor("cooked_yale_shank", "Slow heat softens the highland muscle. A hearty end to a hard climb.");
        flavor("cooked_bobeko_chop", "Golden fat over crisp meat. The frost finally gives way to the fire.");
        flavor("cooked_arisaur_steak", "A dark crust seals in ancient flavor. Carve it while the embers glow.");
        flavor("cooked_jouste_haunch", "Desert meat, gently roasted. A traveler's reward at the end of the trail.");
        flavor("cooked_silex_fillet", "Briny flakes beneath a crisp skin. The river's catch, warmed through.");
        flavor("cooked_ika_tentacle", "Tender curls with charred tips. At last, it stays still on the plate.");
        flavor("cooked_krake_steak", "Thick, smoky, and surprisingly tender. A small victory over the deep.");
        flavor("cooked_concapede_segment", "Crack the toasted shell for the morsel within. Mind the crunch.");
        flavor("cooked_aspid_cutlet", "Sizzling marbling and a sharp, earthy bite. Best served straight from the fire.");
        flavor("cooked_chupacabra_flank", "Charred lean strips with a coppery finish. Warmth drives the cave-chill out.");
        flavor("cooked_kathoga_loin", "Smoked over fierce embers until rich and clean. Dense meat for a hard fight.");
        flavor("cooked_cephignis_fillet", "Flaky magma-fish already seared by its own element. Spicy straight from the board.");
        flavor("monster_stock", "Rendered from bone and beast. The base of every brave kitchen.");
        flavor("venom_reduction", "Concentrated toxin, reduced to a bead. Not food. Not yet.");
        flavor("veshoney_glaze", "Hive-sweet and faintly wrong. It makes the monstrous palatable.");
        flavor("elemental_spice", "Ground from things that should not burn so cold. A pinch themes a dish.");

        // Wave A — marinades + event platters.
        add(LDItems.FIRE_MARINATED_CUT.get(), "Fire-Marinated Cut");
        add(LDItems.FROST_MARINATED_CUT.get(), "Frost-Marinated Cut");
        add(LDItems.WATER_MARINATED_CUT.get(), "Brine-Marinated Cut");
        add(LDItems.SHADOW_MARINATED_CUT.get(), "Shade-Marinated Cut");
        add(LDItems.VENOM_CURED_CUT.get(), "Venom-Cured Cut");
        add(LDItems.EMBERGUARD_ROAST.get(), "Emberguard Roast");
        add(LDItems.STORMWATCH_CHOWDER.get(), "Stormwatch Chowder");
        add(LDItems.NIGHTWATCH_CUSTARD.get(), "Nightwatch Custard");
        add(LDItems.PLAGUE_DOCTOR_BROTH.get(), "Plague Doctor's Broth");

        flavor("fire_marinated_cut", "Steeped in blaze and spice. The pot can barely hold its heat.");
        flavor("frost_marinated_cut", "Packed in rime. It numbs the tongue before it feeds the gut.");
        flavor("water_marinated_cut", "Brined deep and kelp-wrapped. It tastes of the cold below.");
        flavor("shadow_marinated_cut", "Cured in glow and gloom. Eat it before the dark games begin.");
        flavor("venom_cured_cut", "Milk-drawn and broth-washed. The toxin is gone. Probably.");
        flavor("emberguard_roast", "Set out before the Roasting. Courage you can carve.");
        flavor("stormwatch_chowder", "A bowl against the tide. The watch eats before the wave.");
        flavor("nightwatch_custard", "Glows faintly in the dark. So do the things it wards.");
        flavor("plague_doctor_broth", "Bitter, cleansing, certain. The broth that walks among the sick.");

        // Attunement palate + quality tooltips (rendered by LDTooltipHandler).
        // Each line names the payoff so the mechanic is discoverable (spec §4.3).
        add("tooltip.lycanitesdelight.palate.fire", "Builds Fire palate — resists fire when attuned");
        add("tooltip.lycanitesdelight.palate.frost", "Builds Frost palate — resists freezing when attuned");
        add("tooltip.lycanitesdelight.palate.water", "Builds Tide palate — resists drowning when attuned");
        add("tooltip.lycanitesdelight.palate.shadow", "Builds Shade palate — resists withering when attuned");
        add("tooltip.lycanitesdelight.palate.poison", "Builds Toxin palate — resists acid/ooze and shrugs off poison when attuned");
        add("tooltip.lycanitesdelight.palate.nature", "Builds Verdant palate — slowly mends wounds when attuned");
        add("tooltip.lycanitesdelight.palate.swarm", "Builds Hive palate — resists stings when attuned");
        add("tooltip.lycanitesdelight.quality.prime", "Prime cut");
        add("tooltip.lycanitesdelight.quality.pristine", "Pristine cut");

        // Attunement HUD labels (rendered by LDAttunementOverlay).
        add("hud.lycanitesdelight.palate.fire", "Fire");
        add("hud.lycanitesdelight.palate.frost", "Frost");
        add("hud.lycanitesdelight.palate.water", "Tide");
        add("hud.lycanitesdelight.palate.shadow", "Shade");
        add("hud.lycanitesdelight.palate.poison", "Toxin");
        add("hud.lycanitesdelight.palate.nature", "Verdant");
        add("hud.lycanitesdelight.palate.swarm", "Hive");

        // Diet tooltip strings (rendered by LDTooltipHandler when showDietTooltips is true).
        add("tooltip.lycanitesdelight.diets", "Creature diet: %s");
        add("tooltip.lycanitesdelight.diet.carnivore", "Carnivore");
        add("tooltip.lycanitesdelight.diet.piscivore", "Piscivore");
        add("tooltip.lycanitesdelight.diet.herbivore", "Herbivore");
        add("tooltip.lycanitesdelight.diet.fungivore", "Fungivore");
        add("tooltip.lycanitesdelight.diet.frugivore", "Frugivore");
        add("tooltip.lycanitesdelight.diet.exudativore", "Exudativore");
        add("tooltip.lycanitesdelight.diet.detritivore", "Detritivore");
        add("tooltip.lycanitesdelight.diet.venevore", "Venevore");
        add("tooltip.lycanitesdelight.diet.geovore", "Geovore");
        add("tooltip.lycanitesdelight.diet.insectivore", "Insectivore");

        // Event-platter & feast counter-buff hints (spec §5.2) — rendered when showEventFoodHints.
        add("tooltip.lycanitesdelight.emberguard_roast.buff", "Feast buff: Fire Resistance (4:00)");
        add("tooltip.lycanitesdelight.stormwatch_chowder.buff", "Feast buff: Water Breathing (4:00)");
        add("tooltip.lycanitesdelight.nightwatch_custard.buff", "Feast buff: Night Vision (4:00)");
        add("tooltip.lycanitesdelight.plague_doctor_broth.buff", "Feast buff: cleanses poison and wither, brief Regeneration");
        add("tooltip.lycanitesdelight.dragonfire_banquet.buff", "Feast buff: Fire Resistance (4:00) per serving");
        add("tooltip.lycanitesdelight.abyssal_seafood_platter.buff", "Feast buff: Water Breathing (4:00) per serving");
        add("tooltip.lycanitesdelight.shadow_supper.buff", "Feast buff: Night Vision (4:00) per serving");
        add("tooltip.lycanitesdelight.lushstone_garden_pie.buff", "Feast buff: Absorption (2:00) per serving");

        // Favorite-food hints (spec §17.5) — rendered when showCreatureFoodHints.
        add("tooltip.lycanitesdelight.favorite.maka", "A favorite food of Makas");
        add("tooltip.lycanitesdelight.favorite.aspid", "A favorite food of Aspids");
        add("tooltip.lycanitesdelight.favorite.silex", "A favorite food of Silexes");
        add("tooltip.lycanitesdelight.favorite.ika", "A favorite food of Ikas");
        add("tooltip.lycanitesdelight.favorite.bobeko", "A favorite food of Bobekos");
        add("tooltip.lycanitesdelight.favorite.jouste", "A favorite food of Joustes");
        add("tooltip.lycanitesdelight.favorite.vespid", "A favorite food of Vespids");

        // Advancements (spec §13).
        add("advancements.lycanitesdelight.field_dressing.title", "Field Dressing");
        add("advancements.lycanitesdelight.field_dressing.description", "Butcher a monster's meat into a prepared cut on the cutting board");
        add("advancements.lycanitesdelight.stockmaker.title", "Stockmaker");
        add("advancements.lycanitesdelight.stockmaker.description", "Render bone and beast into Monster Stock, the base of every brave kitchen");
        add("advancements.lycanitesdelight.elemental_palate.title", "Elemental Palate");
        add("advancements.lycanitesdelight.elemental_palate.description", "Eat an elemental marinated cut and let the attunement settle in");
        add("advancements.lycanitesdelight.set_the_table.title", "Set the Table");
        add("advancements.lycanitesdelight.set_the_table.description", "Cook an event platter — courage you can carve, before the horde arrives");
        add("advancements.lycanitesdelight.dungeon_pantry.title", "Dungeon Pantry");
        add("advancements.lycanitesdelight.dungeon_pantry.description", "Find a themed portion of food left behind in a dungeon larder");
        add("advancements.lycanitesdelight.feast_before_fury.title", "Feast Before Fury");
        add("advancements.lycanitesdelight.feast_before_fury.description", "Set out a feast — a table laid against whatever comes next");

        // Feast blocks (spec §6.3).
        add(LDBlocks.DRAGONFIRE_BANQUET.get(), "Dragonfire Banquet");
        flavor("dragonfire_banquet", "Glazed roasts laid out in four. One table stands between the kitchen and the fire.");
        add(LDBlocks.ABYSSAL_SEAFOOD_PLATTER.get(), "Abyssal Seafood Platter");
        flavor("abyssal_seafood_platter", "Silex, ika, and kelp arranged cold on ceramic. A feast for storm-tossed hands.");
        add(LDBlocks.SHADOW_SUPPER.get(), "Shadow Supper");
        flavor("shadow_supper", "Dark mushrooms and glow-custard in four portions. Eat before the lights go out.");
        add(LDBlocks.LUSHSTONE_GARDEN_PIE.get(), "Lushstone Garden Pie");
        flavor("lushstone_garden_pie", "Lattice crust over savory greens and roots. Four slices of quiet courage.");
    }

    private void flavor(String item, String text) {
        add("tooltip.lycanitesdelight." + item + ".flavor", text);
    }
}
