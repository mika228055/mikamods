package net.mika.mikamods.mixin.client;

import net.mika.mikamods.mixin.LoginQueryRequestAccessor;
import net.mika.mikamods.network.Handshake;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.login.LoginQueryResponseC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginQueryRequestS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.text.LiteralText;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLoginNetworkHandler.class)
public class MixinClientLoginNetworkHandler {
    @Shadow @Final private ClientConnection connection;

    @Unique private boolean mikamods$serverHasLoader;

    @Inject(method = "onQueryRequest", at = @At("HEAD"), cancellable = true, require = 1)
    private void mikamods$answer(LoginQueryRequestS2CPacket packet, CallbackInfo ci) {
        LoginQueryRequestAccessor access = (LoginQueryRequestAccessor) packet;
        if (!Handshake.CHANNEL.equals(access.mikamods$getChannel())) return;
        ci.cancel();

        mikamods$serverHasLoader = true;
        connection.send(new LoginQueryResponseC2SPacket(access.mikamods$getQueryId(),
                Handshake.write(Handshake.localMods())));
    }

    // A server without the loader never asks. Refuse it if we have content mods.
    @Inject(method = "onLoginSuccess", at = @At("HEAD"), cancellable = true, require = 1)
    private void mikamods$checkServer(LoginSuccessS2CPacket packet, CallbackInfo ci) {
        boolean onlyLoader = Handshake.localMods().keySet().stream().allMatch("mikamods"::equals);
        if (!mikamods$serverHasLoader && !onlyLoader) {
            ci.cancel();
            connection.disconnect(new LiteralText("This server does not have MikaMods, but your mods need it"));
        }
    }
}
