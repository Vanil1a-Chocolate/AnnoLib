package io.anno.annolib.internal.network;

import io.anno.annolib.api.network.PacketDirection;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PacketHandlerInvokerTest {
    @Test
    void invokesLazyStaticHandler() {
        TestHandler.called = false;
        PacketDefinition definition = new PacketDefinition(
                "test",
                ResourceLocation.fromNamespaceAndPath("test", "packet"),
                PacketDirection.PLAY_TO_SERVER,
                TestPayload.class,
                null,
                TestHandler.class.getName(),
                "handle"
        );

        PacketHandlerInvoker.handle(definition, new TestPayload("hello"), null);

        assertTrue(TestHandler.called);
    }

    record TestPayload(String value) {
    }

    static final class TestHandler {
        static boolean called;

        public static void handle(TestPayload payload, IPayloadContext context) {
            called = true;
        }
    }
}
