package net.mika.mikamods.mixin;

import net.mika.mikamods.network.Handshake;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.login.LoginQueryResponseC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginQueryRequestS2CPacket;
import net.minecraft.server.network.ServerLoginNetworkHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginNetworkHandler.class)
public abstract class MixinServerLoginNetworkHandler {
    @Shadow @Final public ClientConnection connection;
    @Shadow public abstract void disconnect(Text reason);

    @Unique private boolean mikamods$sent;
    @Unique private volatile boolean mikamods$verified;

    // Hold the player in the login phase until the answer arrives (vanilla times out after 30s)
    @Inject(method = "acceptPlayer", at = @At("HEAD"), cancellable = true, require = 1)
    private void mikamods$waitForHandshake(CallbackInfo ci) {
        if (mikamods$verified) return;
        ci.cancel();
        if (mikamods$sent) return;
        mikamods$sent = true;

        LoginQueryRequestS2CPacket packet = new LoginQueryRequestS2CPacket();
        LoginQueryRequestAccessor access = (LoginQueryRequestAccessor) packet;
        access.mikamods$setQueryId(Handshake.QUERY_ID);
        access.mikamods$setChannel(Handshake.CHANNEL);
        access.mikamods$setPayload(Handshake.write(Handshake.localMods()));
        connection.send(packet);
    }

    @Inject(method = "onQueryResponse", at = @At("HEAD"), cancellable = true, require = 1)
    private void mikamods$onResponse(LoginQueryResponseC2SPacket packet, CallbackInfo ci) {
        LoginQueryResponseAccessor access = (LoginQueryResponseAccessor) packet;
        if (!mikamods$sent || access.mikamods$getQueryId() != Handshake.QUERY_ID) return;
        ci.cancel();

        PacketByteBuf data = access.mikamods$getResponse();
        String error;
        if (data == null) { // vanilla and other loaders answer "not understood"
            error = "This server requires MikaMods";
        } else {
            try {
                error = Handshake.compare(Handshake.localMods(), Handshake.read(data));
            } catch (RuntimeException e) {
                error = "Invalid MikaMods handshake";
            }
        }

        if (error == null) {
            mikamods$verified = true;
        } else {
            disconnect(new LiteralText(error));
        }
    }
}
