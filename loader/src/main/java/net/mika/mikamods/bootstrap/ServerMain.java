package net.mika.mikamods.bootstrap;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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

        List<URL> jars = new ArrayList<>();
        jars.add(remapped.toUri().toURL());
        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            jars.add(new File(entry).toURI().toURL());
        }
        URL[] urls = jars.toArray(new URL[0]);

        // The server jar bundles Guava, Gson and others that Mixin and the loader need,
        // so run the launcher in a class loader that can see them
        URLClassLoader libraries = new URLClassLoader(urls, ClassLoader.getSystemClassLoader().getParent());
        Thread.currentThread().setContextClassLoader(libraries);
        Class.forName("net.mika.mikamods.launch.Launcher", true, libraries)
                .getMethod("launch", String.class, URL[].class, String[].class)
                .invoke(null, "SERVER", urls, args);
    }
}
