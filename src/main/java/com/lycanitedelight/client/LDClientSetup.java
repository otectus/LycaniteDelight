package com.lycanitedelight.client;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.client.hud.LDAttunementOverlay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only setup: registers the attunement HUD overlay (spec §4). */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LDClientSetup {
    private LDClientSetup() {}

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("attunement", LDAttunementOverlay.INSTANCE);
    }
}
