package dev.claude.visuals.hud;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.world.WorldFx;
import net.minecraft.client.MinecraftClient;

/** Full-screen overlays: low health warning and hit marker. */
final class ScreenEffects {
    private static final Anim danger = new Anim();

    private ScreenEffects() {}

    static void draw(Gfx g, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float low = danger.to(Modules.LOW_HP.enabled && mc.player.getHealth() <= 8 ? 1 : 0, 6);
        if (low > 0.01f) {
            float pulse = (float) (0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 180.0));
            int red = (Math.round(low * pulse * 120) << 24) | 0xC02020;
            float edge = g.height * 0.28f;
            g.gradient(0, 0, g.width, edge, red, 0x00C02020);
            g.gradient(0, g.height - edge, g.width, edge, 0x00C02020, red);
        }

        float t = (System.currentTimeMillis() - WorldFx.lastHit()) / 300f;
        if (Modules.HIT_MARKER.enabled && t < 1) {
            float cx = g.width / 2f, cy = g.height / 2f, dot = Math.max(2, 2.5f * k);
            float base = g.alpha;
            g.alpha = base * (1 - t);
            for (int i = 0; i < 8; i++) {
                float d = (9 + i + t * 6) * k;
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        g.circle(cx + sx * d, cy + sy * d, dot / 1.5f, Theme.TEXT);
                    }
                }
            }
            g.alpha = base;
        }
    }
}
