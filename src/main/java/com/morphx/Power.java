package com.morphx;

import java.util.function.BiConsumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** Satu kekuatan morph. Semua field opsional kecuali name. */
public final class Power {
    @FunctionalInterface
    public interface Exec { void run(ServerPlayer player, ServerLevel level); }

    public final String name;
    public int cooldown = 0;          // tick (20 tick = 1 detik)
    public boolean flight = false;    // melayang: di udara = naik, sneak = turun
    public Exec execute;              // dijalankan saat Power Crystal dipakai
    public Exec passive;              // dijalankan tiap 1 detik selama morph aktif
    public Exec cleanup;              // dijalankan saat ganti morph / mati
    public BiConsumer<ServerPlayer, LivingEntity> onMelee; // dipicu saat memukul (Llama)
    public Item weapon;               // senjata tak terbatas (busur / crossbow)

    public Power(String name) { this.name = name; }

    public Power cd(int ticks) { this.cooldown = ticks; return this; }
    public Power flies() { this.flight = true; return this; }
    public Power exec(Exec e) { this.execute = e; return this; }
    public Power passive(Exec e) { this.passive = e; return this; }
    public Power cleanup(Exec e) { this.cleanup = e; return this; }
    public Power melee(BiConsumer<ServerPlayer, LivingEntity> e) { this.onMelee = e; return this; }
    public Power weapon(Item i) { this.weapon = i; return this; }
}
