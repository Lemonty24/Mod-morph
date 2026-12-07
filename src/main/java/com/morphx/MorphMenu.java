package com.morphx;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Menu morph berbentuk chest GUI (server-side), jadi pemain Java vanilla bisa memakainya
 * tanpa mod di client. Hijau = sudah dikoleksi, merah = belum.
 */
public class MorphMenu extends ChestMenu {
    private final List<String> ids;

    private MorphMenu(int syncId, Inventory inv, SimpleContainer container, List<String> ids) {
        super(MenuType.GENERIC_9x6, syncId, inv, container, 6);
        this.ids = ids;
    }

    public static void open(ServerPlayer player) {
        SimpleContainer container = new SimpleContainer(54);
        List<String> ids = new ArrayList<>();
        ids.add(Morphs.PLAYER);
        for (Morphs.Morph m : Morphs.ALL) ids.add(m.id());

        String current = MorphState.current(player);
        for (int i = 0; i < ids.size() && i < 54; i++) {
            String id = ids.get(i);
            boolean open = id.equals(Morphs.PLAYER) || MorphState.isUnlocked(player, id);
            String label = id.equals(Morphs.PLAYER) ? "Player (normal)" : Morphs.byId(id).displayName();
            ItemStack icon = new ItemStack(iconFor(id));
            String color = id.equals(current) ? "§e" : (open ? "§a" : "§c");
            icon.set(DataComponents.CUSTOM_NAME, Component.literal(color + label)
                    .withStyle(s -> s.withItalic(false)));
            container.setItem(i, icon);
        }
        player.openMenu(new SimpleMenuProvider(
                (syncId, inv, p) -> new MorphMenu(syncId, inv, container, ids),
                Component.literal("Mob Morph Ex")));
    }

    private static Item iconFor(String id) {
        if (id.equals(Morphs.PLAYER)) return Items.PLAYER_HEAD;
        Item egg = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id + "_spawn_egg"));
        return egg == Items.AIR ? Items.PAPER : egg;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < 54) {
            if (player instanceof ServerPlayer sp && slotId < ids.size()) {
                String id = ids.get(slotId);
                if (id.equals(Morphs.PLAYER) || MorphState.isUnlocked(sp, id)) {
                    MorphManager.setMorph(sp, id);
                    sp.sendSystemMessage(Component.literal("§aBerhasil berubah!"));
                    sp.closeContainer();
                } else {
                    sp.sendSystemMessage(Component.literal("§cKoleksi mob ini dulu (bunuh dengan Soul Stone di inventory)."));
                }
            }
            return; // jangan biarkan item diambil
        }
        // slot inventory pemain sendiri: diabaikan juga supaya tidak ada duplikasi/shift-click
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
