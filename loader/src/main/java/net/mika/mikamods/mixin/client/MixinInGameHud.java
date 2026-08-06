package net.mika.mikamods.mixin.client;

import net.mika.mikamods.event.EventBus;
import net.mika.mikamods.event.events.InGameHudRenderEvent;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {
    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;F)V",
            at = @At("TAIL")
    )
    private void render(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        InGameHudRenderEvent event = new InGameHudRenderEvent();
        event.stack = matrices;
        event.tickDelta = tickDelta;
        EventBus.post(event);
    }
}
