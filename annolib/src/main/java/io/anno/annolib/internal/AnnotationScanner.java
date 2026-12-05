package io.anno.annolib.internal;

import io.anno.annolib.api.AnimatedTexture;
import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.CreativeTab;
import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Lang;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.RegistryType;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.StonecuttingRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.Texture;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registration-specific interpretation of the generic ScannerLib index.
 *
 * <p>This class knows about {@link Register}, {@link CreativeTab},
 * {@link Translation} and {@link Model}. ScannerLib itself does not.</p>
 */
public final class AnnotationScanner {
    private AnnotationScanner() {
    }

    public record Result(List<ScannedEntry> entries, List<ScannedTab> tabs,
                         List<ScannedLang> langs, List<ScannedRecipe> recipes) {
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

        List<ScannedLang> langs = new ArrayList<>();
        index.find(Lang.class, ElementType.TYPE).forEach(hit -> langs.addAll(readLangs(hit)));
        index.find(Lang.class, ElementType.FIELD).forEach(hit -> langs.addAll(readLangs(hit)));

        List<ScannedRecipe> recipes = new ArrayList<>();
        index.find(CookingRecipe.class, ElementType.TYPE)
                .forEach(hit -> addCookingRecipe(recipes, hit));
        index.find(CookingRecipe.class, ElementType.FIELD)
                .forEach(hit -> addCookingRecipe(recipes, hit));
        index.find(StonecuttingRecipe.class, ElementType.TYPE)
                .forEach(hit -> addStonecuttingRecipe(recipes, hit));
        index.find(StonecuttingRecipe.class, ElementType.FIELD)
                .forEach(hit -> addStonecuttingRecipe(recipes, hit));

        entries.sort(Comparator.comparing(ScannedEntry::ownerModId)
                .thenComparing(ScannedEntry::idString));
        tabs.sort(Comparator.comparing(ScannedTab::ownerModId)
                .thenComparing(tab -> tab.id().toString()));
        langs.sort(Comparator.comparing(ScannedLang::ownerModId)
                .thenComparing(ScannedLang::key));
        recipes.sort(Comparator.comparing(ScannedRecipe::ownerModId)
                .thenComparing(recipe -> recipe.id().toString()));

        rejectDuplicateLangs(langs);
        rejectDuplicateRecipes(recipes);
        return new Result(List.copyOf(entries), List.copyOf(tabs), List.copyOf(langs), List.copyOf(recipes));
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
        Texture texture = hit.readAnnotation(Texture.class);
        AnimatedTexture animatedTexture = hit.readAnnotation(AnimatedTexture.class);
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
        if (texture != null && animatedTexture != null) {
            throw new AnnoLibException("@Texture and @AnimatedTexture cannot be used together on " + hit.source());
        }
        ScannedEntry.TextureData textureData = readTextureData(texture, namespace, path, declaredType, hit.source());
        ScannedEntry.AnimatedTextureData animatedTextureData = readAnimatedTextureData(
                animatedTexture, namespace, path, declaredType, hit.source());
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
                register.tab().trim(), register.blockItem(), factoryClass, modelData, textureData,
                animatedTextureData, translationData, tagData, recipeData, spawnEggData, fuelData,
                compostableData, flammableData);
    }

    private static List<ScannedLang> readLangs(AnnotationHit hit) {
        Lang annotation = hit.readAnnotation(Lang.class);
        if (annotation == null) {
            return List.of();
        }

        List<ScannedLang> result = new ArrayList<>();
        String directKey = annotation.key().trim();
        if (!directKey.isEmpty()) {
            result.add(readLang(hit, directKey, annotation.en(), annotation.zhCn(), annotation.other()));
        }
        for (Lang.Entry entry : annotation.entries()) {
            result.add(readLang(hit, entry.key(), entry.en(), entry.zhCn(), entry.other()));
        }
        if (result.isEmpty()) {
            throw new AnnoLibException("@Lang on " + hit.source() + " must set key or entries");
        }
        return result;
    }

    private static ScannedLang readLang(AnnotationHit hit, String rawKey, String en, String zhCn, String[] other) {
        String key = validateLangKey(rawKey, hit.source());
        String fallback = fallbackSegment(key);
        ScannedEntry.TranslationData translation = ScannedEntry.TranslationData.from(en, zhCn, other, fallback);
        return new ScannedLang(hit.ownerModId(), key, translation, hit.source());
    }

    private static String validateLangKey(String rawKey, String source) {
        String key = rawKey == null ? "" : rawKey.trim();
        if (key.isEmpty()) {
            throw new AnnoLibException("@Lang key must not be empty on " + source);
        }
        if (key.chars().anyMatch(Character::isWhitespace)) {
            throw new AnnoLibException("@Lang key must not contain whitespace: \"" + key + "\" on " + source);
        }
        return key;
    }

    private static String fallbackSegment(String key) {
        int dot = key.lastIndexOf('.');
        int colon = key.lastIndexOf(':');
        int split = Math.max(dot, colon);
        return split >= 0 && split + 1 < key.length() ? key.substring(split + 1) : key;
    }

    private static void addCookingRecipe(List<ScannedRecipe> recipes, AnnotationHit hit) {
        CookingRecipe annotation = hit.readAnnotation(CookingRecipe.class);
        if (annotation != null) {
            recipes.add(ScannedRecipe.cooking(annotation, hit.ownerModId(), hit.source()));
        }
    }

    private static void addStonecuttingRecipe(List<ScannedRecipe> recipes, AnnotationHit hit) {
        StonecuttingRecipe annotation = hit.readAnnotation(StonecuttingRecipe.class);
        if (annotation != null) {
            recipes.add(ScannedRecipe.stonecutting(annotation, hit.ownerModId(), hit.source()));
        }
    }

    private static void rejectDuplicateLangs(List<ScannedLang> langs) {
        Map<String, ScannedLang> seen = new LinkedHashMap<>();
        for (ScannedLang lang : langs) {
            String id = lang.ownerModId() + ":" + lang.key();
            ScannedLang previous = seen.putIfAbsent(id, lang);
            if (previous != null) {
                throw new AnnoLibException("Duplicate @Lang key \"" + lang.key() + "\" on "
                        + lang.source() + " and " + previous.source());
            }
        }
    }

    private static void rejectDuplicateRecipes(List<ScannedRecipe> recipes) {
        Map<String, ScannedRecipe> seen = new LinkedHashMap<>();
        for (ScannedRecipe recipe : recipes) {
            String id = recipe.ownerModId() + ":" + recipe.id();
            ScannedRecipe previous = seen.putIfAbsent(id, recipe);
            if (previous != null) {
                throw new AnnoLibException("Duplicate standalone recipe id \"" + recipe.id() + "\" on "
                        + recipe.source() + " and " + previous.source());
            }
        }
    }

    private static ScannedEntry.TextureData readTextureData(Texture texture, String namespace, String path,
                                                            Class<?> declaredType, String source) {
        if (texture == null) {
            return null;
        }
        String textureSource = normalizeSource(texture.source());
        if (textureSource.isEmpty()) {
            throw new AnnoLibException("@Texture source must not be empty on " + source);
        }
        ResourceLocation target = resolveTextureTarget(texture.target(), namespace, path,
                declaredType, source, "@Texture");
        return new ScannedEntry.TextureData(textureSource, target);
    }

    private static ScannedEntry.AnimatedTextureData readAnimatedTextureData(
            AnimatedTexture annotation, String namespace, String path,
            Class<?> declaredType, String source) {
        if (annotation == null) {
            return null;
        }
        if (annotation.frametime() < 1) {
            throw new AnnoLibException("@AnimatedTexture frametime must be at least 1 on " + source);
        }

        List<String> frames = new ArrayList<>();
        for (String raw : annotation.frames()) {
            String frame = normalizeSource(raw);
            if (frame.isEmpty()) {
                throw new AnnoLibException("@AnimatedTexture frame path must not be empty on " + source);
            }
            frames.add(frame);
        }
        String strip = normalizeSource(annotation.strip());
        if (!frames.isEmpty() && !strip.isEmpty()) {
            throw new AnnoLibException("@AnimatedTexture cannot set both frames and strip on " + source);
        }

        ResourceLocation target = resolveTextureTarget(annotation.target(), namespace, path,
                declaredType, source, "@AnimatedTexture");
        return new ScannedEntry.AnimatedTextureData(frames, strip, target,
                annotation.frametime(), annotation.interpolate());
    }

    private static String normalizeSource(String raw) {
        String value = raw == null ? "" : raw.trim().replace('\\', '/');
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        return value;
    }

    private static ResourceLocation resolveTextureTarget(String raw, String namespace, String path,
                                                         Class<?> declaredType, String source,
                                                         String annotation) {
        String value = normalizeSource(raw);
        if (value.isEmpty()) {
            String folder = defaultTextureFolder(declaredType);
            if (folder == null) {
                throw new AnnoLibException(annotation + " on " + source
                        + " cannot infer a texture folder; set target explicitly");
            }
            return ResourceLocation.fromNamespaceAndPath(namespace, folder + "/" + path);
        }
        if (value.contains("..")) {
            throw new AnnoLibException(annotation + " target must not contain '..': \"" + raw
                    + "\" on " + source);
        }

        String targetNamespace = namespace;
        String targetPath = value;
        if (value.startsWith("assets/")) {
            String[] parts = value.split("/", 3);
            if (parts.length < 3) {
                throw new AnnoLibException(annotation + " target must be assets/<namespace>/textures/<path>: \""
                        + raw + "\" on " + source);
            }
            targetNamespace = parts[1];
            targetPath = parts[2];
        } else if (value.contains(":")) {
            ResourceLocation parsed;
            try {
                parsed = ResourceLocation.parse(value);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid " + annotation + " target \"" + raw + "\" on " + source, e);
            }
            targetNamespace = parsed.getNamespace();
            targetPath = parsed.getPath();
        }
        if (targetPath.startsWith("textures/")) {
            targetPath = targetPath.substring("textures/".length());
        }
        if (targetPath.endsWith(".png")) {
            targetPath = targetPath.substring(0, targetPath.length() - ".png".length());
        }
        if (targetPath.isEmpty()) {
            throw new AnnoLibException(annotation + " target is empty on " + source);
        }
        if (!targetPath.contains("/")) {
            String folder = defaultTextureFolder(declaredType);
            if (folder == null) {
                throw new AnnoLibException(annotation + " target needs a folder, for example item/"
                        + targetPath + ", on " + source);
            }
            targetPath = folder + "/" + targetPath;
        }

        try {
            return ResourceLocation.fromNamespaceAndPath(targetNamespace, targetPath);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid " + annotation + " target \"" + raw + "\" on " + source, e);
        }
    }

    private static String defaultTextureFolder(Class<?> declaredType) {
        RegistryType type = RegistryType.infer(declaredType);
        if (type == null) {
            return null;
        }
        return switch (type.registryKey().location().getPath()) {
            case "item" -> "item";
            case "block" -> "block";
            case "entity_type" -> "entity";
            case "particle_type" -> "particle";
            default -> null;
        };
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
