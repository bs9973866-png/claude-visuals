package dev.cinder.screen;

import dev.cinder.module.Theme;
import dev.cinder.render.Anim;
import dev.cinder.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/** Our own title screen: an evening landscape and glass buttons. */
public final class MainMenuScreen extends BaseScreen {
    private static final String[] BUTTONS = {"Одиночная игра", "Сетевая игра", "Гардероб", "Настройки", "Модули",
            "Выйти"};
    private static boolean introPlayed;

    private final Anim[] hover = {new Anim(), new Anim(), new Anim(), new Anim(), new Anim(), new Anim()};
    private final Anim intro = new Anim(introPlayed ? 1 : 0);

    public MainMenuScreen() {
        super("Cinder");
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void draw(Gfx g, float k) {
        k = Math.min(k, Math.min(g.width / 900f, g.height / 560f));
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        g.alpha = 1;
        landscape(g, time, k);

        float t = intro.to(1, 2.2f);
        introPlayed = true;
        float cx = g.width / 2f, top = g.height / 2f - 250 * k;

        g.alpha = t;
        float size = 96 * k;
        g.title("cinder", cx - g.titleWidth("cinder", size) / 2f, top + 60 * k - (1 - t) * 30 * k, size,
                0xFFFFFFFF, 0xFFE8E2FF);
        g.textCentered("Привет, " + client.getSession().getUsername(), cx, top + 128 * k, 16 * k, false, 0xE0FFFFFF);

        int clicked = -1;
        float bw = 340 * k, bh = 54 * k;
        for (int i = 0; i < BUTTONS.length; i++) {
            float appear = Math.max(0, Math.min(1, t * 2.2f - 0.4f - i * 0.14f));
            boolean small = i >= 4;
            float w = small ? (bw - 12 * k) / 2 : bw;
            float x = small ? cx - bw / 2 + (i - 4) * (w + 12 * k) : cx - w / 2;
            float y = top + 156 * k + Math.min(i, 4) * 66 * k + (1 - appear) * 24 * k;
            boolean over = over(x, y, w, bh);
            float h = hover[i].to(over ? 1 : 0, 14);
            g.alpha = appear;
            float grow = 4 * k * h;
            g.shadow(x, y, w, bh, bh / 2, 14 * k);
            g.glass(x - grow, y - grow / 2, w + grow * 2, bh + grow, (bh + grow) / 2, Theme.tint());
            if (h > 0.01f) {
                g.round(x - grow, y - grow / 2, w + grow * 2, bh + grow, bh,
                        (Theme.accent() & 0xFFFFFF) | ((int) (150 * h) << 24));
            }
            g.textCentered(BUTTONS[i], x + w / 2, y + bh / 2, (small ? 16 : 19) * k, true, Theme.TEXT);
            if (over && leftClicked && appear > 0.8f) clicked = i;
        }
        g.alpha = t;
        g.text("Cinder 1.1.0", 14 * k, g.height - 18 * k, 12 * k, false, 0xB0FFFFFF);

        switch (clicked) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new WardrobeScreen(this));
            case 3 -> client.setScreen(new OptionsScreen(this, client.options));
            case 4 -> client.setScreen(new ClickGuiScreen());
            case 5 -> client.scheduleStop();
            default -> {}
        }
    }

    /** Sunset sky, a square sun, drifting clouds and three rows of blocky hills. */
    private void landscape(Gfx g, double time, float k) {
        float w = g.width, h = g.height;
        g.gradient(0, 0, w, h * 0.55f, 0xFF1D2A6B, 0xFFC0569B);
        g.gradient(0, h * 0.55f, w, h * 0.45f, 0xFFC0569B, 0xFFFFB36B);
        float sun = 130 * k;
        g.rect(w * 0.74f - 12 * k, h * 0.24f - 12 * k, sun + 24 * k, sun + 24 * k, 0x30FFE29A);
        g.rect(w * 0.74f, h * 0.24f, sun, sun, 0xFFFFE29A);
        for (int i = 0; i < 5; i++) {
            float span = w + 320 * k;
            float x = (float) ((i * span / 5 + time * (6 + i * 2) * k) % span) - 260 * k;
            float y = h * (0.08f + (i * 37 % 29) / 100f);
            g.rect(x, y, 200 * k, 24 * k, 0x38FFFFFF);
            g.rect(x + 40 * k, y - 20 * k, 110 * k, 20 * k, 0x38FFFFFF);
        }
        hills(g, h * 0.66f, 34 * k, 90 * k, 0xFF5A3F87, 1);
        hills(g, h * 0.78f, 26 * k, 120 * k, 0xFF2F7A68, 2);
        hills(g, h * 0.88f, 18 * k, 150 * k, 0xFF1F5348, 3);
    }

    private static void hills(Gfx g, float base, float step, float width, int color, int seed) {
        int i = 0;
        for (float x = 0; x < g.width; x += width, i++) {
            int level = (i * 31 + seed * 17 + i * i * seed) % 5 - 2;
            float y = base + level * step;
            g.rect(x, y, width + 1, g.height - y, color);
        }
    }
}
