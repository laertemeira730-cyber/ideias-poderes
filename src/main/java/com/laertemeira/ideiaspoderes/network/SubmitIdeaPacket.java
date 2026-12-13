package com.laertemeira.ideiaspoderes.network;

import com.laertemeira.ideiaspoderes.power.PowerRequestService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SubmitIdeaPacket {

    public static final int MAX_IDEA_LENGTH = 100;

    private final String idea;

    public SubmitIdeaPacket(String idea) {
        this.idea = idea;
    }

    public static void encode(SubmitIdeaPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.idea, MAX_IDEA_LENGTH);
    }

    public static SubmitIdeaPacket decode(FriendlyByteBuf buf) {
        return new SubmitIdeaPacket(buf.readUtf(MAX_IDEA_LENGTH));
    }

    public static void handle(SubmitIdeaPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                PowerRequestService.submitIdea(player, packet.idea);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
