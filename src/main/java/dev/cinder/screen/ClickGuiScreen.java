package dev.cinder.screen;

import dev.cinder.Config;
import dev.cinder.Input;
import dev.cinder.hud.HudRenderer;
import dev.cinder.hud.Notifications;
import dev.cinder.module.Category;
import dev.cinder.module.Module;
import dev.cinder.module.Modules;
import dev.cinder.module.Setting;
import dev.cinder.module.Theme;
import dev.cinder.render.Anim;
import dev.cinder.render.Gfx;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

/** One column per category; settings unfold under their module. */
public final class ClickGuiScreen extends BaseScreen {
    private static final float COL = 170, GAP = 8, HEADER = 38, ROW = 30;
    private static final Category[] ORDER = {Category.COMBAT, Category.UTIL, Category.VISUALS, Category.WORLD,
            Category.HUD, Category.MISC};
    private static final Map<Category, float[]> SCROLL = new EnumMap<>(Category.class);

    /** "theme", "configs" or null. */
    private static String window;
    private static Module expanded;

    private final ColorPicker picker = new ColorPicker();
    private final Map<Object, Anim> anims = new HashMap<>();
    private final Anim windowAnim = new Anim();
    private Setting dragging, openColor;
    private Module binding, hovered;
    private boolean middleDown = true, middleClicked;
    private Category under;

    public ClickGuiScreen() {
        super("Cinder");
    }

    private float anim(Object key, boolean active) {
        return anims.computeIfAbsent(key, x -> new Anim()).to(active ? 1 : 0, Theme.speed() * 1.4f);
    }

    private static float[] scroll(Category c) {
        return SCROLL.computeIfAbsent(c, x -> new float[2]); // offset, maximum
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (window == null && under != null) {
            float[] s = scroll(under);
            s[0] = Math.max(0, Math.min(s[1], s[0] - (float) vertical * 36));
        }
        return true;
    }

    @Override
    protected void draw(Gfx g, float k) {
        HudRenderer.animate();
        float columnsWidth = ORDER.length * COL + (ORDER.length - 1) * GAP;
        k = Math.min(k, Math.min(g.width / (columnsWidth + 24), g.height / 560f));
        if (!leftDown) dragging = null;
        boolean middle = Input.mouse(2);
        middleClicked = middle && !middleDown;
        middleDown = middle;
        listenForKey();

        float fade = g.alpha;
        g.gradient(0, 0, g.width, g.height, 0x99060408, 0xCC0C070A);
        g.gradient(0, g.height * 0.6f, g.width, g.height * 0.4f, Theme.accent() & 0x00FFFFFF,
                (Theme.accent() & 0xFFFFFF) | 0x30000000);

        float left = (g.width - columnsWidth * k) / 2;
        float top = 66 * k, bottom = g.height - 62 * k;
        g.logo(left + 17 * k, 34 * k, 36 * k);
        g.title("CINDER", left + 40 * k, 34 * k, 28 * k, Theme.accent(), Theme.accent2());
        String hint = binding != null ? "Нажми клавишу (Delete: убрать бинд)"
                : "ЛКМ: вкл/выкл  ·  ПКМ: настройки  ·  СКМ: бинд";
        g.text(hint, left + columnsWidth * k - g.textWidth(hint, 14 * k, false), 34 * k, 14 * k, false, Theme.MUTED);

        // While a window is open, clicks belong to it.
        boolean clicked = leftClicked, right = rightClicked, mid = middleClicked;
        if (window != null) leftClicked = rightClicked = middleClicked = false;
        hovered = null;
        under = null;
        for (int i = 0; i < ORDER.length; i++) {
            float slide = (1 - Math.min(1, open.value * (1.6f - i * 0.08f))) * 40 * k;
            column(g, ORDER[i], left + i * (COL + GAP) * k, top + slide, bottom - top, k);
        }
        leftClicked = clicked;
        rightClicked = right;
        middleClicked = mid;

        boolean openEditor = bottomBar(g, k);
        if (hovered != null && window == null) {
            String text = hovered.description;
            float w = g.textWidth(text, 14 * k, false) + 20 * k;
            float tx = Math.min(mx + 14 * k, g.width - w - 4), ty = Math.min(my + 14 * k, g.height - 30 * k);
            g.round(tx, ty, w, 24 * k, 4 * k, 0xF0141118);
            g.text(text, tx + 10 * k, ty + 12 * k, 14 * k, false, Theme.TEXT);
        }

        float t = windowAnim.to(window != null ? 1 : 0, Theme.speed() * 1.4f);
        if (window != null) window(g, k, fade * t);
        g.alpha = fade;
        if (openEditor) client.setScreen(new HudEditorScreen());
    }

