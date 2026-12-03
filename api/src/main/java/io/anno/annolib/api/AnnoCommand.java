package io.anno.annolib.api;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

/**
 * Command builder used by {@link Command} classes.
 */
@FunctionalInterface
public interface AnnoCommand {
    /**
     * Adds executors and children to the command root. AnnoLib registers the
     * root under the name from {@link Command#value()}.
     */
    void build(LiteralArgumentBuilder<CommandSourceStack> root, CommandBuildContext context);
}
