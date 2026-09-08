package com.lycanitedelight.compat.crafttweaker;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.event.LDButcheryDropHandler;
import net.minecraft.resources.ResourceLocation;

/**
 * Undoable butchery toggle so CraftTweaker reverts it on script reload before re-applying
 * (keeps the per-creature override set in sync with the current scripts).
 */
final class CTButcheryToggleAction implements IUndoableAction {
    private final ResourceLocation creatureId;
    private final boolean disable;
    private boolean previousDisabled;

    CTButcheryToggleAction(ResourceLocation creatureId, boolean disable) {
        this.creatureId = creatureId;
        this.disable = disable;
    }

    @Override
    public void apply() {
        previousDisabled = LDButcheryDropHandler.isCreatureDisabled(creatureId);
        LDButcheryDropHandler.setCreatureDisabled(creatureId, disable);
    }

    @Override
    public void undo() {
        LDButcheryDropHandler.setCreatureDisabled(creatureId, previousDisabled);
    }

    @Override
    public String describe() {
        return (disable ? "Disabling" : "Enabling") + " Lycanite Delight butchery loot for " + creatureId;
    }

    @Override
    public String describeUndo() {
        return "Reverting Lycanite Delight butchery loot toggle for " + creatureId;
    }

    @Override
    public String systemName() {
        return LycaniteDelight.MOD_ID;
    }
}
