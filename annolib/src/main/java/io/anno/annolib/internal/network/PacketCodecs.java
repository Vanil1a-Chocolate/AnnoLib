package io.anno.annolib.internal.network;

import io.anno.annolib.internal.AnnoLibException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Finds a user-provided codec or generates one for a record of supported field
 * types.
 */
@SuppressWarnings("unchecked")
final class PacketCodecs {
    private static final Map<Class<?>, StreamCodec<?, ?>> CODECS = new LinkedHashMap<>();

    static {
        register(boolean.class, ByteBufCodecs.BOOL);
        register(Boolean.class, ByteBufCodecs.BOOL);
        register(byte.class, ByteBufCodecs.BYTE);
        register(Byte.class, ByteBufCodecs.BYTE);
        register(short.class, ByteBufCodecs.SHORT);
        register(Short.class, ByteBufCodecs.SHORT);
        register(int.class, ByteBufCodecs.VAR_INT);
        register(Integer.class, ByteBufCodecs.VAR_INT);
        register(long.class, ByteBufCodecs.VAR_LONG);
        register(Long.class, ByteBufCodecs.VAR_LONG);
        register(float.class, ByteBufCodecs.FLOAT);
        register(Float.class, ByteBufCodecs.FLOAT);
        register(double.class, ByteBufCodecs.DOUBLE);
        register(Double.class, ByteBufCodecs.DOUBLE);
        register(String.class, ByteBufCodecs.STRING_UTF8);
        register(byte[].class, ByteBufCodecs.BYTE_ARRAY);
        register(UUID.class, UUIDUtil.STREAM_CODEC);
        register(ResourceLocation.class, ResourceLocation.STREAM_CODEC);
        register(BlockPos.class, BlockPos.STREAM_CODEC);
    }

    private PacketCodecs() {
    }

    static StreamCodec<RegistryFriendlyByteBuf, Object> findOrCreate(Class<?> payloadClass, String codecField) {
        if (codecField != null && !codecField.isBlank()) {
            return manual(payloadClass, codecField, true);
        }
        StreamCodec<RegistryFriendlyByteBuf, Object> manual = manual(payloadClass, "CODEC", false);
        return manual != null ? manual : auto(payloadClass);
    }

    private static void register(Class<?> type, StreamCodec<?, ?> codec) {
        CODECS.put(type, codec);
    }

    private static StreamCodec<RegistryFriendlyByteBuf, Object> auto(Class<?> payloadClass) {
        if (!payloadClass.isRecord()) {
            throw new AnnoLibException("@Packet class " + payloadClass.getName()
                    + " is not a record and has no CODEC field");
        }

        RecordComponent[] components = payloadClass.getRecordComponents();
        Class<?>[] parameterTypes = new Class<?>[components.length];
        StreamCodec<RegistryFriendlyByteBuf, Object>[] componentCodecs = new StreamCodec[components.length];

        for (int i = 0; i < components.length; i++) {
            parameterTypes[i] = components[i].getType();
            componentCodecs[i] = codecFor(components[i].getType(), payloadClass);
            components[i].getAccessor().trySetAccessible();
        }

        Constructor<?> constructor;
        try {
            constructor = payloadClass.getDeclaredConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new AnnoLibException("Cannot find canonical constructor of " + payloadClass.getName(), e);
        }
        if (!constructor.trySetAccessible()) {
            throw new AnnoLibException("Cannot access canonical constructor of " + payloadClass.getName());
        }

        return StreamCodec.of(
                (buffer, value) -> {
                    for (int i = 0; i < components.length; i++) {
                        try {
                            componentCodecs[i].encode(buffer, components[i].getAccessor().invoke(value));
                        } catch (ReflectiveOperationException e) {
                            throw new AnnoLibException("Failed to encode " + payloadClass.getName()
                                    + " component " + components[i].getName(), e);
                        }
                    }
                },
                buffer -> {
                    Object[] values = new Object[components.length];
                    for (int i = 0; i < components.length; i++) {
                        values[i] = componentCodecs[i].decode(buffer);
                    }
                    try {
                        return constructor.newInstance(values);
                    } catch (ReflectiveOperationException e) {
                        throw new AnnoLibException("Failed to create " + payloadClass.getName()
                                + " from packet data", e);
                    }
                }
        );
    }

