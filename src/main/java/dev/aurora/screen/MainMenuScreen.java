package dev.aurora.screen;

import dev.aurora.module.Theme;
import dev.aurora.render.Anim;
import dev.aurora.render.Gfx;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/** Our own title screen: a living aurora sky and a glass dock that swells under the pointer. */
public final class MainMenuScreen extends BaseScreen {
    private static final String[] LABELS = {"Одиночная", "Сетевая", "Гардероб", "Модули", "Настройки", "Выйти"};
    private static final String[] ICONS = {"single", "multi", "wardrobe", "modules", "settings", "quit"};
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"));
    private static boolean introPlayed;

    private final Anim[] swell = {new Anim(), new Anim(), new Anim(), new Anim(), new Anim(), new Anim()};
    private final Anim intro = new Anim(introPlayed ? 1 : 0);

    public MainMenuScreen() {
        super("Aurora");
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void draw(Gfx g, float k) {
        k = Math.min(k, Math.min(g.width / 900f, g.height / 520f));
        g.alpha = 1;
        g.sky();

        float t = intro.to(1, 2.2f);
        introPlayed = true;
        float cx = g.width / 2f;
        LocalDateTime now = LocalDateTime.now();

        // Clock and date at the top, like a phone lock screen.
        g.alpha = t;
        float clock = 96 * k;
        String time = TIME.format(now);
        float top = g.height * 0.13f - (1 - t) * 30 * k;
        g.title(time, cx - g.titleWidth(time, clock) / 2f, top + 30 * k, clock, 0xF0FFFFFF, 0xF0FFFFFF);
        g.textCentered(DATE.format(now), cx, top + 94 * k, 17 * k, false, 0xC8FFFFFF);

        // The name of the client in the middle.
        float name = 56 * k, mid = g.height * 0.48f;
        float width = g.titleWidth("aurora", name);
        float logo = 66 * k;
        float start = cx - (logo + 14 * k + width) / 2;
        g.logo(start + logo / 2, mid, logo);
        g.title("aurora", start + logo + 14 * k, mid, name, 0xFFFFFFFF, Theme.mix(Theme.accent(), 0xFFFFFFFF, 0.35f));
        g.textCentered("Привет, " + client.getSession().getUsername(), cx, mid + 48 * k, 15 * k, false, 0xB0FFFFFF);

        // The dock.
        float slot = 96 * k, dockH = 98 * k, dockW = slot * LABELS.length + 20 * k;
        float dockX = cx - dockW / 2, dockY = g.height - dockH - 26 * k + (1 - t) * 70 * k;
        g.shadow(dockX, dockY, dockW, dockH, 34 * k, 22 * k);
        g.glass(dockX, dockY, dockW, dockH, 34 * k, Theme.tint());
        int clicked = -1;
        for (int i = 0; i < LABELS.length; i++) {
            float ix = dockX + 10 * k + slot * i + slot / 2;
            boolean over = over(ix - slot / 2, dockY, slot, dockH);
            float near = over(dockX, dockY - 30 * k, dockW, dockH + 30 * k)
                    ? Math.max(0, 1 - Math.abs(mx - ix) / (slot * 1.5f)) : 0;
            float s = swell[i].to(near, 16);
            float size = (54 + 20 * s) * k;
            float iy = dockY + 40 * k - 16 * k * s;
            float r = size * 0.32f;
            int fill = Theme.mix(0x26FFFFFF, (Theme.gradient(i / 5f) & 0xFFFFFF) | 0xC0000000, s);
            g.round(ix - size / 2, iy - size / 2, size, size, r, fill);
            g.icon(ICONS[i], ix, iy, size * 0.56f, Theme.TEXT);
            g.textCentered(LABELS[i], ix, dockY + dockH - 14 * k, 12 * k, over,
                    over ? Theme.TEXT : 0xB4FFFFFF);
            if (over && leftClicked && t > 0.8f) clicked = i;
        }
        g.alpha = t;
        g.text("Aurora 2.1.0", 14 * k, 20 * k, 12 * k, false, 0x90FFFFFF);

        switch (clicked) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new WardrobeScreen(this));
            case 3 -> client.setScreen(new ClickGuiScreen());
            case 4 -> client.setScreen(new OptionsScreen(this, client.options));
            case 5 -> client.scheduleStop();
            default -> {}
        }
    }
}
