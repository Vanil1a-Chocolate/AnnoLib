package io.anno.testmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class TestKeyMappings {
    private TestKeyMappings() {
    }

    @io.anno.annolib.api.KeyMapping
    public static final KeyMapping RUBY_KEY = new KeyMapping(
            "key.testmod.ruby",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.testmod");
}
