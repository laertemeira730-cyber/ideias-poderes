package com.laertemeira.ideiaspoderes.network;

import com.laertemeira.ideiaspoderes.power.PlayerPowerManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ActivatePowerPacket {

    public static void encode(ActivatePowerPacket packet, FriendlyByteBuf buf) {
    }

    public static ActivatePowerPacket decode(FriendlyByteBuf buf) {
        return new ActivatePowerPacket();
    }

    public static void handle(ActivatePowerPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                PlayerPowerManager.activate(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