    private void column(Gfx g, Category category, float x, float y, float maxHeight, float k) {
        float w = COL * k, head = HEADER * k;
        float[] scroll = scroll(category);
        float content = 0;
        for (Module m : Modules.ALL) {
            if (m.category == category) content += ROW * k + settingsHeight(m, k);
        }
        float body = Math.min(content + 6 * k, maxHeight - head);
        float max = Math.max(0, content + 6 * k - body);
        scroll[1] = max / k;
        scroll[0] = Math.min(scroll[0], scroll[1]);
        if (over(x, y, w, head + body)) under = category;

        if (Theme.GLOW.on()) g.glow(x, y, w, head + body, 6 * k, 6 * k);
        g.round(x, y, w, head + body, 6 * k, 0xF2100D13);
        g.title(category.title.toUpperCase(Locale.ROOT), x + 12 * k, y + head / 2, 16 * k, Theme.TEXT, Theme.TEXT);
        g.hgradient(x + 12 * k, y + head - 3 * k, w - 24 * k, 2 * k, Theme.accent(), Theme.accent2());

        float top = y + head + 3 * k, end = y + head + body - 3 * k;
        float rowY = top - scroll[0] * k;
        for (Module m : Modules.ALL) {
            if (m.category != category) continue;
            float rowH = ROW * k;
            if (rowY >= top - rowH / 2 && rowY + rowH <= end + rowH / 2) module(g, m, x, rowY, w, k);
            rowY += rowH;
            float extra = settingsHeight(m, k);
            if (extra > 0) settings(g, m, x, rowY, w, top, end, k);
            rowY += extra;
        }
        if (max > 0) {
            float track = end - top, size = track * body / (content + 6 * k);
            g.rect(x + w - 3 * k, top + (track - size) * (scroll[0] * k / max), 2 * k, size, Theme.accent());
        }
    }

    private void module(Gfx g, Module m, float x, float y, float w, float k) {
        boolean over = over(x, y, w, ROW * k);
        if (over) hovered = m;
        float on = anim(m, m.enabled), hover = anim("h" + m.id, over);
        if (hover > 0.01f) g.rect(x + 4 * k, y + k, w - 8 * k, (ROW - 2) * k, ((int) (hover * 34) << 24) | 0xFFFFFF);
        if (on > 0.01f) {
            float base = g.alpha;
            g.alpha = base * on;
            g.hgradient(x + 4 * k, y + k, (w - 8 * k) * (0.4f + 0.6f * on), (ROW - 2) * k,
                    (Theme.accent() & 0xFFFFFF) | 0x70000000, Theme.accent2() & 0x00FFFFFF);
            g.rect(x + 4 * k, y + k, 3 * k, (ROW - 2) * k, Theme.accent());
            g.alpha = base;
        }
        String label = m == binding ? "Нажми клавишу…" : m.name;
        g.text(label, x + (13 + 3 * hover) * k, y + ROW * k / 2, 14 * k, true,
                Theme.mix(Theme.MUTED, Theme.TEXT, Math.max(on, hover)));
        String tail = m.key != 0 ? keyName(m.key) : m.settings.stream().anyMatch(s -> s.type != Setting.Type.HIDDEN)
                ? (m == expanded ? "–" : "+") : "";
        g.text(tail, x + w - 12 * k - g.textWidth(tail, 12 * k, true), y + ROW * k / 2, 12 * k, true,
                m.key != 0 ? Theme.accent2() : Theme.MUTED);
        if (!over) return;
        if (leftClicked) {
            m.enabled = !m.enabled;
            Notifications.push(m);
        }
        if (middleClicked) binding = m;
        if (rightClicked) {
            expanded = expanded == m ? null : m;
            openColor = null;
        }
    }

