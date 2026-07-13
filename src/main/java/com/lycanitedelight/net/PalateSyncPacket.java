package com.lycanitedelight.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server → client snapshot of a player's elemental palate (spec §4, attunement HUD).
 * One float per {@code LDElements} value, in enum order. Client stores it for the overlay;
 * the payload never touches server logic, so it's safe on a dedicated server (client handler
 * is loaded only via {@link DistExecutor}).
 */
public final class PalateSyncPacket {
    private final float[] values;

    public PalateSyncPacket(float[] values) {
        this.values = values;
    }

    public static void encode(PalateSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeByte(msg.values.length);
        for (float v : msg.values) buf.writeFloat(v);
    }

    public static PalateSyncPacket decode(FriendlyByteBuf buf) {
        int n = buf.readByte() & 0xFF;
        float[] v = new float[n];
        for (int i = 0; i < n; i++) v[i] = buf.readFloat();
        return new PalateSyncPacket(v);
    }

    public static void handle(PalateSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.lycanitedelight.client.PalateClientState.accept(msg.values)));
        ctx.get().setPacketHandled(true);
    }
}
