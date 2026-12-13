package com.laertemeira.ideiaspoderes.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ModConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.ConfigValue<String> API_URL;
    public static final ForgeConfigSpec.ConfigValue<String> API_KEY;
    public static final ForgeConfigSpec.ConfigValue<String> MODEL;
    public static final ForgeConfigSpec.IntValue TIMEOUT_SECONDS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Configuracao do agente de IA (Ideias = Poderes)").push("ai");
        API_URL = builder
                .comment("URL base da API compativel com OpenAI/Mistral (sem /chat/completions).")
                .define("apiUrl", "https://api.mistral.ai/v1");
        API_KEY = builder
                .comment("Chave de API. NUNCA commite este valor no repositorio: use o arquivo de config local.")
                .define("apiKey", "");
        MODEL = builder
                .comment("Modelo de LLM a usar, por exemplo mistral-small-latest.")
                .define("model", "mistral-small-latest");
        TIMEOUT_SECONDS = builder
                .comment("Timeout da chamada HTTP em segundos.")
                .defineInRange("timeoutSeconds", 20, 3, 120);
        builder.pop();

        SPEC = builder.build();
    }

    private ModConfig() {
    }
}