    @SuppressWarnings("unchecked")
    private static StreamCodec<RegistryFriendlyByteBuf, Object> codecFor(Class<?> type, Class<?> owner) {
        Class<?> boxed = box(type);
        if (boxed.isEnum()) {
            return enumCodec(boxed);
        }
        if (boxed == ItemStack.class) {
            return (StreamCodec<RegistryFriendlyByteBuf, Object>) (StreamCodec<?, ?>)
                    ItemStack.OPTIONAL_STREAM_CODEC;
        }
        if (boxed == Component.class) {
            return (StreamCodec<RegistryFriendlyByteBuf, Object>) (StreamCodec<?, ?>)
                    ComponentSerialization.STREAM_CODEC;
        }
        if (boxed == CompoundTag.class) {
            return (StreamCodec<RegistryFriendlyByteBuf, Object>) (StreamCodec<?, ?>)
                    ByteBufCodecs.COMPOUND_TAG;
        }
        if (boxed == Tag.class) {
            return (StreamCodec<RegistryFriendlyByteBuf, Object>) (StreamCodec<?, ?>)
                    ByteBufCodecs.TAG;
        }
        StreamCodec<?, ?> codec = CODECS.get(boxed);
        if (codec == null) {
            throw new AnnoLibException("Unsupported field type " + type.getName() + " in @Packet "
                    + owner.getName() + ". Use a supported type or add a static CODEC field.");
        }
        return (StreamCodec<RegistryFriendlyByteBuf, Object>) codec;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static StreamCodec<RegistryFriendlyByteBuf, Object> enumCodec(Class<?> type) {
        Object[] constants = type.getEnumConstants();
        return StreamCodec.of(
                (buffer, value) -> buffer.writeVarInt(((Enum) value).ordinal()),
                buffer -> {
                    int ordinal = buffer.readVarInt();
                    if (ordinal < 0 || ordinal >= constants.length) {
                        throw new IllegalArgumentException("Invalid ordinal " + ordinal + " for " + type.getName());
                    }
                    return constants[ordinal];
                }
        );
    }

    @SuppressWarnings("unchecked")
    private static StreamCodec<RegistryFriendlyByteBuf, Object> manual(
            Class<?> payloadClass,
            String fieldName,
            boolean required
    ) {
        Field field;
        try {
            field = payloadClass.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            if (required) {
                throw new AnnoLibException("@Packet " + payloadClass.getName()
                        + " declares codec = \"" + fieldName + "\" but no such field exists", e);
            }
            return null;
        }

        if (!Modifier.isStatic(field.getModifiers())) {
            throw new AnnoLibException("Codec field " + payloadClass.getName() + "#" + fieldName
                    + " must be static");
        }
        if (!StreamCodec.class.isAssignableFrom(field.getType())) {
            throw new AnnoLibException("Codec field " + payloadClass.getName() + "#" + fieldName
                    + " must be a StreamCodec");
        }
        if (!field.trySetAccessible()) {
            throw new AnnoLibException("Cannot access codec field " + payloadClass.getName() + "#" + fieldName);
        }

        try {
            Object value = field.get(null);
            if (value instanceof StreamCodec<?, ?> codec) {
                return (StreamCodec<RegistryFriendlyByteBuf, Object>) codec;
            }
            throw new AnnoLibException("Codec field " + payloadClass.getName() + "#" + fieldName + " is null");
        } catch (IllegalAccessException e) {
            throw new AnnoLibException("Cannot read codec field " + payloadClass.getName() + "#" + fieldName, e);
        }
    }

    private static Class<?> box(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == byte.class) {
            return Byte.class;
        }
        if (type == short.class) {
            return Short.class;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == float.class) {
            return Float.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        if (type == char.class) {
            return Character.class;
        }
        return type;
    }
}
