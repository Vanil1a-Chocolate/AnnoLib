package io.anno.annolib.internal.network;

import com.mojang.logging.LogUtils;
import io.anno.annolib.api.network.PacketDirection;
import io.anno.annolib.internal.AnnoLibException;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Annotation-driven network registration.
 *
 * <p>AnnoLib hooks the mod event bus of every loaded mod and registers the
 * packets declared with {@code @Packet} for that mod. If a mod's event bus is
 * not available, the mod can call
 * {@link #register(IEventBus, String)} from its constructor as a fallback.</p>
 */
public final class AnnoLibNetwork {
    public static final String PROTOCOL_VERSION = "1";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> HOOKED = ConcurrentHashMap.newKeySet();
    private static final Set<String> REGISTERED = ConcurrentHashMap.newKeySet();
    private static final Map<String, ModNetwork> NETWORKS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, PacketDefinition> BY_CLASS = new ConcurrentHashMap<>();

    private AnnoLibNetwork() {
    }

    /**
     * Hooks every loaded mod's event bus. Called from AnnoLib's constructor.
     */
    public static void install() {
        ModList modList = ModList.get();
        if (modList == null) {
            LOGGER.warn("[AnnoLib] Mod list is not ready; automatic packet registration is disabled");
            return;
        }

        for (IModInfo info : modList.getMods()) {
            String modId = info.getModId();
            if ("minecraft".equals(modId) || "neoforge".equals(modId)) {
                continue;
            }
            if (!HOOKED.add(modId)) {
                continue;
            }

            modList.getModContainerById(modId).ifPresent(container -> hook(container, modId));
        }
    }

    /**
     * Fallback for a mod whose event bus could not be hooked automatically.
     */
    public static void register(IEventBus modEventBus, String modId) {
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> register(event, modId));
    }

    private static void hook(ModContainer container, String modId) {
        try {
            IEventBus eventBus = container.getEventBus();
            if (eventBus == null) {
                HOOKED.remove(modId);
                LOGGER.warn("[AnnoLib] Event bus for {} is not available; call AnnoLibNetwork.register(modEventBus, MODID)",
                        modId);
                return;
            }
            eventBus.addListener((RegisterPayloadHandlersEvent event) -> register(event, modId));
            LOGGER.debug("[AnnoLib] Hooked network event bus for {}", modId);
        } catch (Throwable throwable) {
            HOOKED.remove(modId);
            LOGGER.warn("[AnnoLib] Could not hook network event bus for {}; call AnnoLibNetwork.register(modEventBus, MODID)",
                    modId, throwable);
        }
    }

    private static void register(RegisterPayloadHandlersEvent event, String modId) {
        if (!REGISTERED.add(modId)) {
            return;
        }

        try {
            ModNetwork network = ModNetwork.build(modId);
            if (network == null) {
                LOGGER.debug("[AnnoLib] No @Packet declarations found for {}", modId);
                return;
            }

            network.register(event.registrar(PROTOCOL_VERSION));
            NETWORKS.put(modId, network);
            network.byClass().forEach(BY_CLASS::put);
            LOGGER.info("[AnnoLib] Registered {} packet(s) for {}", network.size(), modId);
        } catch (Throwable throwable) {
            REGISTERED.remove(modId);
            throw new AnnoLibException("Failed to register packets for " + modId, throwable);
        }
    }

    /**
     * Wraps a user payload for sending. Used by {@code AnnoPackets}.
     */
    public static CustomPacketPayload envelope(Object payload, PacketDirection expectedDirection) {
        if (payload == null) {
            throw new IllegalArgumentException("Packet payload must not be null");
        }

        PacketDefinition definition = BY_CLASS.get(payload.getClass());
        if (definition == null) {
            throw new IllegalArgumentException("Packet " + payload.getClass().getName()
                    + " is not registered. Add @Packet and @PacketHandler, and make sure AnnoLib is installed.");
        }
        if (definition.direction() != expectedDirection) {
            throw new IllegalArgumentException("Packet " + definition.id() + " is "
                    + definition.direction() + ", not " + expectedDirection);
        }

        ModNetwork network = NETWORKS.get(definition.modId());
        if (network == null) {
            throw new IllegalStateException("Packet " + definition.id()
                    + " is not registered yet; wait until RegisterPayloadHandlersEvent has fired");
        }
        return network.envelope(definition, payload);
    }

    /**
     * Whether packets for a mod have been registered.
     */
    public static boolean isRegistered(String modId) {
        return NETWORKS.containsKey(modId);
    }
}
