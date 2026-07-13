package com.lycanitedelight.client;

/**
 * Client-only cache of the local player's elemental palate, updated by
 * {@link com.lycanitedelight.net.PalateSyncPacket}. Read by the attunement HUD overlay.
 * Values are in {@code LDElements} enum order.
 */
public final class PalateClientState {
    private PalateClientState() {}

    private static volatile float[] palate = new float[0];

    public static void accept(float[] values) {
        palate = values;
    }

    public static float[] palate() {
        return palate;
    }
}
