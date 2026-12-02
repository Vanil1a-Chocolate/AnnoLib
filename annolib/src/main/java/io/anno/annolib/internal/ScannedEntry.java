package io.anno.annolib.internal;

import io.anno.annolib.api.Model;
import io.anno.annolib.api.RegistryType;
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
    private final ModelData model;
    private final TranslationData translation;
    private final List<TagData> tags;

    private RegistryType registryType;
    private Object value;
    private Item blockItemValue;

    public ScannedEntry(String ownerModId, boolean field, Class<?> annotatedClass, String className,
                        String memberName, String path, String namespace, Class<?> declaredType,
                        String explicitRegistry, Class<?> explicitType, String tab, boolean blockItem,
                        ModelData model, TranslationData translation, List<TagData> tags) {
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
        this.model = model;
        this.translation = translation;
        this.tags = List.copyOf(tags);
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

    public boolean blockItem() {
        return blockItem;
    }

    public ModelData model() {
        return model;
    }

    public TranslationData translation() {
        return translation;
    }

    public List<TagData> tags() {
        return tags;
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
            Map<String, String> values = new LinkedHashMap<>();
            if (annotation != null) {
                for (String raw : annotation.value()) {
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

            String en = annotation == null ? "" : annotation.en().trim();
            String zhCn = annotation == null ? "" : annotation.zhCn().trim();
            if (en.isEmpty()) {
                en = values.getOrDefault("en_us", NameUtils.humanize(path));
            }
            if (zhCn.isEmpty()) {
                zhCn = values.getOrDefault("zh_cn", "");
            }
            values.remove("en_us");
            values.remove("zh_cn");
            return new TranslationData(en, zhCn, values);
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

    public record ModelData(boolean generate, boolean handheld, String texture) {
        public static ModelData from(Model annotation) {
            if (annotation == null) {
                return new ModelData(true, false, "");
            }
            return new ModelData(annotation.generate(), annotation.handheld(), annotation.texture().trim());
        }
    }
}
