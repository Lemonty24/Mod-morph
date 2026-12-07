package com.morphx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/**
 * Inti sistem morph di sisi server.
 *
 * Tampilan: pemain dibuat invisible dan sebuah mob vanilla "bayangan" (disguise) menempel
 * di posisi pemain tiap tick. Dengan begitu pemain Java biasa (client vanilla) langsung
 * melihat morph-nya tanpa perlu mod di client.
 */
public final class MorphManager {
    public static final String DISGUISE_TAG = "morphx_disguise";
    private static final String GEAR_KEY = "morphx_gear";

    private static final Map<UUID, Entity> DISGUISES = new HashMap<>();
    private static final Map<UUID, Map<String, Integer>> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Integer> CLIMB_UNTIL = new HashMap<>();
    private static final Map<UUID, Integer> LAST_USE = new HashMap<>();

    // ------------------------------------------------------------------ morph / unmorph

    public static Power powerOf(String morphId) { return Powers.ALL.get(morphId); }

    public static boolean setMorph(ServerPlayer p, String id) {
        String old = MorphState.current(p);
        if (old.equals(id)) return true;
        if (!id.equals(Morphs.PLAYER) && Morphs.byId(id) == null) return false;

        runCleanup(p, old);
        clearGear(p);
        removeDisguise(p);
        p.removeEffect(MobEffects.INVISIBILITY);

        MorphState.setCurrent(p, id);
        if (!id.equals(Morphs.PLAYER)) giveGear(p, id);
        // disguise dibuat oleh tick()
        return true;
    }

    public static void resetPlayer(ServerPlayer p) {
        runCleanup(p, MorphState.current(p));
        clearGear(p);
        removeDisguise(p);
        MorphState.setCurrent(p, Morphs.PLAYER);
        CLIMB_UNTIL.remove(p.getUUID());
        COOLDOWNS.remove(p.getUUID());
    }

    public static void onDisconnect(ServerPlayer p) {
        runCleanup(p, MorphState.current(p));
        clearGear(p);
        removeDisguise(p);
        MorphState.setCurrent(p, Morphs.PLAYER);
        CLIMB_UNTIL.remove(p.getUUID());
        LAST_USE.remove(p.getUUID());
    }

    private static void runCleanup(ServerPlayer p, String morphId) {
        Power pw = powerOf(morphId);
        if (pw != null && pw.cleanup != null) {
            try { pw.cleanup.run(p, (ServerLevel) p.level()); } catch (Throwable ignored) {}
        }
        p.removeEffect(MobEffects.LEVITATION);
        p.removeEffect(MobEffects.SLOW_FALLING);
    }

    // ------------------------------------------------------------------ disguise

