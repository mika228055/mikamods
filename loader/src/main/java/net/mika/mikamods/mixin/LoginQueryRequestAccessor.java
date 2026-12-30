package net.mika.mikamods.mixin;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.login.LoginQueryRequestS2CPacket;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LoginQueryRequestS2CPacket.class)
public interface LoginQueryRequestAccessor {
    @Accessor("queryId") int mikamods$getQueryId();
    @Accessor("queryId") void mikamods$setQueryId(int id);
    @Accessor("channel") Identifier mikamods$getChannel();
    @Accessor("channel") void mikamods$setChannel(Identifier channel);
    @Accessor("payload") void mikamods$setPayload(PacketByteBuf payload);
}
