package dev.claude.visuals.module;

import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;

/** Replaces the vanilla crosshair (see InGameHudMixin). */
public final class CrosshairModule extends Module {
    private final Setting length = add(Setting.slider("length", "Длина", 7, 2, 20, 1));
    private final Setting thickness = add(Setting.slider("thickness", "Толщина", 2, 1, 6, 1));
    private final Setting gap = add(Setting.slider("gap", "Отступ", 4, 0, 14, 1));
    private final Setting dot = add(Setting.toggle("dot", "Точка в центре", false));
    private final Setting accent = add(Setting.toggle("accent", "Цвет акцента", true));
    private final Setting cooldown = add(Setting.toggle("cooldown", "Шкала удара", true));

    CrosshairModule() {
        super("crosshair", "Crosshair", "Свой прицел", Category.VISUALS, true);
    }

    public void draw(Gfx g, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = g.width / 2, cy = g.height / 2;
        int t = Math.max(1, Math.round(thickness.value * k));
        int len = Math.round(length.value * k);
        int space = Math.round(gap.value * k);
        int color = accent.on() ? Theme.accent() : 0xFFFFFFFF;
        int half = t / 2;
        bar(g, cx - half, cy - space - len, t, len, color);
        bar(g, cx - half, cy + space, t, len, color);
        bar(g, cx - space - len, cy - half, len, t, color);
        bar(g, cx + space, cy - half, len, t, color);
        if (dot.on()) bar(g, cx - half, cy - half, t, t, color);

        float progress = mc.player.getAttackCooldownProgress(0);
        if (cooldown.on() && progress < 1) {
            float w = 24 * k, y = cy + space + len + 6 * k;
            g.round(cx - w / 2, y, w, 4 * k, 2 * k, 0x90000000);
            g.round(cx - w / 2, y, w * progress, 4 * k, 2 * k, color);
        }
    }

    private static void bar(Gfx g, int x, int y, int w, int h, int color) {
        g.rect(x - 1, y - 1, w + 2, h + 2, 0x90000000);
        g.rect(x, y, w, h, color);
    }
}
