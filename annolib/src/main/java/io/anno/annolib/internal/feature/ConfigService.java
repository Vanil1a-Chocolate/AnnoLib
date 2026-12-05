package io.anno.annolib.internal.feature;

import io.anno.annolib.api.Config;
import io.anno.annolib.internal.AnnoLibException;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Registers annotation-driven ModConfigSpec fields.
 */
public final class ConfigService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static boolean registered;

    private ConfigService() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        for (AnnotationHit hit : AnnotationScan.index().find(Config.class, ElementType.FIELD)) {
            Config annotation = hit.readAnnotation(Config.class);
            if (annotation == null) {
                continue;
            }
            if (annotation.type() == ModConfig.Type.CLIENT && FMLEnvironment.dist != Dist.CLIENT) {
                continue;
            }
            Class<?> owner = hit.loadClass();
            Field field;
            try {
                field = owner.getDeclaredField(hit.memberName());
            } catch (NoSuchFieldException e) {
                throw new AnnoLibException("Cannot find @Config field " + hit.source(), e);
            }
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new AnnoLibException("@Config field must be static: " + hit.source());
            }
            if (!field.trySetAccessible()) {
                throw new AnnoLibException("Cannot access @Config field " + hit.source());
            }

            Object value;
            try {
                value = field.get(null);
            } catch (IllegalAccessException e) {
                throw new AnnoLibException("Cannot read @Config field " + hit.source(), e);
            } catch (Throwable t) {
                throw new AnnoLibException("Initializing @Config field " + hit.source() + " failed: " + t, t);
            }
            if (!(value instanceof ModConfigSpec spec)) {
                throw new AnnoLibException("@Config field " + hit.source()
                        + " must be a " + ModConfigSpec.class.getName() + ", got "
                        + (value == null ? "null" : value.getClass().getName()));
            }

            ModContainer container = ModList.get().getModContainerById(hit.ownerModId())
                    .orElseThrow(() -> new AnnoLibException("Cannot find mod container for @Config "
                            + hit.source() + " (mod " + hit.ownerModId() + ")"));
            String fileName = annotation.fileName().trim();
            if (fileName.isEmpty()) {
                container.registerConfig(annotation.type(), spec);
            } else {
                container.registerConfig(annotation.type(), spec, fileName);
            }
            LOGGER.debug("[AnnoLib] Registered {} config {} from {}",
                    annotation.type(), fileName.isEmpty() ? "default" : fileName, hit.source());
        }
    }
}