    private float rowHeight(Setting s, float k) {
        return switch (s.type) {
            case TOGGLE -> 28 * k;
            case SLIDER -> 36 * k;
            case MODE -> 46 * k;
            case COLOR -> 28 * k + (s == openColor ? ColorPicker.height(k) : 0);
            case HIDDEN -> 0;
        };
    }

    private float settingsHeight(Module m, float k) {
        if (m != expanded) return 0;
        float h = 0;
        for (Setting s : m.settings) h += rowHeight(s, k);
        if (m == Modules.VIEWMODEL) h += 32 * k;
        return h == 0 ? 0 : h + 8 * k;
    }

    private void settings(Gfx g, Module m, float x, float y, float w, float top, float end, float k) {
        float total = settingsHeight(m, k);
        float from = Math.max(y, top), to = Math.min(y + total, end);
        if (to > from) g.rect(x + 4 * k, from, w - 8 * k, to - from, 0x50000000);
        float rowY = y + 4 * k;
        for (Setting s : m.settings) {
            float h = rowHeight(s, k);
            if (h > 0 && rowY >= top - 4 * k && rowY + h <= end + 4 * k) row(g, s, x + 12 * k, rowY, w - 24 * k, k);
            rowY += h;
        }
        if (m == Modules.VIEWMODEL && rowY >= top && rowY + 28 * k <= end + 4 * k
                && button(g, "Настроить мышкой", x + 10 * k, rowY + 2 * k, w - 20 * k, 26 * k, Theme.accent(), k)) {
            client.setScreen(new HandEditorScreen());
        }
    }

    private void row(Gfx g, Setting s, float x, float y, float w, float k) {
        switch (s.type) {
            case HIDDEN -> {}
            case TOGGLE -> {
                float t = anim(s, s.on());
                g.text(s.name, x, y + 14 * k, 12 * k, false, Theme.TEXT);
                g.round(x + w - 26 * k, y + 7 * k, 26 * k, 14 * k, 7 * k, Theme.mix(0xFF3A3342, Theme.accent(), t));
                g.circle(x + w - (19 - 12 * t) * k, y + 14 * k, 5 * k, Theme.TEXT);
                if (leftClicked && over(x, y, w, 28 * k)) s.value = s.on() ? 0 : 1;
            }
            case SLIDER -> {
                g.text(s.name, x, y + 10 * k, 12 * k, false, Theme.TEXT);
                String value = s.step < 0.1f ? String.format(Locale.ROOT, "%.2f", s.value)
                        : s.step < 1 ? String.format(Locale.ROOT, "%.1f", s.value)
                        : String.valueOf(Math.round(s.value));
                g.text(value, x + w - g.textWidth(value, 12 * k, true), y + 10 * k, 12 * k, true, Theme.accent2());
                if (leftClicked && over(x - 6 * k, y + 18 * k, w + 12 * k, 16 * k)) dragging = s;
                if (dragging == s) s.set(s.min + (mx - x) / w * (s.max - s.min));
                float t = Math.max(0, Math.min(1, (s.value - s.min) / (s.max - s.min)));
                g.rect(x, y + 24 * k, w, 4 * k, Theme.CARD_HOVER);
                g.hgradient(x, y + 24 * k, w * t, 4 * k, Theme.accent(), Theme.gradient(t));
                g.rect(x + w * t - 2 * k, y + 20 * k, 4 * k, 12 * k, Theme.TEXT);
            }
            case MODE -> {
                g.text(s.name, x, y + 10 * k, 12 * k, false, Theme.TEXT);
                boolean over = over(x, y + 19 * k, w, 24 * k);
                g.round(x, y + 19 * k, w, 24 * k, 4 * k, over ? Theme.CARD_HOVER : Theme.CARD);
                g.textCentered("‹  " + s.options[(int) s.value] + "  ›", x + w / 2, y + 31 * k, 12 * k, true,
                        Theme.TEXT);
                if (over && (leftClicked || rightClicked)) {
                    int step = rightClicked || mx < x + w / 3 ? -1 : 1;
                    s.value = ((int) s.value + step + s.options.length) % s.options.length;
                }
            }
            case COLOR -> {
                g.text(s.name, x, y + 14 * k, 12 * k, false, Theme.TEXT);
                g.round(x + w - 34 * k, y + 6 * k, 34 * k, 16 * k, 4 * k, s.rgb());
                if (leftClicked && over(x, y, w, 28 * k)) openColor = openColor == s ? null : s;
                if (openColor == s) picker.draw(g, this, s, x, y + 30 * k, w, k);
            }
        }
    }

