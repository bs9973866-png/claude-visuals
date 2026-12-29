package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public final class InventoryElement extends HudElement {
    public InventoryElement() {
        super("inventory", "Inventory HUD", "Инвентарь на экране", false, 0.99f, 0.86f);
    }

    @Override
    public float width(Gfx g, float k) {
        return (9 * 26 + 10) * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return (3 * 26 + 10) * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        panel(g, x, y, width(g, k), height(g, k), k);
        for (int i = 0; i < 27; i++) {
            float sx = x + (6 + i % 9 * 26) * k, sy = y + (6 + i / 9 * 26) * k;
            g.round(sx, sy, 24 * k, 24 * k, 5 * k, 0x30FFFFFF);
            ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getInventory().getStack(9 + i);
            if (stack.isEmpty()) continue;
            g.item(stack, sx + 2 * k, sy + 2 * k, 20 * k);
            if (stack.getCount() > 1) {
                String n = String.valueOf(stack.getCount());
                g.overlayText(n, sx + 25 * k - g.textWidth(n, 12 * k, true), sy + 19 * k, 12 * k, 0xFF000000);
                g.overlayText(n, sx + 24 * k - g.textWidth(n, 12 * k, true), sy + 18 * k, 12 * k, Theme.TEXT);
            }
        }
    }
}
