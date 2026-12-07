package com.morphx;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Data morph per-pemain: morph yang sudah dibuka + morph yang sedang dipakai. Tersimpan di world. */
public final class MorphState {
    public static final AttachmentType<List<String>> UNLOCKED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("morphx", "unlocked"),
            b -> b.initializer(ArrayList::new).persistent(Codec.STRING.listOf()).copyOnDeath());

    public static final AttachmentType<String> CURRENT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("morphx", "current"),
            b -> b.initializer(() -> Morphs.PLAYER).persistent(Codec.STRING));

    public static List<String> unlocked(ServerPlayer p) {
        return new ArrayList<>(p.getAttachedOrCreate(UNLOCKED));
    }

    public static boolean isUnlocked(ServerPlayer p, String id) {
        return p.isCreative() || p.getAttachedOrCreate(UNLOCKED).contains(id);
    }

    /** @return true kalau morph baru berhasil dibuka (belum pernah dimiliki). */
    public static boolean unlock(ServerPlayer p, String id) {
        List<String> list = unlocked(p);
        if (list.contains(id)) return false;
        list.add(id);
        p.setAttached(UNLOCKED, list);
        return true;
    }

    public static String current(ServerPlayer p) {
        return p.getAttachedOrCreate(CURRENT);
    }

    public static void setCurrent(ServerPlayer p, String id) {
        p.setAttached(CURRENT, id);
    }

    private MorphState() {}
}
