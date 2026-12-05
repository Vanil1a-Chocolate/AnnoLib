package io.anno.annolib.datagen;

import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Shared model/texture path helpers for AnnoLib's model providers.
 */
final class ModelSupport {
    private ModelSupport() {
    }

    static ResourceLocation resolveTexture(ScannedEntry entry, String folder) {
        String raw = entry.model().texture();
        if (raw == null || raw.isBlank()) {
            if (entry.texture() != null) {
                return entry.texture().target();
            }
            if (entry.animatedTexture() != null) {
                return entry.animatedTexture().target();
            }
            return ResourceLocation.fromNamespaceAndPath(entry.namespace(), folder + "/" + entry.path());
        }
        if (raw.startsWith("textures/")) {
            raw = raw.substring("textures/".length());
        }
        if (raw.endsWith(".png")) {
            raw = raw.substring(0, raw.length() - ".png".length());
        }
        try {
            ResourceLocation location = raw.contains(":")
                    ? ResourceLocation.parse(raw)
                    : ResourceLocation.fromNamespaceAndPath(entry.namespace(), raw);
            if (!location.getPath().contains("/")) {
                location = ResourceLocation.fromNamespaceAndPath(location.getNamespace(),
                        folder + "/" + location.getPath());
            }
            return location;
        } catch (Exception e) {
            throw new AnnoLibException("Invalid texture \"" + raw + "\" on " + entry.source(), e);
        }
    }

    static boolean textureWillBeGenerated(ScannedEntry entry) {
        if (entry.texture() != null) {
            return true;
        }
        return entry.animatedTexture() != null && entry.animatedTexture().generatesTexture();
    }

    static boolean textureExists(ExistingFileHelper existing, ResourceLocation texture) {
        return existing.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    static ResourceLocation modelPath(ResourceLocation id, String folder) {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), folder + "/" + id.getPath());
    }
}