    private boolean bottomBar(Gfx g, float k) {
        float bw = 150 * k, bh = 34 * k, gap = 8 * k;
        float x = g.width / 2f - (bw * 3 + gap * 2) / 2, y = g.height - 48 * k;
        boolean editor = button(g, "Редактор HUD", x, y, bw, bh, Theme.CARD, k);
        if (button(g, "Оформление", x + bw + gap, y, bw, bh, "theme".equals(window) ? Theme.accent() : Theme.CARD, k)) {
            window = "theme".equals(window) ? null : "theme";
            openColor = null;
        }
        if (button(g, "Конфиги", x + (bw + gap) * 2, y, bw, bh, "configs".equals(window) ? Theme.accent()
                : Theme.CARD, k)) {
            window = "configs".equals(window) ? null : "configs";
        }
        return editor;
    }

    private void window(Gfx g, float k, float alpha) {
        boolean theme = "theme".equals(window);
        float w = 320 * k;
        float h = 56 * k;
        if (theme) {
            for (Setting s : Theme.SETTINGS) h += rowHeight(s, k);
        } else {
            h += 244 * k;
        }
        float x = (g.width - w) / 2, y = Math.max(4 * k, (g.height - 54 * k - h) / 2);
        g.alpha = alpha;
        g.glow(x, y, w, h, 8 * k, 14 * k);
        g.round(x, y, w, h, 8 * k, 0xFA121015);
        g.hgradient(x + 8 * k, y, w - 16 * k, 3 * k, Theme.accent(), Theme.accent2());
        g.title(theme ? "ОФОРМЛЕНИЕ" : "КОНФИГИ", x + 18 * k, y + 26 * k, 16 * k, Theme.TEXT, Theme.TEXT);
        boolean close = button(g, "✕", x + w - 38 * k, y + 12 * k, 28 * k, 28 * k, Theme.CARD, k);
        if (theme) {
            float rowY = y + 48 * k;
            for (Setting s : Theme.SETTINGS) {
                float rowH = rowHeight(s, k);
                row(g, s, x + 18 * k, rowY, w - 36 * k, k);
                rowY += rowH;
            }
        } else {
            configs(g, x + 18 * k, y + 50 * k, w - 36 * k, k);
        }
        if (close) window = null;
    }

    private void configs(Gfx g, float x, float y, float w, float k) {
        float half = (w - 8 * k) / 2;
        g.text("Готовые", x, y + 8 * k, 12 * k, false, Theme.MUTED);
        if (button(g, "Максимум FPS", x, y + 20 * k, half, 34 * k, Theme.CARD, k)) Presets.performance();
        if (button(g, "Красота", x + half + 8 * k, y + 20 * k, half, 34 * k, Theme.CARD, k)) Presets.beauty();
        y += 68 * k;
        g.text("Свои", x, y + 8 * k, 12 * k, false, Theme.MUTED);
        for (int slot = 1; slot <= 3; slot++) {
            float rowY = y + 20 * k + (slot - 1) * 50 * k;
            g.round(x, rowY, w, 42 * k, 5 * k, Theme.CARD);
            boolean exists = Config.hasPreset(slot);
            g.text("Слот " + slot, x + 12 * k, rowY + 21 * k, 14 * k, true, exists ? Theme.TEXT : Theme.MUTED);
            if (button(g, "Сохранить", x + w - 180 * k, rowY + 7 * k, 84 * k, 28 * k, Theme.CARD_HOVER, k)) {
                Config.savePreset(slot);
            }
            if (button(g, "Загрузить", x + w - 90 * k, rowY + 7 * k, 84 * k, 28 * k,
                    exists ? Theme.accent() : Theme.CARD_HOVER, k)) {
                Config.loadPreset(slot);
            }
        }
    }

    private boolean button(Gfx g, String label, float x, float y, float w, float h, int color, float k) {
        boolean hover = over(x, y, w, h);
        int fill = hover ? Theme.mix(color, Theme.TEXT, 0.14f) : color;
        g.round(x, y, w, h, 5 * k, fill);
        g.textCentered(label, x + w / 2, y + h / 2, 14 * k, true, Theme.on(fill));
        return hover && leftClicked;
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
}
