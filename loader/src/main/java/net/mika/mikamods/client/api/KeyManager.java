package net.mika.mikamods.client.api;

import net.mika.mikamods.util.LoggerUtil;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public class KeyManager {

    private static final List<CustomKey> KEYS = new ArrayList<>();

    public static void register(CustomKey key) {
        KEYS.add(key);
    }

    public static void register(int key, Runnable action) {
        register(new CustomKey(key, action));
    }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc == null) return;

        if (mc.getWindow() == null)
            return;

        long window = mc.getWindow().getHandle();

        for (CustomKey key : KEYS) {
            key.tick(window);
        }
    }
}