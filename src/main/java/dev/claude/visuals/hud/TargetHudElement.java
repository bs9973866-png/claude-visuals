package dev.claude.visuals.hud;

import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.screen.HudEditorScreen;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

public final class TargetHudElement extends HudElement {
    private static final long KEEP_MS = 1500;

    private final Anim appear = new Anim();
    private final Anim health = new Anim(1);
    private final Anim trail = new Anim(1);
    private LivingEntity target;
    private long seen;

    public TargetHudElement() {
        super("targethud", "Target HUD", "Здоровье цели", true, 0.5f, 0.66f, Category.VISUALS);
    }

    @Override
    public float width(Gfx g, float k) {
        return 210 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 62 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity living && living.isAlive()) {
            if (living != target) {
                float ratio = ratio(living);
                health.snap(ratio);
                trail.snap(ratio);
                target = living;
            }
            seen = now;
        }
        if (target != null && target.isRemoved()) seen = Math.min(seen, now - KEEP_MS);

        boolean editing = mc.currentScreen instanceof HudEditorScreen;
        float t = appear.to(editing || (target != null && now - seen < KEEP_MS) ? 1 : 0, Theme.speed());
        if (t < 0.01f) {
            if (now - seen >= KEEP_MS) target = null;
            return;
        }

        String name = "Цель";
        float hp = 14, max = 20;
        String extra = "Броня 8  ·  2.4 м";
        if (target != null) {
            name = target.getName().getString();
            hp = target.getHealth();
            max = target.getMaxHealth();
            float distance = mc.player == null ? 0 : mc.player.distanceTo(target);
            extra = String.format(Locale.ROOT, "Броня %d  ·  %.1f м", target.getArmor(), distance);
        }

        float base = g.alpha;
        g.alpha = base * t;
        y += (1 - t) * 12 * k;
        float w = width(g, k), h = height(g, k);
        panel(g, x, y, w, h, k);

        String number = String.format(Locale.ROOT, "%.1f", hp);
        float numberWidth = g.textWidth(number, 18 * k, true);
        g.text(fit(g, name, w - 36 * k - numberWidth, 16 * k), x + 12 * k, y + 17 * k, 16 * k, true, Theme.TEXT);
        g.text(number, x + w - 12 * k - numberWidth, y + 17 * k, 18 * k, true, Theme.accent());
        g.text(extra, x + 12 * k, y + 35 * k, 12 * k, false, Theme.MUTED);

        float ratio = max <= 0 ? 0 : Math.max(0, Math.min(1, hp / max));
        float shown = health.to(ratio, Theme.speed());
        float ghost = trail.to(ratio, Theme.speed() / 4);
        float bw = w - 24 * k, by = y + 47 * k, bh = 7 * k;
        g.round(x + 12 * k, by, bw, bh, bh / 2, Theme.CARD_HOVER);
        if (ghost > 0.005f) g.round(x + 12 * k, by, bw * ghost, bh, bh / 2, 0x90FFFFFF);
        if (shown > 0.005f) g.round(x + 12 * k, by, bw * shown, bh, bh / 2, Theme.accent());
        g.alpha = base;
    }

    private static float ratio(LivingEntity entity) {
        return Math.max(0, Math.min(1, entity.getHealth() / Math.max(1, entity.getMaxHealth())));
    }

    private static String fit(Gfx g, String text, float maxWidth, float size) {
        if (g.textWidth(text, size, true) <= maxWidth) return text;
        while (text.length() > 1 && g.textWidth(text + "…", size, true) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "…";
    }
}
