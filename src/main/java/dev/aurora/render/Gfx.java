package dev.aurora.render;

import dev.aurora.module.Theme;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Draws in real screen pixels (ignores GUI scale), so corners are
 * anti-aliased and TTF glyphs map 1:1 to the display.
 */
public final class Gfx {
    private static final int MAX_RADIUS = 64;
    private static final Identifier[] CIRCLES = new Identifier[MAX_RADIUS + 1];

    static {
        for (int r = 1; r <= MAX_RADIUS; r++) {
            CIRCLES[r] = Identifier.of("aurora", "textures/gui/circle_" + r + ".png");
        }
    }

    private final DrawContext ctx;
    private final TextRenderer font;
    public final int width, height;
    /** Global opacity multiplier, used by fade animations. */
    public float alpha = 1f;

    private Gfx(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        this.ctx = ctx;
        this.font = mc.textRenderer;
        this.width = mc.getWindow().getFramebufferWidth();
        this.height = mc.getWindow().getFramebufferHeight();
        double scale = mc.getWindow().getScaleFactor();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale((float) (1.0 / scale), (float) (1.0 / scale));
    }

    public static Gfx begin(DrawContext ctx) {
        return new Gfx(ctx);
    }

    public void end() {
        ctx.getMatrices().popMatrix();
    }

    private int apply(int color, float coverage) {
        int a = Math.round((color >>> 24) * alpha * coverage);
        return (Math.max(0, Math.min(255, a)) << 24) | (color & 0xFFFFFF);
    }

    private void fill(int x1, int y1, int x2, int y2, int color, float coverage) {
        int c = apply(color, coverage);
        if ((c >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;
        ctx.fill(x1, y1, x2, y2, c);
    }

    public void rect(float x, float y, float w, float h, int color) {
        fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), color, 1f);
    }

