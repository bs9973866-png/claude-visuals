package dev.aurora.hud;

import dev.aurora.lyrics.Lyrics;
import dev.aurora.module.HudElement;
import dev.aurora.module.Theme;
import dev.aurora.render.Gfx;
import dev.aurora.render.Spring;
import net.minecraft.client.MinecraftClient;

/**
 * A pill at the top of the screen that stretches to fit what is happening:
 * the song line, a module toggle, or just FPS and ping.
 */
public final class IslandElement extends HudElement {
    private final Spring wide = new Spring(), tall = new Spring();
    private String shown = "";
    private long changed;
    private int fps, ping;
    private long sampled;

    public IslandElement() {
        super("island", "Island", "Островок: статус, уведомления, песня", true, 0.5f, 0.012f);
    }

    private enum Kind { IDLE, TOAST, SONG }

    private Kind kind() {
        if (Notifications.latest() != null) return Kind.TOAST;
        return Lyrics.line() != null ? Kind.SONG : Kind.IDLE;
    }

    private String status() {
        if (System.currentTimeMillis() - sampled > 500) {
            sampled = System.currentTimeMillis();
            MinecraftClient mc = MinecraftClient.getInstance();
            fps = mc.getCurrentFps();
            var entry = mc.getNetworkHandler() == null || mc.player == null ? null
                    : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            ping = entry == null ? 0 : entry.getLatency();
        }
        return fps + " FPS  ·  " + ping + " мс";
    }

    private float targetWidth(Gfx g, float k) {
        return switch (kind()) {
            case TOAST -> {
                var toast = Notifications.latest();
                yield Math.max(g.textWidth(toast.title(), 16 * k, true), g.textWidth(toast.note(), 13 * k, false))
                        + 112 * k;
            }
            case SONG -> Math.min(g.width * 0.7f, g.textWidth(Lyrics.line(), 17 * k, true) + 96 * k);
            case IDLE -> 40 * k + g.titleWidth("aurora", 16 * k) + 30 * k + g.textWidth(status(), 13 * k, false)
                    + 14 * k;
        };
    }

    @Override
    public float width(Gfx g, float k) {
        return wide.value > 1 ? wide.value : targetWidth(g, k);
    }

    @Override
    public float height(Gfx g, float k) {
        return tall.value > 1 ? tall.value : 38 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        Kind kind = kind();
        var toast = Notifications.latest();
        String content = kind + (kind == Kind.SONG ? Lyrics.line() : kind == Kind.TOAST ? toast.title() + toast.note() : "");
        if (!content.equals(shown)) {
            shown = content;
            changed = System.currentTimeMillis();
        }
        float w = wide.to(targetWidth(g, k));
        float h = tall.to((kind == Kind.TOAST ? 52 : kind == Kind.SONG ? 44 : 38) * k);
        x = Math.round(fx * Math.max(0, g.width - w));
        float cy = y + h / 2;
        // A faint breath of colour around the pill.
        g.round(x - 3 * k, y - 3 * k, w + 6 * k, h + 6 * k, h, (Theme.accent() & 0xFFFFFF) | 0x22000000);
        g.shadow(x, y, w, h, h / 2, 12 * k);
        g.glass(x, y, w, h, h / 2, 0xB4060A14);

        float base = g.alpha;
        g.alpha = base * Math.min(1, (System.currentTimeMillis() - changed) / 220f);
        switch (kind) {
            case TOAST -> {
                g.circle(x + 28 * k, cy, 17 * k, toast.on() ? (Theme.accent() & 0xFFFFFF) | 0x40000000 : 0x30FFFFFF);
                g.logo(x + 28 * k, cy, 24 * k);
                g.text(toast.title(), x + 54 * k, cy - 9 * k, 16 * k, true, Theme.TEXT);
                g.text(toast.note(), x + 54 * k, cy + 11 * k, 13 * k, false,
                        toast.on() ? Theme.accent() : Theme.MUTED);
                // A small switch shows the new state.
                float sx = x + w - 44 * k;
                g.round(sx, cy - 8 * k, 30 * k, 16 * k, 8 * k, toast.on() ? Theme.accent() : 0x50FFFFFF);
                g.circle(sx + (toast.on() ? 22 : 8) * k, cy, 6 * k, Theme.TEXT);
            }
            case SONG -> {
                equalizer(g, x + 18 * k, cy, k);
                g.textCentered(Lyrics.line(), x + w / 2 + 14 * k, cy, 17 * k, true, Theme.TEXT);
            }
            case IDLE -> {
                g.logo(x + 21 * k, cy, 24 * k);
                g.title("aurora", x + 39 * k, cy, 16 * k, Theme.accent(), Theme.accent2());
                float after = x + 39 * k + g.titleWidth("aurora", 16 * k) + 15 * k;
                g.round(after - 2 * k, cy - 2 * k, 4 * k, 4 * k, 2 * k, 0x80FFFFFF);
                g.text(status(), after + 13 * k, cy, 13 * k, false, Theme.MUTED);
            }
        }
        g.alpha = base;
    }

    private void equalizer(Gfx g, float x, float cy, float k) {
        double t = (System.currentTimeMillis() % 100_000) / 1000.0;
        for (int i = 0; i < 4; i++) {
            float bar = (float) (5 + 11 * Math.abs(Math.sin(t * (4 + i * 1.3) + i))) * k;
            g.round(x + i * 6 * k, cy - bar / 2, 3.5f * k, bar, 2 * k, Theme.gradient(i / 3f));
        }
    }
}
