package dev.aurora.screen;

import dev.aurora.lyrics.Lyrics;
import dev.aurora.Config;
import dev.aurora.Input;
import dev.aurora.hud.HudRenderer;
import dev.aurora.hud.Notifications;
import dev.aurora.module.Category;
import dev.aurora.module.Module;
import dev.aurora.module.Modules;
import dev.aurora.module.Setting;
import dev.aurora.module.Theme;
import dev.aurora.render.Anim;
import dev.aurora.render.Gfx;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

/** One column per category; settings unfold under their module. */
public final class ClickGuiScreen extends BaseScreen {
    private static final float COL = 200, GAP = 16, HEADER = 48, ROW = 38;
    private static final Category[] ORDER = {Category.COMBAT, Category.UTIL, Category.VISUALS, Category.WORLD,
            Category.HUD};
    private static final Map<Category, float[]> SCROLL = new EnumMap<>(Category.class);

    /** "theme", "configs" or null. */
    private static String window;
    private static Module expanded;
    private static String query = "";
    /** The song title typed into the music window. */
    private String title = "";

    private final ColorPicker picker = new ColorPicker();
    private final Map<Object, Anim> anims = new HashMap<>();
    private final Anim windowAnim = new Anim();
    private Setting dragging, openColor;
    private Module binding, hovered;
    private boolean middleDown = true, middleClicked;
    private Category under;

    public ClickGuiScreen() {
        super("Aurora");
    }

    private float anim(Object key, boolean active) {
        return anims.computeIfAbsent(key, x -> new Anim()).to(active ? 1 : 0, Theme.speed() * 1.4f);
    }

