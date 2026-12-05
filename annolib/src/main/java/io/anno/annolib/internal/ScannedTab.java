package io.anno.annolib.internal;

import net.minecraft.resources.ResourceLocation;

/**
 * Metadata for a {@link io.anno.annolib.api.CreativeTab} definition.
 */
public final class ScannedTab {
    private final String ownerModId;
    private final ResourceLocation id;
    private final String icon;
    private final EntryDeclaration.TranslationData translation;
    private final String source;

    public ScannedTab(String ownerModId, ResourceLocation id, String icon,
                      EntryDeclaration.TranslationData translation, String source) {
        this.ownerModId = ownerModId;
        this.id = id;
        this.icon = icon == null ? "" : icon;
        this.translation = translation;
        this.source = source;
    }

    public String ownerModId() {
        return ownerModId;
    }

    public ResourceLocation id() {
        return id;
    }

    public String icon() {
        return icon;
    }

    public EntryDeclaration.TranslationData translation() {
        return translation;
    }

    public String source() {
        return source;
    }

    public String translationKey() {
        return "itemGroup." + id.getNamespace() + "." + id.getPath();
    }

    /** Parses the icon id, defaulting to the tab namespace when it has no colon. */
    public ResourceLocation iconId() {
        if (icon.isBlank()) {
            return null;
        }
        try {
            return icon.contains(":") ? ResourceLocation.parse(icon) : ResourceLocation.fromNamespaceAndPath(id.getNamespace(), icon);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid creative tab icon \"" + icon + "\" on " + source, e);
        }
    }

    @Override
    public String toString() {
        return id + " (" + source + ")";
    }
}
