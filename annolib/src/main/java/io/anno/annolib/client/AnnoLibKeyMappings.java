package io.anno.annolib.client;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.internal.AnnoLibException;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import java.lang.annotation.ElementType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Client-only key mapping registration, kept out of the common AnnoLib class
 * so dedicated servers never load {@link KeyMapping}.
 */
public final class AnnoLibKeyMappings {
    private static final Set<KeyMapping> REGISTERED =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private AnnoLibKeyMappings() {
    }

    public static void install(IEventBus modEventBus) {
        modEventBus.addListener(AnnoLibKeyMappings::onRegister);
    }

    private static void onRegister(RegisterKeyMappingsEvent event) {
        for (AnnotationHit hit : AnnotationScan.index().find(io.anno.annolib.api.KeyMapping.class,
                ElementType.FIELD)) {
            Class<?> owner = hit.loadClass();
            Field field;
            try {
                field = owner.getDeclaredField(hit.memberName());
            } catch (NoSuchFieldException e) {
                throw new AnnoLibException("Cannot find @KeyMapping field " + hit.source(), e);
            }
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new AnnoLibException("@KeyMapping field must be static: " + hit.source());
            }
            if (!field.trySetAccessible()) {
                throw new AnnoLibException("Cannot access @KeyMapping field " + hit.source());
            }

            Object value;
            try {
                value = field.get(null);
            } catch (IllegalAccessException e) {
                throw new AnnoLibException("Cannot read @KeyMapping field " + hit.source(), e);
            } catch (Throwable t) {
                throw new AnnoLibException("Initializing @KeyMapping field " + hit.source() + " failed: " + t, t);
            }
            if (!(value instanceof KeyMapping mapping)) {
                throw new AnnoLibException("@KeyMapping field " + hit.source()
                        + " must be a net.minecraft.client.KeyMapping, got "
                        + (value == null ? "null" : value.getClass().getName()));
            }
            if (REGISTERED.add(mapping)) {
                event.register(mapping);
                AnnoLib.LOGGER.debug("[AnnoLib] Registered key mapping {} from {}", mapping.getName(), hit.source());
            }
        }
    }
}
