package io.anno.testmod.network;

import io.anno.annolib.api.network.Packet;
import io.anno.annolib.api.network.PacketDirection;

@Packet(value = "test_request", direction = PacketDirection.PLAY_TO_SERVER)
public record TestRequestPacket(String message) {
}
