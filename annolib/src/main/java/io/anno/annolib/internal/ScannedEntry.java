package io.anno.annolib.internal;

import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.api.RegistryType;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.api.Translation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Immutable scan metadata plus the mutable registration result for one annotation.
 */
public final class ScannedEntry {
    private final String ownerModId;
    private final boolean field;
    private final Class<?> annotatedClass;
    private final String className;
    private final String memberName;
    private final String path;
    private final String namespace;
    private final Class<?> declaredType;
    private final String explicitRegistry;
    private final Class<?> explicitType;
    private final String tab;
    private final boolean blockItem;
    private final Class<? extends EntryFactory> factoryClass;
    private final ModelData model;
    private final TextureData texture;
    private final AnimatedTextureData animatedTexture;
    private final TranslationData translation;
    private final List<TagData> tags;
    private final List<RecipeData> recipes;
    private final SpawnEggData spawnEgg;
    private final FuelData fuel;
    private final CompostableData compostable;
    private final FlammableData flammable;

    private RegistryType registryType;
    private Object value;
    private Item blockItemValue;
    private Item spawnEggItem;

    public ScannedEntry(String ownerModId, boolean field, Class<?> annotatedClass, String className,
                        String memberName, String path, String namespace, Class<?> declaredType,
                        String explicitRegistry, Class<?> explicitType, String tab, boolean blockItem,
                        Class<? extends EntryFactory> factoryClass,
                        ModelData model, TextureData texture, AnimatedTextureData animatedTexture,
                        TranslationData translation, List<TagData> tags,
                        List<RecipeData> recipes, SpawnEggData spawnEgg, FuelData fuel,
                        CompostableData compostable, FlammableData flammable) {
        this.ownerModId = ownerModId;
        this.field = field;
        this.annotatedClass = annotatedClass;
        this.className = className;
        this.memberName = memberName;
        this.path = path;
        this.namespace = namespace;
        this.declaredType = declaredType;
        this.explicitRegistry = explicitRegistry;
        this.explicitType = explicitType;
        this.tab = tab == null ? "" : tab;
        this.blockItem = blockItem;
        this.factoryClass = factoryClass;
        this.model = model;
        this.texture = texture;
        this.animatedTexture = animatedTexture;
        this.translation = translation;
        this.tags = List.copyOf(tags);
        this.recipes = List.copyOf(recipes);
        this.spawnEgg = spawnEgg;
        this.fuel = fuel;
        this.compostable = compostable;
        this.flammable = flammable;
    }

    public String ownerModId() {
        return ownerModId;
    }

    public boolean isField() {
        return field;
    }

    public Class<?> annotatedClass() {
        return annotatedClass;
    }

    public String className() {
        return className;
    }

    public String memberName() {
        return memberName;
    }

    public String path() {
        return path;
    }

    public String namespace() {
        return namespace;
    }

    public Class<?> declaredType() {
        return declaredType;
    }

    public String explicitRegistry() {
        return explicitRegistry;
    }

    public Class<?> explicitType() {
        return explicitType;
    }

    public String tab() {
        return tab;
    }

    public Class<? extends EntryFactory> factoryClass() {
        return factoryClass;
    }

    public boolean blockItem() {
        return blockItem;
    }

    public ModelData model() {
        return model;
    }

    public TextureData texture() {
        return texture;
    }

    public AnimatedTextureData animatedTexture() {
        return animatedTexture;
    }

    public TranslationData translation() {
        return translation;
    }

    public List<TagData> tags() {
        return tags;
    }

    public List<RecipeData> recipes() {
        return recipes;
    }

    public SpawnEggData spawnEgg() {
        return spawnEgg;
    }

    public FuelData fuel() {
        return fuel;
    }

    public CompostableData compostable() {
        return compostable;
    }

    public FlammableData flammable() {
        return flammable;
    }

    public Item spawnEggItem() {
        return spawnEggItem;
    }

    public void setSpawnEggItem(Item spawnEggItem) {
        this.spawnEggItem = spawnEggItem;
    }

    public RegistryType registryType() {
        return registryType;
    }

    public void setRegistryType(RegistryType registryType) {
        this.registryType = registryType;
    }

    public Object value() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public Item blockItemValue() {
        return blockItemValue;
    }

