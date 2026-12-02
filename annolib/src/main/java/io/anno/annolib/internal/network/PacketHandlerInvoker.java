package io.anno.annolib.internal.network;

import io.anno.annolib.internal.AnnoLibException;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads and invokes packet handlers lazily, so client-only handler classes are
 * never loaded on a dedicated server.
 */
final class PacketHandlerInvoker {
    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();

    private PacketHandlerInvoker() {
    }

    static void handle(PacketDefinition definition, Object payload, IPayloadContext context) {
        Method method = METHODS.computeIfAbsent(key(definition), ignored -> find(definition));
        try {
            method.invoke(null, payload, context);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new AnnoLibException("Packet handler " + definition.handlerClassName()
                    + "#" + definition.handlerMethodName() + " failed for " + definition.id(), cause);
        } catch (ReflectiveOperationException e) {
            throw new AnnoLibException("Cannot invoke packet handler " + definition.handlerClassName()
                    + "#" + definition.handlerMethodName(), e);
        }
    }

    private static Method find(PacketDefinition definition) {
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            if (loader == null) {
                loader = PacketHandlerInvoker.class.getClassLoader();
            }
            Class<?> handlerClass = Class.forName(definition.handlerClassName(), false, loader);
            Method method = handlerClass.getDeclaredMethod(
                    definition.handlerMethodName(),
                    definition.payloadClass(),
                    IPayloadContext.class
            );
            if (!Modifier.isStatic(method.getModifiers())) {
                throw new AnnoLibException("Packet handler method " + definition.handlerClassName()
                        + "#" + definition.handlerMethodName() + " must be static");
            }
            if (!method.trySetAccessible()) {
                throw new AnnoLibException("Cannot access packet handler " + definition.handlerClassName()
                        + "#" + definition.handlerMethodName());
            }
            return method;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            throw new AnnoLibException("Cannot find packet handler " + definition.handlerClassName()
                    + "#" + definition.handlerMethodName() + "(" + definition.payloadClass().getName()
                    + ", IPayloadContext)", e);
        }
    }

    private static String key(PacketDefinition definition) {
        return definition.handlerClassName() + "#" + definition.handlerMethodName()
                + "(" + definition.payloadClass().getName() + ")";
    }
}
