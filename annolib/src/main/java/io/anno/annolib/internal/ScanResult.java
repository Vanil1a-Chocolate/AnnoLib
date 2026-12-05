package io.anno.annolib.internal;

import java.util.List;

/**
 * Immutable snapshot of one annotation scan.
 */
public record ScanResult(
        List<ScannedEntry> entries,
        List<ScannedTab> tabs,
        List<ScannedLang> langs,
        List<ScannedRecipe> recipes
) {
    public ScanResult {
        entries = List.copyOf(entries);
        tabs = List.copyOf(tabs);
        langs = List.copyOf(langs);
        recipes = List.copyOf(recipes);
    }

    public static ScanResult empty() {
        return new ScanResult(List.of(), List.of(), List.of(), List.of());
    }
}
