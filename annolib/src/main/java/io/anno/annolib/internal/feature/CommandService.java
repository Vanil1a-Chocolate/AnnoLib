package io.anno.annolib.internal.feature;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.anno.annolib.api.AnnoCommand;
import io.anno.annolib.api.Command;
import io.anno.annolib.internal.AnnoLibException;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Set;

/**
 * Registers annotation-driven Brigadier commands.
 */
public final class CommandService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");

    private CommandService() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        Set<String> names = new HashSet<>();
        for (AnnotationHit hit : AnnotationScan.index().find(Command.class, ElementType.TYPE)) {
            Command annotation = hit.readAnnotation(Command.class);
            if (annotation == null) {
                continue;
            }
            String name = annotation.value().trim();
            if (name.isEmpty() || name.indexOf('/') >= 0
                    || name.chars().anyMatch(Character::isWhitespace)) {
                throw new AnnoLibException("Invalid @Command name \"" + annotation.value()
                        + "\" on " + hit.source());
            }
            if (!names.add(name)) {
                throw new AnnoLibException("Duplicate @Command name \"" + name + "\" on " + hit.source());
            }

            Class<?> type = hit.loadClass();
            if (!AnnoCommand.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@Command class " + hit.source()
                        + " must implement " + AnnoCommand.class.getName());
            }

            AnnoCommand command;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                command = (AnnoCommand) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@Command class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @Command class " + hit.source(), e);
            }

            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(name);
            if (annotation.permission() >= 0) {
                root.requires(source -> source.hasPermission(annotation.permission()));
            }
            command.build(root, event.getBuildContext());
            event.getDispatcher().register(root);
            LOGGER.debug("[AnnoLib] Registered command /{} from {}", name, hit.source());
        }
    }
}
