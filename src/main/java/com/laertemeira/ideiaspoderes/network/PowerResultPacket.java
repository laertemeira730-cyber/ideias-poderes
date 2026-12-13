package com.laertemeira.ideiaspoderes.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PowerResultPacket {

    public static final int TYPE_INFO = 0;
    public static final int TYPE_SUCCESS = 1;
    public static final int TYPE_ERROR = 2;

    private final int type;
    private final String message;

    public PowerResultPacket(int type, String message) {
        this.type = type;
        this.message = message;
    }

    public static void encode(PowerResultPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.type);
        buf.writeUtf(packet.message, 512);
    }

    public static PowerResultPacket decode(FriendlyByteBuf buf) {
        return new PowerResultPacket(buf.readVarInt(), buf.readUtf(512));
    }

    public static void handle(PowerResultPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        com.laertemeira.ideiaspoderes.client.ClientPacketHandler.handleResult(packet.type, packet.message)));
        ctx.get().setPacketHandled(true);
    }
}
