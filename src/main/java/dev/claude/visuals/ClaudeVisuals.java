package dev.claude.visuals;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.screen.ClickGuiScreen;
import dev.claude.visuals.screen.HandEditorScreen;
import dev.claude.visuals.screen.HudEditorScreen;
import dev.claude.visuals.world.WorldFx;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class ClaudeVisuals implements ClientModInitializer {
    private static boolean openKeyWasDown;
    private static double lastX, lastZ;
    /** Horizontal speed in blocks per second. */
    public static double speed;

    @Override
    public void onInitializeClient() {
        Config.load();
        WorldFx.init();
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
