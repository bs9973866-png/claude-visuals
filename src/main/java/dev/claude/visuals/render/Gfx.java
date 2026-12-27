package dev.claude.visuals.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Draws in real screen pixels (ignores GUI scale), so corners are
 * anti-aliased and TTF glyphs map 1:1 to the display.
 */
public final class Gfx {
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

    /** Rounded rectangle with anti-aliased corners. */
    public void round(float fx, float fy, float fw, float fh, float radius, int color) {
        int x = Math.round(fx), y = Math.round(fy), w = Math.round(fw), h = Math.round(fh);
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(Math.round(radius), Math.min(w, h) / 2));
        fill(x, y + r, x + w, y + h - r, color, 1f);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            double inset = r - Math.sqrt(r * r - dy * dy);
            int solid = (int) Math.ceil(inset);
            float edge = (float) (solid - inset);
            for (int yy : new int[] {y + row, y + h - 1 - row}) {
                fill(x + solid, yy, x + w - solid, yy + 1, color, 1f);
                if (edge > 0.02f) {
                    fill(x + solid - 1, yy, x + solid, yy + 1, color, edge);
                    fill(x + w - solid, yy, x + w - solid + 1, yy + 1, color, edge);
                }
            }
        }
    }

    public void circle(float cx, float cy, float r, int color) {
        round(cx - r, cy - r, r * 2, r * 2, r, color);
    }

    public void shadow(float x, float y, float w, float h, float radius, float size) {
        for (int i = 4; i >= 1; i--) {
            float grow = size * i / 4f;
            round(x - grow, y - grow + size * 0.3f, w + grow * 2, h + grow * 2, radius + grow, 0x12000000);
        }
    }

    private Text styled(String s, int size, boolean bold) {
        int px = Math.max(10, Math.min(48, (size + 1) / 2 * 2));
        Identifier id = Identifier.of("claudevisuals", (bold ? "bold_" : "medium_") + px);
        return Text.literal(s).setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(id)));
    }

    public int textWidth(String s, float size, boolean bold) {
        return font.getWidth(styled(s, Math.round(size), bold));
    }

    /** Draws text vertically centred on {@code cy}. */
    public void text(String s, float x, float cy, float size, boolean bold, int color) {
        int c = apply(color, 1f);
        if ((c >>> 24) < 8) return;
        int px = Math.round(size);
        // Minecraft puts the baseline 7 units below the draw position.
        int y = Math.round(cy + px * 0.36f - 7);
        ctx.drawText(font, styled(s, px, bold), Math.round(x), y, c, false);
    }

    public void textCentered(String s, float cx, float cy, float size, boolean bold, int color) {
        text(s, cx - textWidth(s, size, bold) / 2f, cy, size, bold, color);
    }
}
