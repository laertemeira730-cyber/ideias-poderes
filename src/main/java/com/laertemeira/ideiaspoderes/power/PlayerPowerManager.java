package com.laertemeira.ideiaspoderes.power;

import com.laertemeira.ideiaspoderes.ai.PowerDefinition;
import com.laertemeira.ideiaspoderes.network.ModNetwork;
import com.laertemeira.ideiaspoderes.network.PowerResultPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerPowerManager {

    private static final Map<UUID, PowerDefinition> POWERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> ACTIVE_UNTIL = new ConcurrentHashMap<>();

    private PlayerPowerManager() {
    }

    public static void grant(ServerPlayer player, PowerDefinition definition) {
        POWERS.put(player.getUUID(), definition);
        ACTIVE_UNTIL.remove(player.getUUID());
    }

    public static void activate(ServerPlayer player) {
        PowerDefinition definition = POWERS.get(player.getUUID());
        if (definition == null) {
            send(player, PowerResultPacket.TYPE_ERROR, "Voce ainda nao tem um poder. Crie um com a aba de ideias!");
            return;
        }

        long now = System.currentTimeMillis();
        Long until = ACTIVE_UNTIL.get(player.getUUID());
        if (until != null && now < until) {
            long secondsLeft = (until - now + 999) / 1000;
            send(player, PowerResultPacket.TYPE_ERROR, definition.name + " em recarga: " + secondsLeft + "s restantes.");
            return;
        }

        ACTIVE_UNTIL.put(player.getUUID(), now + definition.cooldown * 1000L);
        PowerExecutor.execute(player, definition);
    }

    public static void clear(UUID playerId) {
        POWERS.remove(playerId);
        ACTIVE_UNTIL.remove(playerId);
    }

    private static void send(ServerPlayer player, int type, String message) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PowerResultPacket(type, message));
    }
}
