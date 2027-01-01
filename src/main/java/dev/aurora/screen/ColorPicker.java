package dev.aurora.screen;

import dev.aurora.module.Setting;
import dev.aurora.module.Theme;
import dev.aurora.render.Gfx;
import java.awt.Color;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;

/** Saturation/brightness square, hue bar, quick swatches and hex copy and paste. */
final class ColorPicker {
    private static final int[] SWATCHES = {0xFF6A2B, 0xFFC247, 0xE5304F, 0xFF4FD8, 0x8B5CFF, 0x3D8BFF, 0x2EE6C8,
            0x62E04F, 0xFFFFFF, 0x8E8E9A};

    private final Map<Setting, float[]> hsv = new HashMap<>();
    private Setting dragging;
    private boolean draggingHue;

    static float height(float k) {
        return 192 * k;
    }

    /** Hue is remembered separately, otherwise it is lost on black and grey. */
    private float[] state(Setting s) {
        float[] h = hsv.get(s);
        if (h == null || (Color.HSBtoRGB(h[0], h[1], h[2]) & 0xFFFFFF) != (s.rgb() & 0xFFFFFF)) {
            int c = s.rgb();
            h = Color.RGBtoHSB((c >> 16) & 255, (c >> 8) & 255, c & 255, null);
            hsv.put(s, h);
        }
        return h;
    }

    void draw(Gfx g, BaseScreen screen, Setting s, float x, float y, float w, float k) {
        if (!screen.leftDown) dragging = null;
        float[] h = state(s);
        float sh = 92 * k, hy = y + sh + 8 * k, hh = 12 * k;
        if (screen.leftClicked && screen.over(x, y, w, sh)) {
            dragging = s;
            draggingHue = false;
        }
        if (screen.leftClicked && screen.over(x, hy - 3 * k, w, hh + 6 * k)) {
            dragging = s;
            draggingHue = true;
        }
        if (dragging == s) {
            if (draggingHue) {
                h[0] = clamp((screen.mx - x) / w) * 0.999f;
            } else {
                h[1] = clamp((screen.mx - x) / w);
                h[2] = 1 - clamp((screen.my - y) / sh);
            }
            s.value = Color.HSBtoRGB(h[0], h[1], h[2]) & 0xFFFFFF;
        }

        int columns = 40;
        for (int i = 0; i < columns; i++) {
            float left = x + w * i / columns, right = x + w * (i + 1) / columns;
            int top = Color.HSBtoRGB(h[0], (i + 0.5f) / columns, 1);
            g.gradient(left, y, right - left + 0.5f, sh, top, 0xFF000000);
        }
        for (int i = 0; i < 36; i++) {
            float left = x + w * i / 36, right = x + w * (i + 1) / 36;
            g.rect(left, hy, right - left + 0.5f, hh, Color.HSBtoRGB(i / 36f, 0.9f, 1));
        }
        float px = x + h[1] * w, py = y + (1 - h[2]) * sh;
        g.circle(px, py, 6 * k, 0xFFFFFFFF);
        g.circle(px, py, 4 * k, s.rgb());
        g.round(x + h[0] * w - 3 * k, hy - 3 * k, 6 * k, hh + 6 * k, 3 * k, 0xFFFFFFFF);

        float sy = hy + hh + 14 * k, step = w / SWATCHES.length;
        for (int i = 0; i < SWATCHES.length; i++) {
            float cx = x + step * (i + 0.5f);
            g.circle(cx, sy, Math.min(8 * k, step / 2 - 1), 0xFF000000 | SWATCHES[i]);
            if (screen.leftClicked && screen.over(cx - step / 2, sy - 9 * k, step, 18 * k)) s.value = SWATCHES[i];
        }

        float by = sy + 16 * k, third = (w - 8 * k) / 3;
        String hex = String.format(Locale.ROOT, "#%06X", s.rgb() & 0xFFFFFF);
        g.round(x, by, third, 24 * k, 4 * k, s.rgb());
        g.textCentered(hex, x + third / 2, by + 12 * k, 12 * k, true, Theme.on(s.rgb()));
        if (button(g, screen, "Копия", x + third + 4 * k, by, third, k)) {
            MinecraftClient.getInstance().keyboard.setClipboard(hex);
        }
        if (button(g, screen, "Вставить", x + (third + 4 * k) * 2, by, third, k)) {
            String text = MinecraftClient.getInstance().keyboard.getClipboard().trim().replace("#", "");
            if (text.matches("[0-9a-fA-F]{6}")) s.value = Integer.parseInt(text, 16);
        }
    }

    private static boolean button(Gfx g, BaseScreen screen, String label, float x, float y, float w, float k) {
        boolean hover = screen.over(x, y, w, 24 * k);
        g.round(x, y, w, 24 * k, 4 * k, hover ? Theme.CARD_HOVER : Theme.CARD);
        g.textCentered(label, x + w / 2, y + 12 * k, 12 * k, true, Theme.TEXT);
        return hover && screen.leftClicked;
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }
}
