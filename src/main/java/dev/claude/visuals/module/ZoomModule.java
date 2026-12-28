package dev.claude.visuals.module;

import dev.claude.visuals.Input;
import dev.claude.visuals.render.Anim;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class ZoomModule extends Module {
    private final Setting amount = add(Setting.slider("amount", "Приближение, x", 4, 2, 10, 0.5f));
    private final Anim anim = new Anim();

    ZoomModule() {
        super("zoom", "Zoom", "Приближение на C", Category.VISUALS, true);
    }

    /** Mouse wheel while zooming changes the zoom; returns true if it was used. */
    public boolean scroll(double amountScrolled) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.currentScreen != null || !Input.key(GLFW.GLFW_KEY_C)) return false;
        amount.set(amount.value + (float) Math.signum(amountScrolled) * 0.5f);
        return true;
    }

    public float factor() {
        boolean held = enabled && MinecraftClient.getInstance().currentScreen == null && Input.key(GLFW.GLFW_KEY_C);
        return 1 + (amount.value - 1) * anim.to(held ? 1 : 0, Theme.speed());
    }
}
