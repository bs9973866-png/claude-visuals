package dev.claude.visuals.module;

import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.screen.HudEditorScreen;
import net.minecraft.client.MinecraftClient;

public abstract class HudElement extends Module {
    /** Position as a fraction of the free screen space, so it survives resizes. */
    public float fx, fy;
    public final float defaultX, defaultY;

    protected HudElement(String id, String name, String description, boolean enabled, float x, float y) {
        super(id, name, description, Category.HUD, enabled);
        this.fx = this.defaultX = x;
        this.fy = this.defaultY = y;
    }

    protected HudElement(String id, String name, String description, boolean enabled, float x, float y,
            Category category) {
        super(id, name, description, category, enabled);
        this.fx = this.defaultX = x;
        this.fy = this.defaultY = y;
    }

    /** True in the HUD editor, where empty elements should show a sample. */
    protected static boolean editing() {
        return MinecraftClient.getInstance().currentScreen instanceof HudEditorScreen;
    }

    public abstract float width(Gfx g, float k);

    public abstract float height(Gfx g, float k);

    public abstract void draw(Gfx g, float x, float y, float k);

    public float x(Gfx g, float k) {
        return Math.round(fx * Math.max(0, g.width - width(g, k)));
    }

    public float y(Gfx g, float k) {
        return Math.round(fy * Math.max(0, g.height - height(g, k)));
    }

    protected static void panel(Gfx g, float x, float y, float w, float h, float k) {
        float r = Theme.ROUNDING.value * k;
        if (Theme.OPACITY.value > 40) g.shadow(x, y, w, h, r, 8 * k);
        g.round(x, y, w, h, r, Theme.hudBackground());
    }
}
