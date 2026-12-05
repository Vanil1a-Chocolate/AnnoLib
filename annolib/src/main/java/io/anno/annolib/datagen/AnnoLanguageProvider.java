package io.anno.annolib.datagen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.anno.annolib.AnnoLib;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

/**
 * Merges AnnoLib's translations with the owning mod's language provider output.
 */
final class AnnoLanguageProvider implements DataProvider {
    private final String name;
    private final Path path;
    private final Map<String, String> values;

    AnnoLanguageProvider(PackOutput output, String modid, String locale, Map<String, String> values) {
        this.name = "AnnoLib Languages: " + locale + " for mod: " + modid;
        this.path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                .resolve(modid).resolve("lang").resolve(locale + ".json");
        this.values = values;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Map<String, String> merged = new TreeMap<>();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                JsonObject existing = JsonParser.parseReader(reader).getAsJsonObject();
                existing.entrySet().forEach(entry -> {
                    if (entry.getValue().isJsonPrimitive()) {
                        merged.put(entry.getKey(), entry.getValue().getAsString());
                    }
                });
            } catch (Exception e) {
                AnnoLib.LOGGER.warn("[AnnoLib] Could not merge existing language file {}; it will be overwritten",
                        path, e);
            }
        }
        merged.putAll(values);

        JsonObject json = new JsonObject();
        merged.forEach(json::addProperty);
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public String getName() {
        return name;
    }
}
