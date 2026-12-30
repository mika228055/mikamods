package net.mika.mikamods.launch;

import org.spongepowered.asm.service.IGlobalPropertyService;
import org.spongepowered.asm.service.IPropertyKey;

import java.util.HashMap;
import java.util.Map;

/** Mixin's shared key/value store (LaunchWrapper's "blackboard"). */
public final class MikaPropertyService implements IGlobalPropertyService {
    private final Map<String, Object> values = new HashMap<>();

    private static final class Key implements IPropertyKey {
        private final String name;

        Key(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Override
    public IPropertyKey resolveKey(String name) {
        return new Key(name);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getProperty(IPropertyKey key) {
        return (T) values.get(key.toString());
    }

    @Override
    public void setProperty(IPropertyKey key, Object value) {
        values.put(key.toString(), value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getProperty(IPropertyKey key, T defaultValue) {
        Object value = values.get(key.toString());
        return value != null ? (T) value : defaultValue;
    }

    @Override
    public String getPropertyString(IPropertyKey key, String defaultValue) {
        Object value = values.get(key.toString());
        return value != null ? value.toString() : defaultValue;
    }
}
