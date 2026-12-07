package com.morphx;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public class MorphX implements ModInitializer {
    public static final String MOD_ID = "morphx";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.init();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(ModItems.SOUL_STONE);
            entries.accept(ModItems.POWER_CRYSTAL);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> MorphCommand.register(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(MorphManager::tick);

        // 1) Mob dibunuh pemain yang membawa Soul Stone -> morph terbuka.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getEntity() instanceof ServerPlayer killer && hasSoulStone(killer)) {
                var morph = Morphs.byType(entity.getType());
                if (morph != null && !MorphManager.isLiveDisguise(entity)) {
                    if (MorphState.unlock(killer, morph.id())) {
                        killer.sendSystemMessage(Component.literal("§aMorph baru terbuka: §e" + morph.displayName()));
                    }
                }
            }
        });

        // 2) Pemain mati: lepas morph + gear SEBELUM item dijatuhkan.
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer p) MorphManager.setMorph(p, Morphs.PLAYER);
            return true;
        });

        // 3) Mob bayangan kena damage -> teruskan ke pemilik (panah, pukulan, api, dll).
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float amount) -> {
            if (entity.getTags().contains(MorphManager.DISGUISE_TAG)) {
                ServerPlayer owner = MorphManager.ownerOf(entity);
                if (owner != null && source.getEntity() != owner) {
                    owner.hurtServer((net.minecraft.server.level.ServerLevel) owner.level(), source, amount);
                }
                return false;
            }
            return true;
        });

        // 4) Pemain memukul -> power Llama (spit otomatis).
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (source.getEntity() instanceof ServerPlayer attacker && entity != attacker) {
                MorphManager.onMelee(attacker, entity);
            }
        });

        // 5) Bersihkan mob bayangan yang tertinggal di world (crash / server dimatikan paksa).
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity.getTags().contains(MorphManager.DISGUISE_TAG) && !MorphManager.isLiveDisguise(entity)) {
                entity.discard();
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> {
            MorphState.setCurrent(newP, Morphs.PLAYER);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> MorphManager.onDisconnect(handler.player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            // selalu mulai sesi sebagai pemain normal (sama seperti reset saat join di addon asli)
            MorphManager.resetPlayer(handler.player);
        });

        LOGGER.info("Mob Morph Ex dimuat (Minecraft 26.2).");
    }

    private static boolean hasSoulStone(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModItems.SOUL_STONE)) return true;
        }
        return false;
    }
}
