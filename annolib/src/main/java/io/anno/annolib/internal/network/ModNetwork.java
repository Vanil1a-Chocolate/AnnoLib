package io.anno.annolib.internal.network;

import io.anno.annolib.api.network.Packet;
import io.anno.annolib.api.network.PacketDirection;
import io.anno.annolib.api.network.PacketHandler;
import io.anno.annolib.internal.AnnoLibException;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationIndex;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Packet registry and envelope codecs for one mod.
 */
final class ModNetwork {
    private final String modId;
    private final Map<ResourceLocation, PacketDefinition> byId;
    private final Map<Class<?>, PacketDefinition> byClass;
    private final CustomPacketPayload.Type<AnnoPayload> c2sType;
    private final CustomPacketPayload.Type<AnnoPayload> s2cType;
    private final StreamCodec<RegistryFriendlyByteBuf, AnnoPayload> c2sCodec;
    private final StreamCodec<RegistryFriendlyByteBuf, AnnoPayload> s2cCodec;

    private ModNetwork(
            String modId,
            Map<ResourceLocation, PacketDefinition> byId,
            Map<Class<?>, PacketDefinition> byClass
    ) {
        this.modId = modId;
        this.byId = Map.copyOf(byId);
        this.byClass = Map.copyOf(byClass);
        this.c2sType = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(modId, "annolib_c2s"));
        this.s2cType = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(modId, "annolib_s2c"));
        this.c2sCodec = AnnoPayload.codec(c2sType, PacketDirection.PLAY_TO_SERVER, this.byId);
        this.s2cCodec = AnnoPayload.codec(s2cType, PacketDirection.PLAY_TO_CLIENT, this.byId);
    }

    static ModNetwork build(String modId) {
        AnnotationIndex index = AnnotationScan.index();
        List<AnnotationHit> packetHits = index.find(Packet.class, modId);
        if (packetHits.isEmpty()) {
            return null;
        }

        Map<String, HandlerSpec> handlers = new LinkedHashMap<>();
        for (AnnotationHit hit : index.find(PacketHandler.class, modId)) {
            String packetClass = hit.classValue("value");
            if (packetClass == null || packetClass.isBlank()) {
                continue;
            }
            String method = hit.string("method");
            HandlerSpec handler = new HandlerSpec(
                    hit.className(),
                    method == null || method.isBlank() ? "handle" : method
            );
            if (handlers.putIfAbsent(packetClass, handler) != null) {
                throw new AnnoLibException("Duplicate @PacketHandler for packet " + packetClass);
            }
        }

        Map<ResourceLocation, PacketDefinition> byId = new LinkedHashMap<>();
        Map<Class<?>, PacketDefinition> byClass = new LinkedHashMap<>();

        for (AnnotationHit hit : packetHits) {
            String path = hit.string("value");
            if (path == null || path.isBlank()) {
                throw new AnnoLibException("@Packet value must not be blank on " + hit.className());
            }

            String directionName = normalizeEnumName(hit.enumName("direction"));
            PacketDirection direction;
            try {
                direction = PacketDirection.valueOf(directionName);
            } catch (RuntimeException e) {
                throw new AnnoLibException("@Packet direction must be PLAY_TO_SERVER or PLAY_TO_CLIENT on "
                        + hit.className() + ", got " + directionName, e);
            }

            Class<?> payloadClass = hit.loadClass(false);
            HandlerSpec handler = handlers.get(payloadClass.getName());
            if (handler == null) {
                throw new AnnoLibException("Missing @PacketHandler for " + payloadClass.getName());
            }

            StreamCodec<RegistryFriendlyByteBuf, Object> codec;
            try {
                codec = PacketCodecs.findOrCreate(payloadClass, hit.string("codec"));
            } catch (AnnoLibException e) {
                throw new AnnoLibException("Cannot create codec for @Packet " + payloadClass.getName(), e);
            }

            ResourceLocation id;
            try {
                id = ResourceLocation.fromNamespaceAndPath(modId, path);
            } catch (RuntimeException e) {
                throw new AnnoLibException("Invalid @Packet id '" + path + "' on " + payloadClass.getName(), e);
            }

            PacketDefinition definition = new PacketDefinition(
                    modId,
                    id,
                    direction,
                    payloadClass,
                    codec,
                    handler.className(),
                    handler.methodName()
            );

            if (byId.putIfAbsent(id, definition) != null) {
                throw new AnnoLibException("Duplicate @Packet id " + id);
            }
            if (byClass.putIfAbsent(payloadClass, definition) != null) {
                throw new AnnoLibException("Duplicate @Packet payload class " + payloadClass.getName());
            }
        }

        return new ModNetwork(modId, byId, byClass);
    }

    String modId() {
        return modId;
    }

    int size() {
        return byId.size();
    }

    Collection<PacketDefinition> packets() {
        return byId.values();
    }

    Map<Class<?>, PacketDefinition> byClass() {
        return byClass;
    }

    CustomPacketPayload envelope(PacketDefinition definition, Object value) {
        CustomPacketPayload.Type<AnnoPayload> type = definition.direction() == PacketDirection.PLAY_TO_SERVER
                ? c2sType
                : s2cType;
        return new AnnoPayload(type, definition.id(), value);
    }

    void register(PayloadRegistrar registrar) {
        boolean hasClientbound = byId.values().stream()
                .anyMatch(definition -> definition.direction() == PacketDirection.PLAY_TO_CLIENT);
        boolean hasServerbound = byId.values().stream()
                .anyMatch(definition -> definition.direction() == PacketDirection.PLAY_TO_SERVER);

        if (hasServerbound) {
            registrar.playToServer(c2sType, c2sCodec, handler(PacketDirection.PLAY_TO_SERVER));
        }
        if (hasClientbound) {
            registrar.playToClient(s2cType, s2cCodec, handler(PacketDirection.PLAY_TO_CLIENT));
        }
    }

    private IPayloadHandler<AnnoPayload> handler(PacketDirection direction) {
        return (payload, context) -> {
            PacketDefinition definition = byId.get(payload.packetId());
            if (definition == null || definition.direction() != direction) {
                throw new AnnoLibException("Unknown " + direction + " packet " + payload.packetId());
            }
            PacketHandlerInvoker.handle(definition, payload.value(), context);
        };
    }

    /**
     * NeoForge's scan data represents annotation enum values as an
     * {@code EnumHolder[desc=..., value=NAME]} object. Normalize both that form
     * and a plain enum name.
     */
    private static String normalizeEnumName(String value) {
        if (value == null) {
            return null;
        }
        int valueIndex = value.indexOf("value=");
        if (valueIndex >= 0) {
            String name = value.substring(valueIndex + "value=".length());
            int end = name.indexOf(']');
            if (end >= 0) {
                name = name.substring(0, end);
            }
            return name.trim();
        }
        int dot = value.lastIndexOf('.');
        return dot >= 0 ? value.substring(dot + 1) : value;
    }

    private record HandlerSpec(String className, String methodName) {
    }
}
