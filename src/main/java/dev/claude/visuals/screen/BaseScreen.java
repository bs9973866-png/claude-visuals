package dev.claude.visuals.screen;

import dev.claude.visuals.Config;
import dev.claude.visuals.Input;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Polls the mouse every frame and exposes click edges in framebuffer pixels. */
abstract class BaseScreen extends Screen {
    protected float mx, my;
    protected boolean leftDown, leftClicked, rightClicked;
    protected boolean rightDown;
    private boolean first = true;
    protected final Anim open = new Anim();

    BaseScreen(String title) {
        super(Text.literal(title));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        double[] c = Input.cursor();
        mx = (float) c[0];
        my = (float) c[1];
        boolean l = Input.mouse(0), r = Input.mouse(1);
        leftClicked = !first && l && !leftDown;
        rightClicked = !first && r && !rightDown;
        leftDown = l;
        rightDown = r;
        first = false;

        Gfx g = Gfx.begin(context);
        g.alpha = open.to(1, Theme.speed());
        draw(g, Theme.scale(g.height));
        g.end();
    }

    protected abstract void draw(Gfx g, float k);

    protected boolean over(float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void removed() {
        first = true;
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
