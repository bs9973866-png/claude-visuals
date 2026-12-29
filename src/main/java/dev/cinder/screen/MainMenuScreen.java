package dev.cinder.screen;

import dev.cinder.module.Theme;
import dev.cinder.render.Anim;
import dev.cinder.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/** Our own title screen: a big wordmark, a side menu and rising embers. */
public final class MainMenuScreen extends BaseScreen {
    private static final String[] BUTTONS = {"Одиночная игра", "Сетевая игра", "Настройки", "Модули", "Выйти"};
    private static boolean introPlayed;

    private final Anim[] hover = {new Anim(), new Anim(), new Anim(), new Anim(), new Anim()};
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
        background(g, time, k);

        float t = intro.to(1, 2.2f);
        introPlayed = true;
        float x = g.width * 0.09f, top = g.height / 2f - 215 * k;

        float pulse = (float) (Math.sin(time * 1.8) * 0.5 + 0.5);
        float lx = g.width * 0.70f, ly = g.height * 0.45f;
        g.alpha = t;
        for (int i = 3; i >= 1; i--) {
            g.circle(lx, ly + 20 * k, (50 + i * 24 + pulse * 8) * k, (Theme.accent() & 0xFFFFFF) | 0x0B000000);
        }
        g.logo(lx, ly + (float) Math.sin(time * 1.1) * 6 * k + (1 - t) * 50 * k, 240 * k);

        g.title("CINDER", x - (1 - t) * 60 * k, top + 48 * k, 96 * k, Theme.accent(), Theme.accent2());
        g.hgradient(x + 4 * k, top + 108 * k, 300 * k * t, 3 * k, Theme.accent(), Theme.accent2() & 0x00FFFFFF);
        g.text("Minecraft 1.21.11  ·  PvP и визуалы", x + 4 * k, top + 128 * k, 16 * k, false, Theme.MUTED);

        float bw = 320 * k, bh = 46 * k;
        int clicked = -1;
        for (int i = 0; i < BUTTONS.length; i++) {
            float appear = Math.max(0, Math.min(1, t * 2.2f - 0.4f - i * 0.16f));
            float by = top + 160 * k + i * 54 * k;
            float bx = x - (1 - appear) * 40 * k;
            boolean over = over(x, by, bw, bh);
            float h = hover[i].to(over ? 1 : 0, 14);
            g.alpha = appear;
            g.hgradient(bx, by, bw, bh, Theme.mix(0x90120E14, (Theme.accent() & 0xFFFFFF) | 0xC0000000, h),
                    Theme.mix(0x00120E14, Theme.accent2() & 0x00FFFFFF, h));
            g.rect(bx, by, (3 + 3 * h) * k, bh, Theme.mix(0x60FFFFFF, Theme.accent2(), h));
            g.text(BUTTONS[i], bx + (22 + 12 * h) * k, by + bh / 2, 20 * k, true,
                    Theme.mix(0xFFD8CFD8, 0xFFFFFFFF, h));
            if (over && leftClicked && appear > 0.8f) clicked = i;
        }
        g.alpha = t;
        g.text("Cinder 1.0.0", 14 * k, g.height - 18 * k, 12 * k, false, Theme.MUTED);

        switch (clicked) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            case 3 -> client.setScreen(new ClickGuiScreen());
            case 4 -> client.scheduleStop();
            default -> {}
        }
    }

    /** Near-black sky, a fire glow from below and embers drifting up. */
    private void background(Gfx g, double time, float k) {
        g.gradient(0, 0, g.width, g.height, 0xFF08060A, 0xFF150A0C);
        int accent = Theme.accent() & 0xFFFFFF, second = Theme.accent2() & 0xFFFFFF;
        float flicker = (float) (Math.sin(time * 2.3) * 0.5 + Math.sin(time * 5.7) * 0.25);
        g.gradient(0, g.height * 0.45f, g.width, g.height * 0.55f, accent, accent | ((int) (70 + 14 * flicker) << 24));
        g.gradient(0, g.height * 0.82f, g.width, g.height * 0.18f, second, second | 0x38000000);
        for (int i = 0; i < 140; i++) {
            double speed = 24 + (i * 53 % 70);
            double travel = (i * 131.7 + time * speed * k) % (g.height + 40);
            float y = (float) (g.height + 20 - travel);
            float x = (float) ((((i * 0.7548 % 1) * g.width) + Math.sin(time * 0.9 + i) * 30 * k + g.width) % g.width);
            float life = (float) Math.max(0, 1 - travel / g.height);
            int color = i % 3 == 0 ? second : accent;
            float r = (1 + i % 3) * k;
            g.circle(x, y, r * 3, color | ((int) (26 * life) << 24));
            g.circle(x, y, r, color | ((int) (230 * life) << 24));
        }
    }
}
