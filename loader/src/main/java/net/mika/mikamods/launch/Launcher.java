package net.mika.mikamods.launch;

import net.mika.mikamods.access.AccessWidenerHolder;
import net.mika.mikamods.access.AccessWidenerReader;
import net.mika.mikamods.api.Side;
import net.mika.mikamods.api.Util;
import net.mika.mikamods.loader.ModLoader;
import net.mika.mikamods.util.Constants;
import net.mika.mikamods.util.LoggerUtil;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Sets up the class loader, Mixin and mods, then starts the game. */
public final class Launcher {
    public static void launch(String sideName, URL[] gameJars, String[] args) throws Exception {
        Side side = Side.valueOf(sideName);
        LoggerUtil.info("Launching MikaMods v" + Constants.MODLOADER_VERSION + " " + side);

        List<String> gameArgs = gameArgs(side, args);
        Path gameDir = Paths.get(side == Side.CLIENT ? gameArgs.get(gameArgs.indexOf("--gameDir") + 1) : ".")
                .toAbsolutePath();

        MikaClassLoader loader = new MikaClassLoader(gameJars, Launcher.class.getClassLoader());
        Thread.currentThread().setContextClassLoader(loader);

        try (InputStream in = loader.getResourceAsStream("mikamods.accesswidener")) {
            if (in == null) throw new FileNotFoundException("mikamods.accesswidener");
            AccessWidenerHolder.INSTANCE = AccessWidenerReader.read(in);
        }
        // The transformer inside the loader reads INSTANCE, so create the rules before using it
        loader.initTransformers();

        MikaMixinService.configure(loader);
        MixinBootstrap.init();
        MixinEnvironment environment = MixinEnvironment.getDefaultEnvironment();
        environment.setSide(side == Side.CLIENT ? MixinEnvironment.Side.CLIENT : MixinEnvironment.Side.SERVER);
        environment.setObfuscationContext("named");
        Mixins.addConfiguration("mixins.mikamods.json");

        Util.updateDirs(gameDir);
        ModLoader.init(loader, gameDir.resolve("mods"), side);
        ModLoader.loadMods();

        // All mixin configs are registered: move Mixin to its last phase and start transforming
        gotoPhase(MixinEnvironment.Phase.INIT);
        gotoPhase(MixinEnvironment.Phase.DEFAULT);
        loader.setMixinTransformer(MikaMixinService.createTransformer());

        String mainClass = side == Side.CLIENT ? "net.minecraft.client.main.Main" : "net.minecraft.server.Main";
        try {
            loader.loadClass(mainClass)
                    .getMethod("main", String[].class)
                    .invoke(null, (Object) gameArgs.toArray(new String[0]));
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Error) throw (Error) e.getCause();
            throw (Exception) e.getCause();
        }
    }

    private static List<String> gameArgs(Side side, String[] args) {
        List<String> result = new ArrayList<>(Arrays.asList(args));

        // Old launcher profiles still pass LaunchWrapper's --tweakClass
        int tweak;
        while ((tweak = result.indexOf("--tweakClass")) != -1) {
            result.subList(tweak, Math.min(tweak + 2, result.size())).clear();
        }

        if (side == Side.CLIENT) {
            addIfMissing(result, "--version", "MikaMods");
            addIfMissing(result, "--gameDir", ".");
            addIfMissing(result, "--accessToken", "MikaMods");
        }
        return result;
    }

    private static void addIfMissing(List<String> args, String key, String value) {
        if (!args.contains(key)) {
            args.add(key);
            args.add(value);
        }
    }

    // Mixin only exposes this to launchers through reflection
    private static void gotoPhase(MixinEnvironment.Phase phase) throws Exception {
        Method method = MixinEnvironment.class.getDeclaredMethod("gotoPhase", MixinEnvironment.Phase.class);
        method.setAccessible(true);
        method.invoke(null, phase);
    }
}
