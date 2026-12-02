package io.anno.annolib.internal.network;

import io.anno.annolib.api.network.PacketDirection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Internal envelope used by AnnoLib. Every annotated packet travels through one
 * of these payloads; the real packet id and value are written inside.
 */
record AnnoPayload(
        CustomPacketPayload.Type<? extends CustomPacketPayload> type,
        ResourceLocation packetId,
        Object value
) implements CustomPacketPayload {


    static StreamCodec<RegistryFriendlyByteBuf, AnnoPayload> codec(
            CustomPacketPayload.Type<AnnoPayload> type,
            PacketDirection direction,
            Map<ResourceLocation, PacketDefinition> byId
    ) {
        return StreamCodec.of(
                (buffer, payload) -> {
                    buffer.writeResourceLocation(payload.packetId());
                    PacketDefinition definition = byId.get(payload.packetId());
                    if (definition == null || definition.direction() != direction) {
                        throw new IllegalArgumentException("Unknown " + direction + " packet " + payload.packetId());
                    }
                    definition.encode(buffer, payload.value());
                },
                buffer -> {
                    ResourceLocation id = buffer.readResourceLocation();
                    PacketDefinition definition = byId.get(id);
                    if (definition == null || definition.direction() != direction) {
                        throw new IllegalArgumentException("Unknown " + direction + " packet " + id);
                    }
                    return new AnnoPayload(type, id, definition.decode(buffer));
                }
        );
    }
}