    /**
     * Rounded rectangle: three quads plus four corners taken from a pre-rendered
     * anti-aliased circle. Keep the quad count low, the GUI renderer is slow with
     * thousands of small elements.
     */
    public void round(float fx, float fy, float fw, float fh, float radius, int color) {
        int x = Math.round(fx), y = Math.round(fy), w = Math.round(fw), h = Math.round(fh);
        int c = apply(color, 1f);
        if (w <= 0 || h <= 0 || (c >>> 24) == 0) return;
        int r = Math.max(0, Math.min(MAX_RADIUS, Math.min(Math.round(radius), Math.min(w, h) / 2)));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, c);
            return;
        }
        if (h > r * 2) ctx.fill(x, y + r, x + w, y + h - r, c);
        if (w > r * 2) {
            ctx.fill(x + r, y, x + w - r, y + r, c);
            ctx.fill(x + r, y + h - r, x + w - r, y + h, c);
        }
        Identifier circle = CIRCLES[r];
        corner(circle, x, y, 0, 0, r, c);
        corner(circle, x + w - r, y, r, 0, r, c);
        corner(circle, x, y + h - r, 0, r, r, c);
        corner(circle, x + w - r, y + h - r, r, r, r, c);
    }

    private void corner(Identifier circle, int x, int y, int u, int v, int r, int color) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, circle, x, y, u, v, r, r, r * 2, r * 2, color);
    }

    /** Vertical gradient. */
    public void gradient(float x, float y, float w, float h, int top, int bottom) {
        ctx.fillGradient(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), apply(top, 1f),
                apply(bottom, 1f));
    }

    public void circle(float cx, float cy, float r, int color) {
        round(cx - r, cy - r, r * 2, r * 2, r, color);
    }

    public void shadow(float x, float y, float w, float h, float radius, float size) {
        float grow = size / 2f;
        round(x - grow, y - grow + size * 0.3f, w + grow * 2, h + grow * 2, radius + grow, 0x30000000);
    }

    private static final Map<String, Style> STYLES = new HashMap<>();
    /** Recently drawn strings, so text is not rebuilt and re-measured every frame. */
    private static final Map<String, Line> LINES = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Line> eldest) {
            return size() > 600;
        }
    };

    private static Style style(int size, boolean bold) {
        int px = Math.max(10, Math.min(48, (size + 1) / 2 * 2));
        return STYLES.computeIfAbsent((bold ? "bold_" : "medium_") + px,
                name -> Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("aurora", name))));
    }

    private record Line(OrderedText text, int width) {}

    private Line line(String s, int size, boolean bold) {
        String key = (bold ? 'b' : 'm') + Integer.toString(size) + ':' + s;
        Line line = LINES.get(key);
        if (line == null) {
            Text text = Text.literal(s).setStyle(style(size, bold));
            line = new Line(text.asOrderedText(), font.getWidth(text));
            LINES.put(key, line);
        }
        return line;
    }

    public int textWidth(String s, float size, boolean bold) {
        return line(s, Math.round(size), bold).width();
    }

    private Text styled(Text text, int size, boolean bold) {
        // Children inherit the font, so server colours survive.
        return Text.empty().setStyle(style(size, bold)).append(text);
    }

    public int textWidth(Text s, float size, boolean bold) {
        return font.getWidth(styled(s, Math.round(size), bold));
    }

    public void text(Text s, float x, float cy, float size, boolean bold, int color) {
        int c = apply(color, 1f);
        if ((c >>> 24) < 8) return;
        int px = Math.round(size);
        ctx.drawText(font, styled(s, px, bold), Math.round(x), Math.round(cy + px * 0.36f - 7), c, false);
    }

    /** An item icon scaled to {@code size} pixels. */
    public void item(ItemStack stack, float x, float y, float size) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(Math.round(x), Math.round(y));
        ctx.getMatrices().scale(size / 16f, size / 16f);
        ctx.drawItem(stack, 0, 0);
        ctx.getMatrices().popMatrix();
    }

    /** A piece of liquid glass; falls back to a translucent panel. */
    public void glass(float fx, float fy, float fw, float fh, float radius, int tint) {
        int x = Math.round(fx), y = Math.round(fy), w = Math.round(fw), h = Math.round(fh);
        if (w <= 0 || h <= 0 || alpha < 0.02f) return;
        int r = Math.max(0, Math.min(Math.round(radius), Math.min(w, h) / 2));
        if (Glass.draw(ctx, x, y, w, h, r, tint, alpha)) return;
        round(x, y, w, h, r, Theme.mix(tint, 0xFF2A2C4A, 0.35f) | 0x80000000);
        round(x + r, y, w - r * 2, Math.max(1, h / 90f), 0, 0x55FFFFFF);
    }

    /** The northern-lights sky over the whole screen; a gradient if shaders are unavailable. */
    public void sky() {
        if (!Glass.backdrop(ctx, width, height)) gradient(0, 0, width, height, 0xFF0A1030, 0xFF12343A);
    }

    /** A HUD panel. */
    public void panel(float x, float y, float w, float h, float k) {
        shadow(x, y, w, h, Theme.ROUNDING.value * k, 8 * k);
        glass(x, y, w, h, Theme.ROUNDING.value * k, Theme.tint());
    }

    /** Horizontal gradient, built from a few strips. */
    public void hgradient(float x, float y, float w, float h, int left, int right) {
        if (w <= 0 || h <= 0) return;
        int steps = left == right ? 1 : Math.max(1, Math.min(32, Math.round(w / 6)));
        for (int i = 0; i < steps; i++) {
            float t = steps == 1 ? 0 : i / (float) (steps - 1);
            rect(x + w * i / steps, y, w * (i + 1) / steps - w * i / steps + 0.5f, h, Theme.mix(left, right, t));
        }
    }

    private static Style titleStyle(int size) {
        int px = Math.max(12, Math.min(96, (size + 2) / 4 * 4));
        return STYLES.computeIfAbsent("title_" + px,
                name -> Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("aurora", name))));
    }

    private Line titleLine(String s, int size) {
        return LINES.computeIfAbsent("t" + size + ':' + s, key -> {
            Text text = Text.literal(s).setStyle(titleStyle(size));
            return new Line(text.asOrderedText(), font.getWidth(text));
        });
    }

    public int titleWidth(String s, float size) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += titleLine(s.substring(i, i + 1), Math.round(size)).width();
        return w;
    }

    /** Heading text with the theme gradient running across its letters. */
    public void title(String s, float x, float cy, float size, int left, int right) {
        int px = Math.round(size);
        int y = Math.round(cy + px * 0.36f - 7);
        float tx = x;
        for (int i = 0; i < s.length(); i++) {
            Line line = titleLine(s.substring(i, i + 1), px);
            int c = apply(Theme.mix(left, right, s.length() < 2 ? 0 : i / (float) (s.length() - 1)), 1f);
            if ((c >>> 24) >= 8) ctx.drawText(font, line.text(), Math.round(tx), y, c, false);
            tx += line.width();
        }
    }

    /** Small text drawn above item icons. */
    public void overlayText(String s, float x, float cy, float size, int color) {
        ctx.createNewRootLayer();
        text(s, x, cy, size, true, color);
    }

    /** The flame logo centred on a point, tinted with the theme colours. */
    public void logo(float cx, float cy, float size) {
        int n = Math.max(16, Math.min(256, Math.round(size / 4) * 4));
        layer("logo_", cx, cy, n, apply(Theme.accent(), 1f));
        layer("core_", cx, cy, n, apply(Theme.accent2(), 1f));
    }

    private void layer(String name, float cx, float cy, int n, int color) {
        if ((color >>> 24) == 0) return;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aurora", "textures/gui/" + name + n + ".png"),
                Math.round(cx - n / 2f), Math.round(cy - n / 2f), 0, 0, n, n, n, n, color);
    }

    /** One of the menu icons, centred on a point. */
    public void icon(String name, float cx, float cy, float size, int color) {
        int c = apply(color, 1f);
        if ((c >>> 24) == 0) return;
        int n = Math.max(20, Math.min(96, Math.round(size / 4) * 4));
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED,
                Identifier.of("aurora", "textures/gui/ic_" + name + "_" + n + ".png"),
                Math.round(cx - n / 2f), Math.round(cy - n / 2f), 0, 0, n, n, n, n, c);
    }

    /** Draws text vertically centred on {@code cy}. */
    public void text(String s, float x, float cy, float size, boolean bold, int color) {
        int c = apply(color, 1f);
        if ((c >>> 24) < 8) return;
        int px = Math.round(size);
        // Minecraft puts the baseline 7 units below the draw position.
        int y = Math.round(cy + px * 0.36f - 7);
        ctx.drawText(font, line(s, px, bold).text(), Math.round(x), y, c, false);
    }

    public void textCentered(String s, float cx, float cy, float size, boolean bold, int color) {
        text(s, cx - textWidth(s, size, bold) / 2f, cy, size, bold, color);
    }
}
