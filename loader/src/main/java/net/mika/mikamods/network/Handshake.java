package net.mika.mikamods.network;

import io.netty.buffer.Unpooled;
import net.mika.mikamods.loader.ModContainer;
import net.mika.mikamods.loader.ModLoader;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.*;

/** Login-phase check that client and server have the loader and the same shared mods. */
public final class Handshake {
    public static final Identifier CHANNEL = new Identifier("mikamods", "handshake");
    public static final int QUERY_ID = 0x4D494B41;

    /** id -> version of every mod that must be on both sides. Includes the loader itself. */
    public static Map<String, String> localMods() {
        Map<String, String> result = new TreeMap<>();
        for (ModContainer mod : ModLoader.getMods()) {
            if (mod.id.equals("minecraft") || mod.id.equals("java")) continue;
            if (!"*".equals(mod.environment)) continue; // client-only or server-only
            result.put(mod.id, mod.version);
        }
        return result;
    }

    public static PacketByteBuf write(Map<String, String> mods) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(mods.size());
        mods.forEach((id, version) -> {
            buf.writeString(id);
            buf.writeString(version);
        });
        return buf;
    }

    public static Map<String, String> read(PacketByteBuf buf) {
        int size = buf.readVarInt();
        if (size < 0 || size > 1000) throw new IllegalArgumentException("Bad mod count: " + size);
        Map<String, String> mods = new TreeMap<>();
        for (int i = 0; i < size; i++) {
            mods.put(buf.readString(256), buf.readString(256));
        }
        return mods;
    }

    /** Returns null if the client matches, otherwise the kick message. */
    public static String compare(Map<String, String> server, Map<String, String> client) {
        StringBuilder problems = new StringBuilder();
        server.forEach((id, version) -> {
            String other = client.get(id);
            if (other == null) {
                problems.append("\nMissing: ").append(id).append(' ').append(version);
            } else if (!other.equals(version)) {
                problems.append("\nWrong version of ").append(id).append(": need ").append(version).append(", you have ").append(other);
            }
        });
        client.keySet().forEach(id -> {
            if (!server.containsKey(id)) problems.append("\nNot on the server: ").append(id);
        });
        return problems.length() == 0 ? null : "Mod mismatch" + problems;
    }
}
