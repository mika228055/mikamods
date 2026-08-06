package net.mika.mikamods.event;

import net.mika.mikamods.api.SubscribeEvent;
import net.mika.mikamods.util.LoggerUtil;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public class EventBus {
    private static final Map<Class<?>, List<RegisteredListener>> listeners = new HashMap<>();

    private static class RegisteredListener {
        final Object owner;
        final Method method;

        RegisteredListener(Object owner, Method method) { this.owner = owner; this.method = method; }
    }

    public static void register(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(SubscribeEvent.class)) continue;

            Class<?>[] parameters = method.getParameterTypes();

            if (parameters.length != 1) throw new IllegalArgumentException("Event handler must have 1 argument: " + method);

            Class<?> eventType = parameters[0];

            if (!Event.class.isAssignableFrom(eventType)) throw new IllegalArgumentException("Event handler argument must extend Event: " + method);

            method.setAccessible(true);

            listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(new RegisteredListener(object, method));
        }
    }

    public static void register(Class<?> clazz) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(SubscribeEvent.class)) continue;

            if (!Modifier.isStatic(method.getModifiers())) throw new IllegalArgumentException("Static event handler must be static: " + method);

            Class<?>[] parameters = method.getParameterTypes();

            if (parameters.length != 1) throw new IllegalArgumentException("Event handler must have 1 argument: " + method);

            Class<?> eventType = parameters[0];

            if (!Event.class.isAssignableFrom(eventType)) throw new IllegalArgumentException("Event handler argument must extend Event: " + method);

            method.setAccessible(true);

            listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(new RegisteredListener(null, method));
        }
    }

    public static void unregister(Object object) {
        for (List<RegisteredListener> list : listeners.values()) {
            list.removeIf(listener -> listener.owner == object);
        }
    }

    public static void post(Event event) {
        List<RegisteredListener> list = listeners.get(event.getClass());

        if (list == null) return;

        for (RegisteredListener listener : list) {
            try {
                listener.method.invoke(listener.owner, event);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
