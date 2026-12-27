package dev.claude.visuals.screen;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Setting;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.module.ViewModelModule;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Arm;

/** Drag the hands with the mouse, resize them with the wheel. */
public final class HandEditorScreen extends BaseScreen {
    private ViewModelModule.Hand dragging, turning, selected;
    private float lastX, lastY;

    public HandEditorScreen() {
        super("Hand Editor");
        Modules.VIEWMODEL.enabled = true;
    }

    /** No blur or darkening: the hands must stay visible. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    private ViewModelModule.Hand handAt(float x, float screenWidth) {
        boolean rightSide = x > screenWidth / 2;
        boolean mainIsRight = client.player == null || client.player.getMainArm() == Arm.RIGHT;
        return rightSide == mainIsRight ? Modules.VIEWMODEL.main : Modules.VIEWMODEL.off;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        ViewModelModule.Hand hand = handAt((float) mouseX, width);
        hand.scale.set(hand.scale.value + (float) vertical * 5);
        selected = hand;
        return true;
    }

    private static void nudge(Setting s, float delta) {
        s.value = Math.max(s.min, Math.min(s.max, s.value + delta));
    }

    @Override
    protected void draw(Gfx g, float k) {
        if (!leftDown) dragging = null;
        if (!rightDown) turning = null;

        float perPixel = 1.008f / g.height; // world units at the depth of the hand (70° FOV)
        if (dragging != null) {
            nudge(dragging.x, (mx - lastX) * perPixel);
            nudge(dragging.y, -(my - lastY) * perPixel);
        }
        if (turning != null) {
            nudge(turning.yaw, (mx - lastX) * 0.3f);
            nudge(turning.pitch, (my - lastY) * 0.3f);
        }
        lastX = mx;
        lastY = my;

        float w = 520 * k, x = (g.width - w) / 2f, y = 24 * k;
        g.round(x, y, w, 76 * k, 14 * k, Theme.hudBackground());
        g.textCentered("ЛКМ: двигать   Колесо: размер   ПКМ: вращать", g.width / 2f, y + 22 * k, 16 * k, true,
                Theme.TEXT);
        float bw = 140 * k, bh = 32 * k, by = y + 38 * k;
        boolean reset = button(g, "Сбросить", g.width / 2f - bw - 5 * k, by, bw, bh, Theme.CARD, k);
        boolean done = button(g, "Готово", g.width / 2f + 5 * k, by, bw, bh, Theme.accent(), k);
        if (selected != null) {
            g.textCentered("Размер " + Math.round(selected.scale.value) + "%", g.width / 2f, y + 96 * k, 14 * k, false,
                    Theme.TEXT);
        }

        if (leftClicked && reset) {
            Modules.VIEWMODEL.main.reset();
            Modules.VIEWMODEL.off.reset();
        } else if (leftClicked && done) {
            client.setScreen(new ClickGuiScreen());
        } else if (leftClicked) {
            dragging = selected = handAt(mx, g.width);
        } else if (rightClicked) {
            turning = selected = handAt(mx, g.width);
        }
    }

    private boolean button(Gfx g, String label, float x, float y, float w, float h, int color, float k) {
        g.round(x, y, w, h, 9 * k, color);
        g.textCentered(label, x + w / 2, y + h / 2, 14 * k, true, Theme.TEXT);
        return over(x, y, w, h);
    }
}
