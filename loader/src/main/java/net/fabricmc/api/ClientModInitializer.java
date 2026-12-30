package net.fabricmc.api;

import net.mika.mikamods.api.ModInitializer;

public interface ClientModInitializer extends ModInitializer {
    void onInitializeClient();

    @Override
    default void onInitialize() {
        onInitializeClient();
    }
}
