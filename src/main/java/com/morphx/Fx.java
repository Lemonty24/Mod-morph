package com.morphx;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Helper kecil: suara, partikel, dorongan, damage area, proyektil, efek. Dipakai oleh Powers. */
public final class Fx {

    /** Suara pakai ID string Java, contoh "entity.generic.explode". Tidak ada kalau ID salah (aman). */
    public static void sound(ServerLevel level, Vec3 pos, String id, float volume, float pitch) {
        try {
            SoundEvent ev = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(id));
            if (ev != null) level.playSound(null, pos.x, pos.y, pos.z, ev, SoundSource.PLAYERS, volume, pitch);
        } catch (Throwable ignored) {}
    }

    /** Partikel pakai ID string Java, contoh "explosion_emitter". Hanya partikel tanpa parameter. */
    public static void particle(ServerLevel level, Vec3 pos, String id, int count, double spread) {
        try {
            ParticleType<?> t = BuiltInRegistries.PARTICLE_TYPE.getValue(Identifier.withDefaultNamespace(id));
            if (t instanceof ParticleOptions opt) {
                level.sendParticles(opt, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.02);
            }
        } catch (Throwable ignored) {}
    }

    public static void feedback(ServerPlayer p, String particle, String sound, float vol, float pitch) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 head = p.getEyePosition();
        if (particle != null) particle(l, head, particle, 6, 0.3);
        if (sound != null) sound(l, p.position(), sound, vol, pitch);
    }

    /** Dorong entity (termasuk pemain) dengan vektor v. */
    public static void impulse(Entity e, Vec3 v) {
        e.setDeltaMovement(e.getDeltaMovement().add(v));
        if (e instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        } else {
            e.hurtMarked = true;
        }
    }

    public static void launch(Entity e, double dirX, double dirZ, double h, double v) {
        double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
        double nx = len > 1.0E-4 ? dirX / len : 0;
        double nz = len > 1.0E-4 ? dirZ / len : 0;
        impulse(e, new Vec3(nx * h, v, nz * h));
    }

    public static Vec3 forward(ServerPlayer p, double dist) {
        return p.position().add(p.getLookAngle().scale(dist));
    }

    /** Damage + knockback ke semua makhluk hidup dalam radius, kecuali si pemakai. */
    public static void aoe(ServerPlayer p, Vec3 center, double radius, float damage, double knockback, double vertical) {
        ServerLevel l = (ServerLevel) p.level();
        AABB box = new AABB(center, center).inflate(radius);
        List<LivingEntity> list = l.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != p && e.position().distanceTo(center) <= radius);
        DamageSource src = l.damageSources().playerAttack(p);
        for (LivingEntity e : list) {
            if (damage > 0) e.hurtServer(l, src, damage);
            if (knockback > 0) launch(e, e.getX() - center.x, e.getZ() - center.z, knockback, vertical);
        }
    }

    /** Efek ke semua makhluk dekat pemain (bukan pemain itu sendiri). */
    public static void effectAround(ServerPlayer p, double radius, net.minecraft.core.Holder<MobEffect> effect, int ticks, int amp) {
        ServerLevel l = (ServerLevel) p.level();
        AABB box = p.getBoundingBox().inflate(radius);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, box, x -> x != p)) {
            e.addEffect(new MobEffectInstance(effect, ticks, amp));
        }
    }

    public static void effect(ServerPlayer p, net.minecraft.core.Holder<MobEffect> effect, int ticks, int amp) {
        p.addEffect(new MobEffectInstance(effect, ticks, amp, false, false));
    }

    /** Tembakkan proyektil vanilla dari mata pemain. */
    public static Projectile shoot(ServerPlayer p, EntityType<? extends Projectile> type, double speed) {
        ServerLevel l = (ServerLevel) p.level();
        Entity raw = type.create(l, EntitySpawnReason.TRIGGERED);
        if (!(raw instanceof Projectile proj)) return null;
        Vec3 view = p.getLookAngle();
        Vec3 head = p.getEyePosition();
        proj.setPos(head.x + view.x * 1.2, head.y + view.y * 1.2 - 0.2, head.z + view.z * 1.2);
        proj.setOwner(p);
        proj.shoot(view.x, view.y, view.z, (float) speed, 0.0F);
        l.addFreshEntity(proj);
        return proj;
    }

    /** Teleport pendek ke depan tanpa masuk ke dalam blok. */
    public static boolean blinkForward(ServerPlayer p, double max) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 view = p.getLookAngle();
        Vec3 start = p.position();
        for (double d = max; d >= 1; d -= 0.5) {
            Vec3 dest = start.add(view.x * d, view.y * d, view.z * d);
            net.minecraft.core.BlockPos feet = net.minecraft.core.BlockPos.containing(dest);
            if (l.getBlockState(feet).isAir() && l.getBlockState(feet.above()).isAir()) {
                p.teleportTo(dest.x, dest.y, dest.z);
                return true;
            }
        }
        return false;
    }

    private Fx() {}
}
