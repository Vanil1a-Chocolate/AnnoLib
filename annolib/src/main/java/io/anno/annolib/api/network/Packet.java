package io.anno.annolib.api.network;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a record as an AnnoLib network packet.
 *
 * <p>AnnoLib creates the payload channel and codec automatically. The record
 * should only contain side-neutral fields. Handler code belongs in a class
 * annotated with {@link PacketHandler} so client-only classes are not loaded
 * on a dedicated server.</p>
 *
 * <pre>{@code
 * @Packet(value = "sync_config", direction = PacketDirection.PLAY_TO_CLIENT)
 * public record SyncConfigPacket(String key, String value) {
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Packet {
    /**
     * Packet path inside the owning mod's namespace, for example {@code "sync_config"}.
     */
    String value();

    /**
     * Direction of this packet.
     */
    PacketDirection direction();

    /**
     * Optional static {@code StreamCodec} field name. Empty means AnnoLib first
     * looks for a field named {@code CODEC}, then generates a codec from the
     * record components.
     */
    String codec() default "";
}
