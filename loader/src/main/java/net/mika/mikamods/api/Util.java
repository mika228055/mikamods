package net.mika.mikamods.api;

import java.nio.file.Path;

public class Util {
    public static Path gameDir;
    public static Path configDir;

    public static void updateDirs(Path gd) {
        gameDir = gd;
        configDir = gd.resolve("config");
    }
}
