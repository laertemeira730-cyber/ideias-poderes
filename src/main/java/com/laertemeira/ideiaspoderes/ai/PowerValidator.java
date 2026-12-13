package com.laertemeira.ideiaspoderes.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.particles.SimpleParticleType;

import java.util.Locale;
import java.util.Optional;

public final class PowerValidator {

    private static final int MAX_NAME = 40;
    private static final int MAX_EFFECTS = 4;
    private static final int MAX_DAMAGE = 20;
    private static final int MAX_RADIUS = 8;
    private static final int MAX_PARTICLE_COUNT = 200;
    private static final int MAX_COOLDOWN_SECONDS = 300;
    private static final int MAX_EFFECT_DURATION_SECONDS = 30;

    private PowerValidator() {
    }

    public static Optional<PowerDefinition> validate(JsonObject root) {
        PowerDefinition def = new PowerDefinition();

        def.name = sanitizeName(stringOr(root, "name", "Poder"));
        if (def.name.isEmpty()) {
            return Optional.empty();
        }

        def.activation = switch (stringOr(root, "activation", "self").toLowerCase(Locale.ROOT)) {
            case "self" -> "self";
            case "blast" -> "blast";
            case "beam" -> "beam";
            default -> "self";
        };

        def.damage = clamp(floatOr(root, "damage", 0), 0, MAX_DAMAGE);
        def.radius = Math.round(clamp(floatOr(root, "radius", 3), 1, MAX_RADIUS));
        def.cooldown = (int) clamp(floatOr(root, "cooldown", 15), 3, MAX_COOLDOWN_SECONDS);

        JsonElement particleElement = root.get("particles");
        if (particleElement != null && particleElement.isJsonObject()) {
            JsonObject particles = particleElement.getAsJsonObject();
            def.particles.id = normalizeId(stringOr(particles, "id", "minecraft:cloud"));
            def.particles.count = (int) clamp(floatOr(particles, "count", 60), 5, MAX_PARTICLE_COUNT);
            def.particles.spread = clamp(floatOr(particles, "spread", 1.5F), 0.2F, 3.0F);
            def.particles.speed = clamp(floatOr(particles, "speed", 0.05F), 0.0F, 1.0F);
        }
        if (!isSimpleParticle(def.particles.id)) {
            def.particles.id = "minecraft:cloud";
        }

        JsonElement soundElement = root.get("sound");
        if (soundElement != null && soundElement.isJsonPrimitive()) {
            String sound = normalizeId(soundElement.getAsString());
            if (BuiltInRegistries.SOUND_EVENT.getOptional(new ResourceLocation(sound)).isPresent()) {
                def.sound = sound;
            }
        }

        JsonElement effectsElement = root.get("effects");
        if (effectsElement != null && effectsElement.isJsonArray()) {
            JsonArray effects = effectsElement.getAsJsonArray();
            int added = 0;
            for (JsonElement element : effects) {
                if (added >= MAX_EFFECTS) {
                    break;
                }
                if (element == null || !element.isJsonObject()) {
                    continue;
                }
                JsonObject effectObject = element.getAsJsonObject();
                String effectId = normalizeId(stringOr(effectObject, "id", ""));
                if (BuiltInRegistries.MOB_EFFECT.getOptional(new ResourceLocation(effectId)).isEmpty()) {
                    continue;
                }
                PowerDefinition.EffectSpec spec = new PowerDefinition.EffectSpec();
                spec.id = effectId;
                spec.amplifier = (int) clamp(floatOr(effectObject, "amplifier", 0), 0, 3);
                spec.duration = (int) clamp(floatOr(effectObject, "duration", 10), 1, MAX_EFFECT_DURATION_SECONDS);
                def.effects.add(spec);
                added++;
            }
        }

        return Optional.of(def);
    }

    private static String sanitizeName(String raw) {
        String stripped = raw.replaceAll("[§&][0-9a-fk-orA-FK-OR]", "").strip();
        if (stripped.length() > MAX_NAME) {
            stripped = stripped.substring(0, MAX_NAME);
        }
        return stripped;
    }

    private static String normalizeId(String raw) {
        String value = raw.strip().toLowerCase(Locale.ROOT);
        if (!value.contains(":")) {
            value = "minecraft:" + value;
        }
        return value;
    }

    private static boolean isSimpleParticle(String id) {
        return BuiltInRegistries.PARTICLE_TYPE.getOptional(new ResourceLocation(id))
                .map(type -> type instanceof SimpleParticleType)
                .orElse(false);
    }

    private static String stringOr(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            return element.getAsString();
        }
        return fallback;
    }

    private static float floatOr(JsonObject object, String key, float fallback) {
        JsonElement element = object.get(key);
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsFloat();
        }
        return fallback;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
