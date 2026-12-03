package io.anno.testmod;

import io.anno.annolib.api.Config;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TestConfig {
    public static final ModConfigSpec.BooleanValue RUBY_ENABLED;
    public static final ModConfigSpec.DoubleValue RUBY_DAMAGE_BONUS;

    @Config(type = ModConfig.Type.COMMON)
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Test mod settings").push("ruby");
        RUBY_ENABLED = builder.comment("Enable ruby features").define("enabled", true);
        RUBY_DAMAGE_BONUS = builder.comment("Ruby sword damage bonus")
                .defineInRange("damage_bonus", 2.0D, 0.0D, 100.0D);
        builder.pop();
        SPEC = builder.build();
    }

    private TestConfig() {
    }
}
