package dev.claude.visuals.hud;

import dev.claude.visuals.ClaudeVisuals;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import java.util.Locale;

public final class SpeedElement extends HudElement {
    private final float[] history = new float[21];
    private final Anim shown = new Anim();

    public SpeedElement() {
        super("speed", "Speed", "Скорость с графиком", true, 0.008f, 0.9f);
    }

    public void sample(float speed) {
        System.arraycopy(history, 1, history, 0, history.length - 1);
        history[history.length - 1] = speed;
    }

    @Override
    public float width(Gfx g, float k) {
        return 150 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 64 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        panel(g, x, y, width(g, k), height(g, k), k);
        float value = shown.to((float) ClaudeVisuals.speed, Theme.speed());
        g.text("Speed", x + 12 * k, y + 16 * k, 14 * k, false, Theme.MUTED);
        String s = String.format(Locale.ROOT, "%.1f b/s", value);
        g.text(s, x + width(g, k) - 12 * k - g.textWidth(s, 16 * k, true), y + 16 * k, 16 * k, true, Theme.TEXT);

        float max = 8;
        for (float v : history) max = Math.max(max, v);
        float bar = 126 * k / history.length;
        for (int i = 0; i < history.length; i++) {
            float h = Math.max(2 * k, history[i] / max * 26 * k);
            g.rect(x + 12 * k + i * bar, y + 54 * k - h, Math.max(1, bar - k), h, Theme.accent());
        }
    }
}
