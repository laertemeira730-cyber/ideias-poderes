package com.laertemeira.ideiaspoderes.power;

import com.google.gson.JsonObject;
import com.laertemeira.ideiaspoderes.ai.LlmClient;
import com.laertemeira.ideiaspoderes.ai.PowerDefinition;
import com.laertemeira.ideiaspoderes.ai.PowerValidator;
import com.laertemeira.ideiaspoderes.network.ModNetwork;
import com.laertemeira.ideiaspoderes.network.PowerResultPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PowerRequestService {

    private static final long REQUEST_COOLDOWN_MS = 10_000L;
    private static final Map<UUID, Long> LAST_REQUEST = new ConcurrentHashMap<>();

    private PowerRequestService() {
    }

    public static void submitIdea(ServerPlayer player, String rawIdea) {
        String idea = rawIdea == null ? "" : rawIdea.strip();
        if (idea.isEmpty() || idea.length() > 100) {
            sendResult(player, PowerResultPacket.TYPE_ERROR, "Ideia invalida: use de 1 a 100 caracteres.");
            return;
        }

        long now = System.currentTimeMillis();
        Long last = LAST_REQUEST.get(player.getUUID());
        if (last != null && now - last < REQUEST_COOLDOWN_MS) {
            sendResult(player, PowerResultPacket.TYPE_ERROR, "Calma! Aguarde alguns segundos antes de pedir outro poder.");
            return;
        }
        LAST_REQUEST.put(player.getUUID(), now);

        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        sendResult(player, PowerResultPacket.TYPE_INFO, "Forjando seu poder: " + idea);

        LlmClient.generatePower(idea).whenComplete((json, error) -> server.execute(() -> {
            if (error != null) {
                sendResult(player, PowerResultPacket.TYPE_ERROR, "Falha ao gerar o poder: " + error.getMessage());
                return;
            }
            PowerValidator.validate(json).ifPresentOrElse(
                    definition -> {
                        PlayerPowerManager.grant(player, definition);
                        sendResult(player, PowerResultPacket.TYPE_SUCCESS,
                                "Poder criado: " + definition.name + "! Ative com a tecla de ativacao (" + definition.activation + ", cooldown " + definition.cooldown + "s).");
                    },
                    () -> sendResult(player, PowerResultPacket.TYPE_ERROR, "A IA devolveu um poder invalido. Tente reformular a ideia."));
        }));
    }

    public static void sendResult(ServerPlayer player, int type, String message) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PowerResultPacket(type, message));
        if (type == PowerResultPacket.TYPE_SUCCESS) {
            player.sendSystemMessage(Component.literal(message));
        }
    }
}
