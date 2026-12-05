package io.anno.annolib.internal.feature;

import io.anno.annolib.api.EntryContext;
import io.anno.annolib.api.EntryInterceptor;
import io.anno.annolib.api.Intercept;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScannedEntry;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Scans and applies {@link Intercept} entry interceptors.
 */
public final class InterceptorService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static final List<ScannedInterceptor> INTERCEPTORS = new ArrayList<>();

    private InterceptorService() {
    }

    public static void scan() {
        INTERCEPTORS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(Intercept.class, ElementType.TYPE)) {
            Intercept annotation = hit.readAnnotation(Intercept.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!EntryInterceptor.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@Intercept class " + hit.source()
                        + " must implement " + EntryInterceptor.class.getName());
            }

            EntryInterceptor interceptor;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                interceptor = (EntryInterceptor) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@Intercept class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @Intercept class " + hit.source(), e);
            }

            INTERCEPTORS.add(new ScannedInterceptor(interceptor, annotation.mods(), annotation.ids(),
                    annotation.registries(), annotation.priority(), hit.source()));
        }

        INTERCEPTORS.sort(Comparator.comparingInt(ScannedInterceptor::priority).reversed()
                .thenComparing(ScannedInterceptor::source));
        if (!INTERCEPTORS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} entry interceptors", INTERCEPTORS.size());
        }
    }

    public static void beforeRegister(ScannedEntry entry, EntryContext context) {
        for (ScannedInterceptor interceptor : INTERCEPTORS) {
            if (!interceptor.matches(entry)) {
                continue;
            }
            try {
                interceptor.instance().beforeRegister(context);
            } catch (AnnoLibException e) {
                throw e;
            } catch (Throwable t) {
                throw new AnnoLibException("Interceptor " + interceptor.source()
                        + " failed before registering " + entry, t);
            }
        }
    }

    public static void afterRegister(ScannedEntry entry, EntryContext context) {
        for (int i = INTERCEPTORS.size() - 1; i >= 0; i--) {
            ScannedInterceptor interceptor = INTERCEPTORS.get(i);
            if (!interceptor.matches(entry)) {
                continue;
            }
            try {
                interceptor.instance().afterRegister(context);
            } catch (AnnoLibException e) {
                throw e;
            } catch (Throwable t) {
                throw new AnnoLibException("Interceptor " + interceptor.source()
                        + " failed after registering " + entry, t);
            }
        }
    }

    private record ScannedInterceptor(
            EntryInterceptor instance,
            String[] mods,
            String[] ids,
            String[] registries,
            int priority,
            String source
    ) {
        private boolean matches(ScannedEntry entry) {
            if (mods.length > 0) {
                boolean matched = false;
                for (String mod : mods) {
                    if (mod == null || mod.isBlank()) {
                        continue;
                    }
                    if (mod.equals(entry.ownerModId()) || mod.equals(entry.namespace())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            if (ids.length > 0) {
                boolean matched = false;
                for (String id : ids) {
                    if (id == null || id.isBlank()) {
                        continue;
                    }
                    if (matchesId(id, entry.id())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            if (registries.length > 0) {
                ResourceLocation registry = entry.registryType().registryKey().location();
                boolean matched = false;
                for (String pattern : registries) {
                    if (pattern == null || pattern.isBlank()) {
                        continue;
                    }
                    if (pattern.equals(registry.toString())
                            || (!pattern.contains(":") && pattern.equals(registry.getPath()))) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            return true;
        }

        private static boolean matchesId(String pattern, ResourceLocation id) {
            if (pattern.endsWith("*")) {
                return id.toString().startsWith(pattern.substring(0, pattern.length() - 1));
            }
            return pattern.equals(id.toString());
        }
    }
}
