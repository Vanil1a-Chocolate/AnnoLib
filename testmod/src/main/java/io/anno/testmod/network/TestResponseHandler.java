package io.anno.testmod.network;

import com.mojang.logging.LogUtils;
import io.anno.annolib.api.network.PacketHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;

@PacketHandler(TestResponsePacket.class)
public final class TestResponseHandler {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TestResponseHandler() {
    }

    public static void handle(TestResponsePacket packet, IPayloadContext context) {
        LOGGER.info("[testmod] client received packet: {}", packet.message());
    }
}
