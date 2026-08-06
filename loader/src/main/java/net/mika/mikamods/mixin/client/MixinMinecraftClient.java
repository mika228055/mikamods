package net.mika.mikamods.mixin.client;

import net.mika.mikamods.client.api.KeyManager;
import net.mika.mikamods.event.EventBus;
import net.mika.mikamods.event.events.ClientRunEvent;
import net.mika.mikamods.event.events.ClientTickEvent;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MixinMinecraftClient {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        KeyManager.tick();
        EventBus.post(new ClientTickEvent());
    }

    @Inject(method = "run", at = @At("HEAD"))
    private void onRun(CallbackInfo ci) {
        EventBus.post(new ClientRunEvent());
    }
}
