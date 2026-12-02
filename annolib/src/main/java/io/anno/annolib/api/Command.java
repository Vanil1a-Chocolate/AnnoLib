package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a Brigadier command rooted at {@link #value()}.
 *
 * <p>The annotated class must implement {@link AnnoCommand} and have a no-arg
 * constructor. AnnoLib creates the root literal and registers the result when
 * the server starts.</p>
 *
 * <pre>{@code
 * @Command("ruby")
 * public final class RubyCommand implements AnnoCommand {
 *     @Override
 *     public void build(LiteralArgumentBuilder<CommandSourceStack> root, CommandBuildContext context) {
 *         root.executes(ctx -> 1);
 *     }
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Command {
    /**
     * Root command name, without a leading slash.
     */
    String value();

    /**
     * Required permission level, or {@code -1} to accept every source.
     */
    int permission() default -1;
}
