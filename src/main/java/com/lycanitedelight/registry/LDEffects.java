package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Status effects owned by the bridge (spec §5.4, §5.9, §9.5).
 * Effects are narrow and single-purpose — no multi-effect immunity bundles.
 */
public final class LDEffects {
    private LDEffects() {}

    public static final DeferredRegister<MobEffect> REGISTRY =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, LycaniteDelight.MOD_ID);

    /** §5.4 feeding memory — short, non-stacking, applied when a farmable creature is fed a matching FD meal. */
    public static final RegistryObject<MobEffect> WELL_FED = REGISTRY.register("well_fed",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0x9BCF6B));

    /** Minimal concrete MobEffect; behavior is applied by handlers, not the effect tick. */
    private static final class SimpleEffect extends MobEffect {
        private SimpleEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
