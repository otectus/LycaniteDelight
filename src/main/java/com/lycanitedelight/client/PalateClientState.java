package com.lycanitedelight.client;

import com.lycanitedelight.LycaniteDelight;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only cache of the local player's elemental palate, updated by
 * {@link com.lycanitedelight.net.PalateSyncPacket}. Read by the attunement HUD overlay.
 * Values are in {@code LDElements} enum order.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PalateClientState {
    private PalateClientState() {}

    private static volatile float[] palate = new float[0];

    public static void accept(float[] values) {
        palate = values.clone();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        palate = new float[0];
    }

    public static float[] palate() {
        return palate;
    }
}
