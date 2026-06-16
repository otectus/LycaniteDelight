package com.lycanitedelight.content.food;

/**
 * Recipe-cost / power tiers (spec §5.2, §14). Recipe complexity must match food
 * strength so strong buffs always require real preparation.
 */
public enum FoodTier {
    /** Raw/cooked cuts, no special preparation. */
    T0_CUT,
    /** Simple handheld foods, light effects, short duration. */
    T1_HANDHELD,
    /** Cooking-pot meals: nourishment + one Lycanites-themed effect. */
    T2_POT,
    /** Plated meals / feasts: long prep, group-serving, strong but narrow. */
    T3_FEAST,
    /** Event/boss banquet foods: rare, cooldown, limited stack, advancement-gated. */
    T4_BANQUET
}
