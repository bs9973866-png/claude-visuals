package dev.aurora.hud;

import dev.aurora.module.Category;
import dev.aurora.module.HudElement;
import dev.aurora.module.Module;
import dev.aurora.module.Modules;
import dev.aurora.module.Theme;
import dev.aurora.render.Gfx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ModuleListElement extends HudElement {
    public ModuleListElement() {
        super("modulelist", "Module List", "Что сейчас включено", true, 0.992f, 0.012f);
    }

    private List<Module> entries(Gfx g, float k) {
        List<Module> list = new ArrayList<>();
        for (Module m : Modules.ALL) {
            // HUD panels are visible anyway, so only list the rest.
            if (m.category != Category.HUD && m != Modules.NOTIFICATIONS && m != Modules.COSMETICS
                    && (m.enabled || m.visibility.value > 0.01f)) list.add(m);
        }
        list.sort(Comparator.comparingInt((Module m) -> -g.textWidth(m.name, 16 * k, true)));
        return list;
    }

    @Override
    public float width(Gfx g, float k) {
        float w = 90 * k;
        for (Module m : entries(g, k)) w = Math.max(w, g.textWidth(m.name, 16 * k, true) + 30 * k);
        return w;
    }

    @Override
    public float height(Gfx g, float k) {
        float h = 0;
        for (Module m : entries(g, k)) h += 30 * k * m.visibility.value;
        return Math.max(26 * k, h);
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float total = width(g, k);
        boolean alignRight = fx > 0.5f;
        float base = g.alpha, rowY = y;
        for (Module m : entries(g, k)) {
            float t = m.visibility.value;
            float w = g.textWidth(m.name, 16 * k, true) + 22 * k;
            float rowX = alignRight ? x + total - w + (1 - t) * 40 * k : x - (1 - t) * 40 * k;
            g.alpha = base * t;
            // A wave of the two theme colours travels down the list.
            float wave = (float) (Math.sin(System.currentTimeMillis() / 700.0 - rowY / (90.0 * k)) * 0.5 + 0.5);
            int color = Theme.gradient(wave);
            g.glass(rowX, rowY, w, 26 * k * t, 13 * k, Theme.tint());
            g.circle(alignRight ? rowX + w - 9 * k : rowX + 9 * k, rowY + 13 * k * t, 3 * k * t, color);
            g.text(m.name, rowX + (alignRight ? 8 : 18) * k, rowY + 13 * k, 15 * k, true, Theme.TEXT);
            rowY += 30 * k * t;
        }
        g.alpha = base;
    }
}
