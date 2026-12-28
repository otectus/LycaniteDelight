package com.lycanitedelight;

import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.net.LDNetwork;
import com.lycanitedelight.registry.LDBlocks;
import com.lycanitedelight.registry.LDCreativeTabs;
import com.lycanitedelight.registry.LDEffects;
import com.lycanitedelight.registry.LDItems;
import com.lycanitedelight.registry.LDLoot;
import com.lycanitedelight.registry.LDTriggers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * Lycanite Delight — cross-mod bridge turning Lycanites Mobs creatures into
 * Farmer's Delight cuisine. "Monster ecology through cuisine" (spec §2).
 *
 * <p>Architectural rule: registry/content/data packages MUST NOT import Lycanites
 * or Farmer's Delight classes directly. All foreign symbols funnel through
 * {@code bridge/*Proxy} resolved by ResourceLocation, because Lycanites 1.20.1 is
 * {@code 0.0.9-alpha} — a moving target whose internals refactor every push.
 */
@Mod(LycaniteDelight.MOD_ID)
public final class LycaniteDelight {
    public static final String MOD_ID = "lycanitesdelight";
    public static final Logger LOG = LogUtils.getLogger();

    public LycaniteDelight() {
        final IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Config first — it gates every behavior feature (spec §10).
        LDConfig.register();

        // DeferredRegisters. Effects/Blocks classload before Items (food props reference effects;
        // LDBlocks queues its feast BlockItems into the item register during classload).
        LDEffects.REGISTRY.register(modBus);
        LDBlocks.REGISTRY.register(modBus);
        LDItems.REGISTRY.register(modBus);
        LDCreativeTabs.REGISTRY.register(modBus);
        LDLoot.REGISTRY.register(modBus);

        // Networking for the attunement HUD (server → client palate sync).
        LDNetwork.register();

        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(LDTriggers::register));

        LOG.info("[Lycanite Delight] Bridge initialising — targeting Lycanites Mobs 0.0.9-alpha+ & Farmer's Delight 1.3.2 (MC 1.20.1).");
    }
}
