package io.anno.testmod;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.anno.annolib.api.AnnoCommand;
import io.anno.annolib.api.Command;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@Command("ruby")
public final class RubyCommand implements AnnoCommand {
    @Override
    public void build(LiteralArgumentBuilder<CommandSourceStack> root, CommandBuildContext context) {
        root.executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.literal("Ruby command works!"), false);
            return 1;
        }).then(Commands.literal("hello").executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.literal("Hello from Ruby!"), false);
            return 1;
        }));
    }
}
