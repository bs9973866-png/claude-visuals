package dev.claude.visuals.hud;

import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.pvp.Combat;
import dev.claude.visuals.render.Gfx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TotemPopsElement extends HudElement {
    public TotemPopsElement() {
        super("totempops", "Totem Pops", "Тотемы врагов", false, 0.99f, 0.62f, Category.COMBAT);
    }

    private List<String[]> rows() {
        long now = System.currentTimeMillis();
        List<Combat.Pops> pops = new ArrayList<>(Combat.POPS.values());
        pops.removeIf(p -> now - p.last > 120_000);
        pops.sort(Comparator.comparingLong((Combat.Pops p) -> -p.last));
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < Math.min(5, pops.size()); i++) {
            out.add(new String[] {pops.get(i).name, "-" + pops.get(i).count});
        }
        if (out.isEmpty() && editing()) out.add(new String[] {"Player", "-2"});
        return out;
    }

    @Override
    public float width(Gfx g, float k) {
        return 170 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return (Math.max(1, rows().size()) * 22 + 10) * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        List<String[]> rows = rows();
        if (rows.isEmpty()) return;
        panel(g, x, y, width(g, k), height(g, k), k);
        float rowY = y + 16 * k;
        for (String[] row : rows) {
            g.text(row[0], x + 12 * k, rowY, 14 * k, false, Theme.TEXT);
            g.text(row[1], x + width(g, k) - 12 * k - g.textWidth(row[1], 14 * k, true), rowY, 14 * k, true,
                    Theme.accent());
            rowY += 22 * k;
        }
    }
}
