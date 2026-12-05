package io.anno.annolib.internal.feature;

import io.anno.annolib.api.EntityAttributes;
import io.anno.annolib.api.EntityAttributesHandler;
import io.anno.annolib.internal.AnnoLibException;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Scans and applies {@link EntityAttributes} handlers.
 */
public final class EntityAttributeService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static final List<ScannedEntityAttributes> ENTITY_ATTRIBUTES = new ArrayList<>();

    private EntityAttributeService() {
    }

    public static void scan() {
        ENTITY_ATTRIBUTES.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(EntityAttributes.class, ElementType.TYPE)) {
            EntityAttributes annotation = hit.readAnnotation(EntityAttributes.class);
            if (annotation == null) {
                continue;
            }
            if (annotation.entities().length == 0) {
                throw new AnnoLibException("@EntityAttributes on " + hit.source()
                        + " must list at least one entity id");
            }

            Class<?> type = hit.loadClass();
            if (!EntityAttributesHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@EntityAttributes class " + hit.source()
                        + " must implement " + EntityAttributesHandler.class.getName());
            }

            EntityAttributesHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (EntityAttributesHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@EntityAttributes class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @EntityAttributes class " + hit.source(), e);
            }

            List<ResourceLocation> entities = parseEntityIds(annotation.entities(), hit.ownerModId(), hit.source());
            ENTITY_ATTRIBUTES.add(new ScannedEntityAttributes(handler, entities, annotation.priority(), hit.source()));
        }

        ENTITY_ATTRIBUTES.sort(Comparator.comparingInt(ScannedEntityAttributes::priority).reversed()
                .thenComparing(ScannedEntityAttributes::source));
        if (!ENTITY_ATTRIBUTES.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} entity attribute handler(s)", ENTITY_ATTRIBUTES.size());
        }
    }

    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        if (ENTITY_ATTRIBUTES.isEmpty()) {
            return;
        }

        Set<ResourceLocation> applied = new HashSet<>();
        for (ScannedEntityAttributes attributes : ENTITY_ATTRIBUTES) {
            for (ResourceLocation id : attributes.entities()) {
                if (applied.contains(id)) {
                    continue;
                }
                EntityType<?> rawType = BuiltInRegistries.ENTITY_TYPE.get(id);
                if (rawType == null) {
                    LOGGER.warn("[AnnoLib] @EntityAttributes {} targets unregistered entity type {}",
                            attributes.source(), id);
                    continue;
                }

                @SuppressWarnings("unchecked")
                EntityType<? extends LivingEntity> entityType = (EntityType<? extends LivingEntity>) rawType;
                try {
                    AttributeSupplier.Builder builder = attributes.handler().create(entityType);
                    if (builder == null) {
                        LOGGER.warn("[AnnoLib] @EntityAttributes handler {} returned null for {}",
                                attributes.source(), id);
                        continue;
                    }
                    event.put(entityType, builder.build());
                    applied.add(id);
                    LOGGER.debug("[AnnoLib] Applied entity attributes to {} from {}", id, attributes.source());
                } catch (Throwable throwable) {
                    LOGGER.error("[AnnoLib] @EntityAttributes handler {} failed for {}",
                            attributes.source(), id, throwable);
                }
            }
        }
    }

    private static List<ResourceLocation> parseEntityIds(String[] rawIds, String namespace, String source) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (String raw : rawIds) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.trim();
            try {
                ResourceLocation id = value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath(namespace, value);
                if (!ids.contains(id)) {
                    ids.add(id);
                }
            } catch (Exception e) {
                throw new AnnoLibException("Invalid @EntityAttributes entity id \"" + raw + "\" on " + source, e);
            }
        }
        if (ids.isEmpty()) {
            throw new AnnoLibException("@EntityAttributes on " + source + " must list at least one entity id");
        }
        return List.copyOf(ids);
    }

    private record ScannedEntityAttributes(
            EntityAttributesHandler handler,
            List<ResourceLocation> entities,
            int priority,
            String source
    ) {
    }
}
