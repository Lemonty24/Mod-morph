package com.morphx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.entity.EntityType;

/**
 * Daftar morph yang bisa dimainkan di Java. Disalin dari morph_item.js (addon Bedrock),
 * khusus mob vanilla. Mob custom (dinosaurus, naga, mech, dll) belum di-port - lihat README.
 */
public final class Morphs {
    public record Morph(String id, EntityType<?> type) {
        public String displayName() {
            StringBuilder sb = new StringBuilder();
            for (String part : id.split("_")) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
            return sb.toString();
        }
    }

    public static final String PLAYER = "player";

    public static final List<Morph> ALL = new ArrayList<>();
    private static final Map<String, Morph> BY_ID = new HashMap<>();
    private static final Map<EntityType<?>, Morph> BY_TYPE = new HashMap<>();

    private static void add(String id, EntityType<?> type) {
        Morph m = new Morph(id, type);
        ALL.add(m);
        BY_ID.put(id, m);
        BY_TYPE.put(type, m);
    }

    static {
        add("cat", EntityType.CAT);
        add("cow", EntityType.COW);
        add("chicken", EntityType.CHICKEN);
        add("creeper", EntityType.CREEPER);
        add("drowned", EntityType.DROWNED);
        add("enderman", EntityType.ENDERMAN);
        add("ghast", EntityType.GHAST);
        add("goat", EntityType.GOAT);
        add("husk", EntityType.HUSK);
        add("iron_golem", EntityType.IRON_GOLEM);
        add("llama", EntityType.LLAMA);
        add("panda", EntityType.PANDA);
        add("pig", EntityType.PIG);
        add("piglin", EntityType.PIGLIN);
        add("pillager", EntityType.PILLAGER);
        add("sheep", EntityType.SHEEP);
        add("skeleton", EntityType.SKELETON);
        add("slime", EntityType.SLIME);
        add("snow_golem", EntityType.SNOW_GOLEM);
        add("stray", EntityType.STRAY);
        add("vex", EntityType.VEX);
        add("vindicator", EntityType.VINDICATOR);
        add("wandering_trader", EntityType.WANDERING_TRADER);
        add("warden", EntityType.WARDEN);
        add("zoglin", EntityType.ZOGLIN);
        add("witch", EntityType.WITCH);
        add("wither", EntityType.WITHER);
        add("zombie", EntityType.ZOMBIE);
        add("zombie_villager", EntityType.ZOMBIE_VILLAGER);
        add("allay", EntityType.ALLAY);
        add("spider", EntityType.SPIDER);
        add("blaze", EntityType.BLAZE);
        add("phantom", EntityType.PHANTOM);
        add("dolphin", EntityType.DOLPHIN);
    }

    public static Morph byId(String id) { return BY_ID.get(id); }
    public static Morph byType(EntityType<?> type) { return BY_TYPE.get(type); }

    private Morphs() {}
}
