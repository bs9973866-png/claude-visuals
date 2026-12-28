package dev.claude.visuals.screen;

import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/** Our own title screen. */
public final class MainMenuScreen extends BaseScreen {
    private static final String[] BUTTONS = {"Одиночная игра", "Сетевая игра", "Настройки", "Модули", "Выйти"};
    private static boolean introPlayed;

    private final Anim[] hover = {new Anim(), new Anim(), new Anim(), new Anim(), new Anim()};
    private final Anim intro = new Anim(introPlayed ? 1 : 0);

    public MainMenuScreen() {
        super("Claude Visuals");
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void draw(Gfx g, float k) {
        k = Math.min(k, Math.min(g.width / 700f, g.height / 640f));
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        g.alpha = 1;
        background(g, time, k);

        float t = intro.to(1, 2.2f);
        introPlayed = true;
        float cx = g.width / 2f, top = g.height / 2f - 250 * k;

        g.alpha = Math.min(1, t * 1.4f);
        float pulse = (float) (Math.sin(time * 1.6) * 0.5 + 0.5);
        g.circle(cx, top + 75 * k, (78 + pulse * 6) * k, (Theme.accent() & 0xFFFFFF) | 0x14000000);
        g.logo(cx, top + 75 * k + (1 - t) * 60 * k, 140 * k);
        float first = g.textWidth("Claude ", 48 * k, true);
        float second = g.textWidth("visuals", 48 * k, false);
        float tx = cx - (first + second) / 2, ty = top + 182 * k + (1 - t) * 30 * k;
        g.text("Claude ", tx, ty, 48 * k, true, Theme.TEXT);
        g.text("visuals", tx + first, ty, 48 * k, false, Theme.accent());

        float bw = 300 * k, bh = 44 * k;
        int clicked = -1;
        for (int i = 0; i < BUTTONS.length; i++) {
            float appear = Math.max(0, Math.min(1, t * 2.2f - 0.4f - i * 0.16f));
            float by = top + 226 * k + i * 54 * k + (1 - appear) * 24 * k;
            boolean over = over(cx - bw / 2, by, bw, bh);
            float h = hover[i].to(over ? 1 : 0, 14);
            float grow = h * 8 * k;
            g.alpha = appear;
            g.round(cx - bw / 2 - grow, by, bw + grow * 2, bh, 12 * k, Theme.mix(0xD0211F1D, Theme.accent(), h));
            g.textCentered(BUTTONS[i], cx, by + bh / 2, 18 * k, true, Theme.TEXT);
            if (over && leftClicked && appear > 0.8f) clicked = i;
        }
        g.alpha = t;
        g.text("Minecraft 1.21.11  ·  Claude Visuals", 14 * k, g.height - 20 * k, 14 * k, false, Theme.MUTED);

        switch (clicked) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            case 3 -> client.setScreen(new ClickGuiScreen());
            case 4 -> client.scheduleStop();
            default -> {}
        }
    }

    /** Night sky with soft aurora bands, hills and snow. Everything is vector-drawn. */
    private void background(Gfx g, double time, float k) {
        g.gradient(0, 0, g.width, g.height, 0xFF0E1024, 0xFF2A1A22);
        int columns = 64;
        float cw = g.width / (float) columns;
        for (int band = 0; band < 2; band++) {
            for (int i = 0; i < columns; i++) {
                double f = i / (double) columns;
                float y = (float) (g.height * (0.14 + band * 0.12 + Math.sin(f * 7 + time * 0.3 + band * 2) * 0.05
                        + Math.sin(f * 17 - time * 0.5) * 0.02));
                float h = g.height * 0.2f;
                int color = band == 0 ? 0x3DF5A6 : 0xD97757;
                int alpha = (int) (34 + 20 * Math.sin(f * 40 + time + band));
                g.gradient(i * cw, y, cw + 1, h * 0.35f, color, (alpha << 24) | color);
                g.gradient(i * cw, y + h * 0.35f, cw + 1, h * 0.65f, (alpha << 24) | color, color);
            }
        }
        for (int i = 0; i < 90; i++) { // stars
            float x = (float) ((i * 0.6180339 % 1) * g.width), y = (float) ((i * 0.3819 * 7 % 1) * g.height * 0.6);
            int a = (int) (90 + 80 * Math.sin(time * 1.5 + i));
            g.circle(x, y, (1 + i % 2) * k, (a << 24) | 0xFFFFFF);
        }
        int hills = 80;
        float hw = g.width / (float) hills;
        for (int i = 0; i < hills; i++) {
            double f = i / (double) hills;
            float h1 = (float) (g.height * (0.16 + 0.05 * Math.sin(f * 9) + 0.03 * Math.sin(f * 23 + 1)));
            float h2 = (float) (g.height * (0.09 + 0.035 * Math.sin(f * 13 + 2) + 0.015 * Math.sin(f * 31)));
            g.rect(i * hw, g.height - h1, hw + 1, h1, 0xFF25202E);
            g.rect(i * hw, g.height - h2, hw + 1, h2, 0xFF15131A);
        }
        for (int i = 0; i < 110; i++) { // snow
            double speed = 18 + (i * 37 % 40);
            float y = (float) (((i * 97.3 + time * speed * k) % (g.height + 20)) - 10);
            float x = (float) ((((i * 0.7548 % 1) * g.width) + Math.sin(time * 0.6 + i) * 24 * k + g.width) % g.width);
            g.circle(x, y, (1.5f + i % 3) * k, 0x90FFFFFF);
        }
    }
}
