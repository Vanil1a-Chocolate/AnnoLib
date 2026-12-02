package io.anno.testmod.network;

import io.anno.annolib.api.network.Packet;
import io.anno.annolib.api.network.PacketDirection;

@Packet(value = "test_response", direction = PacketDirection.PLAY_TO_CLIENT)
public record TestResponsePacket(String message) {
}
