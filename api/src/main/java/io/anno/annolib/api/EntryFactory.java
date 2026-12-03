package io.anno.annolib.api;

/**
 * Creates the final value for a {@link Register#factory()} entry.
 *
 * <p>The factory is instantiated with a no-arg constructor. It must return a
 * non-null object compatible with the entry's registry and declared field
 * type.</p>
 */
@FunctionalInterface
public interface EntryFactory {
    Object create(EntryFactoryContext context);
}
