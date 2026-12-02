package io.anno.annolib.internal.network;

import io.anno.annolib.api.network.PacketDirection;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnnoPayloadTest {
    @Test
    void envelopeRoundTripsPacketIdAndValue() {
        CustomPacketPayload.Type<AnnoPayload> type = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath("test", "annolib_c2s"));
        StreamCodec<RegistryFriendlyByteBuf, Object> codec = PacketCodecs.findOrCreate(Payload.class, "");
        PacketDefinition definition = new PacketDefinition(
                "test",
                ResourceLocation.fromNamespaceAndPath("test", "payload"),
                PacketDirection.PLAY_TO_SERVER,
                Payload.class,
                codec,
                "test.Handler",
                "handle"
        );
        StreamCodec<RegistryFriendlyByteBuf, AnnoPayload> envelopeCodec = AnnoPayload.codec(
                type, PacketDirection.PLAY_TO_SERVER, Map.of(definition.id(), definition));

        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.OTHER);
        AnnoPayload original = new AnnoPayload(type, definition.id(), new Payload("hello", 7));

        envelopeCodec.encode(buffer, original);
        AnnoPayload decoded = envelopeCodec.decode(buffer);

        assertEquals(original.packetId(), decoded.packetId());
        assertEquals(original.value(), decoded.value());
        assertEquals(original.type(), decoded.type());
    }

    record Payload(String text, int number) {
    }
}
