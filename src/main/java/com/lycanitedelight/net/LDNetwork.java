package com.lycanitedelight.net;

import com.lycanitedelight.LycaniteDelight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/**
 * Networking for client-facing attunement state (spec §4, HUD/client sync). One S2C packet
 * pushes the palate snapshot; there is no C2S traffic (attunement stays server-authoritative).
 */
public final class LDNetwork {
    private LDNetwork() {}

    private static final String PROTOCOL = "1";

    @SuppressWarnings("removal")
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LycaniteDelight.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, PalateSyncPacket.class,
                PalateSyncPacket::encode, PalateSyncPacket::decode, PalateSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** Push a palate snapshot to one player. */
    public static void toPlayer(ServerPlayer player, PalateSyncPacket msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }
}
