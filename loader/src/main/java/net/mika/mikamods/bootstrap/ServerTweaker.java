package net.mika.mikamods.bootstrap;

import net.mika.mikamods.api.Side;
import net.mika.mikamods.util.Constants;
import net.mika.mikamods.util.LoggerUtil;
import net.minecraft.launchwrapper.Launch;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.io.File;
import java.util.HashMap;
import java.util.List;

public class ServerTweaker extends BootstrapTweaker {
    private String[] serverArgs = new String[0];

    @Override
    protected Side side() {
        return Side.SERVER;
    }

    @Override
    public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile) {
        LoggerUtil.info("Launching MikaMods v" + Constants.MODLOADER_VERSION + " server");
        Thread.currentThread().setContextClassLoader(Launch.classLoader);

        // The server's option parser rejects client flags, so pass through only what the user typed
        this.serverArgs = args.toArray(new String[0]);

        this.args = new HashMap<>();
        this.args.put("--gameDir", new File(".").getAbsolutePath());

        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.mikamods.json");

        MixinEnvironment.getDefaultEnvironment().setSide(MixinEnvironment.Side.SERVER);
        MixinEnvironment.getDefaultEnvironment().setObfuscationContext("named");
    }

    @Override
    public String getLaunchTarget() {
        return "net.minecraft.server.Main";
    }

    @Override
    public String[] getLaunchArguments() {
        return serverArgs;
    }
}
