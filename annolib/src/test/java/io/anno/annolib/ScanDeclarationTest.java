package io.anno.annolib;

import io.anno.annolib.api.AnimatedTexture;
import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.Texture;
import io.anno.annolib.api.Translation;
import io.scannerlib.api.ScanAnnotations;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarFile;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScanDeclarationTest {
    /**
     * These annotations are read from the same element as {@code @Register};
     * ScannerLib only needs to index {@code @Register} to find them.
     */
    private static final Set<Class<?>> ENTRY_ATTACHED = Set.of(
            Translation.class,
            Model.class,
            Texture.class,
            AnimatedTexture.class,
            ShapedRecipe.class,
            ShapelessRecipe.class,
            SpawnEgg.class,
            Fuel.class,
            Compostable.class,
            Flammable.class
    );

    @Test
    void allRuntimeApiAnnotationsAreDeclared() throws Exception {
        Set<Class<?>> discovered = discoverApiAnnotations();
        discovered.removeAll(ENTRY_ATTACHED);
        ScanAnnotations declared = AnnoLibScanDeclarations.class.getAnnotation(ScanAnnotations.class);
        assertNotNull(declared, "AnnoLibScanDeclarations must be annotated with @ScanAnnotations");

        Set<Class<?>> listed = new HashSet<>(Arrays.asList(declared.value()));
        Set<String> missing = names(discovered);
        missing.removeAll(names(listed));
        Set<String> extra = names(listed);
        extra.removeAll(names(discovered));

        assertTrue(missing.isEmpty(), "Missing @ScanAnnotations entries: " + missing);
        assertTrue(extra.isEmpty(), "Unknown @ScanAnnotations entries: " + extra);
    }

    private static Set<Class<?>> discoverApiAnnotations() throws Exception {
        ClassLoader loader = ScanDeclarationTest.class.getClassLoader();
        Enumeration<URL> roots = loader.getResources("io/anno/annolib/api");
        Set<String> classNames = new TreeSet<>();

        while (roots.hasMoreElements()) {
            URL url = roots.nextElement();
            if ("file".equals(url.getProtocol())) {
                Path root = Path.of(url.toURI());
                try (Stream<Path> paths = Files.walk(root)) {
                    paths.filter(path -> path.toString().endsWith(".class"))
                            .forEach(path -> {
                                String relative = root.relativize(path).toString().replace('\\', '/');
                                if (!relative.contains("$")) {
                                    classNames.add("io.anno.annolib.api."
                                            + relative.substring(0, relative.length() - ".class".length())
                                            .replace('/', '.'));
                                }
                            });
                }
            } else if ("jar".equals(url.getProtocol())) {
                JarURLConnection connection = (JarURLConnection) url.openConnection();
                try (JarFile jar = connection.getJarFile()) {
                    jar.stream()
                            .filter(entry -> !entry.isDirectory()
                                    && entry.getName().startsWith("io/anno/annolib/api/")
                                    && entry.getName().endsWith(".class")
                                    && !entry.getName().contains("$"))
                            .forEach(entry -> classNames.add(entry.getName()
                                    .substring(0, entry.getName().length() - ".class".length())
                                    .replace('/', '.')));
                }
            }
        }

        Set<Class<?>> result = new HashSet<>();
        for (String className : classNames) {
            Class<?> type = Class.forName(className, false, loader);
            if (!type.isAnnotation()) {
                continue;
            }
            Retention retention = type.getAnnotation(Retention.class);
            Target target = type.getAnnotation(Target.class);
            if (retention != null
                    && retention.value() == RetentionPolicy.RUNTIME
                    && target != null
                    && target.value().length > 0) {
                result.add(type);
            }
        }
        return result;
    }

    private static Set<String> names(Set<Class<?>> classes) {
        Set<String> names = new TreeSet<>();
        for (Class<?> type : classes) {
            names.add(type.getName());
        }
        return names;
    }
}
