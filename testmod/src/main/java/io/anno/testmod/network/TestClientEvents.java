package io.anno.testmod.network;

import com.mojang.logging.LogUtils;
import io.anno.annolib.api.network.AnnoPackets;
import io.anno.testmod.TestMod;
import io.anno.testmod.client.TestClientAudit;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = TestMod.MODID, value = Dist.CLIENT)
public final class TestClientEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TestClientEvents() {
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        LOGGER.info("[testmod] client logged in, sending test packet");
        TestClientAudit.run();
        AnnoPackets.sendToServer(new TestRequestPacket("hello from client"));
    }
}
