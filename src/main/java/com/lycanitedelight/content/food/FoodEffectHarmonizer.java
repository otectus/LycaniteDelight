package com.lycanitedelight.content.food;

import com.lycanitedelight.config.LDConfig;

import java.util.EnumSet;
import java.util.Set;

/**
 * Gatekeeps stacking of major effect families per meal (spec §9.5). Attunement is the
 * standing layer; meal effects are the burst layer routed through here so no single meal
 * becomes a complete boss kit. {@code nourishment} is never gated — it is the baseline
 * identity. This is the documented seam meal-effect application calls; live meals that
 * carry LD effects are staged work.
 */
public final class FoodEffectHarmonizer {
    private FoodEffectHarmonizer() {}

    /** @return true if {@code candidate} may apply given families already granted this meal. */
    public static boolean allows(Set<EffectFamily> already, EffectFamily candidate) {
        return switch (LDConfig.SERVER.foodEffectStackingMode.get()) {
            case FREE -> true;
            case MODERATE -> already.isEmpty() || already.contains(candidate);
            case STRICT -> already.isEmpty();
        };
    }

    /** A fresh per-meal budget of granted families. */
    public static Set<EffectFamily> newBudget() {
        return EnumSet.noneOf(EffectFamily.class);
    }
}
