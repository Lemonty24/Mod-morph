package com.morphx;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Semua kekuatan morph, diport dari powers.js. Satu entri per id morph. */
public final class Powers {
    private static final int S = 20; // 1 detik = 20 tick
    public static final Map<String, Power> ALL = new HashMap<>();

    private static void put(String id, Power p) { ALL.put(id, p); }

    static {
        put("creeper", new Power("Creeper Blast").cd(15 * S).exec((p, l) -> {
            Fx.feedback(p, "explosion_emitter", "entity.generic.explode", 0.6f, 1f);
            Fx.aoe(p, p.position(), 4, 6, 1.1, 0.5);
        }));

        put("enderman", new Power("Teleport Pearl").cd(3 * S).exec((p, l) ->
                Fx.shoot(p, EntityType.ENDER_PEARL, 1.5)));

        put("blaze", new Power("Fire Burst").flies().cd(8 * S).exec((p, l) -> {
            Fx.feedback(p, "flame", "entity.blaze.shoot", 1f, 1f);
            var f = Fx.shoot(p, EntityType.SMALL_FIREBALL, 1.5);
            if (f != null) f.igniteForSeconds(5);
        }));

        put("spider", new Power("Wall Climb").cd(12 * S).exec((p, l) -> {
            Fx.feedback(p, "crit", "entity.spider.step", 0.6f, 0.6f);
            MorphManager.startClimb(p, 10 * S);
        }).cleanup((p, l) -> {
            MorphManager.stopClimb(p);
            p.removeEffect(MobEffects.LEVITATION);
            p.removeEffect(MobEffects.SLOW_FALLING);
        }));

        put("warden", new Power("Sonic Boom").cd(10 * S).exec((p, l) -> {
            Fx.feedback(p, "sonic_boom", "entity.warden.sonic_boom", 1f, 1f);
            Fx.aoe(p, Fx.forward(p, 4), 5, 10, 1.6, 0.6);
        }));

        put("slime", new Power("Slime Jump").passive((p, l) ->
                Fx.effect(p, MobEffects.JUMP_BOOST, 30, 3)));

        put("phantom", new Power("Glide").flies().cd(15 * S).exec((p, l) -> {
            Fx.feedback(p, "cloud", "entity.phantom.flap", 0.7f, 1f);
            Fx.effect(p, MobEffects.SLOW_FALLING, 8 * S, 0);
            Fx.effect(p, MobEffects.SPEED, 8 * S, 0);
        }).cleanup((p, l) -> {
            p.removeEffect(MobEffects.SLOW_FALLING);
            p.removeEffect(MobEffects.SPEED);
        }));

        put("iron_golem", new Power("Iron Might").passive((p, l) ->
                Fx.effect(p, MobEffects.STRENGTH, 30, 0)));

        put("zombie", new Power("Undead Lunge").cd(9 * S).exec((p, l) -> {
            Fx.feedback(p, "crit", "entity.zombie.ambient", 1f, 0.7f);
            Vec3 d = p.getLookAngle();
            Fx.launch(p, d.x, d.z, 0.7, 0.1);
            Fx.aoe(p, Fx.forward(p, 1.5), 2, 4, 0.6, 0.2);
            Fx.effectAround(p, 2.5, MobEffects.NAUSEA, 3 * S, 0);
        }));

        put("skeleton", new Power("Bone Marksman").weapon(Items.BOW));

        put("cow", new Power("Fresh Milk").cd(15 * S).exec((p, l) -> {
            Fx.feedback(p, "happy_villager", "entity.cow.ambient", 1f, 1.1f);
            p.removeAllEffects();
            Fx.effect(p, MobEffects.REGENERATION, 5 * S, 1);
        }));

        put("chicken", new Power("Egg Toss").cd(2 * S).exec((p, l) ->
                Fx.shoot(p, EntityType.EGG, 1.5)));

        put("drowned", new Power("Water Surge").cd(3 * S).exec((p, l) -> {
            Fx.feedback(p, "bubble", "entity.drowned.ambient_water", 1f, 1f);
            Vec3 d = p.getLookAngle();
            Fx.launch(p, d.x, d.z, p.isInWater() ? 1.4 : 0.5, 0.15);
        }).passive((p, l) -> Fx.effect(p, MobEffects.WATER_BREATHING, 6 * S, 0))
          .cleanup((p, l) -> p.removeEffect(MobEffects.WATER_BREATHING)));

        put("ghast", new Power("Fireball").flies().cd(3 * S).exec((p, l) -> {
            Fx.feedback(p, "large_smoke", "entity.ghast.shoot", 1f, 0.9f);
            Fx.shoot(p, EntityType.FIREBALL, 1.3);
        }).cleanup((p, l) -> {
            p.removeEffect(MobEffects.LEVITATION);
            p.removeEffect(MobEffects.SLOW_FALLING);
        }));

        put("goat", new Power("Super Jump").cd(5 * S).exec((p, l) -> {
            Fx.feedback(p, "crit", "entity.goat.long_jump", 1f, 1f);
            Fx.impulse(p, new Vec3(0, 1.15, 0));
            Fx.effect(p, MobEffects.SLOW_FALLING, 6 * S, 0);
        }).cleanup((p, l) -> p.removeEffect(MobEffects.SLOW_FALLING)));

        put("llama", new Power("Llama Spit").cd(6 * S).melee((p, target) -> {
            Fx.feedback(p, null, "entity.llama.spit", 1f, 1f);
            Fx.shoot(p, EntityType.LLAMA_SPIT, 1.6);
        }));

        put("pig", new Power("Boost Dash").cd(6 * S).exec((p, l) -> {
            Fx.feedback(p, null, "entity.pig.ambient", 1f, 1.2f);
            Fx.effect(p, MobEffects.SPEED, 3 * S, 2);
        }).cleanup((p, l) -> p.removeEffect(MobEffects.SPEED)));

        put("piglin", new Power("Piglin Marksman").weapon(Items.CROSSBOW));
        put("pillager", new Power("Pillager Marksman").weapon(Items.CROSSBOW));

        put("snow_golem", new Power("Snowball Barrage").cd(5 * S).exec((p, l) -> {
            Fx.feedback(p, null, "entity.snow_golem.shoot", 1f, 1f);
            Fx.shoot(p, EntityType.SNOWBALL, 1.5);
            Fx.shoot(p, EntityType.SNOWBALL, 1.3);
        }));

        put("stray", new Power("Frost Arrow").cd(6 * S).exec((p, l) -> {
            Fx.feedback(p, "snowflake", "entity.stray.ambient", 1f, 0.8f);
            Fx.shoot(p, EntityType.ARROW, 2.0);
        }));

        put("vex", new Power("Blink Strike").flies().cd(7 * S).exec((p, l) -> {
            Fx.feedback(p, "portal", "entity.vex.charge", 1f, 1.4f);
            Fx.blinkForward(p, 3);
            Fx.aoe(p, p.position(), 2, 3, 0.5, 0.2);
        }));

        put("vindicator", new Power("Axe Rampage").cd(10 * S).exec((p, l) -> {
            Fx.feedback(p, null, "entity.vindicator.ambient", 1f, 0.8f);
            Fx.effect(p, MobEffects.STRENGTH, 4 * S, 1);
            Vec3 d = p.getLookAngle();
            Fx.launch(p, d.x, d.z, 0.6, 0.1);
        }).cleanup((p, l) -> p.removeEffect(MobEffects.STRENGTH)));

        put("wandering_trader", new Power("Vanishing Trick").cd(14 * S).exec((p, l) -> {
            Fx.feedback(p, "witch", "entity.wandering_trader.disappeared", 1f, 1f);
            Fx.effect(p, MobEffects.INVISIBILITY, 5 * S, 0);
            Fx.effect(p, MobEffects.SPEED, 5 * S, 1);
        }).cleanup((p, l) -> {
            p.removeEffect(MobEffects.INVISIBILITY);
            p.removeEffect(MobEffects.SPEED);
        }));

        // Di Bedrock: lempar splash potion. Di sini: semburan racun/harming di depan pemain (lebih stabil).
        put("witch", new Power("Hex Bottle").cd(9 * S).exec((p, l) -> {
            Fx.feedback(p, "witch", "entity.witch.throw", 1f, 1f);
            Vec3 c = Fx.forward(p, 5);
            Fx.aoe(p, c, 3, 4, 0.3, 0.2);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class,
                    new net.minecraft.world.phys.AABB(c, c).inflate(3), x -> x != p)) {
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 5 * S, 1));
            }
        }));

        put("wither", new Power("Wither Skull").cd(10 * S).exec((p, l) -> {
            Fx.feedback(p, null, "entity.wither.shoot", 1f, 0.8f);
            Fx.shoot(p, EntityType.WITHER_SKULL, 1.6);
        }));

        put("zoglin", new Power("Rampage Charge").cd(9 * S).exec((p, l) -> {
            Fx.feedback(p, null, "entity.zoglin.attack", 1f, 0.9f);
            Vec3 d = p.getLookAngle();
            Fx.launch(p, d.x, d.z, 1.2, 0.15);
            Fx.aoe(p, Fx.forward(p, 2), 2.5, 6, 1.7, 0.4);
        }));

        put("zombie_villager", new Power("Infectious Groan").cd(10 * S).exec((p, l) -> {
            Fx.feedback(p, "crit", "entity.zombie_villager.ambient", 1f, 0.7f);
            Fx.effectAround(p, 3, MobEffects.WEAKNESS, 5 * S, 1);
            Fx.effectAround(p, 3, MobEffects.NAUSEA, 3 * S, 0);
        }));

        put("allay", new Power("Flutter Dash").flies().cd(8 * S).exec((p, l) -> {
            Fx.feedback(p, "happy_villager", "entity.allay.item_given", 1f, 1.2f);
            Fx.impulse(p, new Vec3(0, 0.3, 0));
            Fx.effect(p, MobEffects.SPEED, 4 * S, 1);
            Fx.effect(p, MobEffects.SLOW_FALLING, 4 * S, 0);
        }).cleanup((p, l) -> {
            p.removeEffect(MobEffects.SPEED);
            p.removeEffect(MobEffects.SLOW_FALLING);
        }));

        put("dolphin", new Power("Echo Dash").cd(7 * S).exec((p, l) -> {
            Fx.feedback(p, "bubble", "entity.dolphin.play", 1f, 1.2f);
            Vec3 d = p.getLookAngle();
            Fx.launch(p, d.x, d.z, 1.0, 0.2);
            Fx.effect(p, MobEffects.SPEED, 4 * S, 2);
            Fx.effect(p, MobEffects.WATER_BREATHING, 6 * S, 0);
        }).cleanup((p, l) -> {
            p.removeEffect(MobEffects.SPEED);
            p.removeEffect(MobEffects.WATER_BREATHING);
        }));
        // husk, panda, sheep, cat, dan "player" sengaja tanpa power (sama seperti addon asli).
    }

    private Powers() {}
}
