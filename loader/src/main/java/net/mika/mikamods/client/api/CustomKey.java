package net.mika.mikamods.client.api;

import net.mika.mikamods.util.LoggerUtil;

public class CustomKey {

    private final int key;
    private final Runnable action;

    private boolean wasDown;

    public CustomKey(int key, Runnable action) {
        this.key = key;
        this.action = action;
    }

    public int getKey() {
        return key;
    }

    public void tick(long window) {
        boolean down = org.lwjgl.glfw.GLFW.glfwGetKey(window, key)
                == org.lwjgl.glfw.GLFW.GLFW_PRESS;

        if (down && !wasDown) {
            action.run();
        }

        wasDown = down;
    }
}