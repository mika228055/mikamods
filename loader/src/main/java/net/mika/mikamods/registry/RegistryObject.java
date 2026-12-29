package net.mika.mikamods.registry;

import net.minecraft.util.Identifier;

import java.util.function.Supplier;

/** Handle to a deferred entry. get() works only after registration has run. */
public final class RegistryObject<T> implements Supplier<T> {
    private final Identifier id;
    private T value;

    RegistryObject(Identifier id) {
        this.id = id;
    }

    void set(T value) {
        this.value = value;
    }

    public Identifier getId() {
        return id;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException("Not registered yet: " + id);
        }
        return value;
    }
}
