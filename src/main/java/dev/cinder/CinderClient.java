package dev.cinder;

import dev.cinder.hud.Notifications;
import dev.cinder.module.Module;
import dev.cinder.module.Modules;
import dev.cinder.screen.MainMenuScreen;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.screen.TitleScreen;
import dev.cinder.screen.ClickGuiScreen;
import dev.cinder.screen.HandEditorScreen;
import dev.cinder.screen.HudEditorScreen;
import dev.cinder.world.WorldFx;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class CinderClient implements ClientModInitializer {
    private static boolean openKeyWasDown;
    private static double lastX, lastZ;
    /** Horizontal speed in blocks per second. */
    public static double speed;

    @Override
    public void onInitializeClient() {
        Config.load();
        if (System.getenv("CINDER_ALL") != null) { // test only: every option on from startup
            for (Module m : Modules.ALL) {
                m.enabled = true;
                for (var s : m.settings) if (s.type == dev.cinder.module.Setting.Type.TOGGLE) s.value = 1;
            }
        }
        WorldFx.init();
        dev.cinder.pvp.Utility.init();
        dev.cinder.cosmetic.CosmeticsFeature.init();
    }

    private static final Set<Integer> heldBinds = new HashSet<>();

    private static void binds(MinecraftClient client) {
        for (Module m : Modules.ALL) {
            if (m.key == 0) continue;
            boolean down = Input.key(m.key);
            if (down && !heldBinds.contains(m.key) && client.currentScreen == null && client.player != null) {
                m.enabled = !m.enabled;
                Notifications.push(m);
                Config.save();
            }
        }
        for (Module m : Modules.ALL) {
            if (m.key == 0) continue;
            if (Input.key(m.key)) heldBinds.add(m.key);
            else heldBinds.remove(m.key);
        }
    }

    public static void tick(MinecraftClient client) {
        boolean down = Input.key(GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (down && !openKeyWasDown) {
            if (client.currentScreen == null && client.player != null) {
                client.setScreen(new ClickGuiScreen());
            } else if (client.currentScreen instanceof ClickGuiScreen || client.currentScreen instanceof HudEditorScreen
                    || client.currentScreen instanceof HandEditorScreen) {
                client.setScreen(null);
            }
        }
        openKeyWasDown = down;
        binds(client);
        dev.cinder.cosmetic.Emotes.tick(client);
        dev.cinder.pvp.Utility.tick(client);
        Modules.FPS_BOOST.tick(client);
        Modules.HIT_COLOR.tick(client);
        Modules.FULLBRIGHT.tick(client);
        if (client.world != null && Modules.TIME.enabled) {
            client.world.setTime(client.world.getTime(), Modules.TIME.time(), false);
        }
        // The automated game test needs the vanilla title screen.
        if (Modules.MAIN_MENU.enabled && client.currentScreen != null
                && client.currentScreen.getClass() == TitleScreen.class
                && System.getProperty("fabric.client.gametest") == null) {
            client.setScreen(new MainMenuScreen());
        }
        WorldFx.tick(client);

        if (client.player != null) {
            double x = client.player.getX(), z = client.player.getZ();
            double moved = Math.hypot(x - lastX, z - lastZ);
            speed = moved > 20 ? 0 : moved * 20; // ignore teleports
            lastX = x;
            lastZ = z;
            Modules.SPEED.sample((float) speed);
        }
    }
}