    private static void ensureDisguise(ServerPlayer p, Morphs.Morph morph) {
        Entity d = DISGUISES.get(p.getUUID());
        ServerLevel level = (ServerLevel) p.level();

        if (d != null && (d.isRemoved() || d.getType() != morph.type() || d.level() != level)) {
            d.discard();
            DISGUISES.remove(p.getUUID());
            d = null;
        }
        if (d == null) {
            d = morph.type().create(level, EntitySpawnReason.TRIGGERED);
            if (d == null) return;
            d.addTag(DISGUISE_TAG);
            d.addTag(DISGUISE_TAG + ":" + p.getUUID());
            d.setSilent(true);
            d.setNoGravity(true);
            d.noPhysics = true;
            if (d instanceof Mob m) {
                m.setNoAi(true);
                m.setPersistenceRequired();
            }
            d.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
            DISGUISES.put(p.getUUID(), d); // daftarkan SEBELUM addFreshEntity (lihat ENTITY_LOAD)
            level.addFreshEntity(d);
        }
        d.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        if (d instanceof LivingEntity le) {
            le.setYHeadRot(p.getYHeadRot());
            le.setYBodyRot(p.yBodyRot);
        }
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.INVISIBILITY, 40, 0, false, false));
    }

    public static void removeDisguise(ServerPlayer p) {
        Entity d = DISGUISES.remove(p.getUUID());
        if (d != null) d.discard();
    }

    public static boolean isLiveDisguise(Entity e) {
        return DISGUISES.containsValue(e);
    }

    /** Pemilik dari mob bayangan ini, atau null. */
    public static ServerPlayer ownerOf(Entity disguise) {
        MinecraftServer server = disguise.level().getServer();
        if (server == null) return null;
        for (Map.Entry<UUID, Entity> en : DISGUISES.entrySet()) {
            if (en.getValue() == disguise) return server.getPlayerList().getPlayer(en.getKey());
        }
        return null;
    }

    // ------------------------------------------------------------------ gear (busur, crossbow, crystal)

    private static ItemStack tagged(Item item, int count) {
        ItemStack s = new ItemStack(item, count);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(GEAR_KEY, true);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return s;
    }

    private static boolean isGear(ItemStack s) {
        if (s.isEmpty()) return false;
        if (s.is(ModItems.POWER_CRYSTAL)) return true;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd != null && cd.contains(GEAR_KEY);
    }

    public static void clearGear(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isGear(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
        }
    }

    private static void giveGear(ServerPlayer p, String morphId) {
        Power pw = powerOf(morphId);
        if (pw == null) return;
        var inv = p.getInventory();
        if (pw.execute != null) inv.add(new ItemStack(ModItems.POWER_CRYSTAL));
        if (pw.weapon != null) {
            inv.add(tagged(pw.weapon, 1));
            inv.add(tagged(Items.ARROW, 64));
        }
    }

    // ------------------------------------------------------------------ power activation

    public static void activatePower(ServerPlayer p) {
        String id = MorphState.current(p);
        if (id.equals(Morphs.PLAYER)) {
            bar(p, "§7Kamu harus berubah (morph) dulu untuk memakai power.");
            return;
        }
        Power pw = powerOf(id);
        if (pw == null || pw.execute == null) {
            bar(p, "§7Morph ini tidak punya power aktif.");
            return;
        }
        MinecraftServer server = p.level().getServer();
        int now = server.getTickCount();

        // debounce: satu aksi fisik jangan memicu dua kali
        Integer last = LAST_USE.get(p.getUUID());
        if (last != null && now - last < 4) return;
        LAST_USE.put(p.getUUID(), now);

        int readyAt = COOLDOWNS.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).getOrDefault(id, 0);
        if (now < readyAt) {
            bar(p, "§c" + pw.name + " cooldown: " + (int) Math.ceil((readyAt - now) / 20.0) + "s");
            return;
        }
        try {
            pw.execute.run(p, (ServerLevel) p.level());
        } catch (Throwable t) {
            MorphX.LOGGER.warn("Power {} gagal: {}", id, t.toString());
            return;
        }
        COOLDOWNS.get(p.getUUID()).put(id, now + pw.cooldown);
        bar(p, "§a⚡ " + pw.name + "!");
    }

    /** Dipanggil saat pemain memukul makhluk lain (untuk Llama Spit). */
    public static void onMelee(ServerPlayer p, LivingEntity target) {
        String id = MorphState.current(p);
        Power pw = powerOf(id);
        if (pw == null || pw.onMelee == null) return;
        int now = p.level().getServer().getTickCount();
        var map = COOLDOWNS.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        if (now < map.getOrDefault(id, 0)) return;
        pw.onMelee.accept(p, target);
        map.put(id, now + pw.cooldown);
    }

    public static void startClimb(ServerPlayer p, int ticks) {
        CLIMB_UNTIL.put(p.getUUID(), p.level().getServer().getTickCount() + ticks);
    }

    public static void stopClimb(ServerPlayer p) { CLIMB_UNTIL.remove(p.getUUID()); }

    private static void bar(ServerPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }

    // ------------------------------------------------------------------ tick

    public static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            String id = MorphState.current(p);
            if (id.equals(Morphs.PLAYER)) {
                if (DISGUISES.containsKey(p.getUUID())) removeDisguise(p);
                continue;
            }
            Morphs.Morph morph = Morphs.byId(id);
            if (morph == null) { MorphState.setCurrent(p, Morphs.PLAYER); continue; }

            if (!p.isAlive() || p.isSpectator()) { removeDisguise(p); continue; }
            ensureDisguise(p, morph);

            Power pw = powerOf(id);
            if (pw == null) continue;

            // melayang (Ghast, Phantom, Vex, Blaze, Allay)
            if (pw.flight && now % 2 == 0) {
                if (p.onGround()) {
                    // di tanah: biasa saja
                } else if (p.isShiftKeyDown()) {
                    p.removeEffect(MobEffects.LEVITATION);
                    Fx.effect(p, MobEffects.SLOW_FALLING, 6, 0);
                } else {
                    p.removeEffect(MobEffects.SLOW_FALLING);
                    Fx.effect(p, MobEffects.LEVITATION, 4, 1);
                }
            }

            // wall climb (Spider)
            Integer until = CLIMB_UNTIL.get(p.getUUID());
            if (until != null) {
                if (now >= until) {
                    CLIMB_UNTIL.remove(p.getUUID());
                    p.removeEffect(MobEffects.LEVITATION);
                    Fx.effect(p, MobEffects.SLOW_FALLING, 60, 0);
                } else if (p.horizontalCollision) {
                    Fx.effect(p, MobEffects.SLOW_FALLING, 40, 0);
                    if (p.isShiftKeyDown() || p.getXRot() > 35) p.removeEffect(MobEffects.LEVITATION);
                    else Fx.effect(p, MobEffects.LEVITATION, 4, 2);
                }
            }

            // passive tiap 1 detik + isi ulang amunisi
            if (now % 20 == 0) {
                if (pw.passive != null) {
                    try { pw.passive.run(p, (ServerLevel) p.level()); } catch (Throwable ignored) {}
                }
                if (pw.weapon != null) topUpAmmo(p);
            }

            // HUD cooldown di action bar
            if (now % 5 == 0 && pw.execute != null && until == null) {
                int readyAt = COOLDOWNS.getOrDefault(p.getUUID(), Map.of()).getOrDefault(id, 0);
                int remaining = readyAt - now;
                if (remaining > 0) {
                    int filled = Math.max(0, Math.min(10, Math.round(10f * (1f - (float) remaining / pw.cooldown))));
                    bar(p, "§e" + pw.name + " §8[§a" + "█".repeat(filled) + "§8" + "█".repeat(10 - filled)
                            + "§8] §c" + String.format("%.1f", remaining / 20.0) + "s");
                }
            }
        }
        // buang bayangan yatim (pemilik sudah offline)
        Iterator<Map.Entry<UUID, Entity>> it = DISGUISES.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (server.getPlayerList().getPlayer(en.getKey()) == null) {
                en.getValue().discard();
                it.remove();
            }
        }
    }

    private static void topUpAmmo(ServerPlayer p) {
        int have = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (isGear(s) && s.is(Items.ARROW)) have += s.getCount();
        }
        if (have < 32) inv.add(tagged(Items.ARROW, 64 - have));
    }

    private MorphManager() {}
}
