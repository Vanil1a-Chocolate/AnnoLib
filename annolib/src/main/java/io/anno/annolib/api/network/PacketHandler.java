package io.anno.annolib.api.network;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares the handler class for an AnnoLib packet.
 *
 * <p>The handler class must contain a static method with this signature:</p>
 *
 * <pre>{@code
 * public static void handle(MyPacket packet, IPayloadContext context) {
 *     // ...
 * }
 * }</pre>
 *
 * <p>The handler class is loaded lazily on the side that receives the packet.
 * This means a client-bound handler may safely reference client-only classes;
 * it will not be loaded on a dedicated server.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PacketHandler {
    /**
     * Packet record class handled by this class.
     */
    Class<?> value();

    /**
     * Static method name. Defaults to {@code "handle"}.
     */
    String method() default "handle";
}
