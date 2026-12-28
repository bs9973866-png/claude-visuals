package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.screen.HudEditorScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public final class PotionElement extends HudElement {
    public PotionElement() {
        super("potions", "Potions HUD", "Эффекты и таймеры", false, 0.008f, 0.19f);
    }

    /** {name, time left} */
    private List<String[]> effects() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<String[]> list = new ArrayList<>();
        if (mc.player != null) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                if (e.getEffectType().equals(StatusEffects.NIGHT_VISION) && e.isInfinite()
                        && Modules.FULLBRIGHT.enabled) continue;
                String name = e.getEffectType().value().getName().getString();
                if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
                int seconds = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
                list.add(new String[] {name, time});
            }
        }
        if (list.isEmpty() && mc.currentScreen instanceof HudEditorScreen) list.add(new String[] {"Эффект", "1:00"});
        return list;
    }

    @Override
    public float width(Gfx g, float k) {
        float w = 150 * k;
        for (String[] e : effects()) {
            w = Math.max(w, g.textWidth(e[0], 14 * k, true) + g.textWidth(e[1], 14 * k, false) + 40 * k);
        }
        return w;
    }

    @Override
    public float height(Gfx g, float k) {
        return Math.max(1, effects().size()) * 30 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float w = width(g, k);
        for (String[] e : effects()) {
            panel(g, x, y, w, 26 * k, k);
            g.text(e[0], x + 12 * k, y + 13 * k, 14 * k, true, Theme.TEXT);
            g.text(e[1], x + w - 12 * k - g.textWidth(e[1], 14 * k, false), y + 13 * k, 14 * k, false, Theme.accent());
            y += 30 * k;
        }
    }
}
