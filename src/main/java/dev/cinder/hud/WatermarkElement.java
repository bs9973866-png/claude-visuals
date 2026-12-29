package dev.cinder.hud;

import dev.cinder.module.HudElement;
import dev.cinder.module.Theme;
import dev.cinder.render.Gfx;

public final class WatermarkElement extends HudElement {
    public WatermarkElement() {
        super("watermark", "Watermark", "Название клиента", true, 0.008f, 0.012f);
    }

    @Override
    public float width(Gfx g, float k) {
        return 38 * k + g.titleWidth("CINDER", 16 * k) + 14 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 36 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float h = height(g, k), cy = y + h / 2;
        panel(g, x, y, width(g, k), h, k);
        g.logo(x + 20 * k, cy, 26 * k);
        // The gradient slowly breathes between the two theme colours.
        float t = (float) (Math.sin(System.currentTimeMillis() / 900.0) * 0.5 + 0.5);
        g.title("CINDER", x + 37 * k, cy, 16 * k, Theme.gradient(t), Theme.gradient(1 - t));
    }
}
