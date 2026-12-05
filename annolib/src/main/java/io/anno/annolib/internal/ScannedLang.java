package io.anno.annolib.internal;

/**
 * One arbitrary translation key discovered through {@code @Lang}.
 */
public record ScannedLang(
        String ownerModId,
        String key,
        EntryDeclaration.TranslationData translation,
        String source
) {
}
