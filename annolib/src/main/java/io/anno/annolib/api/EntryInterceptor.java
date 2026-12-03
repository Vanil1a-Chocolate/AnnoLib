package io.anno.annolib.api;

/**
 * Registration hooks for an AnnoLib-managed entry.
 *
 * <p>{@link #beforeRegister(EntryContext)} runs after the field/class value is
 * resolved (or created by a {@link Register#factory()}) but before it is
 * registered. It can mutate the value in place, but it cannot replace it.</p>
 *
 * <p>{@link #afterRegister(EntryContext)} is read-only: the value is already
 * registered and cannot be replaced.</p>
 *
 * <p>If you need a wrapper object, use {@link Register#factory()} so only the
 * final object is constructed. Creating an extra {@code Item}/{@code Block} and
 * discarding it leaves an unregistered intrusive holder and fails startup.</p>
 */
public interface EntryInterceptor {
    /**
     * Called before the entry is registered. Mutate the current value in place.
     */
    default void beforeRegister(EntryContext context) {
    }

    /**
     * Called after the entry has been registered. The context value is the
     * final registered object.
     */
    default void afterRegister(EntryContext context) {
    }
}