    public void setBlockItemValue(Item blockItemValue) {
        this.blockItemValue = blockItemValue;
    }

    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    /** Parses the tab reference, defaulting to the entry namespace when it has no colon. */
    public ResourceLocation tabId() {
        if (tab.isBlank()) {
            return null;
        }
        try {
            return tab.contains(":") ? ResourceLocation.parse(tab) : ResourceLocation.fromNamespaceAndPath(namespace, tab);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid tab id \"" + tab + "\" on " + source(), e);
        }
    }

    public String translationKey() {
        if (registryType == null) {
            throw new IllegalStateException("Registry type has not been resolved for " + source());
        }
        return registryType.translationKey(namespace, path);
    }

    public String source() {
        return className + (field ? "#" + memberName : "");
    }

    public String idString() {
        return namespace + ":" + path;
    }

    @Override
    public String toString() {
        return idString() + " (" + source() + ")";
    }

    public record TranslationData(String en, String zhCn, Map<String, String> others) {
        public TranslationData {
            others = Map.copyOf(others);
        }

        public static TranslationData from(Translation annotation, String path) {
            return from(annotation == null ? "" : annotation.en(),
                    annotation == null ? "" : annotation.zhCn(),
                    annotation == null ? new String[0] : annotation.value(),
                    path);
        }

        /**
         * Builds translation data from raw values. Used by both {@link Translation}
         * and arbitrary {@code @Lang} keys.
         */
        public static TranslationData from(String enText, String zhCnText, String[] other,
                                           String fallbackPath) {
            Map<String, String> values = new LinkedHashMap<>();
            if (other != null) {
                for (String raw : other) {
                    if (raw == null || raw.isBlank()) {
                        continue;
                    }
                    int equals = raw.indexOf('=');
                    int colon = raw.indexOf(':');
                    int split = equals >= 0 && (colon < 0 || equals < colon) ? equals : colon;
                    if (split <= 0 || split >= raw.length() - 1) {
                        throw new AnnoLibException("Invalid translation \"" + raw
                                + "\"; expected locale=text (for example ja_jp=ルビー)");
                    }
                    String locale = raw.substring(0, split).trim().toLowerCase(Locale.ROOT);
                    String text = raw.substring(split + 1).trim();
                    if (!NameUtils.isValidLocale(locale)) {
                        throw new AnnoLibException("Invalid locale \"" + locale + "\" in translation \"" + raw + "\"");
                    }
                    if (text.isEmpty()) {
                        throw new AnnoLibException("Empty translation text for locale \"" + locale + "\"");
                    }
                    values.put(locale, text);
                }
            }

            String en = enText == null ? "" : enText.trim();
            String zhCn = zhCnText == null ? "" : zhCnText.trim();
            if (en.isEmpty()) {
                en = values.getOrDefault("en_us", NameUtils.humanize(fallbackPath));
            }
            if (zhCn.isEmpty()) {
                zhCn = values.getOrDefault("zh_cn", "");
            }
            values.remove("en_us");
            values.remove("zh_cn");
            return new TranslationData(en, zhCn, values);
        }
    }

    public sealed interface RecipeData permits ShapedRecipeData, ShapelessRecipeData {
        ResourceLocation id();

        ResourceLocation result();

        int count();

        static List<RecipeData> from(ShapedRecipe shaped, ShapelessRecipe shapeless,
                                     String namespace, String path, String source) {
            List<RecipeData> result = new ArrayList<>();
            if (shaped != null) {
                result.add(shaped(shaped, namespace, path, source));
            }
            if (shapeless != null) {
                result.add(shapeless(shapeless, namespace, path, source));
            }
            return List.copyOf(result);
        }

        private static ShapedRecipeData shaped(ShapedRecipe recipe, String namespace,
                                               String path, String source) {
            String[] rows = recipe.pattern();
            if (rows.length < 1 || rows.length > 3) {
                throw new AnnoLibException("@ShapedRecipe pattern must have 1-3 rows on " + source);
            }
            int width = rows[0].length();
            if (width < 1 || width > 3) {
                throw new AnnoLibException("@ShapedRecipe rows must be 1-3 characters wide on " + source);
            }
            for (String row : rows) {
                if (row.length() != width) {
                    throw new AnnoLibException("@ShapedRecipe rows must have the same width on " + source);
                }
            }

            Map<Character, String> keys = new LinkedHashMap<>();
            for (String raw : recipe.key()) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                int equals = raw.indexOf('=');
                if (equals <= 0 || equals >= raw.length() - 1) {
                    throw new AnnoLibException("Invalid @ShapedRecipe key \"" + raw
                            + "\"; expected symbol=ingredient on " + source);
                }
                String symbol = raw.substring(0, equals);
                if (symbol.length() != 1 || symbol.charAt(0) == ' ') {
                    throw new AnnoLibException("Invalid @ShapedRecipe symbol \"" + symbol + "\" on " + source);
                }
                char key = symbol.charAt(0);
                String ingredient = normalizeIngredient(raw.substring(equals + 1), namespace, source);
                if (keys.putIfAbsent(key, ingredient) != null) {
                    throw new AnnoLibException("Duplicate @ShapedRecipe symbol \"" + key + "\" on " + source);
                }
            }

            boolean used = false;
            for (String row : rows) {
                for (int i = 0; i < row.length(); i++) {
                    char key = row.charAt(i);
                    if (key == ' ') {
                        continue;
                    }
                    if (!keys.containsKey(key)) {
                        throw new AnnoLibException("Pattern symbol \"" + key
                                + "\" is not defined in @ShapedRecipe on " + source);
                    }
                    used = true;
                }
            }
            if (!used) {
                throw new AnnoLibException("@ShapedRecipe pattern is empty on " + source);
            }

            ResourceLocation result = resolveResult(recipe.result(), namespace, path, source);
            ResourceLocation id = resolveId(recipe.id(), result, source);
            return new ShapedRecipeData(id, result, validateCount(recipe.count(), source),
                    List.of(rows), keys);
        }

        private static ShapelessRecipeData shapeless(ShapelessRecipe recipe, String namespace,
                                                     String path, String source) {
            String[] rawIngredients = recipe.ingredients();
            if (rawIngredients.length < 1 || rawIngredients.length > 9) {
                throw new AnnoLibException("@ShapelessRecipe must have 1-9 ingredients on " + source);
            }
            List<String> ingredients = new ArrayList<>(rawIngredients.length);
            for (String raw : rawIngredients) {
                ingredients.add(normalizeIngredient(raw, namespace, source));
            }

            ResourceLocation result = resolveResult(recipe.result(), namespace, path, source);
            ResourceLocation id = resolveId(recipe.id(), result, source);
            return new ShapelessRecipeData(id, result, validateCount(recipe.count(), source),
                    ingredients);
        }

        private static ResourceLocation resolveResult(String raw, String namespace,
                                                      String path, String source) {
            String value = raw == null ? "" : raw.trim();
            try {
                return value.isEmpty()
                        ? ResourceLocation.fromNamespaceAndPath(namespace, path)
                        : (value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath(namespace, value));
            } catch (Exception e) {
                throw new AnnoLibException("Invalid recipe result \"" + raw + "\" on " + source, e);
            }
        }

        private static ResourceLocation resolveId(String raw, ResourceLocation result, String source) {
            String value = raw == null ? "" : raw.trim();
            try {
                if (value.isEmpty()) {
                    return ResourceLocation.fromNamespaceAndPath(result.getNamespace(), result.getPath());
                }
                return value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath(result.getNamespace(), value);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid recipe id \"" + raw + "\" on " + source, e);
            }
        }

        private static String normalizeIngredient(String raw, String namespace, String source) {
            String value = raw == null ? "" : raw.trim();
            if (value.isEmpty()) {
                throw new AnnoLibException("Recipe ingredient must not be empty on " + source);
            }
            boolean tag = value.startsWith("#");
            String id = tag ? value.substring(1) : value;
            try {
                ResourceLocation location = id.contains(":")
                        ? ResourceLocation.parse(id)
                        : ResourceLocation.fromNamespaceAndPath(namespace, id);
                return (tag ? "#" : "") + location;
            } catch (Exception e) {
                throw new AnnoLibException("Invalid recipe ingredient \"" + raw + "\" on " + source, e);
            }
        }

        private static int validateCount(int count, String source) {
            if (count < 1 || count > 99) {
                throw new AnnoLibException("Recipe result count must be 1-99 on " + source);
            }
            return count;
        }
    }

    public record ShapedRecipeData(
            ResourceLocation id,
            ResourceLocation result,
            int count,
            List<String> pattern,
            Map<Character, String> key
    ) implements RecipeData {
        public ShapedRecipeData {
            pattern = List.copyOf(pattern);
            key = Map.copyOf(key);
        }
    }

    public record ShapelessRecipeData(
            ResourceLocation id,
            ResourceLocation result,
            int count,
            List<String> ingredients
    ) implements RecipeData {
        public ShapelessRecipeData {
            ingredients = List.copyOf(ingredients);
        }
    }

    public record FuelData(int burnTime) {
        public static FuelData from(Fuel annotation, String source) {
            if (annotation == null) {
                return null;
            }
            if (annotation.burnTime() < 1) {
                throw new AnnoLibException("@Fuel burnTime must be positive on " + source);
            }
            return new FuelData(annotation.burnTime());
        }
    }

    public record CompostableData(float chance, boolean villager) {
        public static CompostableData from(Compostable annotation, String source) {
            if (annotation == null) {
                return null;
            }
            if (annotation.chance() < 0.0F || annotation.chance() > 1.0F) {
                throw new AnnoLibException("@Compostable chance must be between 0 and 1 on " + source);
            }
            return new CompostableData(annotation.chance(), annotation.villager());
        }
    }

    public record FlammableData(int encouragement, int flammability) {
        public static FlammableData from(Flammable annotation, String source) {
            if (annotation == null) {
                return null;
            }
            if (annotation.encouragement() < 0 || annotation.encouragement() > 300) {
                throw new AnnoLibException("@Flammable encouragement must be between 0 and 300 on " + source);
            }
            if (annotation.flammability() < 0 || annotation.flammability() > 300) {
                throw new AnnoLibException("@Flammable flammability must be between 0 and 300 on " + source);
            }
            return new FlammableData(annotation.encouragement(), annotation.flammability());
        }
    }

    public record SpawnEggData(ResourceLocation id, int background, int highlight, String tab) {
        public static SpawnEggData from(SpawnEgg annotation, String namespace, String entityPath, String source) {
            if (annotation == null) {
                return null;
            }
            String raw = annotation.value().trim();
            try {
                ResourceLocation id = raw.isEmpty()
                        ? ResourceLocation.fromNamespaceAndPath(namespace, entityPath + "_spawn_egg")
                        : (raw.contains(":")
                        ? ResourceLocation.parse(raw)
                        : ResourceLocation.fromNamespaceAndPath(namespace, raw));
                return new SpawnEggData(id, annotation.background(), annotation.highlight(),
                        annotation.tab().trim());
            } catch (Exception e) {
                throw new AnnoLibException("Invalid spawn egg id \"" + raw + "\" on " + source, e);
            }
        }

        public ResourceLocation tabId(String fallbackNamespace) {
            if (tab.isBlank()) {
                return null;
            }
            try {
                return tab.contains(":")
                        ? ResourceLocation.parse(tab)
                        : ResourceLocation.fromNamespaceAndPath(fallbackNamespace, tab);
            } catch (Exception e) {
                throw new AnnoLibException("Invalid spawn egg tab \"" + tab + "\"", e);
            }
        }
    }

    public record TagData(TagType type, String id) {
        public static List<TagData> from(Tag annotation, String source) {
            if (annotation == null) {
                return List.of();
            }
            TagType[] types = annotation.type();
            if (types.length == 0) {
                types = new TagType[]{TagType.ITEM};
            }
            List<TagData> result = new ArrayList<>();
            for (String raw : annotation.value()) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                String id = raw.trim();
                try {
                    if (id.contains(":")) {
                        ResourceLocation.parse(id);
                    } else {
                        ResourceLocation.fromNamespaceAndPath("test", id);
                    }
                } catch (Exception e) {
                    throw new AnnoLibException("Invalid tag id \"" + raw + "\" on " + source, e);
                }
                for (TagType type : types) {
                    if (type != null) {
                        result.add(new TagData(type, id));
                    }
                }
            }
            return List.copyOf(result);
        }
    }

    public record TextureData(String source, ResourceLocation target) {
    }

    public record AnimatedTextureData(
            List<String> frames,
            String strip,
            ResourceLocation target,
            int frametime,
            boolean interpolate
    ) {
        public AnimatedTextureData {
            frames = List.copyOf(frames);
        }

        /** True when the provider writes a PNG, not only a .mcmeta file. */
        public boolean generatesTexture() {
            return !frames.isEmpty() || !strip.isEmpty();
        }
    }

    public record ModelData(boolean generate, boolean handheld, ModelType type, String texture) {
        public static ModelData from(Model annotation) {
            if (annotation == null) {
                return new ModelData(true, false, ModelType.CUBE_ALL, "");
            }
            return new ModelData(annotation.generate(), annotation.handheld(), annotation.type(),
                    annotation.texture().trim());
        }
    }
}
