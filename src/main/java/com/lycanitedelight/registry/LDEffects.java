package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

    /**
     * Feeding memory (§5.4, §6.1): a gentle hunger trickle while active. Granted for
     * eating quality-graded butchery cuts; the farmable-creature feeding bridge will
     * reuse it when that lands.
     */
    public static final RegistryObject<MobEffect> WELL_FED = REGISTRY.register("well_fed",
            WellFedEffect::new);

    private static final class WellFedEffect extends MobEffect {
        private WellFedEffect() {
            super(MobEffectCategory.BENEFICIAL, 0x9BCF6B);
        }

        @Override
        public void applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity instanceof Player p && !p.level().isClientSide) {
                p.getFoodData().eat(1, 0.1f * (amplifier + 1));
            }
        }

        @Override
        public boolean isDurationEffectTick(int duration, int amplifier) {
            return duration % 100 == 0; // one gentle pulse every 5 seconds
        }
    }
}
