package net.mika.mikamods.bootstrap;

import net.mika.mikamods.launch.Launcher;

import java.io.File;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("MikaMods remapper");

        Collection<Path> classPath = new ArrayList<>();

        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            File file = new File(entry);

            String name = file.getName();

            if (!file.exists()) continue;
            if (!name.endsWith(".jar")) continue;

            classPath.add(file.toPath());
        }

        Path remappedJar = Paths.get("mikamods/1.16.5-named.jar");
        Path gameJar = Remapper.findMinecraftJarFromClasspath();
        // Earlier versions overwrote the game jar and left the original as .old
        Path backUp = Paths.get(gameJar + ".old");
        Path originalJar = Files.exists(backUp) ? backUp : gameJar;

        Remapper.remapIfNeeded(originalJar, remappedJar, classPath);

        // The game loader sees the remapped jar instead of the obfuscated one
        List<URL> gameJars = new ArrayList<>();
        gameJars.add(remappedJar.toUri().toURL());
        for (Path path : classPath) {
            if (!Files.isSameFile(path, gameJar)) gameJars.add(path.toUri().toURL());
        }

        Launcher.launch("CLIENT", gameJars.toArray(new URL[0]), args);
    }
}
