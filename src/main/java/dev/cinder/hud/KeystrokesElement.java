package dev.cinder.hud;

import dev.cinder.Input;
import dev.cinder.module.HudElement;
import dev.cinder.module.Setting;
import dev.cinder.module.Theme;
import dev.cinder.render.Anim;
import dev.cinder.render.Gfx;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class KeystrokesElement extends HudElement {
    private final Setting mouse = add(Setting.toggle("mouse", "Кнопки мыши и CPS", true));
    private final Setting space = add(Setting.toggle("space", "Пробел", true));
    private final Anim[] press = {new Anim(), new Anim(), new Anim(), new Anim(), new Anim(), new Anim(), new Anim()};
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private boolean leftDown, rightDown;

    public KeystrokesElement() {
        super("keystrokes", "Keystrokes", "WASD, мышь и CPS", true, 0.008f, 0.5f);
    }

    /** Called every frame, so clicks are counted even between ticks. */
    public void poll() {
        boolean playing = MinecraftClient.getInstance().currentScreen == null;
        long now = System.currentTimeMillis();
        boolean l = playing && Input.mouse(0), r = playing && Input.mouse(1);
        if (l && !leftDown) left.add(now);
        if (r && !rightDown) right.add(now);
        leftDown = l;
        rightDown = r;
        while (!left.isEmpty() && now - left.peek() > 1000) left.poll();
        while (!right.isEmpty() && now - right.peek() > 1000) right.poll();
    }

    @Override
    public float width(Gfx g, float k) {
        return 128 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return (84 + (mouse.on() ? 44 : 0) + (space.on() ? 28 : 0)) * k;
    }

    private void cap(Gfx g, int index, boolean down, String label, String sub, float x, float y, float w, float h, float k) {
        float t = press[index].to(down ? 1 : 0, Theme.speed() * 2);
        float r = Math.min(Theme.ROUNDING.value, 10) * k;
        g.round(x, y, w, h, r, Theme.mix(Theme.hudBackground(), Theme.gradient(index / 6f), t));
        g.rect(x + r, y + h - 2 * k, w - r * 2, 2 * k, Theme.gradient(index / 6f));
        if (sub == null) {
            g.textCentered(label, x + w / 2, y + h / 2, 16 * k, true, Theme.TEXT);
        } else {
            g.textCentered(label, x + w / 2, y + h / 2 - 7 * k, 14 * k, true, Theme.TEXT);
            g.textCentered(sub, x + w / 2, y + h / 2 + 9 * k, 12 * k, false, Theme.mix(Theme.MUTED, Theme.TEXT, t));
        }
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        boolean playing = MinecraftClient.getInstance().currentScreen == null;
        float s = 40 * k, gap = 4 * k;
        cap(g, 0, playing && Input.key(GLFW.GLFW_KEY_W), "W", null, x + s + gap, y, s, s, k);
        cap(g, 1, playing && Input.key(GLFW.GLFW_KEY_A), "A", null, x, y + s + gap, s, s, k);
        cap(g, 2, playing && Input.key(GLFW.GLFW_KEY_S), "S", null, x + s + gap, y + s + gap, s, s, k);
        cap(g, 3, playing && Input.key(GLFW.GLFW_KEY_D), "D", null, x + (s + gap) * 2, y + s + gap, s, s, k);
        float cy = y + (s + gap) * 2;
        float half = (128 * k - gap) / 2;
        if (mouse.on()) {
            cap(g, 4, leftDown, "ЛКМ", left.size() + " CPS", x, cy, half, s, k);
            cap(g, 5, rightDown, "ПКМ", right.size() + " CPS", x + half + gap, cy, half, s, k);
            cy += s + gap;
        }
        if (space.on()) {
            boolean down = playing && Input.key(GLFW.GLFW_KEY_SPACE);
            cap(g, 6, down, "", null, x, cy, 128 * k, 24 * k, k);
            g.round(x + 44 * k, cy + 11 * k, 40 * k, 3 * k, k, Theme.TEXT);
        }
    }
}
