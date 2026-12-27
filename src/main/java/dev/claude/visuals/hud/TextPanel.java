package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;

/** A one-line panel made of "label value" pairs. */
abstract class TextPanel extends HudElement {
    TextPanel(String id, String name, String description, boolean enabled, float x, float y) {
        super(id, name, description, enabled, x, y);
    }

    /** Pairs of {label, value}. */
    abstract String[][] parts();

    @Override
    public float width(Gfx g, float k) {
        float w = 12 * k;
        for (String[] p : parts()) {
            w += g.textWidth(p[0], 14 * k, false) + 5 * k + g.textWidth(p[1], 16 * k, true) + 12 * k;
        }
        return w;
    }

    @Override
    public float height(Gfx g, float k) {
        return 32 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float h = height(g, k), cy = y + h / 2;
        panel(g, x, y, width(g, k), h, k);
        float tx = x + 12 * k;
        for (String[] p : parts()) {
            g.text(p[0], tx, cy, 14 * k, false, Theme.MUTED);
            tx += g.textWidth(p[0], 14 * k, false) + 5 * k;
            g.text(p[1], tx, cy, 16 * k, true, Theme.TEXT);
            tx += g.textWidth(p[1], 16 * k, true) + 12 * k;
        }
    }
}
