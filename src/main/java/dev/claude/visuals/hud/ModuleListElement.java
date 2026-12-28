package dev.claude.visuals.hud;

import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ModuleListElement extends HudElement {
    public ModuleListElement() {
        super("modulelist", "Module List", "Список включённых модулей", true, 0.992f, 0.012f);
    }

    private List<Module> entries(Gfx g, float k) {
        List<Module> list = new ArrayList<>();
        for (Module m : Modules.ALL) {
            // HUD panels are visible anyway, so only list the rest.
            if (m.category != Category.HUD && m != Modules.NOTIFICATIONS
                    && (m.enabled || m.visibility.value > 0.01f)) list.add(m);
        }
        list.sort(Comparator.comparingInt((Module m) -> -g.textWidth(m.name, 16 * k, true)));
        return list;
    }

    @Override
    public float width(Gfx g, float k) {
        float w = 90 * k;
        for (Module m : entries(g, k)) w = Math.max(w, g.textWidth(m.name, 16 * k, true) + 26 * k);
        return w;
    }

    @Override
    public float height(Gfx g, float k) {
        float h = 0;
        for (Module m : entries(g, k)) h += 26 * k * m.visibility.value;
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
            g.round(rowX, rowY, w, 24 * k, Math.min(Theme.ROUNDING.value, 8) * k, Theme.hudBackground());
            float barX = alignRight ? rowX + w - 6 * k : rowX + 3 * k;
            g.round(barX, rowY + 5 * k, 3 * k, 14 * k, 2 * k, Theme.accent());
            g.text(m.name, rowX + (alignRight ? 8 : 13) * k, rowY + 12 * k, 16 * k, true, Theme.TEXT);
            rowY += 26 * k * t;
        }
        g.alpha = base;
    }
}
