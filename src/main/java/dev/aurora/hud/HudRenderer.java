package dev.aurora.hud;

import dev.aurora.module.HudElement;
import dev.aurora.module.Module;
import dev.aurora.module.Modules;
import dev.aurora.module.Theme;
import dev.aurora.render.Gfx;
import dev.aurora.screen.HudEditorScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudRenderer {
    /** CPU time of the last HUD frame, for profiling. */
    public static long nanos;

    private HudRenderer() {}

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof HudEditorScreen) return;
        long start = System.nanoTime();
        Modules.KEYSTROKES.poll();
        Gfx g = Gfx.begin(context);
        float k = Theme.scale(g.height);
        animate();
        if (Modules.ATMOSPHERE.enabled && Modules.ATMOSPHERE.frost.on()) {
            float edge = g.height * 0.16f;
            g.gradient(0, 0, g.width, edge, 0x38CFE4FF, 0x00CFE4FF);
            g.gradient(0, g.height - edge, g.width, edge, 0x00CFE4FF, 0x38CFE4FF);
        }
        ScreenEffects.draw(g, k);
        DamageNumbers.draw(g, k);
        WorldLabels.draw(g, k);
        for (Module m : Modules.ALL) {
            if (!(m instanceof HudElement element)) continue;
            float t = m.visibility.value;
            if (t < 0.01f) continue;
            g.alpha = t;
            element.draw(g, element.x(g, k), element.y(g, k) + (1 - t) * 14 * k, k);
        }
        g.alpha = 1;
        if (Modules.CROSSHAIR.enabled) Modules.CROSSHAIR.draw(g, k);
        Notifications.draw(g, k);
        g.end();
        nanos = System.nanoTime() - start;
    }

    public static void animate() {
        for (Module m : Modules.ALL) m.visibility.to(m.enabled ? 1 : 0, Theme.speed());
    }
}
