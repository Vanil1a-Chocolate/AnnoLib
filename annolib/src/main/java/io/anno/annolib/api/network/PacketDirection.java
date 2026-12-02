package io.anno.annolib.api.network;

/**
 * Network direction for an AnnoLib packet.
 */
public enum PacketDirection {
    /** Client sends the packet; the server handles it. */
    PLAY_TO_SERVER,
    /** Server sends the packet; the client handles it. */
    PLAY_TO_CLIENT
}
