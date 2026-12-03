package io.anno.annolib.internal;

import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.CreativeTab;
import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.Translation;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationIndex;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.resources.ResourceLocation;

import java.lang.annotation.ElementType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Registration-specific interpretation of the generic ScannerLib index.
 *
 * <p>This class knows about {@link Register}, {@link CreativeTab},
 * {@link Translation} and {@link Model}. ScannerLib itself does not.</p>
 */
public final class AnnotationScanner {
    private AnnotationScanner() {
    }

    public record Result(List<ScannedEntry> entries, List<ScannedTab> tabs) {
    }

    public static Result scan() {
        AnnotationIndex index = AnnotationScan.index();
        if (!index.scannedAnnotationNames().contains(Register.class.getName())) {
            throw new AnnoLibException("ScannerLib did not index @Register. Ensure scannerlib is installed and "
                    + "AnnoLibScanDeclarations is present.");
        }

        List<ScannedEntry> entries = new ArrayList<>();
        index.find(Register.class, ElementType.TYPE).forEach(hit -> entries.add(readEntry(hit)));
        index.find(Register.class, ElementType.FIELD).forEach(hit -> entries.add(readEntry(hit)));

        List<ScannedTab> tabs = new ArrayList<>();
        index.find(CreativeTab.class, ElementType.TYPE).forEach(hit -> tabs.add(readTab(hit)));

        entries.sort(Comparator.comparing(ScannedEntry::ownerModId)
                .thenComparing(ScannedEntry::idString));
        tabs.sort(Comparator.comparing(ScannedTab::ownerModId)
                .thenComparing(tab -> tab.id().toString()));
        return new Result(List.copyOf(entries), List.copyOf(tabs));
    }

    private static ScannedEntry readEntry(AnnotationHit hit) {
        ElementType targetType = hit.targetType();
        if (targetType != ElementType.TYPE && targetType != ElementType.FIELD) {
            throw new AnnoLibException("Unsupported @Register target " + targetType + " on " + hit.source());
        }

        Register register = hit.readAnnotation(Register.class);
        if (register == null) {
            throw new AnnoLibException("Missing @Register on " + hit.source()
                    + " (the annotation must be retained at runtime)");
        }
        Translation translation = hit.readAnnotation(Translation.class);
        Model model = hit.readAnnotation(Model.class);
        Tag tag = hit.readAnnotation(Tag.class);
        ShapedRecipe shapedRecipe = hit.readAnnotation(ShapedRecipe.class);
        ShapelessRecipe shapelessRecipe = hit.readAnnotation(ShapelessRecipe.class);
        SpawnEgg spawnEgg = hit.readAnnotation(SpawnEgg.class);
        Fuel fuel = hit.readAnnotation(Fuel.class);
        Compostable compostable = hit.readAnnotation(Compostable.class);
        Flammable flammable = hit.readAnnotation(Flammable.class);

        Class<?> annotatedClass = hit.loadClass();
        String className = hit.className();
        String memberName = hit.memberName();
        Class<?> declaredType;

        if (targetType == ElementType.FIELD) {
            try {
                Field field = annotatedClass.getDeclaredField(memberName);
                if (!Modifier.isStatic(field.getModifiers())) {
                    throw new AnnoLibException("@Register field must be static: " + className + "#" + memberName);
                }
                declaredType = field.getType();
            } catch (NoSuchFieldException e) {
                throw new AnnoLibException("Cannot find field " + className + "#" + memberName, e);
            }
        } else {
            declaredType = annotatedClass;
        }

        String defaultName = targetType == ElementType.TYPE ? annotatedClass.getSimpleName() : memberName;
        String namespace = register.namespace().trim();
        String path = register.value().trim();

        if (path.contains(":")) {
            ResourceLocation parsed;
            try {
                parsed = ResourceLocation.parse(path);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid entry id \"" + path + "\" on " + className
                        + (memberName == null ? "" : "#" + memberName), e);
            }
            if (!namespace.isEmpty() && !namespace.equals(parsed.getNamespace())) {
                throw new AnnoLibException("Conflicting namespace for entry \"" + path + "\" on " + className
                        + (memberName == null ? "" : "#" + memberName));
            }
            namespace = parsed.getNamespace();
            path = parsed.getPath();
        }

        if (path.isEmpty()) {
            path = NameUtils.toSnakeCase(defaultName);
        }
        if (namespace.isEmpty()) {
            namespace = hit.ownerModId();
        }
        if (path.isEmpty()) {
            throw new AnnoLibException("Cannot derive an entry id for " + className
                    + (memberName == null ? "" : "#" + memberName) + "; set @Register(\"...\")");
        }

