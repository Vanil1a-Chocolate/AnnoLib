package io.anno.annolib.internal.network;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketCodecsTest {
    @Test
    void encodesAndDecodesSupportedRecordFields() {
        StreamCodec<RegistryFriendlyByteBuf, Object> codec = PacketCodecs.findOrCreate(TestPacket.class, "");
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.OTHER);

        TestPacket original = new TestPacket(
                "hello",
                42,
                true,
                UUID.randomUUID(),
                ResourceLocation.fromNamespaceAndPath("test", "id"),
                TestEnum.SECOND
        );

        codec.encode(buffer, original);
        Object decoded = codec.decode(buffer);

        assertEquals(original, decoded);
    }

    record TestPacket(
            String text,
            int number,
            boolean flag,
            UUID uuid,
            ResourceLocation id,
            TestEnum mode
    ) {
    }

    enum TestEnum {
        FIRST,
        SECOND
    }
}
