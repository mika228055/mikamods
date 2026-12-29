package net.mika.mikamods.registry;

import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String modId;
    private final List<Runnable> pending = new ArrayList<>();
    private boolean attached;

    private DeferredRegister(Registry<T> registry, String modId) {
        this.registry = registry;
        this.modId = modId;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modId) {
        return new DeferredRegister<>(registry, modId);
    }

    public <I extends T> RegistryObject<I> register(String name, Supplier<I> supplier) {
        if (RegistryManager.isFrozen()) {
            throw new IllegalStateException("Too late to register " + modId + ":" + name);
        }
        Identifier id = new Identifier(modId, name);
        RegistryObject<I> object = new RegistryObject<>(id);
        pending.add(() -> object.set(Registry.register(registry, id, supplier.get())));
        return object;
    }

    /** Call once from onInitialize(), like register(modEventBus) in Forge. */
    public void register() {
        if (attached) return;
        attached = true;
        RegistryManager.add(this);
    }

    Registry<T> registry() {
        return registry;
    }

    void apply() {
        pending.forEach(Runnable::run);
        pending.clear();
    }
}
