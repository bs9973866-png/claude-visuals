package dev.claude.visuals.pvp;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** /cv friend, /cv wp and /cv bind. These stay on the client. */
public final class Commands {
    private Commands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(literal("cv")
                .executes(c -> say(c.getSource(), "/cv friend add|del <ник>, /cv friend list\n"
                        + "/cv wp add|del <имя>, /cv wp list\n"
                        + "/cv bind <клавиша> <команда>, /cv unbind <клавиша>, /cv bind"))
                .then(literal("friend")
                        .then(literal("add").then(argument("name", StringArgumentType.word()).executes(c -> {
                            String name = StringArgumentType.getString(c, "name");
                            Data.get().friends.add(name);
                            Data.save();
                            return say(c.getSource(), "Друг добавлен: " + name);
                        })))
                        .then(literal("del").then(argument("name", StringArgumentType.word()).executes(c -> {
                            String name = StringArgumentType.getString(c, "name");
                            boolean removed = Data.get().friends.removeIf(name::equalsIgnoreCase);
                            Data.save();
                            return say(c.getSource(), removed ? "Удалён: " + name : "Нет такого друга: " + name);
                        })))
                        .then(literal("list").executes(c -> say(c.getSource(),
                                "Друзья: " + String.join(", ", Data.get().friends)))))
                .then(literal("wp")
                        .then(literal("add").then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            MinecraftClient mc = c.getSource().getClient();
                            var p = c.getSource().getPlayer();
                            String name = StringArgumentType.getString(c, "name");
                            Data.get().points.add(new Data.Point(name, Marks.world(mc), p.getBlockX(), p.getBlockY(),
                                    p.getBlockZ()));
                            Data.save();
                            return say(c.getSource(), "Метка «" + name + "» поставлена (включи модуль Waypoints)");
                        })))
                        .then(literal("del").then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            String name = StringArgumentType.getString(c, "name");
                            String here = Marks.world(c.getSource().getClient());
                            boolean removed = Data.get().points
                                    .removeIf(p -> p.world.equals(here) && p.name.equalsIgnoreCase(name));
                            Data.save();
                            return say(c.getSource(), removed ? "Метка удалена" : "Нет такой метки");
                        })))
                        .then(literal("list").executes(c -> {
                            String here = Marks.world(c.getSource().getClient());
                            StringBuilder out = new StringBuilder("Метки:");
                            for (Data.Point p : Data.get().points) {
                                if (p.world.equals(here)) {
                                    out.append('\n').append(p.name).append(": ").append(p.x).append(' ').append(p.y)
                                            .append(' ').append(p.z);
                                }
                            }
                            return say(c.getSource(), out.toString());
                        })))
                .then(literal("bind")
                        .executes(c -> say(c.getSource(), "Бинды: " + Data.get().commands))
                        .then(argument("key", StringArgumentType.word())
                                .then(argument("command", StringArgumentType.greedyString()).executes(c -> {
                                    String key = StringArgumentType.getString(c, "key").toLowerCase();
                                    if (Keys.code(key) == 0) {
                                        return say(c.getSource(), "Клавиша: буква, цифра или f1-f12");
                                    }
                                    String command = StringArgumentType.getString(c, "command");
                                    if (command.startsWith("/")) command = command.substring(1);
                                    Data.get().commands.put(key, command);
                                    Data.save();
                                    return say(c.getSource(), key + " → /" + command
                                            + " (включи модуль Command Binds)");
                                }))))
                .then(literal("unbind").then(argument("key", StringArgumentType.word()).executes(c -> {
                    Data.get().commands.remove(StringArgumentType.getString(c, "key").toLowerCase());
                    Data.save();
                    return say(c.getSource(), "Бинд убран");
                })))));
    }

    private static int say(FabricClientCommandSource source, String text) {
        source.sendFeedback(Text.literal(text));
        return 1;
    }
}
