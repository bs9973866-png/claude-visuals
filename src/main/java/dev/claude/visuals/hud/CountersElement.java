package dev.claude.visuals.hud;

import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class CountersElement extends HudElement {
    private static final Item[][] GROUPS = {{Items.TOTEM_OF_UNDYING},
            {Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE}, {Items.ENDER_PEARL},
            {Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW}};

    public CountersElement() {
        super("counters", "Item Counter", "Тотемы, гэплы, перлы", false, 0.36f, 0.82f, Category.COMBAT);
    }

    /** How many of these items are in the inventory and offhand. */
    public static int count(Item... items) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return 0;
        PlayerInventory inventory = mc.player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            for (Item item : items) {
                if (stack.isOf(item)) total += stack.getCount();
            }
        }
        return total;
    }

    @Override
    public float width(Gfx g, float k) {
        return (GROUPS.length * 44 + 8) * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 50 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        panel(g, x, y, width(g, k), height(g, k), k);
        for (int i = 0; i < GROUPS.length; i++) {
            float cx = x + (4 + i * 44 + 22) * k;
            int n = count(GROUPS[i]);
            g.item(new ItemStack(GROUPS[i][0]), cx - 12 * k, y + 5 * k, 24 * k);
            g.textCentered(String.valueOf(n), cx, y + 39 * k, 14 * k, true, n == 0 ? Theme.MUTED : Theme.TEXT);
        }
    }
}
