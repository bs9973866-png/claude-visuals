package dev.claude.visuals.screen;

import dev.claude.visuals.Config;
import dev.claude.visuals.Input;
import dev.claude.visuals.hud.HudRenderer;
import dev.claude.visuals.hud.Notifications;
import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Setting;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends BaseScreen {
    private static Category category = Category.HUD;
    private static boolean themeTab;
    private static boolean configTab;
    private Module binding;
    private boolean middleDown = true;
    private boolean middleClicked;
    private float gridScroll, gridMax;

    private Module selected;
    private Module shownInPanel;
    private Setting dragging;
    private float scroll, scrollMax;
    private float panelLeft = 100000;
    private final Anim tabY = new Anim(-1);
    private final Anim panel = new Anim();
    private final Map<Object, Anim> anims = new HashMap<>();

    public ClickGuiScreen() {
        super("Claude Visuals");
    }

    private float anim(Object key, boolean active) {
        return anims.computeIfAbsent(key, x -> new Anim()).to(active ? 1 : 0, Theme.speed() * 1.4f);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (mx < panelLeft) gridScroll = Math.max(0, Math.min(gridMax, gridScroll - (float) vertical * 64));
        else scroll = Math.max(0, Math.min(scrollMax, scroll - (float) vertical * 40));
        return true;
    }

    @Override
    protected void draw(Gfx g, float k) {
        HudRenderer.animate();
        k = Math.min(k, Math.min(g.width / 920f, g.height / 530f));
        float winW = 640 * k, winH = 490 * k, sideW = 176 * k, panelW = 244 * k;
        float slide = panel.to(selected != null ? 1 : 0, Theme.speed());
        float x = (g.width - winW - (panelW + 12 * k) * slide) / 2;
        float y = (g.height - winH) / 2 + (1 - open.value) * 24 * k;
        if (!leftDown) dragging = null;
        boolean middle = Input.mouse(2);
        middleClicked = middle && !middleDown;
        middleDown = middle;
        listenForKey();
        boolean openHands = false;

        panelLeft = x + winW;
        g.shadow(x, y, winW, winH, 18 * k, 18 * k);
        g.round(x, y, winW, winH, 18 * k, Theme.SIDEBAR);
        g.round(x + sideW, y + 8 * k, winW - sideW - 8 * k, winH - 16 * k, 14 * k, Theme.BG);

        // Sidebar
        g.logo(x + 25 * k, y + 34 * k, 28 * k);
        g.text("Claude", x + 42 * k, y + 32 * k, 22 * k, true, Theme.TEXT);
        g.text("visuals", x + 42 * k, y + 54 * k, 14 * k, false, Theme.accent());

        Category[] categories = Category.values();
        int active = configTab ? categories.length + 1 : themeTab ? categories.length : category.ordinal();
        float target = y + (80 + active * 40) * k;
        if (tabY.value < 0 || open.value < 0.95f) tabY.snap(target);
        g.round(x + 12 * k, tabY.to(target, Theme.speed() * 1.4f), sideW - 24 * k, 34 * k, 10 * k, Theme.CARD_HOVER);
        for (int i = 0; i <= categories.length + 1; i++) {
            float ty = y + (80 + i * 40) * k;
            boolean hover = over(x + 12 * k, ty, sideW - 24 * k, 36 * k);
            String title = i == categories.length + 1 ? "Конфиги" : i == categories.length ? "Оформление"
                    : categories[i].title;
            g.text(title, x + 28 * k, ty + 18 * k, 16 * k, i == active, i == active || hover ? Theme.TEXT : Theme.MUTED);
            if (hover && leftClicked) {
                themeTab = i == categories.length;
                configTab = i == categories.length + 1;
                if (i < categories.length) category = categories[i];
                gridScroll = 0;
                selected = null;
                scroll = 0;
            }
        }

        float bx = x + 12 * k, by = y + winH - 52 * k, bw = sideW - 24 * k, bh = 40 * k;
        float hover = anim("editor", over(bx, by, bw, bh));
        g.round(bx, by, bw, bh, 10 * k, Theme.mix(Theme.CARD, Theme.accent(), hover));
        g.textCentered("Редактор HUD", bx + bw / 2, by + bh / 2, 16 * k, true, Theme.TEXT);
        boolean openEditor = leftClicked && over(bx, by, bw, bh);

        // Content
        float cx = x + sideW + 20 * k, cw = winW - sideW - 48 * k;
        g.text(configTab ? "Конфиги" : themeTab ? "Оформление" : category.title, cx, y + 36 * k, 22 * k, true, Theme.TEXT);
        g.text(configTab ? "Пресеты всех настроек" : themeTab ? "Цвета, размер и анимации"
                : binding != null ? "Нажми клавишу (Delete: убрать бинд)" : "ЛКМ: вкл/выкл · ПКМ: настройки · СКМ: бинд",
                cx, y + 60 * k, 14 * k, false, Theme.MUTED);

        if (configTab) {
            configs(g, cx, y + 88 * k, cw, k);
        } else if (themeTab) {
            settings(g, Theme.SETTINGS, cx, y + 88 * k, cw, y + winH, k);
        } else {
            modules(g, cx, y + 84 * k, cw, y + winH - 10 * k, k);
        }

        // Settings side panel
        if (selected != null) shownInPanel = selected;
        if (slide > 0.01f && shownInPanel != null) {
            float px = x + winW + 12 * k + (1 - slide) * 30 * k;
            float base = g.alpha;
            g.alpha = base * slide;
            g.shadow(px, y, panelW, winH, 18 * k, 14 * k);
            g.round(px, y, panelW, winH, 18 * k, Theme.BG);
            g.text(shownInPanel.name, px + 18 * k, y + 32 * k, 20 * k, true, Theme.TEXT);
            g.text(shownInPanel.description, px + 18 * k, y + 56 * k, 12 * k, false, Theme.MUTED);
            boolean hands = shownInPanel == Modules.VIEWMODEL;
            float bottom = y + winH - (hands ? 64 : 12) * k;
            if (shownInPanel.settings.isEmpty()) {
                g.text("Настроек пока нет", px + 18 * k, y + 100 * k, 14 * k, false, Theme.MUTED);
            } else {
                float end = settings(g, shownInPanel.settings, px + 18 * k, y + 84 * k - scroll * k, panelW - 36 * k,
                        bottom, k);
                scrollMax = Math.max(0, (end + scroll * k - bottom) / k + 8);
                if (scrollMax > 0) g.text("колесо: листать", px + 18 * k, y + 74 * k, 12 * k, false, Theme.accent());
            }
            if (hands) {
                float hx = px + 12 * k, hy = y + winH - 52 * k, hw = panelW - 24 * k;
                g.round(hx, hy, hw, 40 * k, 10 * k, Theme.accent());
                g.textCentered("Настроить мышкой", hx + hw / 2, hy + 20 * k, 16 * k, true, Theme.TEXT);
                openHands = leftClicked && over(hx, hy, hw, 40 * k);
            }
            g.alpha = base;
        }

        if (openEditor) client.setScreen(new HudEditorScreen());
        if (openHands) client.setScreen(new HandEditorScreen());
    }

    private void modules(Gfx g, float x, float y, float w, float bottom, float k) {
        float cardW = (w - 10 * k) / 2, cardH = 56 * k, row = cardH + 8 * k;
        int total = 0;
        for (Module m : Modules.ALL) {
            if (m.category == category) total++;
        }
        int visible = (int) ((bottom - y + 8 * k) / row);
        gridMax = Math.max(0, ((total + 1) / 2 - visible) * 64);
        gridScroll = Math.min(gridScroll, gridMax);
        int skip = Math.round(gridScroll / 64);
        int i = 0;
        for (Module m : Modules.ALL) {
            if (m.category != category) continue;
            int line = i / 2 - skip;
            float cx = x + (i % 2) * (cardW + 10 * k), cy = y + line * row;
            i++;
            if (line < 0 || line >= visible) continue;
            boolean hovered = over(cx, cy, cardW, cardH);
            float hover = anim("h" + m.id, hovered);
            float on = anim(m, m.enabled);
            cy -= hover * 2 * k;
            if (m == selected) g.round(cx - 2 * k, cy - 2 * k, cardW + 4 * k, cardH + 4 * k, 14 * k, Theme.accent());
            g.round(cx, cy, cardW, cardH, 12 * k, Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover));
            g.text(m.name, cx + 14 * k, cy + 19 * k, 16 * k, true, Theme.TEXT);
            String note = m == binding ? "Нажми клавишу…" : m.description;
            g.text(note, cx + 14 * k, cy + 40 * k, 12 * k, false, m == binding ? Theme.accent() : Theme.MUTED);
            if (m.key != 0) {
                String key = "[" + keyName(m.key) + "]";
                g.text(key, cx + cardW - 54 * k - g.textWidth(key, 12 * k, true), cy + 19 * k, 12 * k, true,
                        Theme.accent());
            }
            toggle(g, cx + cardW - 46 * k, cy + 9 * k, on, k);
            if (hovered && leftClicked) {
                m.enabled = !m.enabled;
                Notifications.push(m);
            }
            if (hovered && middleClicked) binding = m;
            if (hovered && rightClicked) {
                selected = selected == m ? null : m;
                scroll = 0;
            }
        }
        if (gridMax > 0) {
            float track = visible * row - 8 * k, size = track * visible / ((total + 1) / 2);
            g.round(x + w + 6 * k, y + (track - size) * gridScroll / gridMax, 3 * k, size, k, Theme.accent());
        }
    }

    private void listenForKey() {
        if (binding == null) return;
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            if (key == GLFW.GLFW_KEY_RIGHT_SHIFT || !Input.key(key)) continue;
            binding.key = key == GLFW.GLFW_KEY_DELETE ? 0 : key;
            binding = null;
            return;
        }
    }

    private static String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase(Locale.ROOT);
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "Space";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LShift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCtrl";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LAlt";
            default -> "#" + key;
        };
    }

    private boolean button(Gfx g, String label, float x, float y, float w, float h, int color, float k) {
        boolean hover = over(x, y, w, h);
        g.round(x, y, w, h, 9 * k, hover ? Theme.mix(color, Theme.TEXT, 0.15f) : color);
        g.textCentered(label, x + w / 2, y + h / 2, 14 * k, true, Theme.TEXT);
        return hover && leftClicked;
    }

    private void configs(Gfx g, float x, float y, float w, float k) {
        float half = (w - 10 * k) / 2;
        g.text("Готовые", x, y + 8 * k, 14 * k, false, Theme.MUTED);
        if (button(g, "Максимум FPS", x, y + 22 * k, half, 40 * k, Theme.CARD, k)) Presets.performance();
        if (button(g, "Красота", x + half + 10 * k, y + 22 * k, half, 40 * k, Theme.CARD, k)) Presets.beauty();
        y += 82 * k;
        g.text("Свои", x, y + 8 * k, 14 * k, false, Theme.MUTED);
        for (int slot = 1; slot <= 3; slot++) {
            float rowY = y + 22 * k + (slot - 1) * 52 * k;
            g.round(x, rowY, w, 44 * k, 10 * k, Theme.CARD);
            boolean exists = Config.hasPreset(slot);
            g.text("Пресет " + slot + (exists ? "" : " (пусто)"), x + 14 * k, rowY + 22 * k, 16 * k, true,
                    exists ? Theme.TEXT : Theme.MUTED);
            if (button(g, "Сохранить", x + w - 214 * k, rowY + 6 * k, 100 * k, 32 * k, Theme.CARD_HOVER, k)) {
                Config.savePreset(slot);
            }
            if (button(g, "Загрузить", x + w - 108 * k, rowY + 6 * k, 100 * k, 32 * k,
                    exists ? Theme.accent() : Theme.CARD_HOVER, k)) {
                Config.loadPreset(slot);
            }
        }
    }

    private void toggle(Gfx g, float x, float y, float t, float k) {
        g.round(x, y, 34 * k, 20 * k, 10 * k, Theme.mix(0xFF4A4642, Theme.accent(), t));
        g.circle(x + (10 + 14 * t) * k, y + 10 * k, 7 * k, Theme.TEXT);
    }

    /** Draws the rows that fit above {@code bottom}; returns where the list ends. */
    private float settings(Gfx g, List<Setting> list, float x, float y, float w, float bottom, float k) {
        float top = (g.height - 490 * k) / 2 + 80 * k;
        for (Setting s : list) {
            float rowH = switch (s.type) {
                case TOGGLE -> 40 * k;
                case SLIDER -> 52 * k;
                case MODE -> 58 * k;
                case COLOR -> 60 * k;
                case HIDDEN -> 0;
            };
            if (rowH > 0 && y >= top && y + rowH <= bottom + 8 * k) row(g, s, x, y, w, k);
            y += rowH;
        }
        return y;
    }

    private void row(Gfx g, Setting s, float x, float y, float w, float k) {
        switch (s.type) {
            case HIDDEN -> {}
            case TOGGLE -> {
                g.text(s.name, x, y + 16 * k, 14 * k, false, Theme.TEXT);
                toggle(g, x + w - 34 * k, y + 6 * k, anim(s, s.on()), k);
                if (leftClicked && over(x, y, w, 32 * k)) s.value = s.on() ? 0 : 1;
            }
            case SLIDER -> {
                g.text(s.name, x, y + 10 * k, 14 * k, false, Theme.TEXT);
                String value = s.step < 0.1f ? String.format(Locale.ROOT, "%.2f", s.value)
                        : s.step < 1 ? String.format(Locale.ROOT, "%.1f", s.value)
                        : String.valueOf(Math.round(s.value));
                g.text(value, x + w - g.textWidth(value, 14 * k, true), y + 10 * k, 14 * k, true, Theme.accent());
                if (leftClicked && over(x - 8 * k, y + 20 * k, w + 16 * k, 22 * k)) dragging = s;
                if (dragging == s) s.set(s.min + (mx - x) / w * (s.max - s.min));
                float t = (s.value - s.min) / (s.max - s.min);
                g.round(x, y + 28 * k, w, 6 * k, 3 * k, Theme.CARD_HOVER);
                g.round(x, y + 28 * k, Math.max(6 * k, w * t), 6 * k, 3 * k, Theme.accent());
                g.circle(x + w * t, y + 31 * k, 8 * k, Theme.TEXT);
            }
            case MODE -> {
                g.text(s.name, x, y + 10 * k, 14 * k, false, Theme.TEXT);
                boolean hover = over(x, y + 20 * k, w, 30 * k);
                g.round(x, y + 20 * k, w, 30 * k, 8 * k, hover ? Theme.CARD_HOVER : Theme.CARD);
                g.textCentered("‹  " + s.options[(int) s.value] + "  ›", x + w / 2, y + 35 * k, 14 * k, true,
                        Theme.TEXT);
                if (leftClicked && hover) {
                    int step = mx < x + w / 3 ? -1 : 1;
                    s.value = ((int) s.value + step + s.options.length) % s.options.length;
                }
            }
            case COLOR -> {
                g.text(s.name, x, y + 10 * k, 14 * k, false, Theme.TEXT);
                for (int i = 0; i < Theme.ACCENTS.length; i++) {
                    float sx = x + 12 * k + i * 32 * k, sy = y + 34 * k;
                    if ((int) s.value == i) g.circle(sx, sy, 14 * k, Theme.TEXT);
                    g.circle(sx, sy, 11 * k, Theme.ACCENTS[i]);
                    if (leftClicked && over(sx - 14 * k, sy - 14 * k, 28 * k, 28 * k)) s.value = i;
                }
            }
        }
    }
}
