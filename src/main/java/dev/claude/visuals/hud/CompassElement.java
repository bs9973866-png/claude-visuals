package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;

public final class CompassElement extends HudElement {
    // Minecraft yaw: 0 = south, 90 = west.
    private static final String[] LABELS = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};

    public CompassElement() {
        super("compass", "Compass", "Лента компаса", false, 0.5f, 0.07f);
    }

    @Override
    public float width(Gfx g, float k) {
        return 280 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 36 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float yaw = mc.player == null ? 0 : mc.player.getYaw();
        float w = width(g, k), h = height(g, k), middle = x + w / 2;
        panel(g, x, y, w, h, k);
        float base = g.alpha;
        for (int degrees = 0; degrees < 360; degrees += 15) {
            float diff = ((degrees - yaw) % 360 + 540) % 360 - 180;
            if (Math.abs(diff) > 70) continue;
            float tx = middle + diff / 70f * (w / 2 - 18 * k);
            g.alpha = base * Math.max(0, 1 - Math.abs(diff) / 80f);
            if (degrees % 45 == 0) {
                boolean main = degrees % 90 == 0;
                g.textCentered(LABELS[degrees / 45], tx, y + h / 2, (main ? 16 : 12) * k, main, Theme.TEXT);
            } else {
                g.rect(tx, y + h / 2 - 4 * k, Math.max(1, k), 8 * k, Theme.MUTED);
            }
        }
        g.alpha = base;
        g.round(middle - 1.5f * k, y + h - 7 * k, 3 * k, 5 * k, k, Theme.accent());
    }
}
