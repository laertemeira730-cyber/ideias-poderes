package com.laertemeira.ideiaspoderes.client;

import com.laertemeira.ideiaspoderes.IdeiasPoderes;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ClientPacketHandler {

    private ClientPacketHandler() {
    }

    public static void handleResult(int type, String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        Component component = Component.translatable("chat." + IdeiasPoderes.MODID + "." + type + ".prefix")
                .append(Component.literal(message));
        minecraft.player.displayClientMessage(component, false);
    }
}
