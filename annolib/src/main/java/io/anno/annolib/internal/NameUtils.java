package io.anno.annolib.internal;

import java.util.Locale;

public final class NameUtils {
    private NameUtils() {
    }

    /**
     * Converts Java identifiers to registry paths:
     * {@code RubySword -> ruby_sword}, {@code RUBY_SWORD -> ruby_sword},
     * {@code rubySword -> ruby_sword}, {@code XMLParser -> xml_parser}.
     */
    public static String toSnakeCase(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String value = input
                .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                .replaceAll("[^A-Za-z0-9]+", "_")
                .toLowerCase(Locale.ROOT)
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
        return value;
    }

    /** Turns {@code ruby_sword} into {@code Ruby Sword}. */
    public static String humanize(String id) {
        if (id == null || id.isEmpty()) {
            return "";
        }
        String[] parts = id.replaceAll("[._/\\-]+", " ").trim().split("\\s+");
        StringBuilder result = new StringBuilder(id.length());
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!result.isEmpty()) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                result.append(part.substring(1));
            }
        }
        return result.toString();
    }

    public static boolean isValidLocale(String locale) {
        return locale != null && locale.matches("[a-z]{2,3}(?:_[a-z]{2,4})?");
    }
}
