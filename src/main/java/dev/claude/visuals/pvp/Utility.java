package dev.claude.visuals.pvp;

import dev.claude.visuals.Input;
import dev.claude.visuals.hud.Notifications;
import dev.claude.visuals.module.Modules;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

/** Toggle sprint and sneak, command binds, reconnect and mention alerts. */
public final class Utility {
    private Utility() {}

    private static boolean sprinting;
    private static Boolean oldSneakToggle;
    private static ServerInfo lastServer;
    private static Object lastWorld;
    private static final Set<String> held = new HashSet<>();

    public static void init() {
        Commands.register();
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || sender == null || sender.id().equals(mc.player.getUuid())) return;
            mention(mc, message.getString());
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!overlay && mc.player != null) {
                String text = message.getString();
                String own = mc.getSession().getUsername();
                // Plugin chat arrives as a system line; skip lines that start with our own name.
                if (!text.startsWith(own) && !text.startsWith("<" + own)) mention(mc, text);
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof DisconnectedScreen) || !Modules.RECONNECT.enabled || lastServer == null) return;
            ServerInfo server = lastServer;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Перезайти"),
                    button -> ConnectScreen.connect(new MultiplayerScreen(new TitleScreen()), client,
                            ServerAddress.parse(server.address), server, false, null))
                    .dimensions(width / 2 - 100, height - 30, 200, 20).build());
        });
    }

    private static void mention(MinecraftClient mc, String text) {
        if (Modules.CHAT.enabled && Modules.CHAT.mentions()
                && text.toLowerCase().contains(mc.getSession().getUsername().toLowerCase())) {
            Notifications.info("Тебя упомянули", text.length() > 26 ? text.substring(0, 26) + "…" : text);
            Sounds.play("bell", 0.7f);
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world != lastWorld) {
            lastWorld = mc.world;
            Combat.reset();
            Tps.reset();
        }
        if (mc.getCurrentServerEntry() != null) lastServer = mc.getCurrentServerEntry();

        if (Modules.TOGGLE_SNEAK.enabled && oldSneakToggle == null) {
            oldSneakToggle = mc.options.getSneakToggled().getValue();
            mc.options.getSneakToggled().setValue(true);
        } else if (!Modules.TOGGLE_SNEAK.enabled && oldSneakToggle != null) {
            mc.options.getSneakToggled().setValue(oldSneakToggle);
            oldSneakToggle = null;
        }

        boolean sprint = Modules.TOGGLE_SPRINT.enabled && mc.player != null && mc.currentScreen == null
                && !mc.options.getSprintToggled().getValue();
        if (sprint) mc.options.sprintKey.setPressed(true);
        else if (sprinting) mc.options.sprintKey.setPressed(false);
        sprinting = sprint;

        Combat.tick(mc);
        Marks.tick(mc);
        Freelook.tick(mc);
        commands(mc);
    }

    private static void commands(MinecraftClient mc) {
        if (!Modules.COMMAND_BINDS.enabled) return;
        for (var bind : Data.get().commands.entrySet()) {
            int code = Keys.code(bind.getKey());
            boolean down = code != 0 && Input.key(code);
            if (!down) {
                held.remove(bind.getKey());
            } else if (held.add(bind.getKey()) && mc.currentScreen == null && mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendChatCommand(bind.getValue());
            }
        }
    }
}
