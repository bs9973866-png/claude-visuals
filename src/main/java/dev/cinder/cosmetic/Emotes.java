package dev.cinder.cosmetic;

import dev.cinder.Input;
import dev.cinder.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import org.lwjgl.glfw.GLFW;

/** Poses the player model for a few seconds, seen from the front. */
public final class Emotes {
    private Emotes() {}

    private static final long LENGTH_MS = 6000;
    private static int current;
    private static long started;
    private static Perspective before;
    private static boolean keyWasDown;

    public static boolean playing() {
        return current > 0;
    }

    public static void play(int emote) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || emote <= 0) return;
        if (current == 0) before = mc.options.getPerspective();
        current = emote;
        started = System.currentTimeMillis();
        mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
    }

    private static void stop(MinecraftClient mc) {
        current = 0;
        if (before != null) mc.options.setPerspective(before);
    }

    public static void tick(MinecraftClient mc) {
        boolean key = Input.key(GLFW.GLFW_KEY_B);
        if (key && !keyWasDown && mc.currentScreen == null && mc.player != null && Modules.COSMETICS.enabled) {
            if (current > 0) stop(mc);
            else play((int) Modules.COSMETICS.emote.value);
        }
        keyWasDown = key;
        if (current == 0) return;
        if (mc.player == null) {
            stop(mc);
            return;
        }
        boolean moved = mc.currentScreen == null && (mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed() || mc.options.jumpKey.isPressed()
                || mc.options.attackKey.isPressed());
        if (moved || System.currentTimeMillis() - started > LENGTH_MS) stop(mc);
    }

    public static void pose(BipedEntityModel<?> m) {
        float t = (System.currentTimeMillis() - started) / 1000f;
        float beat = (float) Math.sin(t * 7);
        switch (current) {
            case 1 -> {
                m.rightArm.pitch = -1.5f + beat * 0.9f;
                m.leftArm.pitch = -1.5f - beat * 0.9f;
                m.rightArm.roll = 0.3f;
                m.leftArm.roll = -0.3f;
                m.body.yaw = beat * 0.25f;
                m.head.roll = beat * 0.2f;
                m.rightLeg.pitch = Math.max(0, beat) * -0.6f;
                m.leftLeg.pitch = Math.max(0, -beat) * -0.6f;
            }
            case 2 -> {
                m.rightArm.pitch = 0;
                m.rightArm.roll = 2.5f + (float) Math.sin(t * 9) * 0.35f;
                m.head.roll = 0.15f;
            }
            case 3 -> {
                float up = 2.7f + (float) Math.sin(t * 10) * 0.2f;
                m.rightArm.pitch = 0;
                m.leftArm.pitch = 0;
                m.rightArm.roll = up;
                m.leftArm.roll = -up;
                m.head.pitch = -0.3f;
            }
            case 4 -> {
                m.rightArm.pitch = -1.7f;
                m.rightArm.yaw = -0.9f;
                m.leftArm.pitch = 0;
                m.leftArm.roll = -2.2f;
                m.head.pitch = 0.55f;
                m.head.yaw = -0.5f;
            }
            default -> {}
        }
    }
}
