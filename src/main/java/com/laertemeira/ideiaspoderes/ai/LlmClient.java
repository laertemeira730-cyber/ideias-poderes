package com.laertemeira.ideiaspoderes.ai;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.laertemeira.ideiaspoderes.config.ModConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class LlmClient {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final String SYSTEM_PROMPT = """
            Você é o motor de poderes de um mod de Minecraft 1.20.1. O jogador envia uma ideia curta (maximo 100 caracteres) e voce responde APENAS com um objeto JSON, sem texto fora do JSON, sem markdown, no seguinte formato:
            {
              "name": "nome curto do poder (max 40 caracteres, sem codigos de cor)",
              "activation": "self" | "blast" | "beam",
              "damage": numero de 0 a 20,
              "radius": numero de 1 a 8,
              "cooldown": numero de segundos de 3 a 300,
              "effects": [{"id": "minecraft:<mob_effect>", "amplifier": 0-3, "duration": segundos 1-30}],
              "particles": {"id": "minecraft:<particle>", "count": 5-200, "spread": 0.2-3.0, "speed": 0.0-1.0},
              "sound": "minecraft:<som>"
            }
            Regras:
            - "self" = poder no proprio jogador (buffs, cura, voo, explosao de velocidade). "blast" = explosao de area no ponto mirado. "beam" = raio de energia na direcao do olhar.
            - "effects" aceita apenas IDs vanilla de mob effect, por exemplo minecraft:speed, minecraft:strength, minecraft:regeneration, minecraft:fire_resistance, minecraft:levitation, minecraft:slow_falling, minecraft:jump_boost, minecraft:invisibility, minecraft:glowing, minecraft:water_breathing, minecraft:night_vision, minecraft:haste, minecraft:resistance. Maximo 4 efeitos.
            - "particles" aceita apenas IDs vanilla de particula simples, por exemplo minecraft:cloud, minecraft:flame, minecraft:soul_fire_flame, minecraft:heart, minecraft:end_rod, minecraft:portal, minecraft:crit, minecraft:electric_spark, minecraft:snowflake, minecraft:bubble, minecraft:lava, minecraft:smoke, minecraft:witch, minecraft:dragon_breath, minecraft:happy_villager, minecraft:wax_on, minecraft:glow, minecraft:sculk_soul, minecraft:sonic_boom, minecraft:firework.
            - "sound" aceita apenas IDs vanilla de sound event, por exemplo minecraft:entity.ender_dragon.growl, minecraft:entity.lightning_bolt.thunder, minecraft:block.beacon.activate, minecraft:entity.evoker.cast_spell, minecraft:entity.ghast.shoot, minecraft:entity.wither.spawn, minecraft:block.enchantment_table.use.
            - Escolha valores coerentes com a ideia: um poder de cura nao deve ter dano; um meteoro deve ter dano alto e particulas de fogo; um escudo deve ser self com resistencia.
            - Responda somente o JSON. Nenhuma chave extra. Nenhum comentario.
            """;

    private LlmClient() {
    }

    public static CompletableFuture<JsonObject> generatePower(String idea) {
        String apiKey = ModConfig.API_KEY.get().strip();
        if (apiKey.isEmpty()) {
            return CompletableFuture.failedFuture(new IllegalStateException("Chave de API nao configurada no arquivo de config do mod."));
        }

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", ModConfig.MODEL.get().strip());
        requestBody.addProperty("temperature", 0.4);
        JsonObject responseFormat = new JsonObject();
        responseFormat.addProperty("type", "json_object");
        requestBody.add("response_format", responseFormat);

        com.google.gson.JsonArray messages = new com.google.gson.JsonArray();
        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", SYSTEM_PROMPT);
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", idea);
        messages.add(systemMessage);
        messages.add(userMessage);
        requestBody.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ModConfig.API_URL.get().strip() + "/chat/completions"))
                .timeout(Duration.ofSeconds(ModConfig.TIMEOUT_SECONDS.get()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new IllegalStateException(describeApiError(response.statusCode(), response.body()));
                    }
                    JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
                    String content = body.getAsJsonArray("choices").get(0).getAsJsonObject()
                            .getAsJsonObject("message").get("content").getAsString();
                    return JsonParser.parseString(content).getAsJsonObject();
                });
    }

    private static String describeApiError(int statusCode, String rawBody) {
        String detail = rawBody == null ? "" : rawBody.strip();
        try {
            JsonObject body = JsonParser.parseString(detail).getAsJsonObject();
            detail = firstMessage(body);
        } catch (Exception ignored) {
        }
        if (detail.isEmpty()) {
            return "A API de IA respondeu com erro HTTP " + statusCode + " (sem detalhes na resposta).";
        }
        if (detail.length() > 300) {
            detail = detail.substring(0, 300) + "...";
        }
        return "A API de IA respondeu com erro HTTP " + statusCode + ": " + detail;
    }

    private static String firstMessage(JsonObject body) {
        for (String key : new String[] {"message", "detail", "error"}) {
            JsonElement element = body.get(key);
            if (element == null) {
                continue;
            }
            if (element.isJsonPrimitive()) {
                return element.getAsString();
            }
            if (element.isJsonObject()) {
                String nested = firstMessage(element.getAsJsonObject());
                if (!nested.isEmpty()) {
                    return nested;
                }
            }
        }
        return "";
    }
}
