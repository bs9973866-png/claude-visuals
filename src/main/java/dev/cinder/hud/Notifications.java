package dev.cinder.hud;

import dev.cinder.module.Module;
import dev.cinder.module.Modules;
import dev.cinder.module.Theme;
import dev.cinder.render.Anim;
import dev.cinder.render.Gfx;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Toasts that slide in from the bottom-right corner. */
public final class Notifications {
    private Notifications() {}

    private static final long LIFETIME = 2200;

    private static final class Toast {
        final String title;
        final boolean on;
        String note;
        final long born = System.currentTimeMillis();
        final Anim slide = new Anim();

        Toast(String title, boolean on) {
            this.title = title;
            this.on = on;
        }
    }

    private static final List<Toast> TOASTS = new ArrayList<>();

    public static void push(Module m) {
        if (!Modules.NOTIFICATIONS.enabled) return;
        TOASTS.add(new Toast(m.name, m.enabled));
        if (TOASTS.size() > 4) TOASTS.remove(0);
    }

    /** A toast with its own second line. */
    public static void info(String title, String note) {
        if (!Modules.NOTIFICATIONS.enabled) return;
        Toast toast = new Toast(title, true);
        toast.note = note;
        TOASTS.add(toast);
        if (TOASTS.size() > 4) TOASTS.remove(0);
    }

    public static void draw(Gfx g, float k) {
        float y = g.height - 70 * k;
        for (Iterator<Toast> it = TOASTS.iterator(); it.hasNext();) {
            Toast toast = it.next();
            long age = System.currentTimeMillis() - toast.born;
            float t = toast.slide.to(age < LIFETIME ? 1 : 0, Theme.speed());
            if (age > LIFETIME && t < 0.02f) {
                it.remove();
                continue;
            }
            float w = 220 * k, h = 50 * k, x = g.width - (w + 14 * k) * t;
            g.alpha = t;
            g.panel(x, y, w, h, k);
            g.logo(x + 22 * k, y + h / 2, toast.on ? 26 * k : 20 * k);
            g.text(toast.title, x + 40 * k, y + 17 * k, 16 * k, true, Theme.TEXT);
            g.text(toast.note != null ? toast.note : toast.on ? "включён" : "выключен", x + 40 * k, y + 35 * k, 14 * k, false, Theme.MUTED);
            float left = Math.max(0, 1 - age / (float) LIFETIME);
            g.hgradient(x + 12 * k, y + h - 4 * k, (w - 24 * k) * left, 2 * k, Theme.accent(), Theme.accent2());
            g.alpha = 1;
            y -= (h + 8 * k) * t;
        }
    }
}
