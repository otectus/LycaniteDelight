package com.lycanitedelight.compat.crafttweaker;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.lycanitedelight.event.LDButcheryDropHandler;
import net.minecraft.resources.ResourceLocation;
import org.openzen.zencode.java.ZenCodeType;

/**
 * CraftTweaker bindings for Lycanite Delight butchery (spec §11.2). Scripts can disable or
 * re-enable knife-butchery loot per Lycanites creature, e.g.
 * <pre>mods.lycanitesdelight.Butchery.disable("lycanitesmobs:maka");</pre>
 * Cooking/cutting recipe edits and diet/cuisine tag edits use CraftTweaker's own native recipe
 * and tag managers (LD recipes are standard Farmer's Delight types; the bridge tags are plain
 * item tags) — this class exposes only the LD-specific seam CraftTweaker can't reach generically.
 *
 * <p>Soft dependency: compiled against CraftTweaker's API ({@code compileOnly}) and loaded only
 * when CraftTweaker is present (discovered via {@link ZenRegister}). Client-unverified in CI.
 */
@ZenRegister
@ZenCodeType.Name("mods.lycanitesdelight.Butchery")
public final class CTButchery {
    private CTButchery() {}

    /** Stop knife butchery from dropping cuts/byproducts for the given creature id. */
    @ZenCodeType.Method
    public static void disable(String creatureId) {
        CraftTweakerAPI.apply(new CTButcheryToggleAction(new ResourceLocation(creatureId), true));
    }

    /** Re-enable knife butchery loot for the given creature id. */
    @ZenCodeType.Method
    public static void enable(String creatureId) {
        CraftTweakerAPI.apply(new CTButcheryToggleAction(new ResourceLocation(creatureId), false));
    }

    /** @return true if butchery loot is currently disabled for the creature id. */
    @ZenCodeType.Method
    public static boolean isDisabled(String creatureId) {
        return LDButcheryDropHandler.isCreatureDisabled(new ResourceLocation(creatureId));
    }
}
