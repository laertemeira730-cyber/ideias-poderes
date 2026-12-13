package com.laertemeira.ideiaspoderes.power;

import com.laertemeira.ideiaspoderes.ai.PowerDefinition;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.Mth;
import net.minecraftforge.entity.PartEntity;

import java.util.List;
import java.util.Optional;

public final class PowerExecutor {

    private static final double BLAST_RANGE = 16.0D;
    private static final double BEAM_RANGE = 24.0D;

    private PowerExecutor() {
    }

    public static void execute(ServerPlayer player, PowerDefinition power) {
        ServerLevel level = (ServerLevel) player.level();
        player.sendSystemMessage(Component.literal("✦ " + power.name + " ✦"));

        switch (power.activation) {
            case "blast" -> executeBlast(player, level, power);
            case "beam" -> executeBeam(player, level, power);
            default -> executeSelf(player, level, power);
        }
    }

    private static void executeSelf(ServerPlayer player, ServerLevel level, PowerDefinition power) {
        applyEffects(player, power);

        spawnParticles(level, power, player.getX(), player.getY() + 1.0D, player.getZ());
        playSound(level, power, player.getX(), player.getY() + 1.0D, player.getZ());
    }

    private static void executeBlast(ServerPlayer player, ServerLevel level, PowerDefinition power) {
        Vec3 origin = resolveBlastOrigin(player);
        double radius = power.radius;

        spawnParticles(level, power, origin.x, origin.y, origin.z);
        playSound(level, power, origin.x, origin.y, origin.z);

        if (power.damage > 0) {
            AABB box = new AABB(origin, origin).inflate(radius);
            List<Entity> targets = level.getEntities(player, box, EntitySelector.NO_SPECTATORS.and(e -> e instanceof PartEntity<?> ? false : e.isAttackable()));
            for (Entity target : targets) {
                target.hurt(player.damageSources().playerAttack(player), power.damage);
                Vec3 away = target.position().subtract(origin).normalize();
                target.push(away.x * 0.8D, 0.4D, away.z * 0.8D);
                if (target instanceof LivingEntity living) {
                    applyEffects(living, power);
                }
            }
        }
    }

    private static void executeBeam(ServerPlayer player, ServerLevel level, PowerDefinition power) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = start.add(direction.scale(BEAM_RANGE));

        HitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        Optional<EntityHitResult> entityHit = Optional.ofNullable(
                net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                        level, player, start, end,
                        player.getBoundingBox().expandTowards(direction.scale(BEAM_RANGE)).inflate(1.0D),
                        EntitySelector.NO_SPECTATORS.and(e -> e != player && e.isAttackable())));

        for (double d = 0.0D; d <= start.distanceTo(end); d += 0.5D) {
            Vec3 point = start.add(direction.scale(d));
            level.sendParticles(particle(power), point.x, point.y, point.z, 2, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        playSound(level, power, start.x, start.y, start.z);

        entityHit.ifPresent(hit -> {
            Entity target = hit.getEntity();
            if (power.damage > 0) {
                target.hurt(player.damageSources().playerAttack(player), power.damage);
            }
            if (target instanceof LivingEntity living) {
                applyEffects(living, power);
            }
        });
    }

    private static Vec3 resolveBlastOrigin(ServerPlayer player) {
        HitResult hit = player.pick(BLAST_RANGE, 1.0F, false);
        if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation();
        }
        return player.getEyePosition().add(player.getLookAngle().scale(BLAST_RANGE * 0.5D));
    }

    private static void applyEffects(LivingEntity target, PowerDefinition power) {
        if (power.effects.isEmpty()) {
            return;
        }
        for (PowerDefinition.EffectSpec spec : power.effects) {
            BuiltInRegistries.MOB_EFFECT.getOptional(new ResourceLocation(spec.id)).ifPresent(effect ->
                    target.addEffect(new MobEffectInstance(effect, spec.duration * 20, Mth.clamp(spec.amplifier, 0, 3))));
        }
    }

    private static void spawnParticles(ServerLevel level, PowerDefinition power, double x, double y, double z) {
        SimpleParticleType particle = particle(power);
        double spread = power.particles.spread;
        level.sendParticles(particle, x, y, z, power.particles.count, spread, spread * 0.6D, spread, power.particles.speed);
    }

    private static void playSound(ServerLevel level, PowerDefinition power, double x, double y, double z) {
        if (power.sound.isEmpty()) {
            return;
        }
        Optional<SoundEvent> sound = BuiltInRegistries.SOUND_EVENT.getOptional(new ResourceLocation(power.sound));
        sound.ifPresent(event -> level.playSound(null, x, y, z, event, SoundSource.PLAYERS, 1.0F, 1.0F));
    }

    private static SimpleParticleType particle(PowerDefinition power) {
        return BuiltInRegistries.PARTICLE_TYPE.getOptional(new ResourceLocation(power.particles.id))
                .filter(type -> type instanceof SimpleParticleType)
                .map(type -> (SimpleParticleType) type)
                .orElse(net.minecraft.core.particles.ParticleTypes.CLOUD);
    }
}
