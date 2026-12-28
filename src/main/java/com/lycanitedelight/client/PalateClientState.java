package com.lycanitedelight.client;

/**
 * Pure-Java client cache of the local player's elemental palate, updated by
 * {@link com.lycanitedelight.net.PalateSyncPacket} and cleared on disconnect from
 * {@link com.lycanitedelight.client.tooltip.LDTooltipHandler}. Keeps zero client/Forge
 * event imports so dedicated-server classloading of {@code PalateSyncPacket} stays safe.
 */
public final class PalateClientState {
    private PalateClientState() {}

    private static volatile float[] palate = new float[0];

    public static void accept(float[] values) {
        palate = values.clone();
    }

    public static void clear() {
        palate = new float[0];
    }

    public static float[] palate() {
        return palate;
    }
}
