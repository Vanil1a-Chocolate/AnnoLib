package io.anno.annolib.internal.network;

import io.anno.annolib.api.network.PacketDirection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Internal metadata for one annotated packet.
 */
record PacketDefinition(
        String modId,
        ResourceLocation id,
        PacketDirection direction,
        Class<?> payloadClass,
        StreamCodec<RegistryFriendlyByteBuf, Object> codec,
        String handlerClassName,
        String handlerMethodName
) {
    void encode(RegistryFriendlyByteBuf buffer, Object value) {
        codec.encode(buffer, value);
    }

    Object decode(RegistryFriendlyByteBuf buffer) {
        return codec.decode(buffer);
    }
}
