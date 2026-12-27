package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;

public final class WatermarkElement extends HudElement {
    public WatermarkElement() {
        super("watermark", "Watermark", "Название клиента", true, 0.008f, 0.012f);
    }

    @Override
    public float width(Gfx g, float k) {
        return 38 * k + g.textWidth("Claude", 18 * k, true) + 6 * k + g.textWidth("visuals", 18 * k, false) + 14 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 36 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float h = height(g, k), cy = y + h / 2;
        panel(g, x, y, width(g, k), h, k);
        float pulse = (float) (Math.sin(System.currentTimeMillis() / 600.0) * 0.5 + 0.5);
        g.circle(x + 20 * k, cy, (8 + pulse * 1.5f) * k, (Theme.accent() & 0xFFFFFF) | 0x44000000);
        g.circle(x + 20 * k, cy, 5 * k, Theme.accent());
        float tx = x + 38 * k;
        g.text("Claude", tx, cy, 18 * k, true, Theme.TEXT);
        g.text("visuals", tx + g.textWidth("Claude", 18 * k, true) + 6 * k, cy, 18 * k, false, Theme.accent());
    }
}
