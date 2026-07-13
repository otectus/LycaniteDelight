package com.lycanitedelight.registry;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.loot.LDPantryModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Global loot modifier serializers owned by the bridge (spec §8.1, §8.2). */
public final class LDLoot {
    private LDLoot() {}

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, LycaniteDelight.MOD_ID);

    public static final RegistryObject<Codec<LDPantryModifier>> PANTRY =
            REGISTRY.register("pantry", () -> LDPantryModifier.CODEC);
}
