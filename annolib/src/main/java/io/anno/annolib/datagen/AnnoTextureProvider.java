package io.anno.annolib.datagen;

import com.google.common.hash.Hashing;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.EntryDeclaration;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Writes static textures, composes animated strips, and generates .mcmeta files.
 */
final class AnnoTextureProvider implements DataProvider {
    private final String name;
    private final Path outputRoot;
    private final Path resourceRoot;
    private final List<ScannedEntry> entries;
    private final ExistingFileHelper existing;

    AnnoTextureProvider(PackOutput output, String modId, List<ScannedEntry> entries,
                        ExistingFileHelper existing) {
        this.name = "AnnoLib Textures: " + modId;
        this.outputRoot = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK);
        this.resourceRoot = findResourceRoot(output);
        this.entries = entries;
        this.existing = existing;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        try {
            for (ScannedEntry entry : entries) {
                if (entry.texture() != null) {
                    writeStatic(entry, cache);
                }
                if (entry.animatedTexture() != null) {
                    writeAnimated(entry, cache);
                }
            }
        } catch (IOException e) {
            throw new AnnoLibException("Failed to generate textures for " + name, e);
        }
        return CompletableFuture.completedFuture(null);
    }

    private void writeStatic(ScannedEntry entry, CachedOutput cache) throws IOException {
        EntryDeclaration.TextureData texture = entry.texture();
        Path source = sourcePath(texture.source(), entry);
        byte[] bytes = Files.readAllBytes(source);
        assertPng(bytes, source, entry);
        write(targetPath(texture.target()), bytes, cache);
        existing.trackGenerated(texture.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    private void writeAnimated(ScannedEntry entry, CachedOutput cache) throws IOException {
        EntryDeclaration.AnimatedTextureData animated = entry.animatedTexture();
        Path target = targetPath(animated.target());
        if (!animated.frames().isEmpty()) {
            List<BufferedImage> frames = new ArrayList<>();
            for (String frame : animated.frames()) {
                Path framePath = sourcePath(frame, entry);
                BufferedImage image = ImageIO.read(framePath.toFile());
                if (image == null) {
                    throw new AnnoLibException("Cannot read texture frame " + framePath
                            + " on " + entry.source());
                }
                frames.add(image);
            }

            int width = frames.getFirst().getWidth();
            int height = frames.getFirst().getHeight();
            if (width != height) {
                throw new AnnoLibException("Animated texture frames must be square on " + entry.source());
            }
            for (BufferedImage frame : frames) {
                if (frame.getWidth() != width || frame.getHeight() != height) {
                    throw new AnnoLibException("Animated texture frames must have the same size on "
                            + entry.source());
                }
            }

            BufferedImage strip = new BufferedImage(width, height * frames.size(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = strip.createGraphics();
            try {
                for (int i = 0; i < frames.size(); i++) {
                    graphics.drawImage(frames.get(i), 0, i * height, null);
                }
            } finally {
                graphics.dispose();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (!ImageIO.write(strip, "png", out)) {
                throw new AnnoLibException("Cannot encode animated texture for " + entry.source());
            }
            write(target, out.toByteArray(), cache);
            writeMcmeta(target, animated.frametime(), animated.interpolate(), frames.size(), cache);
            existing.trackGenerated(animated.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
        } else if (!animated.strip().isEmpty()) {
            Path source = sourcePath(animated.strip(), entry);
            byte[] bytes = Files.readAllBytes(source);
            assertPng(bytes, source, entry);
            write(target, bytes, cache);
            writeMcmeta(target, animated.frametime(), animated.interpolate(), -1, cache);
            existing.trackGenerated(animated.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
        } else {
            writeMcmeta(target, animated.frametime(), animated.interpolate(), -1, cache);
        }
    }

    private Path sourcePath(String raw, ScannedEntry entry) {
        String value = raw.replace('\\', '/');
        if (value.contains("..")) {
            throw new AnnoLibException("Texture source must not contain '..': \"" + raw
                    + "\" on " + entry.source());
        }
        Path direct = resourceRoot.resolve(value).normalize();
        if (Files.isRegularFile(direct)) {
            return direct;
        }
        Path parent = resourceRoot.getParent();
        Path animations = (parent == null ? resourceRoot : parent)
                .resolve("animations").resolve(value).normalize();
        if (Files.isRegularFile(animations)) {
            return animations;
        }
        throw new AnnoLibException("Texture source not found: " + raw + " (tried "
                + direct + " and " + animations + ") on " + entry.source());
    }

    private void writeMcmeta(Path target, int frametime, boolean interpolate,
                             int frameCount, CachedOutput cache) throws IOException {
        JsonObject animation = new JsonObject();
        animation.addProperty("frametime", frametime);
        if (interpolate) {
            animation.addProperty("interpolate", true);
        }
        if (frameCount > 0) {
            JsonArray frames = new JsonArray();
            for (int i = 0; i < frameCount; i++) {
                frames.add(i);
            }
            animation.add("frames", frames);
        }
        JsonObject root = new JsonObject();
        root.add("animation", animation);
        byte[] bytes = root.toString().getBytes(StandardCharsets.UTF_8);
        write(target.resolveSibling(target.getFileName() + ".mcmeta"), bytes, cache);
    }

    private void write(Path path, byte[] bytes, CachedOutput cache) throws IOException {
        cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static void assertPng(byte[] bytes, Path path, ScannedEntry entry) {
        if (bytes.length < 8
                || (bytes[0] & 0xFF) != 0x89
                || bytes[1] != 'P' || bytes[2] != 'N' || bytes[3] != 'G') {
            throw new AnnoLibException("Texture source is not a PNG: " + path + " on " + entry.source());
        }
    }

    private Path targetPath(ResourceLocation target) {
        return outputRoot.resolve(target.getNamespace())
                .resolve("textures")
                .resolve(target.getPath() + ".png");
    }

    private static Path findResourceRoot(PackOutput output) {
        Path generated = output.getOutputFolder();
        if (generated != null) {
            Path src = generated.getParent() == null ? null : generated.getParent().getParent();
            if (src != null) {
                Path candidate = src.resolve("main/resources");
                if (Files.isDirectory(candidate)) {
                    return candidate;
                }
            }
        }
        Path fallback = Path.of("src/main/resources");
        if (Files.isDirectory(fallback)) {
            return fallback;
        }
        return generated != null ? generated : fallback;
    }
}
