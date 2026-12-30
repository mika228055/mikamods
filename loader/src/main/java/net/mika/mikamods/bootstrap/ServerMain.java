package net.mika.mikamods.bootstrap;

import net.minecraft.launchwrapper.Launch;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Server entry point. Run from the folder that contains the vanilla 1.16.5 server.jar. */
public class ServerMain {
    public static void main(String[] args) throws Exception {
        Path serverJar = Paths.get(System.getProperty("mikamods.serverJar", "server.jar"));
        if (!Files.exists(serverJar)) {
            throw new IllegalStateException("Put the vanilla 1.16.5 server jar at " + serverJar.toAbsolutePath());
        }

        Path remapped = Paths.get("mikamods/1.16.5-server-named.jar");
        Files.createDirectories(remapped.getParent());
        Remapper.remapIfNeeded(serverJar, remapped, Collections.<Path>emptyList());

        // LaunchWrapper copies the system classloader's URLs, so add the jar before launching.
        // This cast works on Java 8 only, which LaunchWrapper needs anyway.
        Method addUrl = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
        addUrl.setAccessible(true);
        addUrl.invoke(ClassLoader.getSystemClassLoader(), remapped.toUri().toURL());

        List<String> launchArgs = new ArrayList<>(Arrays.asList(args));
        launchArgs.add("--tweakClass");
        launchArgs.add(ServerTweaker.class.getName());

        Launch.main(launchArgs.toArray(new String[0]));
    }
}