    /** Modules of a column that match the search; the last column also holds the rest. */
    private static boolean shows(Category column, Module m) {
        Category own = m.category == Category.MISC ? Category.HUD : m.category;
        if (own != column || m == Modules.COSMETICS) return false;
        if (query.isEmpty()) return true;
        String q = query.toLowerCase(Locale.ROOT);
        return m.name.toLowerCase(Locale.ROOT).contains(q) || m.description.toLowerCase(Locale.ROOT).contains(q);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if ("music".equals(window) && title.length() < 60 && input.codepoint() >= 32) {
            title += Character.toString(input.codepoint());
        }
        if (binding == null && window == null && query.length() < 20 && input.codepoint() >= 32) {
            query += Character.toString(input.codepoint());
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if ("music".equals(window)) {
            if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !title.isEmpty()) {
                title = title.substring(0, title.length() - 1);
                return true;
            }
            if (input.key() == GLFW.GLFW_KEY_ENTER || input.key() == GLFW.GLFW_KEY_KP_ENTER) {
                find();
                return true;
            }
        }
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && binding == null && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return super.keyPressed(input);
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

    private List<String> songs = List.of();
    private int page;
    private long listed;

    @Override
    protected void draw(Gfx g, float k) {
        HudRenderer.animate();
        float columnsWidth = ORDER.length * COL + (ORDER.length - 1) * GAP;
        k = Math.min(k, Math.min(g.width / (columnsWidth + 40), g.height / 600f));
        if (!leftDown) dragging = null;
        boolean middle = Input.mouse(2);
        middleClicked = middle && !middleDown;
        middleDown = middle;
        listenForKey();

        float fade = g.alpha;
        g.gradient(0, 0, g.width, g.height, 0x40080814, 0x70080814);

        float left = (g.width - columnsWidth * k) / 2;
        float top = 46 * k, bottom = g.height - 78 * k;
        String hint = binding != null ? "Нажми клавишу (Delete: убрать бинд)"
                : "ЛКМ: вкл/выкл  ·  ПКМ: настройки  ·  СКМ: бинд";
        g.textCentered(hint, g.width / 2f, 24 * k, 13 * k, false, Theme.MUTED);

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

        int action = bottomBar(g, k);
        if (hovered != null && window == null) {
            String text = hovered.description;
            float w = g.textWidth(text, 14 * k, false) + 20 * k;
            float tx = Math.min(mx + 14 * k, g.width - w - 4), ty = Math.min(my + 14 * k, g.height - 30 * k);
            g.glass(tx, ty, w, 24 * k, 12 * k, 0xC014162C);
            g.text(text, tx + 10 * k, ty + 12 * k, 14 * k, false, Theme.TEXT);
        }

        float t = windowAnim.to(window != null ? 1 : 0, Theme.speed() * 1.4f);
        if (window != null) window(g, k, fade * t);
        g.alpha = fade;
        if (action == 1) client.setScreen(new HudEditorScreen());
        if (action == 2) client.setScreen(new WardrobeScreen(this));
    }

    private void column(Gfx g, Category category, float x, float y, float maxHeight, float k) {
        float w = COL * k, head = HEADER * k;
        float[] scroll = scroll(category);
        float content = 0;
        for (Module m : Modules.ALL) {
            if (shows(category, m)) content += (ROW + 3) * k + settingsHeight(m, k);
        }
        float body = Math.min(content + 6 * k, maxHeight - head);
        float max = Math.max(0, content + 6 * k - body);
        scroll[1] = max / k;
        scroll[0] = Math.min(scroll[0], scroll[1]);
        if (over(x, y, w, head + body)) under = category;

        float r = Theme.ROUNDING.value * 1.6f * k;
        g.shadow(x, y, w, head + body, r, 16 * k);
        g.glass(x, y, w, head + body, r, Theme.tint());
        String title = category == Category.COMBAT ? "Бой" : category.title;
        float tw = g.textWidth(title, 18 * k, true);
        g.circle(x + (w - tw) / 2 - 12 * k, y + head / 2, 5 * k, Theme.accent2());
        g.text(title, x + (w - tw) / 2, y + head / 2, 18 * k, true, Theme.TEXT);

        float top = y + head, end = y + head + body - 4 * k;
        float rowY = top - scroll[0] * k;
        for (Module m : Modules.ALL) {
            if (!shows(category, m)) continue;
            float rowH = ROW * k;
            if (rowY >= top - rowH / 2 && rowY + rowH <= end + rowH / 2) module(g, m, x, rowY, w, k);
            rowY += rowH + 3 * k;
            float extra = settingsHeight(m, k);
            if (extra > 0) settings(g, m, x, rowY, w, top, end, k);
            rowY += extra;
        }
        if (max > 0) {
            float track = end - top, size = track * body / (content + 6 * k);
            g.round(x + w - 5 * k, top + (track - size) * (scroll[0] * k / max), 3 * k, size, k, 0x90FFFFFF);
        }
    }

    private void module(Gfx g, Module m, float x, float y, float w, float k) {
        boolean over = over(x, y, w, ROW * k);
        if (over) hovered = m;
        float on = anim(m, m.enabled), hover = anim("h" + m.id, over);
        float rx = x + 8 * k, rw = w - 16 * k, rr = Math.min(Theme.ROUNDING.value, 14) * k;
        if (hover > 0.01f) g.round(rx, y, rw, ROW * k, rr, ((int) (hover * 26) << 24) | 0xFFFFFF);
        if (on > 0.01f) {
            g.round(rx, y, rw, ROW * k, rr, ((int) (on * 44) << 24) | 0xFFFFFF);
            g.rect(rx + rr, y, rw - rr * 2, Math.max(1, k), ((int) (on * 90) << 24) | 0xFFFFFF);
            g.circle(rx + rw - 14 * k, y + ROW * k / 2, 6 * k * on, (Theme.accent() & 0xFFFFFF) | 0x45000000);
            g.circle(rx + rw - 14 * k, y + ROW * k / 2, 3 * k * on, Theme.accent());
        }
        String label = m == binding ? "Нажми клавишу…" : m.name;
        g.text(label, rx + 13 * k, y + ROW * k / 2, 14 * k, true,
                Theme.mix(Theme.MUTED, Theme.TEXT, Math.max(on, hover)));
        String tail = m.key != 0 ? keyName(m.key) : "";
        g.text(tail, rx + rw - 26 * k - g.textWidth(tail, 11 * k, true), y + ROW * k / 2, 11 * k, true, Theme.MUTED);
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
        if (to > from) g.round(x + 8 * k, from, w - 16 * k, to - from, 12 * k, 0x38000000);
        float rowY = y + 4 * k;
        for (Setting s : m.settings) {
            float h = rowHeight(s, k);
            if (h > 0 && rowY >= top - 4 * k && rowY + h <= end + 4 * k) row(g, s, x + 18 * k, rowY, w - 36 * k, k);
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
                g.round(x + w - 30 * k, y + 6 * k, 30 * k, 17 * k, 9 * k, Theme.mix(0x40FFFFFF, Theme.accent(), t));
                g.circle(x + w - (21.5f - 13 * t) * k, y + 14.5f * k, 6.5f * k, Theme.TEXT);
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
                g.round(x, y + 23 * k, w, 6 * k, 3 * k, Theme.CARD_HOVER);
                g.hgradient(x + 2 * k, y + 23 * k, Math.max(0, w * t - 2 * k), 6 * k, Theme.accent(), Theme.gradient(t));
                g.circle(x + w * t, y + 26 * k, 6 * k, Theme.TEXT);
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

    /** Search box and tabs. Returns 1 for the HUD editor, 2 for the wardrobe. */
    private int bottomBar(Gfx g, float k) {
        float h = 50 * k, y = g.height - 64 * k;
        String[] tabs = {"Модули", "Гардероб", "Музыка", "Темы", "Конфиги", "HUD"};
        float tab = 98 * k, search = 220 * k, gap = 14 * k;
        float width = search + gap + tab * tabs.length + 10 * k;
        float x = (g.width - width) / 2;
        g.glass(x, y, search, h, h / 2, Theme.tint());
        String text = query.isEmpty() ? "Поиск…" : query + "_";
        g.text(text, x + 20 * k, y + h / 2, 14 * k, false, query.isEmpty() ? Theme.MUTED : Theme.TEXT);

        float bx = x + search + gap;
        g.glass(bx, y, tab * tabs.length + 10 * k, h, h / 2, Theme.tint());
        int action = 0;
        for (int i = 0; i < tabs.length; i++) {
            float tx = bx + 5 * k + i * tab;
            boolean active = i == 0 && window == null || i == 2 && "music".equals(window)
                    || i == 3 && "theme".equals(window) || i == 4 && "configs".equals(window);
            boolean over = over(tx, y + 5 * k, tab, h - 10 * k);
            if (active) g.round(tx, y + 5 * k, tab, h - 10 * k, h, Theme.accent());
            else if (over) g.round(tx, y + 5 * k, tab, h - 10 * k, h, Theme.CARD);
            g.textCentered(tabs[i], tx + tab / 2, y + h / 2, 14 * k, true,
                    active ? Theme.on(Theme.accent()) : Theme.TEXT);
            if (!over || !leftClicked) continue;
            openColor = null;
            switch (i) {
                case 0 -> window = null;
                case 1 -> action = 2;
                case 2 -> {
                    window = "music".equals(window) ? null : "music";
                    songs = Lyrics.songs();
                    Lyrics.fetchMissing();
                }
                case 3 -> window = "theme".equals(window) ? null : "theme";
                case 4 -> window = "configs".equals(window) ? null : "configs";
                default -> action = 1;
            }
        }
        return action;
    }

    private void window(Gfx g, float k, float alpha) {
        boolean theme = "theme".equals(window);
        float w = 320 * k;
        float h = 56 * k;
        if (theme) {
            for (Setting s : Theme.SETTINGS) h += rowHeight(s, k);
        } else if ("music".equals(window)) {
            h += (146 + Math.max(1, Math.min(5, songs.size())) * 42) * k;
        } else {
            h += 244 * k;
        }
        float x = (g.width - w) / 2, y = Math.max(4 * k, (g.height - 70 * k - h) / 2);
        g.alpha = alpha;
        g.shadow(x, y, w, h, 24 * k, 24 * k);
        g.glass(x, y, w, h, 24 * k, 0xB814162C);
        g.title(theme ? "Темы" : "music".equals(window) ? "Музыка" : "Конфиги", x + 18 * k, y + 26 * k, 16 * k, Theme.TEXT, Theme.TEXT);
        boolean close = button(g, "✕", x + w - 38 * k, y + 12 * k, 28 * k, 28 * k, Theme.CARD, k);
        if (theme) {
            float rowY = y + 48 * k;
            for (Setting s : Theme.SETTINGS) {
                float rowH = rowHeight(s, k);
                row(g, s, x + 18 * k, rowY, w - 36 * k, k);
                rowY += rowH;
            }
        } else if ("music".equals(window)) {
            music(g, x + 18 * k, y + 50 * k, w - 36 * k, k);
        } else {
            configs(g, x + 18 * k, y + 50 * k, w - 36 * k, k);
        }
        if (close) window = null;
    }

    private void find() {
        if (title.isBlank()) return;
        Lyrics.search(title);
        title = "";
    }

    private void music(Gfx g, float x, float y, float w, float k) {
        // Texts downloaded while the window is open appear in the list.
        if (System.currentTimeMillis() - listed > 500) {
            listed = System.currentTimeMillis();
            songs = Lyrics.songs();
        }
        g.round(x, y, w - 78 * k, 36 * k, 12 * k, Theme.CARD);
        String typed = title.length() > 22 ? "…" + title.substring(title.length() - 21) : title;
        g.text(title.isEmpty() ? "Название песни…" : typed + "_", x + 12 * k, y + 18 * k, 14 * k, false,
                title.isEmpty() ? Theme.MUTED : Theme.TEXT);
        if (button(g, "Найти", x + w - 72 * k, y, 72 * k, 36 * k, Theme.accent(), k)) find();
        y += 48 * k;

        int pages = Math.max(1, (songs.size() + 4) / 5);
        page = Math.min(page, pages - 1);
        if (songs.isEmpty()) g.text("Пока нет песен", x, y + 20 * k, 14 * k, false, Theme.MUTED);
        for (int i = 0; i < 5 && page * 5 + i < songs.size(); i++) {
            String song = songs.get(page * 5 + i);
            boolean playing = song.equals(Lyrics.current());
            String name = song.length() > 24 ? song.substring(0, 23) + "…" : song;
            String note = Lyrics.searching(song) ? "  (ищу…)" : !Lyrics.hasText(song) ? "  (нет текста)"
                    : Lyrics.hasAudio(song) ? "" : "  (только текст)";
            String label = (playing ? "■  " : "▶  ") + name + note;
            if (button(g, label, x, y + i * 42 * k, w, 36 * k, playing ? Theme.accent() : Theme.CARD, k)) {
                if (playing) Lyrics.stop();
                else Lyrics.play(song);
            }
        }
        float below = y + Math.max(1, Math.min(5, songs.size())) * 42 * k;
        if (pages > 1 && button(g, "Ещё (" + (page + 1) + "/" + pages + ")", x, below, w, 24 * k, Theme.CARD, k)) {
            page = (page + 1) % pages;
        }
        g.text("Музыку (mp3 или ogg) клади сюда:", x, below + 36 * k, 11 * k, false, Theme.MUTED);
        g.text("config/aurora/lyrics", x, below + 51 * k, 11 * k, true, Theme.accent());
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
        g.round(x, y, w, h, 12 * k, fill);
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
