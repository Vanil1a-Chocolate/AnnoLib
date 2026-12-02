package io.anno.annolib.api.network;

import io.anno.annolib.internal.network.AnnoLibNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sending helpers for AnnoLib packets.
 *
 * <p>The payload must be a record annotated with {@link Packet} and must have a
 * matching {@link PacketHandler}.</p>
 */
public final class AnnoPackets {
    private AnnoPackets() {
    }

    /** Sends a client-to-server packet. */
    public static void sendToServer(Object payload) {
        CustomPacketPayload envelope = AnnoLibNetwork.envelope(payload, PacketDirection.PLAY_TO_SERVER);
        PacketDistributor.sendToServer(envelope);
    }

    /** Sends a server-to-client packet to one player. */
    public static void sendToPlayer(ServerPlayer player, Object payload) {
        CustomPacketPayload envelope = AnnoLibNetwork.envelope(payload, PacketDirection.PLAY_TO_CLIENT);
        PacketDistributor.sendToPlayer(player, envelope);
    }

    /** Sends a server-to-client packet to every connected player. */
    public static void sendToAllPlayers(Object payload) {
        CustomPacketPayload envelope = AnnoLibNetwork.envelope(payload, PacketDirection.PLAY_TO_CLIENT);
        PacketDistributor.sendToAllPlayers(envelope);
    }

    /** Sends a server-to-client packet to players tracking the entity. */
    public static void sendToPlayersTrackingEntity(Entity entity, Object payload) {
        CustomPacketPayload envelope = AnnoLibNetwork.envelope(payload, PacketDirection.PLAY_TO_CLIENT);
        PacketDistributor.sendToPlayersTrackingEntity(entity, envelope);
    }

    /** Sends a server-to-client packet to every player in the dimension. */
    public static void sendToPlayersInDimension(ServerLevel level, Object payload) {
        CustomPacketPayload envelope = AnnoLibNetwork.envelope(payload, PacketDirection.PLAY_TO_CLIENT);
        PacketDistributor.sendToPlayersInDimension(level, envelope);
    }
}
