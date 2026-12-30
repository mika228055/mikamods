package net.mika.mikamods.mixin;

import net.mika.mikamods.loader.ModLoader;
import net.mika.mikamods.registry.RegistryManager;
import net.minecraft.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Bootstrap.class)
public class MixinRegistryBootstrap {
    @Inject(method = "initialize", at = @At("HEAD"), require = 1)
    private static void mikamods$initMods(CallbackInfo ci) {
        ModLoader.initMods();
    }

    @Inject(method = "initialize",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Bootstrap;setOutputStreams()V"),
            require = 1)
    private static void mikamods$register(CallbackInfo ci) {
        RegistryManager.fire();
    }
}
