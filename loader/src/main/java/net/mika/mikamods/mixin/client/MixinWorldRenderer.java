package net.mika.mikamods.mixin.client;

import net.mika.mikamods.event.EventBus;
import net.mika.mikamods.event.events.WorldRenderEvent;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class MixinWorldRenderer {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(MatrixStack stack, float tickDelta, long l, boolean bl, Camera arg2, GameRenderer arg3, LightmapTextureManager arg4, Matrix4f arg5, CallbackInfo ci) {
        WorldRenderEvent e = new WorldRenderEvent();
        e.stack = stack;
        e.tickDelta = tickDelta;
        EventBus.post(e);
    }
}
