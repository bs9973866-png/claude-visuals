package dev.claude.visuals.pvp;

import dev.claude.visuals.Input;
import dev.claude.visuals.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

/** Hold Left Alt to look around without turning the player. */
public final class Freelook {
    private Freelook() {}

    public static boolean active;
    public static float yaw, pitch;
    private static Perspective previous;

    public static void tick(MinecraftClient mc) {
        boolean want = Modules.FREELOOK.enabled && mc.player != null && mc.currentScreen == null
                && Input.key(GLFW.GLFW_KEY_LEFT_ALT);
        if (want && !active) {
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            previous = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!want && active) {
            mc.options.setPerspective(previous);
        }
        active = want;
    }

    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90, Math.min(90, pitch + (float) dy * 0.15f));
    }
}
