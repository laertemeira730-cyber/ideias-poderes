package com.laertemeira.ideiaspoderes.network;

import com.laertemeira.ideiaspoderes.IdeiasPoderes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(IdeiasPoderes.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(id++, SubmitIdeaPacket.class,
                SubmitIdeaPacket::encode, SubmitIdeaPacket::decode, SubmitIdeaPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, ActivatePowerPacket.class,
                ActivatePowerPacket::encode, ActivatePowerPacket::decode, ActivatePowerPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, PowerResultPacket.class,
                PowerResultPacket::encode, PowerResultPacket::decode, PowerResultPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
