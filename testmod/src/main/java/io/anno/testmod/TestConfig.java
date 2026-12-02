package io.anno.testmod;

import io.anno.annolib.api.Config;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TestConfig {
    @Config(type = ModConfig.Type.COMMON)
    public static final ModConfigSpec SPEC = buildSpec();

    private TestConfig() {
    }

    private static ModConfigSpec buildSpec() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Test mod settings").push("ruby");
        builder.comment("Enable ruby features").define("enabled", true);
        builder.comment("Ruby sword damage bonus").defineInRange("damage_bonus", 2.0D, 0.0D, 100.0D);
        builder.pop();
        return builder.build();
    }
}
