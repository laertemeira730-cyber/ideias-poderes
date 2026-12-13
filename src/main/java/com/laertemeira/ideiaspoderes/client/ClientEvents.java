package com.laertemeira.ideiaspoderes.client;

import com.laertemeira.ideiaspoderes.IdeiasPoderes;
import com.laertemeira.ideiaspoderes.network.ActivatePowerPacket;
import com.laertemeira.ideiaspoderes.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IdeiasPoderes.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        while (KeyBinds.OPEN_GUI.consumeClick()) {
            minecraft.setScreen(new PowerIdeaScreen());
        }
        while (KeyBinds.ACTIVATE.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new ActivatePowerPacket());
        }
    }

    private ClientEvents() {
    }
}