        try {
            ResourceLocation.fromNamespaceAndPath(namespace, path);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid entry id " + namespace + ":" + path + " on " + className
                    + (memberName == null ? "" : "#" + memberName), e);
        }

        String explicitRegistry = register.registry().trim();
        if (!explicitRegistry.isEmpty()) {
            try {
                ResourceLocation.parse(explicitRegistry);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid registry id \"" + explicitRegistry + "\" on " + className
                        + (memberName == null ? "" : "#" + memberName), e);
            }
        } else {
            explicitRegistry = null;
        }

        Class<?> explicitType = register.type() == Object.class ? null : register.type();
        Class<? extends EntryFactory> factoryClass = register.factory() == EntryFactory.class
                ? null : register.factory();
        ScannedEntry.TranslationData translationData = ScannedEntry.TranslationData.from(translation, path);
        ScannedEntry.ModelData modelData = ScannedEntry.ModelData.from(model);
        List<ScannedEntry.TagData> tagData = ScannedEntry.TagData.from(tag, hit.source());
        List<ScannedEntry.RecipeData> recipeData = ScannedEntry.RecipeData.from(
                shapedRecipe, shapelessRecipe, namespace, path, hit.source());
        ScannedEntry.SpawnEggData spawnEggData = ScannedEntry.SpawnEggData.from(
                spawnEgg, namespace, path, hit.source());
        ScannedEntry.FuelData fuelData = ScannedEntry.FuelData.from(fuel, hit.source());
        ScannedEntry.CompostableData compostableData = ScannedEntry.CompostableData.from(
                compostable, hit.source());
        ScannedEntry.FlammableData flammableData = ScannedEntry.FlammableData.from(
                flammable, hit.source());

        return new ScannedEntry(hit.ownerModId(), targetType == ElementType.FIELD, annotatedClass, className,
                memberName, path, namespace, declaredType, explicitRegistry, explicitType,
                register.tab().trim(), register.blockItem(), factoryClass, modelData, translationData, tagData,
                recipeData, spawnEggData, fuelData, compostableData, flammableData);
    }

    private static ScannedTab readTab(AnnotationHit hit) {
        if (hit.targetType() != ElementType.TYPE) {
            throw new AnnoLibException("Unsupported @CreativeTab target " + hit.targetType() + " on " + hit.source());
        }

        CreativeTab tab = hit.readAnnotation(CreativeTab.class);
        if (tab == null) {
            throw new AnnoLibException("Missing @CreativeTab on " + hit.source()
                    + " (the annotation must be retained at runtime)");
        }

        String raw = tab.value().trim();
        if (raw.isEmpty()) {
            throw new AnnoLibException("@CreativeTab value must not be empty on " + hit.source());
        }

        String namespace = hit.ownerModId();
        String path = raw;
        if (raw.contains(":")) {
            ResourceLocation parsed;
            try {
                parsed = ResourceLocation.parse(raw);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid creative tab id \"" + raw + "\" on " + hit.source(), e);
            }
            namespace = parsed.getNamespace();
            path = parsed.getPath();
        }

        if ("minecraft".equals(namespace) || "neoforge".equals(namespace)) {
            throw new AnnoLibException("Creative tab " + namespace + ":" + path + " on " + hit.source()
                    + " uses a reserved namespace; use @Register(tab = ...) to add entries to vanilla tabs");
        }

        ResourceLocation id;
        try {
            id = ResourceLocation.fromNamespaceAndPath(namespace, path);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid creative tab id " + namespace + ":" + path + " on " + hit.source(), e);
        }

        String icon = tab.icon().trim();
        if (!icon.isEmpty()) {
            try {
                if (icon.contains(":")) {
                    ResourceLocation.parse(icon);
                } else {
                    ResourceLocation.fromNamespaceAndPath(namespace, icon);
                }
            } catch (Exception e) {
                throw new AnnoLibException("Invalid creative tab icon \"" + icon + "\" on " + hit.source(), e);
            }
        }

        Translation translation = hit.readAnnotation(Translation.class);
        ScannedEntry.TranslationData translationData = ScannedEntry.TranslationData.from(translation, path);
        return new ScannedTab(hit.ownerModId(), id, icon, translationData, hit.className());
    }

    public static Class<?> loadClass(String name, boolean initialize) {
        ClassLoader tccl = Thread.currentThread().getContextClassLoader();
        if (tccl != null) {
            try {
                return Class.forName(name, initialize, tccl);
            } catch (ClassNotFoundException ignored) {
                // Fall through to AnnoLib's own class loader.
            }
        }
        try {
            return Class.forName(name, initialize, AnnotationScanner.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new AnnoLibException("Cannot load class " + name, e);
        }
    }
}
