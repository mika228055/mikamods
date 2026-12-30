package net.mika.mikamods.mixin;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.login.LoginQueryResponseC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LoginQueryResponseC2SPacket.class)
public interface LoginQueryResponseAccessor {
    @Accessor("queryId") int mikamods$getQueryId();
    @Accessor("response") PacketByteBuf mikamods$getResponse();
}
