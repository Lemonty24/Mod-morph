package com.morphx;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class ModItems {

    /** Soul Stone: klik kanan = buka menu morph, sneak + klik kanan = pakai power. */
    public static class SoulStoneItem extends Item {
        public SoulStoneItem(Properties props) { super(props); }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
            if (sp.isShiftKeyDown()) MorphManager.activatePower(sp);
            else MorphMenu.open(sp);
            return InteractionResult.SUCCESS;
        }
    }

    /** Power Crystal: satu klik = pakai power morph yang sedang aktif. */
    public static class PowerCrystalItem extends Item {
        public PowerCrystalItem(Properties props) { super(props); }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
            MorphManager.activatePower(sp);
            return InteractionResult.SUCCESS;
        }
    }

    public static Item SOUL_STONE;
    public static Item POWER_CRYSTAL;

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("morphx", name));
        Item item = factory.apply(props.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        SOUL_STONE = register("soul_stone", SoulStoneItem::new, new Item.Properties().stacksTo(1));
        POWER_CRYSTAL = register("power_crystal", PowerCrystalItem::new, new Item.Properties().stacksTo(1));
    }

    private ModItems() {}
}
