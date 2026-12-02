package io.anno.testmod.network;

import com.mojang.logging.LogUtils;
import io.anno.annolib.api.network.AnnoPackets;
import io.anno.annolib.api.network.PacketHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;

@PacketHandler(TestRequestPacket.class)
public final class TestRequestHandler {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TestRequestHandler() {
    }

    public static void handle(TestRequestPacket packet, IPayloadContext context) {
        LOGGER.info("[testmod] server received packet: {}", packet.message());
        if (context.player() instanceof ServerPlayer player) {
            AnnoPackets.sendToPlayer(player, new TestResponsePacket("pong: " + packet.message()));
        }
    }
}
