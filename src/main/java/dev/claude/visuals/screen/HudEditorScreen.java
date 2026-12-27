package dev.claude.visuals.screen;

import dev.claude.visuals.hud.HudRenderer;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;

public final class HudEditorScreen extends BaseScreen {
    private HudElement dragging;
    private float grabX, grabY;

    public HudEditorScreen() {
        super("HUD Editor");
    }

    @Override
    protected void draw(Gfx g, float k) {
        HudRenderer.animate();
        float fade = g.alpha;
        g.rect(0, 0, g.width, g.height, 0x55000000);
        if (!leftDown) dragging = null;

        if (dragging != null) {
            float w = dragging.width(g, k), h = dragging.height(g, k);
            float nx = snap(g, mx - grabX, w, g.width, k, true);
            float ny = snap(g, my - grabY, h, g.height, k, false);
            dragging.fx = clamp(nx / Math.max(1, g.width - w));
            dragging.fy = clamp(ny / Math.max(1, g.height - h));
        }

        HudElement hovered = null;
        for (Module m : Modules.ALL) {
            if (m instanceof HudElement e && over(e.x(g, k), e.y(g, k), e.width(g, k), e.height(g, k))) hovered = e;
        }

        for (Module m : Modules.ALL) {
            if (!(m instanceof HudElement e)) continue;
            float x = e.x(g, k), y = e.y(g, k), w = e.width(g, k), h = e.height(g, k);
            boolean focus = e == dragging || (dragging == null && e == hovered);
            if (focus) {
                g.alpha = fade;
                g.round(x - 3 * k, y - 3 * k, w + 6 * k, h + 6 * k, (Theme.ROUNDING.value + 3) * k, Theme.accent());
            }
            g.alpha = fade * (0.35f + 0.65f * m.visibility.value);
            e.draw(g, x, y, k);
        }
        g.alpha = fade;

        float bw = 130 * k, bh = 38 * k, gap = 10 * k;
        float bx = g.width / 2f - bw - gap / 2, by = g.height / 2f + 30 * k;
        g.textCentered("Перетаскивай элементы. ПКМ: вкл/выкл", g.width / 2f, g.height / 2f, 18 * k, true, Theme.TEXT);
        boolean reset = button(g, "Сбросить", bx, by, bw, bh, Theme.CARD, k);
        boolean done = button(g, "Готово", bx + bw + gap, by, bw, bh, Theme.accent(), k);

        if (leftClicked && reset) {
            for (Module m : Modules.ALL) {
                if (m instanceof HudElement e) {
                    e.fx = e.defaultX;
                    e.fy = e.defaultY;
                }
            }
        } else if (leftClicked && done) {
            client.setScreen(new ClickGuiScreen());
        } else if (leftClicked && hovered != null) {
            dragging = hovered;
            grabX = mx - hovered.x(g, k);
            grabY = my - hovered.y(g, k);
        } else if (rightClicked && hovered != null) {
            hovered.enabled = !hovered.enabled;
        }
    }

    private boolean button(Gfx g, String label, float x, float y, float w, float h, int color, float k) {
        boolean hover = over(x, y, w, h);
        g.round(x, y - (hover ? 2 * k : 0), w, h, 10 * k, color);
        g.textCentered(label, x + w / 2, y + h / 2 - (hover ? 2 * k : 0), 16 * k, true, Theme.TEXT);
        return hover;
    }

    /** Snaps to screen edges (with a margin) and the centre line. */
    private float snap(Gfx g, float pos, float size, float screen, float k, boolean vertical) {
        float margin = 8 * k, range = 10 * k;
        float center = (screen - size) / 2;
        if (Math.abs(pos - center) < range) {
            if (vertical) g.rect(screen / 2 - 1, 0, 2, g.height, Theme.accent());
            else g.rect(0, screen / 2 - 1, g.width, 2, Theme.accent());
            return center;
        }
        if (Math.abs(pos - margin) < range) return margin;
        if (Math.abs(pos - (screen - size - margin)) < range) return screen - size - margin;
        return pos;
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }
}
