package com.lycanitedelight.content.food;

/**
 * Effect categories for the harmonizer (spec §9.5). A food may grant effects from
 * at most one major family at a time (unless {@code foodEffectStackingMode=free}),
 * preventing any single meal from becoming a complete boss kit. {@code nourishment}
 * is the always-on baseline identity and is never gated by a family.
 */
public enum EffectFamily {
    OFFENSE,
    DEFENSE,
    MOVEMENT,
    CLEANSE,
    ELEMENTAL
}
