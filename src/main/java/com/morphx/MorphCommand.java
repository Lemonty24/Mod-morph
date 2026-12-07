package com.morphx;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** /morph <nama> | /morph list | /morph menu | /morph reset  -  alternatif selain menu. */
public final class MorphCommand {
    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("morph")
                .then(Commands.literal("list").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    StringBuilder sb = new StringBuilder("§6Morph: ");
                    for (Morphs.Morph m : Morphs.ALL) {
                        sb.append(MorphState.isUnlocked(p, m.id()) ? "§a" : "§c").append(m.id()).append("§7, ");
                    }
                    p.sendSystemMessage(Component.literal(sb.toString()));
                    return 1;
                }))
                .then(Commands.literal("menu").executes(c -> {
                    MorphMenu.open(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("reset").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    MorphManager.setMorph(p, Morphs.PLAYER);
                    p.sendSystemMessage(Component.literal("§aKembali jadi pemain normal."));
                    return 1;
                }))
                .then(Commands.argument("nama", StringArgumentType.word())
                        .suggests((ctx, b) -> {
                            for (Morphs.Morph m : Morphs.ALL) b.suggest(m.id());
                            return b.buildFuture();
                        })
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            String id = StringArgumentType.getString(c, "nama");
                            if (Morphs.byId(id) == null) {
                                p.sendSystemMessage(Component.literal("§cMorph tidak dikenal: " + id));
                                return 0;
                            }
                            if (!MorphState.isUnlocked(p, id)) {
                                p.sendSystemMessage(Component.literal("§cBelum dikoleksi. Bunuh mob itu dengan Soul Stone di inventory."));
                                return 0;
                            }
                            MorphManager.setMorph(p, id);
                            p.sendSystemMessage(Component.literal("§aBerhasil berubah jadi " + id + "!"));
                            return 1;
                        })));
    }

    private MorphCommand() {}
}
