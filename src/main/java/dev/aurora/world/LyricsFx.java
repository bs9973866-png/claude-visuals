package dev.aurora.world;

import dev.aurora.lyrics.Lyrics;
import dev.aurora.module.Modules;
import dev.aurora.module.Theme;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Lyric lines floating in the world, appearing word by word. */
final class LyricsFx {
    private LyricsFx() {}

    private static final Style FONT =
            Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("aurora", "title_48")));

    private static final class Floating {
        final List<Text> words = new ArrayList<>();
        final float duration;
        Vec3d at;
        float age, gone;
        boolean over;

        Floating(String line, float duration, Vec3d at) {
            for (String word : line.split("\\s+")) words.add(Text.literal(word).setStyle(FONT));
            this.duration = duration;
            this.at = at;
        }
    }

    private static final List<Floating> LINES = new ArrayList<>();
    private static int shown = -1;
    private static int side = 1;
    private static String song;

    static void clear() {
        LINES.clear();
        shown = -1;
    }

    private static Vec3d place(MinecraftClient mc, int side) {
        double yaw = Math.toRadians(mc.player.getYaw());
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-forward.z, 0, forward.x);
        Vec3d eye = mc.player.getEyePos();
        return eye.add(forward.multiply(7)).add(right.multiply(side * 1.6)).add(0, side > 0 ? 1.5 : 0.7, 0);
    }

    private static void update(MinecraftClient mc, float dt) {
        String now = Lyrics.current();
        if (now == null || !now.equals(song)) {
            song = now;
            shown = -1;
            for (Floating f : LINES) f.over = true;
        }
        int index = now == null ? -1 : Lyrics.index();
        if (index != shown) {
            shown = index;
            for (Floating f : LINES) f.over = true;
            if (index >= 0 && !Lyrics.lines().get(index).text().isEmpty() && (int) Modules.LYRICS.mode.value != 2) {
                side = -side;
                LINES.add(new Floating(Lyrics.lines().get(index).text(), Lyrics.duration(index), place(mc, side)));
            }
        }
        for (Iterator<Floating> it = LINES.iterator(); it.hasNext();) {
            Floating f = it.next();
            f.age += dt;
            if (f.over) f.gone += dt;
            if (f.gone > 1.2f) it.remove();
            else if (!f.over && (int) Modules.LYRICS.mode.value == 1) {
                Vec3d target = place(mc, 0);
                f.at = f.at.lerp(target.add(0, -0.5, 0), Math.min(1, dt * 5));
            }
        }
    }

    /** A few drifting lights around the line being sung. */
    static void sparkles(Shapes s, MinecraftClient mc) {
        if (!Modules.LYRICS.enabled) return;
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        for (Floating f : LINES) {
            float fade = Math.min(1, f.age * 2) * Math.max(0, 1 - f.gone);
            for (int i = 0; i < 14; i++) {
                double a = i * 2.4 + time * 0.4, r = 1.1 + (i % 5) * 0.35;
                s.glow(f.at.x + Math.cos(a) * r, f.at.y + Math.sin(time * 0.9 + i) * 0.55,
                        f.at.z + Math.sin(a) * r * 0.5, 0.025f + (i % 3) * 0.012f,
                        Shapes.alpha(Theme.gradient((i % 7) / 6f), fade * 0.8f));
            }
        }
    }

    static void text(WorldRenderContext context, MinecraftClient mc, float dt) {
        if (!Modules.LYRICS.enabled) {
            clear();
            return;
        }
        update(mc, dt);
        if (LINES.isEmpty()) return;
        TextRenderer font = mc.textRenderer;
        var camera = mc.gameRenderer.getCamera();
        Vec3d cam = camera.getCameraPos();
        MatrixStack matrices = context.matrices();
        float scale = 0.0115f * Modules.LYRICS.size.value / 100f;
        int space = Math.round(13);

        for (Floating f : LINES) {
            // Break long lines into rows of about 420 font pixels.
            List<int[]> rows = new ArrayList<>(); // first word, end, width
            int from = 0, width = 0;
            for (int i = 0; i < f.words.size(); i++) {
                int w = font.getWidth(f.words.get(i));
                if (i > from && width + space + w > 420) {
                    rows.add(new int[] {from, i, width});
                    from = i;
                    width = 0;
                }
                width += (i > from ? space : 0) + w;
            }
            rows.add(new int[] {from, f.words.size(), width});

            matrices.push();
            matrices.translate(f.at.x - cam.x, f.at.y - cam.y + f.gone * 0.8, f.at.z - cam.z);
            matrices.multiply(camera.getRotation());
            matrices.scale(scale, -scale, scale);
            float reveal = Math.min(f.duration * 0.65f, 3.5f) / f.words.size();
            float y = -rows.size() * 27f;
            for (int[] row : rows) {
                float x = -row[2] / 2f;
                for (int i = row[0]; i < row[1]; i++) {
                    Text word = f.words.get(i);
                    float t = Math.max(0, Math.min(1, (f.age - i * reveal) * 4));
                    float alpha = t * Math.max(0, 1 - f.gone / 1.2f);
                    int a = Math.round(alpha * 255);
                    if (a > 8) {
                        boolean newest = !f.over && f.age < (i + 1) * reveal + 0.25f;
                        int rgb = (newest ? Theme.accent() : 0xFFFFFF) & 0xFFFFFF;
                        float rise = (1 - t) * (1 - t) * 22;
                        var matrix = matrices.peek().getPositionMatrix();
                        // A tinted copy underneath reads as a soft coloured edge.
                        font.draw(word, x + 2.5f, y + rise + 2.5f,
                                (Math.round(a * 0.6f) << 24) | (Theme.accent2() & 0xFFFFFF), false, matrix,
                                context.consumers(), TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
                        font.draw(word, x, y + rise, (a << 24) | rgb, false, matrix, context.consumers(),
                                TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
                    }
                    x += font.getWidth(word) + space;
                }
                y += 54;
            }
            matrices.pop();
        }
    }
}
